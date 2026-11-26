package club.itstudio.manager.security;

import club.itstudio.manager.entity.User;
import club.itstudio.manager.entity.UserRole;
import club.itstudio.manager.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class CustomOidcUserService extends OidcUserService {

    static final String AVATAR_SOURCE_LOCAL = "LOCAL";
    static final String AVATAR_SOURCE_OIDC = "OIDC";
    static final String LOCAL_AVATAR_PREFIX = "/api/uploads/avatars/";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserRole defaultRole;

    public CustomOidcUserService(UserRepository userRepository,
                                 PasswordEncoder passwordEncoder,
                                 @Value("${app.security.default-role:RESERVATION_USER}") String defaultRole) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.defaultRole = UserRole.valueOf(defaultRole);
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(isolation = org.springframework.transaction.annotation.Isolation.READ_COMMITTED)
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        OidcUser oidcUser = super.loadUser(userRequest);

        String provider = userRequest.getClientRegistration().getRegistrationId();
        User domainUser = synchronizeUser(oidcUser, provider);

        List<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_" + domainUser.getRole().name()));

        return new CustomOidcUser(authorities, oidcUser.getIdToken(), oidcUser.getUserInfo(), domainUser);
    }

    private User synchronizeUser(OidcUser oidcUser, String provider) {
        String externalId = oidcUser.getSubject();
        String email = oidcUser.getEmail();
        String fullName = oidcUser.getFullName();
        String preferredUsername = oidcUser.getClaimAsString("preferred_username");
        String picture = oidcUser.getClaimAsString("ouc_real_profile_picture");

        Optional<User> optionalUser = userRepository.findByExternalIdAndAuthProvider(externalId, provider);
        User user = optionalUser.orElseGet(() -> {
            if (StringUtils.hasText(email)) {
                return userRepository.findByEmail(email).orElse(null);
            }
            return null;
        });

        if (user != null && !Boolean.TRUE.equals(user.getActive())) {
            throw new OAuth2AuthenticationException(new OAuth2Error("account_disabled"), "账号已停用，请联系管理员");
        }
        if (optionalUser.isEmpty() && user != null) {
            // Never silently attach an unverified email to an existing identity.
            if (!Boolean.TRUE.equals(oidcUser.getEmailVerified()) || !AccountIdentity.isLocal(user)) {
                throw new OAuth2AuthenticationException(new OAuth2Error("account_link_required"), "邮箱对应账号无法自动关联，请联系管理员");
            }
        }

        boolean isNewUser = false;
        if (user == null) {
            user = new User();
            user.setUsername(StringUtils.hasText(preferredUsername)
                    ? preferredUsername
                    : (StringUtils.hasText(email) ? email : externalId));
            if (userRepository.existsByUsername(user.getUsername())) {
                throw new OAuth2AuthenticationException(new OAuth2Error("username_conflict"), "用户名已存在，请联系管理员关联账号");
            }
            user.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
            user.setRole(defaultRole);
            user.setActive(true);
            isNewUser = true;
        }

        user.setEmail(email);
        user.setFullName(StringUtils.hasText(fullName) ? fullName : user.getUsername());
        user.setAuthProvider(provider);
        user.setExternalId(externalId);
        // A locally uploaded avatar is an explicit user action and must not be
        // overwritten by the identity provider on every login.
        if (!hasLocalAvatar(user)) {
            if (StringUtils.hasText(picture)) {
                user.setAvatarUrl(picture);
                user.setAvatarSource(AVATAR_SOURCE_OIDC);
            } else if (StringUtils.hasText(oidcUser.getPicture())) {
                user.setAvatarUrl(oidcUser.getPicture());
                user.setAvatarSource(AVATAR_SOURCE_OIDC);
            }
        }

        // 如果用户没有角色（因历史数据），补上默认角色
        if (user.getRole() == null) {
            user.setRole(defaultRole);
        }

        if (isNewUser) {
            return userRepository.save(user);
        } else {
            return userRepository.save(user);
        }
    }

    /**
     * 兼容旧数据：升级前上传的头像没有 avatarSource，但其 URL 必然是本地头像前缀。
     * 显式 LOCAL 优先；空来源时用本地路径兜底，防止历史头像被 OIDC 覆盖。
     */
    static boolean hasLocalAvatar(User user) {
        if (AVATAR_SOURCE_LOCAL.equals(user.getAvatarSource())) {
            return true;
        }
        return !StringUtils.hasText(user.getAvatarSource())
                && StringUtils.hasText(user.getAvatarUrl())
                && user.getAvatarUrl().startsWith(LOCAL_AVATAR_PREFIX);
    }
}


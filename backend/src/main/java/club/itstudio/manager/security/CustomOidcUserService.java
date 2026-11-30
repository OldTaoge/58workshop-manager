package club.itstudio.manager.security;

import club.itstudio.manager.entity.Department;
import club.itstudio.manager.entity.User;
import club.itstudio.manager.entity.UserRole;
import club.itstudio.manager.repository.UserRepository;
import club.itstudio.manager.service.DirectoryMutationLock;
import club.itstudio.manager.service.DirectorySyncService;
import org.springframework.beans.factory.annotation.Autowired;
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
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CustomOidcUserService extends OidcUserService {

    static final String AVATAR_SOURCE_LOCAL = "LOCAL";
    static final String AVATAR_SOURCE_OIDC = "OIDC";
    static final String LOCAL_AVATAR_PREFIX = "/api/uploads/avatars/";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final DirectorySyncService directorySync;
    private final DirectoryMutationLock directoryLock;
    private final UserRole defaultRole;

    public CustomOidcUserService(UserRepository userRepository,
                                 PasswordEncoder passwordEncoder,
                                 String defaultRole) {
        this(userRepository, passwordEncoder, null, null, defaultRole);
    }

    public CustomOidcUserService(UserRepository userRepository,
                                 PasswordEncoder passwordEncoder,
                                 DirectorySyncService directorySync,
                                 String defaultRole) {
        this(userRepository, passwordEncoder, directorySync, null, defaultRole);
    }

    @Autowired
    public CustomOidcUserService(UserRepository userRepository,
                                 PasswordEncoder passwordEncoder,
                                 DirectorySyncService directorySync,
                                 DirectoryMutationLock directoryLock,
                                 @Value("${app.security.default-role:RESERVATION_USER}") String defaultRole) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.directorySync = directorySync;
        this.directoryLock = directoryLock;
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

    static String normalizeOucId(String raw) {
        if (!StringUtils.hasText(raw)) {
            return null;
        }
        String trimmed = raw.trim();
        if (trimmed.length() > 50) {
            throw new OAuth2AuthenticationException(new OAuth2Error("invalid_ouc_id"), "学工号格式异常，请联系管理员");
        }
        return trimmed;
    }

    private User synchronizeUser(OidcUser oidcUser, String provider) {
        String externalId = oidcUser.getSubject();
        String email = oidcUser.getEmail();
        String fullName = oidcUser.getFullName();
        String preferredUsername = oidcUser.getClaimAsString("preferred_username");
        String oucId = normalizeOucId(oidcUser.getClaimAsString("ouc_id"));
        String picture = oidcUser.getClaimAsString("ouc_real_profile_picture");

        Optional<User> optionalUser = userRepository.findByExternalIdAndAuthProvider(externalId, provider);
        if (optionalUser.isPresent() && !Boolean.TRUE.equals(optionalUser.get().getActive())) {
            throw new OAuth2AuthenticationException(new OAuth2Error("account_disabled"), "账号已停用，请联系管理员");
        }
        boolean needsDirectoryLock = optionalUser.isEmpty()
                || (oucId != null && !Objects.equals(optionalUser.get().getOucId(), oucId));
        if (needsDirectoryLock && directoryLock != null) {
            directoryLock.lock();
            optionalUser = userRepository.findByExternalIdAndAuthProvider(externalId, provider);
        }
        User user = null;
        boolean isNewUser = false;
        String previousUsername = null;
        String previousFullName = null;
        String previousAvatarUrl = null;

        if (optionalUser.isPresent()) {
            user = optionalUser.get();
            if (!Boolean.TRUE.equals(user.getActive())) {
                throw new OAuth2AuthenticationException(new OAuth2Error("account_disabled"), "账号已停用，请联系管理员");
            }
            previousUsername = user.getUsername();
            previousFullName = user.getFullName();
            previousAvatarUrl = user.getAvatarUrl();
            if (oucId != null && !Objects.equals(user.getOucId(), oucId)) {
                Optional<User> existingByOucId = userRepository.findByOucId(oucId);
                if (existingByOucId.isPresent() && !Objects.equals(existingByOucId.get().getId(), user.getId())) {
                    throw new OAuth2AuthenticationException(new OAuth2Error("ouc_id_conflict"), "学工号已关联其他账号，请联系管理员");
                }
                user.setOucId(oucId);
            }
        } else if (oucId != null) {
            Optional<User> pendingCandidate = userRepository.findByOucIdForUpdate(oucId);
            if (pendingCandidate.isPresent()) {
                User candidate = pendingCandidate.get();
                if (!Boolean.TRUE.equals(candidate.getActive())) {
                    throw new OAuth2AuthenticationException(new OAuth2Error("account_disabled"), "账号已停用，请联系管理员");
                }
                if (!AccountIdentity.isPendingOidc(candidate)) {
                    throw new OAuth2AuthenticationException(new OAuth2Error("ouc_id_conflict"), "学工号已关联其他账号，请联系管理员");
                }
                user = candidate;
                previousUsername = user.getUsername();
                previousFullName = user.getFullName();
                previousAvatarUrl = user.getAvatarUrl();
                if (StringUtils.hasText(preferredUsername)) {
                    String trimmedPref = preferredUsername.trim();
                    if (!Objects.equals(user.getUsername(), trimmedPref)
                            && trimmedPref.length() <= 50
                            && !userRepository.existsByUsername(trimmedPref)) {
                        user.setUsername(trimmedPref);
                    }
                }
            }
        }

        if (user == null && StringUtils.hasText(email)) {
            User byEmail = userRepository.findByEmail(email).orElse(null);
            if (byEmail != null) {
                if (!Boolean.TRUE.equals(byEmail.getActive())) {
                    throw new OAuth2AuthenticationException(new OAuth2Error("account_disabled"), "账号已停用，请联系管理员");
                }
                // Never silently attach an unverified email to an existing identity.
                if (!Boolean.TRUE.equals(oidcUser.getEmailVerified()) || !AccountIdentity.isLocal(byEmail)) {
                    throw new OAuth2AuthenticationException(new OAuth2Error("account_link_required"), "邮箱对应账号无法自动关联，请联系管理员");
                }
                if (oucId != null) {
                    if (byEmail.getOucId() != null && !Objects.equals(byEmail.getOucId(), oucId)) {
                        throw new OAuth2AuthenticationException(new OAuth2Error("ouc_id_conflict"), "学工号已关联其他账号，请联系管理员");
                    }
                    byEmail.setOucId(oucId);
                }
                user = byEmail;
                previousUsername = user.getUsername();
                previousFullName = user.getFullName();
                previousAvatarUrl = user.getAvatarUrl();
            }
        }

        if (user == null) {
            user = new User();
            String desiredUsername = StringUtils.hasText(preferredUsername)
                    ? preferredUsername.trim()
                    : (oucId != null ? oucId : (StringUtils.hasText(email) ? email.trim() : externalId));
            user.setUsername(desiredUsername);
            if (userRepository.existsByUsername(user.getUsername())) {
                throw new OAuth2AuthenticationException(new OAuth2Error("username_conflict"), "用户名已存在，请联系管理员关联账号");
            }
            user.setOucId(oucId);
            user.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
            user.setRole(defaultRole);
            user.setActive(true);
            isNewUser = true;
        }

        user.setEmail(email);
        if (StringUtils.hasText(fullName)) {
            user.setFullName(fullName.trim());
        } else if (!StringUtils.hasText(user.getFullName())) {
            user.setFullName(user.getUsername());
        }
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

        User saved = userRepository.save(user);
        User effective = saved != null ? saved : user;
        if (!isNewUser && directorySync != null && effective.getId() != null
                && (!Objects.equals(previousUsername, effective.getUsername())
                    || !Objects.equals(previousFullName, effective.getFullName())
                    || !Objects.equals(previousAvatarUrl, effective.getAvatarUrl()))) {
            Set<Long> departmentIds = effective.getDepartments() == null ? Set.of()
                    : effective.getDepartments().stream()
                            .map(Department::getId)
                            .filter(Objects::nonNull)
                            .collect(Collectors.toCollection(HashSet::new));
            directorySync.usersChanged(Set.of(effective.getId()), departmentIds);
        }
        return effective;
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


package club.itstudio.manager.security;

import club.itstudio.manager.entity.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.OidcUserInfo;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;

import java.util.Collection;

public class CustomOidcUser extends DefaultOidcUser {

    private final User domainUser;

    public CustomOidcUser(Collection<? extends GrantedAuthority> authorities,
                          OidcIdToken idToken,
                          OidcUserInfo userInfo,
                          User domainUser) {
        super(authorities, idToken, userInfo);
        this.domainUser = domainUser;
    }

    public User getDomainUser() {
        return domainUser;
    }
}


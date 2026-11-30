package club.itstudio.manager.security;

import club.itstudio.manager.entity.User;
import org.springframework.security.core.Authentication;

public final class AccountIdentity {
    public static final String OIDC_PENDING = "OIDC_PENDING";

    private AccountIdentity() {}
    public static boolean isLocal(User user) {
        return user.getAuthProvider() == null || user.getAuthProvider().isBlank()
                || "LOCAL".equalsIgnoreCase(user.getAuthProvider());
    }
    public static boolean isPendingOidc(User user) {
        return user != null && OIDC_PENDING.equalsIgnoreCase(user.getAuthProvider())
                && (user.getExternalId() == null || user.getExternalId().isBlank());
    }
    public static User snapshot(Authentication authentication) {
        if (authentication == null) return null;
        if (authentication.getPrincipal() instanceof DomainUserDetails local) return local.getDomainUser();
        if (authentication.getPrincipal() instanceof CustomOidcUser oidc) return oidc.getDomainUser();
        return null;
    }
}

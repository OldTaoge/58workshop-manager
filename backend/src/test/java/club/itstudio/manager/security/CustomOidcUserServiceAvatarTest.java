package club.itstudio.manager.security;

import club.itstudio.manager.entity.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CustomOidcUserServiceAvatarTest {

    @Test
    void explicitLocalSourceIsProtected() {
        User user = new User();
        user.setAvatarSource("LOCAL");
        user.setAvatarUrl("/api/uploads/avatars/local.png");
        assertTrue(CustomOidcUserService.hasLocalAvatar(user));
    }

    @Test
    void legacyLocalUrlWithoutSourceIsProtected() {
        User user = new User();
        user.setAvatarUrl("/api/uploads/avatars/legacy.png");
        assertTrue(CustomOidcUserService.hasLocalAvatar(user));
    }

    @Test
    void oidcAvatarCanBeRefreshed() {
        User user = new User();
        user.setAvatarSource("OIDC");
        user.setAvatarUrl("https://sso.example/picture.png");
        assertFalse(CustomOidcUserService.hasLocalAvatar(user));
    }

    @Test
    void emptyAvatarCanBeFilledFromOidc() {
        User user = new User();
        assertFalse(CustomOidcUserService.hasLocalAvatar(user));
    }

    @Test
    void localAvatarKeepsUrlAndSourceAfterOidcPictureIsProvided() {
        User user = new User();
        user.setAvatarSource("LOCAL");
        user.setAvatarUrl("/api/uploads/avatars/local.png");
        String localUrl = user.getAvatarUrl();
        String oidcPicture = "https://sso.example/new-picture.png";

        if (!CustomOidcUserService.hasLocalAvatar(user)) {
            user.setAvatarUrl(oidcPicture);
            user.setAvatarSource("OIDC");
        }

        assertEquals(localUrl, user.getAvatarUrl());
        assertEquals("LOCAL", user.getAvatarSource());
    }
}

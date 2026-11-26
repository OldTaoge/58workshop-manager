package club.itstudio.manager.controller;

import club.itstudio.manager.dto.ApiResponse;
import club.itstudio.manager.dto.UserProfileDto;
import club.itstudio.manager.entity.User;
import club.itstudio.manager.security.CustomOidcUser;
import club.itstudio.manager.security.DomainUserDetails;
import club.itstudio.manager.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserProfileDto>> currentUser(@AuthenticationPrincipal Object principal) {
        if (principal == null) {
            return ResponseEntity.ok(ApiResponse.success(null));
        }

        User user = null;
        if (principal instanceof CustomOidcUser customOidcUser) {
            user = customOidcUser.getDomainUser();
        } else if (principal instanceof DomainUserDetails domainUserDetails) {
            user = domainUserDetails.getDomainUser();
        }

        if (user == null) {
            return ResponseEntity.ok(ApiResponse.success(null));
        }

        UserProfileDto profile = userService.getOwnProfile(user.getId());

        return ResponseEntity.ok(ApiResponse.success(profile));
    }

}

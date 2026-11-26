package club.itstudio.manager.security;

import club.itstudio.manager.dto.ApiResponse;
import club.itstudio.manager.dto.UserProfileDto;
import club.itstudio.manager.entity.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class RestAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        User user = extractUser(authentication.getPrincipal());
        UserProfileDto profile = null;
        if (user != null) {
            profile = new UserProfileDto(
                    user.getId(),
                    user.getUsername(),
                    user.getFullName(),
                    user.getEmail(),
                    user.getRole(),
                    user.getActive(),
                    user.getAvatarUrl(),
                    user.getAvatarSource()
            );
        }
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(objectMapper.writeValueAsString(ApiResponse.success("登录成功", profile)));
    }

    private User extractUser(Object principal) {
        if (principal instanceof DomainUserDetails domainUserDetails) {
            return domainUserDetails.getDomainUser();
        }
        if (principal instanceof CustomOidcUser customOidcUser) {
            return customOidcUser.getDomainUser();
        }
        return null;
    }
}


package club.itstudio.manager.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Collections;

@Component
public class ApiKeyAuthenticationFilter extends OncePerRequestFilter {

    private static final String API_KEY_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";
    private static final String DOOR_SYNC_PATH = "/door-sync";
    private static final String ACCESS_EVENTS_PATH = "/access-events";

    @Value("${door.service.api-key:your-api-key-here}")
    private String apiKey;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        boolean isDoorSyncRequest = path.startsWith(DOOR_SYNC_PATH);
        boolean isAccessEventReport = "POST".equalsIgnoreCase(request.getMethod())
                && ACCESS_EVENTS_PATH.equals(path);

        if (!isDoorSyncRequest && !isAccessEventReport) {
            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader(API_KEY_HEADER);
        boolean validApiKey = authHeader != null && authHeader.startsWith(BEARER_PREFIX)
                && MessageDigest.isEqual(
                        apiKey.getBytes(StandardCharsets.UTF_8),
                        authHeader.substring(BEARER_PREFIX.length()).getBytes(StandardCharsets.UTF_8));

        if (isAccessEventReport && !validApiKey) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "A valid door-service API key is required");
            return;
        }

        if (validApiKey) {
            Authentication authentication = new UsernamePasswordAuthenticationToken(
                    "door-service",
                    null,
                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_SYSTEM_ADMIN"))
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        filterChain.doFilter(request, response);
    }
}

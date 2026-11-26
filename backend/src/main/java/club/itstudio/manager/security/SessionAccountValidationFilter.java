package club.itstudio.manager.security;

import club.itstudio.manager.entity.User;
import club.itstudio.manager.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.Objects;

/** Check database identity before authorization, including sessions created before an account change. */
public class SessionAccountValidationFilter extends OncePerRequestFilter {
    private final UserRepository users;
    public SessionAccountValidationFilter(UserRepository users) { this.users = users; }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        User snapshot = AccountIdentity.snapshot(SecurityContextHolder.getContext().getAuthentication());
        if (snapshot != null) {
            User fresh = users.findById(snapshot.getId()).orElse(null);
            boolean valid = fresh != null && Boolean.TRUE.equals(fresh.getActive())
                    && fresh.getRole() == snapshot.getRole()
                    && Objects.equals(fresh.getPassword(), snapshot.getPassword())
                    && Objects.equals(fresh.getUsername(), snapshot.getUsername())
                    && Objects.equals(fresh.getAuthProvider(), snapshot.getAuthProvider())
                    && Objects.equals(fresh.getExternalId(), snapshot.getExternalId());
            if (!valid) {
                SecurityContextHolder.clearContext();
                var session = request.getSession(false);
                if (session != null) session.invalidate();
                response.setStatus(401);
                response.setCharacterEncoding("UTF-8");
                response.setContentType("application/json");
                response.getWriter().write("{\"success\":false,\"message\":\"账号状态或权限已变更，请重新登录\"}");
                return;
            }
        }
        chain.doFilter(request, response);
    }
}

package club.itstudio.manager.config;

import club.itstudio.manager.security.ApiKeyAuthenticationFilter;
import club.itstudio.manager.security.DomainUserDetailsService;
import club.itstudio.manager.security.CustomOidcUserService;
import club.itstudio.manager.security.OidcAuthenticationSuccessHandler;

import club.itstudio.manager.security.RestAccessDeniedHandler;
import club.itstudio.manager.security.RestAuthenticationEntryPoint;
import club.itstudio.manager.security.RestAuthenticationFailureHandler;
import club.itstudio.manager.security.RestAuthenticationSuccessHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import club.itstudio.manager.security.SessionAccountValidationFilter;
import club.itstudio.manager.repository.UserRepository;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final DomainUserDetailsService userDetailsService;
    private final RestAuthenticationEntryPoint authenticationEntryPoint;
    private final RestAccessDeniedHandler accessDeniedHandler;
    private final RestAuthenticationSuccessHandler authenticationSuccessHandler;
    private final RestAuthenticationFailureHandler authenticationFailureHandler;
    private final ApiKeyAuthenticationFilter apiKeyAuthenticationFilter;
    private final CustomOidcUserService oidcUserService;
    private final OidcAuthenticationSuccessHandler oidcSuccessHandler;
    private final String frontendBaseUrl;
    private final UserRepository userRepository;

    public SecurityConfig(DomainUserDetailsService userDetailsService,
                          RestAuthenticationEntryPoint authenticationEntryPoint,
                          RestAccessDeniedHandler accessDeniedHandler,
                          RestAuthenticationSuccessHandler authenticationSuccessHandler,
                          RestAuthenticationFailureHandler authenticationFailureHandler,
                          ApiKeyAuthenticationFilter apiKeyAuthenticationFilter,
                          CustomOidcUserService oidcUserService,
                          OidcAuthenticationSuccessHandler oidcSuccessHandler,
                          UserRepository userRepository,
                          @Value("${app.security.frontend-base-url:http://localhost:5173}") String frontendBaseUrl) {
        this.userDetailsService = userDetailsService;

        this.authenticationEntryPoint = authenticationEntryPoint;
        this.accessDeniedHandler = accessDeniedHandler;
        this.authenticationSuccessHandler = authenticationSuccessHandler;
        this.authenticationFailureHandler = authenticationFailureHandler;
        this.apiKeyAuthenticationFilter = apiKeyAuthenticationFilter;
        this.oidcUserService = oidcUserService;
        this.oidcSuccessHandler = oidcSuccessHandler;
        this.userRepository = userRepository;
        this.frontendBaseUrl = frontendBaseUrl;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .userDetailsService(userDetailsService)
                .addFilterBefore(apiKeyAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(new SessionAccountValidationFilter(userRepository), AuthorizationFilter.class)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/oauth2/**", "/login/**", "/error").permitAll()
                        .requestMatchers("/uploads/**").permitAll()
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginProcessingUrl("/auth/login")
                        .successHandler(authenticationSuccessHandler)
                        .failureHandler(authenticationFailureHandler)
                        .permitAll()
                )
                .oauth2Login(oauth2 -> oauth2
                        .userInfoEndpoint(userInfo -> userInfo.oidcUserService(oidcUserService))
                        .successHandler(oidcSuccessHandler)
                        .failureHandler((request, response, exception) -> {
                            String error = "oidc";
                            if (exception instanceof org.springframework.security.oauth2.core.OAuth2AuthenticationException oidc) {
                                String code = oidc.getError().getErrorCode();
                                if ("account_disabled".equals(code)) {
                                    error = "disabled";
                                } else if ("ouc_id_conflict".equals(code)
                                        || "username_conflict".equals(code)
                                        || "account_link_required".equals(code)
                                        || "invalid_ouc_id".equals(code)) {
                                    error = "conflict";
                                }
                            }
                            response.sendRedirect(frontendBaseUrl + "/login?error=" + error);
                        })
                )
                .logout(logout -> logout
                        .logoutUrl("/auth/logout")
                        .deleteCookies("JSESSIONID")
                        .logoutSuccessHandler((request, response, authentication) -> {
                            response.setStatus(200);
                        })
                        .permitAll()
                )
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler)
                );

        return http.build();
    }
}

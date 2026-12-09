package com.martialartssystem.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.martialartssystem.constant.RoleConstants;
import com.martialartssystem.dto.common.ApiErrorResponse;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.DelegatingAuthenticationEntryPoint;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextHolderFilter;
import org.springframework.security.web.util.matcher.RequestMatcher;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final RoleBasedAuthenticationSuccessHandler authenticationSuccessHandler;
    private final CustomUserDetailsService customUserDetailsService;
    private final ObjectProvider<ClientRegistrationRepository> clientRegistrationRepositoryProvider;
    private final ObjectMapper objectMapper;

    public SecurityConfig(
            RoleBasedAuthenticationSuccessHandler authenticationSuccessHandler,
            CustomUserDetailsService customUserDetailsService,
            ObjectProvider<ClientRegistrationRepository> clientRegistrationRepositoryProvider,
            ObjectMapper objectMapper
    ) {
        this.authenticationSuccessHandler = authenticationSuccessHandler;
        this.customUserDetailsService = customUserDetailsService;
        this.clientRegistrationRepositoryProvider = clientRegistrationRepositoryProvider;
        this.objectMapper = objectMapper;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain webSecurityFilterChain(HttpSecurity http) throws Exception {
        AuthenticatedUserSyncFilter authenticatedUserSyncFilter = new AuthenticatedUserSyncFilter(
                customUserDetailsService,
                new HttpSessionSecurityContextRepository()
        );

        http
                .addFilterAfter(authenticatedUserSyncFilter, SecurityContextHolderFilter.class)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/uploads/payment-proofs/**")
                        .hasAnyRole(RoleConstants.STUDENT, RoleConstants.STAFF, RoleConstants.ADMIN)
                        .requestMatchers(
                                "/css/**", "/js/**", "/images/**", "/models/**", "/uploads/**", "/vendor/**",
                                "/", "/martial-arts/**", "/instructors/**", "/classes/**",
                                "/packages", "/trial-requests/**",
                                "/login", "/register",
                                "/error/**"
                        ).permitAll()
                        .requestMatchers("/actuator/health", "/actuator/info").permitAll()
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .requestMatchers("/admin/**").hasRole(RoleConstants.ADMIN)
                        .requestMatchers("/staff/**").hasAnyRole(RoleConstants.STAFF, RoleConstants.ADMIN)
                        .requestMatchers("/instructor/**").hasRole(RoleConstants.INSTRUCTOR)
                        .requestMatchers("/student/**").hasRole(RoleConstants.STUDENT)
                        .requestMatchers("/profile/**").authenticated()
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .usernameParameter("email")
                        .passwordParameter("password")
                        .successHandler(authenticationSuccessHandler)
                        .failureUrl("/login?error=true")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout=true")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )
                .exceptionHandling(ex -> ex
                        .accessDeniedPage("/error/403")
                        .authenticationEntryPoint(buildAuthenticationEntryPoint())
                );

        // Chỉ kích hoạt OAuth2 Login khi đã cấu hình Google client registration trong môi trường
        if (clientRegistrationRepositoryProvider.getIfAvailable() != null) {
            http.oauth2Login(oauth2 -> oauth2
                    .loginPage("/login")
                    .successHandler(authenticationSuccessHandler)
            );
        }

        return http.build();
    }

    private AuthenticationEntryPoint buildAuthenticationEntryPoint() {
        LinkedHashMap<RequestMatcher, AuthenticationEntryPoint> entryPoints = new LinkedHashMap<>();
        entryPoints.put(
                request -> request.getRequestURI() != null && request.getRequestURI().startsWith("/api/"),
                (request, response, authException) -> {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setCharacterEncoding(StandardCharsets.UTF_8.name());
                    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                    ApiErrorResponse body = ApiErrorResponse.of(
                            HttpStatus.UNAUTHORIZED.value(),
                            HttpStatus.UNAUTHORIZED.getReasonPhrase(),
                            "UNAUTHORIZED",
                            "Vui lòng đăng nhập để truy cập tài nguyên API này.",
                            request.getRequestURI(),
                            Map.of()
                    );
                    objectMapper.writeValue(response.getWriter(), body);
                }
        );
        DelegatingAuthenticationEntryPoint delegating = new DelegatingAuthenticationEntryPoint(entryPoints);
        delegating.setDefaultEntryPoint(new LoginUrlAuthenticationEntryPoint("/login"));
        return delegating;
    }
}

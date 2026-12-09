package com.martialartssystem.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Objects;
import java.util.Optional;

/**
 * Đồng bộ CustomUserDetails trong SecurityContext/HttpSession với dữ liệu mới nhất trong DB.
 * Đảm bảo tên hiển thị (Navbar/Topbar/Sidebar), email, vai trò (Role) và trạng thái khoá tài khoản (LOCKED)
 * có hiệu lực tức thì cho mọi vai trò mà không cần đăng xuất đăng nhập lại.
 */
public class AuthenticatedUserSyncFilter extends OncePerRequestFilter {

    private final CustomUserDetailsService customUserDetailsService;
    private final SecurityContextRepository securityContextRepository;

    public AuthenticatedUserSyncFilter(
            CustomUserDetailsService customUserDetailsService,
            SecurityContextRepository securityContextRepository
    ) {
        this.customUserDetailsService = customUserDetailsService;
        this.securityContextRepository = securityContextRepository;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        return path.startsWith("/css/")
                || path.startsWith("/js/")
                || path.startsWith("/images/")
                || path.startsWith("/models/")
                || path.startsWith("/uploads/")
                || path.startsWith("/vendor/")
                || path.equals("/favicon.ico")
                || path.startsWith("/error");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null
                && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof CustomUserDetails currentPrincipal) {

            Optional<CustomUserDetails> latestOpt = customUserDetailsService.loadUserById(currentPrincipal.getId());

            if (latestOpt.isEmpty() || !latestOpt.get().isEnabled() || !latestOpt.get().isAccountNonLocked()) {
                // Tài khoản đã bị khóa/vô hiệu hóa hoặc xóa → thu hồi phiên ngay lập tức
                SecurityContextHolder.clearContext();
                securityContextRepository.saveContext(SecurityContextHolder.createEmptyContext(), request, response);
                HttpSession session = request.getSession(false);
                if (session != null) {
                    session.invalidate();
                }
            } else {
                CustomUserDetails latestPrincipal = latestOpt.get();
                if (hasPrincipalChanged(currentPrincipal, latestPrincipal)) {
                    UsernamePasswordAuthenticationToken refreshedAuth =
                            UsernamePasswordAuthenticationToken.authenticated(
                                    latestPrincipal,
                                    authentication.getCredentials(),
                                    latestPrincipal.getAuthorities()
                            );
                    refreshedAuth.setDetails(authentication.getDetails());

                    SecurityContext refreshedContext = SecurityContextHolder.createEmptyContext();
                    refreshedContext.setAuthentication(refreshedAuth);
                    SecurityContextHolder.setContext(refreshedContext);
                    securityContextRepository.saveContext(refreshedContext, request, response);
                }
            }
        }

        filterChain.doFilter(request, response);
    }

    private boolean hasPrincipalChanged(CustomUserDetails current, CustomUserDetails latest) {
        return !Objects.equals(current.getFullName(), latest.getFullName())
                || !Objects.equals(current.getEmail(), latest.getEmail())
                || current.getStatus() != latest.getStatus()
                || !Objects.equals(current.getRoleCodes(), latest.getRoleCodes());
    }
}

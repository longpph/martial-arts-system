package com.martialartssystem.security;

import com.martialartssystem.enums.RoleCode;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.RequestCache;
import org.springframework.security.web.savedrequest.SavedRequest;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.util.Set;

/**
 * Điều hướng sau đăng nhập theo vai trò ưu tiên:
 * ADMIN -> /admin/dashboard, STAFF -> /staff/dashboard,
 * INSTRUCTOR -> /instructor/dashboard, STUDENT -> /student/dashboard.
 * Nếu có SavedRequest trước khi bị chuyển sang /login, chỉ quay lại URL đó khi khớp quyền
 * của tài khoản vừa đăng nhập (tránh dính 403 chéo vai trò).
 */
@Component
public class RoleBasedAuthenticationSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {

    private final RequestCache requestCache = new HttpSessionRequestCache();

    public RoleBasedAuthenticationSuccessHandler() {
        setDefaultTargetUrl("/");
        setAlwaysUseDefaultTargetUrl(false);
        setRequestCache(this.requestCache);
    }

    public String resolveLandingUrl(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails principal) {
            Set<RoleCode> roles = principal.getRoleCodes();
            if (roles.contains(RoleCode.ROLE_ADMIN)) {
                return "/admin/dashboard";
            }
            if (roles.contains(RoleCode.ROLE_STAFF)) {
                return "/staff/dashboard";
            }
            if (roles.contains(RoleCode.ROLE_INSTRUCTOR)) {
                return "/instructor/dashboard";
            }
            if (roles.contains(RoleCode.ROLE_STUDENT)) {
                return "/student/dashboard";
            }
        }
        return "/";
    }

    @Override
    protected String determineTargetUrl(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) {
        return resolveLandingUrl(authentication);
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws ServletException, IOException {
        SavedRequest savedRequest = requestCache.getRequest(request, response);
        if (savedRequest != null && !isAuthorizedSavedRequest(savedRequest, request.getContextPath(), authentication)) {
            requestCache.removeRequest(request, response);
            clearAuthenticationAttributes(request);
            getRedirectStrategy().sendRedirect(request, response, resolveLandingUrl(authentication));
            return;
        }
        super.onAuthenticationSuccess(request, response, authentication);
    }

    private boolean isAuthorizedSavedRequest(
            SavedRequest savedRequest,
            String contextPath,
            Authentication authentication
    ) {
        if (!"GET".equalsIgnoreCase(savedRequest.getMethod())) {
            return false;
        }
        String path = extractNormalizedPath(savedRequest.getRedirectUrl(), contextPath);
        if (path == null || path.isBlank()) {
            return false;
        }
        if (path.startsWith("/api/")
                || path.startsWith("/error")
                || path.equals("/login")
                || path.equals("/register")
                || path.equals("/logout")
                || path.equals("/favicon.ico")
                || path.startsWith("/css/")
                || path.startsWith("/js/")
                || path.startsWith("/images/")
                || path.startsWith("/models/")
                || path.startsWith("/uploads/")
                || path.startsWith("/vendor/")) {
            return false;
        }
        if (!(authentication != null && authentication.getPrincipal() instanceof CustomUserDetails principal)) {
            return false;
        }
        Set<RoleCode> roles = principal.getRoleCodes();
        if (matchesPrefix(path, "/admin")) {
            return roles.contains(RoleCode.ROLE_ADMIN);
        }
        if (matchesPrefix(path, "/staff")) {
            return roles.contains(RoleCode.ROLE_STAFF) || roles.contains(RoleCode.ROLE_ADMIN);
        }
        if (matchesPrefix(path, "/instructor")) {
            return roles.contains(RoleCode.ROLE_INSTRUCTOR);
        }
        if (matchesPrefix(path, "/student")) {
            return roles.contains(RoleCode.ROLE_STUDENT);
        }
        return true;
    }

    private String extractNormalizedPath(String redirectUrl, String contextPath) {
        if (redirectUrl == null || redirectUrl.isBlank()) {
            return null;
        }
        try {
            String path = URI.create(redirectUrl).getPath();
            if (path == null) {
                return null;
            }
            if (contextPath != null && !contextPath.isEmpty() && path.startsWith(contextPath)) {
                path = path.substring(contextPath.length());
            }
            return path.isEmpty() ? "/" : path;
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private boolean matchesPrefix(String path, String prefix) {
        return path.equals(prefix) || path.startsWith(prefix + "/");
    }
}

package com.martialartssystem.config;

import com.martialartssystem.constant.AppConstants;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.i18n.LocaleContext;
import org.springframework.context.i18n.TimeZoneAwareLocaleContext;
import org.springframework.web.servlet.i18n.CookieLocaleResolver;

import java.time.Duration;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Lưu ngôn ngữ người dùng chọn vào cookie (không cần cột DB, áp dụng cả khách vãng lai).
 * Back-office ({@code /admin/**}, {@code /staff/**}) luôn ép tiếng Việt vì là công cụ vận hành nội bộ,
 * và mọi ngôn ngữ ngoài danh sách hỗ trợ đều quy về tiếng Việt để không lộ khóa thông điệp thiếu bản dịch.
 */
public class BackOfficeAwareLocaleResolver extends CookieLocaleResolver {

    private static final Locale DEFAULT_LOCALE = Locale.forLanguageTag(AppConstants.DEFAULT_LANGUAGE);

    public BackOfficeAwareLocaleResolver() {
        super(AppConstants.LANGUAGE_COOKIE_NAME);
        setDefaultLocale(DEFAULT_LOCALE);
        setCookieMaxAge(Duration.ofDays(AppConstants.LANGUAGE_COOKIE_MAX_AGE_DAYS));
        setCookieHttpOnly(true);
        setCookieSameSite("Lax");
    }

    @Override
    public Locale resolveLocale(HttpServletRequest request) {
        if (isBackOfficeRequest(request)) {
            return DEFAULT_LOCALE;
        }
        return normalize(super.resolveLocale(request));
    }

    @Override
    public LocaleContext resolveLocaleContext(HttpServletRequest request) {
        LocaleContext delegate = super.resolveLocaleContext(request);
        // Đọc lười để thay đổi từ LocaleChangeInterceptor (?lang=) có hiệu lực ngay trong cùng request
        return new TimeZoneAwareLocaleContext() {
            @Override
            public Locale getLocale() {
                return resolveLocale(request);
            }

            @Override
            public TimeZone getTimeZone() {
                return delegate instanceof TimeZoneAwareLocaleContext tz ? tz.getTimeZone() : null;
            }
        };
    }

    @Override
    public void setLocale(HttpServletRequest request, HttpServletResponse response, Locale locale) {
        if (locale != null && !isSupported(locale)) {
            return;
        }
        super.setLocale(request, response, locale == null ? null : Locale.forLanguageTag(locale.getLanguage()));
    }

    public static boolean isSupported(Locale locale) {
        return locale != null && AppConstants.SUPPORTED_LANGUAGES.contains(locale.getLanguage());
    }

    private Locale normalize(Locale locale) {
        return isSupported(locale) ? Locale.forLanguageTag(locale.getLanguage()) : DEFAULT_LOCALE;
    }

    private boolean isBackOfficeRequest(HttpServletRequest request) {
        String uri = request.getRequestURI();
        if (uri == null) {
            return false;
        }
        String path = uri.substring(request.getContextPath() == null ? 0 : request.getContextPath().length());
        return AppConstants.BACK_OFFICE_PATH_PREFIXES.stream()
                .anyMatch(prefix -> path.equals(prefix) || path.startsWith(prefix + "/"));
    }
}

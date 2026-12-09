package com.martialartssystem.config;

import com.martialartssystem.constant.AppConstants;
import com.martialartssystem.enums.LocalizedEnum;
import com.martialartssystem.service.common.UserMessageService;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Tiện ích đa ngôn ngữ cho Thymeleaf, gọi qua {@code ${@i18n...}}:
 * <ul>
 *     <li>{@code ${@i18n.label(x.status)}} — nhãn enum theo ngôn ngữ hiện tại.</li>
 *     <li>{@code ${@i18n.languageOptions()}} — dữ liệu bộ chọn ngôn ngữ trên Navbar.</li>
 * </ul>
 */
@Component("i18n")
public class I18nViewHelper {

    /** Tên ngôn ngữ luôn hiển thị bằng chính ngôn ngữ đó (endonym) để người dùng nhận ra dù đang ở ngôn ngữ nào. */
    private static final Map<String, LanguageMeta> LANGUAGE_META = Map.of(
            "vi", new LanguageMeta("Tiếng Việt", "/images/flags/vn.svg"),
            "en", new LanguageMeta("English", "/images/flags/gb.svg"));

    private final UserMessageService userMessageService;

    public I18nViewHelper(UserMessageService userMessageService) {
        this.userMessageService = userMessageService;
    }

    public String label(LocalizedEnum value) {
        return userMessageService.label(value);
    }

    public String msg(String key, Object[] args, String fallback) {
        return userMessageService.getOrFallback(key, args, fallback);
    }

    public String dayOfWeek(int isoDayOfWeek) {
        if (isoDayOfWeek < 1 || isoDayOfWeek > 7) {
            return "";
        }
        return userMessageService.get("common.dayOfWeek." + DayOfWeek.of(isoDayOfWeek).name());
    }

    public String dayOfWeekShort(int isoDayOfWeek) {
        if (isoDayOfWeek < 1 || isoDayOfWeek > 7) {
            return "";
        }
        return userMessageService.get("common.dayOfWeek.short." + DayOfWeek.of(isoDayOfWeek).name());
    }

    public String dayOfWeek(LocalDate date) {
        return date == null ? "" : dayOfWeek(date.getDayOfWeek().getValue());
    }

    public String currentLanguage() {
        return LocaleContextHolder.getLocale().getLanguage();
    }

    public LanguageOption currentLanguageOption() {
        String current = currentLanguage();
        return languageOptions().stream()
                .filter(LanguageOption::active)
                .findFirst()
                .orElseGet(() -> toOption(AppConstants.DEFAULT_LANGUAGE, current));
    }

    public List<LanguageOption> languageOptions() {
        String current = currentLanguage();
        return AppConstants.SUPPORTED_LANGUAGES.stream()
                .map(code -> toOption(code, current))
                .toList();
    }

    private LanguageOption toOption(String code, String current) {
        LanguageMeta meta = LANGUAGE_META.get(code);
        return new LanguageOption(code, meta.nativeName(), meta.flagPath(), switchUrl(code), code.equals(current));
    }

    /**
     * Giữ nguyên trang & bộ lọc hiện tại, chỉ thay tham số {@code lang}.
     * Dùng URI tương đối (không dựa vào header Host) để tránh bị chèn tên miền giả mạo.
     */
    private String switchUrl(String languageCode) {
        HttpServletRequest request = currentRequest();
        if (request == null) {
            return "/?" + AppConstants.LANGUAGE_PARAM_NAME + "=" + languageCode;
        }
        String path = firstNonNull(
                (String) request.getAttribute(RequestDispatcher.FORWARD_REQUEST_URI),
                (String) request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI),
                request.getRequestURI());
        String query = request.getAttribute(RequestDispatcher.FORWARD_REQUEST_URI) != null
                ? (String) request.getAttribute(RequestDispatcher.FORWARD_QUERY_STRING)
                : request.getQueryString();
        return UriComponentsBuilder.fromPath(path)
                .query(query)
                .replaceQueryParam(AppConstants.LANGUAGE_PARAM_NAME, languageCode)
                .build()
                .toUriString();
    }

    private static HttpServletRequest currentRequest() {
        return RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs
                ? attrs.getRequest()
                : null;
    }

    private static String firstNonNull(String... values) {
        for (String value : values) {
            if (value != null) {
                return value;
            }
        }
        return "/";
    }

    private record LanguageMeta(String nativeName, String flagPath) {
    }

    public record LanguageOption(String code, String nativeName, String flagPath, String switchUrl, boolean active) {
    }
}

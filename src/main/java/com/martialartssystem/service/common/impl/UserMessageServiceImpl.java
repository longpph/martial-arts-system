package com.martialartssystem.service.common.impl;

import com.martialartssystem.enums.LocalizedEnum;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.exception.ResourceNotFoundException;
import com.martialartssystem.service.common.UserMessageService;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

@Service
public class UserMessageServiceImpl implements UserMessageService {

    private static final String ERROR_KEY_PREFIX = "error.";

    private final MessageSource messageSource;

    public UserMessageServiceImpl(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    @Override
    public String get(String key, Object... args) {
        return messageSource.getMessage(key, args, LocaleContextHolder.getLocale());
    }

    @Override
    public String resolve(Exception ex) {
        if (ex == null) {
            return null;
        }
        String fallback = ex.getMessage();
        if (ex instanceof BusinessRuleException bre
                && !BusinessRuleException.DEFAULT_ERROR_CODE.equals(bre.getErrorCode())) {
            return translateOrFallback(ERROR_KEY_PREFIX + bre.getErrorCode(), bre.getMessageArgs(), fallback);
        }
        if (ex instanceof ResourceNotFoundException rnf) {
            return translateOrFallback(ERROR_KEY_PREFIX + rnf.getErrorCode(), null, fallback);
        }
        return fallback;
    }

    @Override
    public String label(LocalizedEnum value) {
        if (value == null) {
            return "";
        }
        return translateOrFallback(value.getMessageKey(), null, value.getDisplayName());
    }

    @Override
    public String getOrFallback(String key, Object[] args, String fallback) {
        if (key == null || key.isBlank()) {
            return fallback != null ? fallback : "";
        }
        return translateOrFallback(key, args, fallback);
    }

    /**
     * Không truyền fallback làm defaultMessage của MessageSource vì khi có tham số, Spring sẽ đưa câu tiếng Việt
     * gốc qua MessageFormat và làm hỏng các ký tự {@code '} hoặc {@code {}} trong câu đã được định dạng sẵn.
     */
    private String translateOrFallback(String key, Object[] args, String fallback) {
        String translated = messageSource.getMessage(key, args, null, LocaleContextHolder.getLocale());
        return translated != null ? translated : fallback;
    }
}

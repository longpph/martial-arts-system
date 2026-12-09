package com.martialartssystem.exception;

/**
 * Vi phạm quy tắc nghiệp vụ.
 * {@code message} luôn là câu tiếng Việt hoàn chỉnh (Back-office & log dùng trực tiếp). Trên Website/Cổng Võ đường,
 * {@code UserMessageService} tra bản dịch theo khóa {@code error.<errorCode>} kèm {@link #getMessageArgs()};
 * thiếu bản dịch sẽ rơi về {@code message} tiếng Việt.
 */
public class BusinessRuleException extends RuntimeException {

    public static final String DEFAULT_ERROR_CODE = "BUSINESS_RULE_VIOLATION";

    private final String errorCode;
    private final Object[] messageArgs;

    public BusinessRuleException(String message) {
        this(DEFAULT_ERROR_CODE, message);
    }

    public BusinessRuleException(String errorCode, String message) {
        this(errorCode, message, new Object[0]);
    }

    public BusinessRuleException(String errorCode, String message, Object... messageArgs) {
        super(message);
        this.errorCode = errorCode;
        this.messageArgs = messageArgs == null ? new Object[0] : messageArgs.clone();
    }

    public String getErrorCode() {
        return errorCode;
    }

    public Object[] getMessageArgs() {
        return messageArgs.clone();
    }
}

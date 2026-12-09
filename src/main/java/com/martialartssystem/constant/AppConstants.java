package com.martialartssystem.constant;

import java.math.BigDecimal;
import java.util.List;

public final class AppConstants {

    public static final String TIMEZONE_ID = "Asia/Ho_Chi_Minh";

    // Tiền tố sinh mã nghiệp vụ
    public static final String STUDENT_CODE_PREFIX = "HV";
    public static final String INSTRUCTOR_CODE_PREFIX = "HLV";
    public static final String STAFF_CODE_PREFIX = "NV";
    public static final String INVOICE_CODE_PREFIX = "INV";
    public static final String REFUND_CODE_PREFIX = "REF";
    public static final String CERTIFICATE_CODE_PREFIX = "CERT";

    // Ngưỡng quy tắc nghiệp vụ (BR-006, BR-007, BR-008, BR-011, BR-015 Hoàn tiền)
    public static final int REFUND_REQUEST_MAX_DAYS = 7;
    public static final BigDecimal REFUND_RETAINED_FEE_RATE = new BigDecimal("0.30");
    public static final BigDecimal REFUND_PACKAGE_RATE = new BigDecimal("0.70");
    public static final int PRIVATE_CANCEL_FREE_HOURS = 12;
    public static final int PRIVATE_INVOICE_DUE_HOURS_AFTER_CONFIRM = 24;
    public static final int PRIVATE_INVOICE_DUE_HOURS_BEFORE_SESSION = 6;
    public static final int PRIVATE_MIN_SLOT_MINUTES = 30;
    public static final int PRIVATE_MAX_SLOT_MINUTES = 180;
    public static final int PRIVATE_DEFAULT_SLOT_MINUTES = 60;
    public static final int ATTENDANCE_EDIT_WINDOW_HOURS = 48;
    public static final int MIN_PAUSE_DAYS = 7;
    public static final int MAX_PAUSE_DAYS = 30;
    public static final int MAX_PAUSE_COUNT = 1;
    public static final int MIN_CLASS_ATTENDANCE_FOR_REVIEW = 3;
    public static final int MAX_SESSION_GENERATION_DAYS = 180;
    public static final BigDecimal PROMOTION_MIN_SCORE = BigDecimal.ZERO;
    public static final BigDecimal PROMOTION_MAX_SCORE = new BigDecimal("10.00");
    public static final BigDecimal PROMOTION_PASSING_AVG_SCORE = new BigDecimal("6.50");
    public static final BigDecimal PROMOTION_MIN_COMPONENT_PASS_SCORE = new BigDecimal("5.00");

    // Định dạng xác thực tài khoản và phân trang
    public static final String VIETNAM_PHONE_REGEX = "^(0|\\+84)[35789]\\d{8}$";
    public static final String STRICT_EMAIL_REGEX =
            "^(?=.{6,150}$)(?!.*\\.\\.)[A-Za-z0-9](?:[A-Za-z0-9._%+-]*[A-Za-z0-9])?@(?:[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?\\.)+[A-Za-z]{2,63}$";
    public static final String STRONG_PASSWORD_REGEX =
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9\\s])\\S{8,100}$";
    public static final String PERSON_NAME_REGEX = "^[\\p{L}](?:[\\p{L}\\s'.-]*[\\p{L}])?$";
    public static final int MIN_USER_AGE_YEARS = 4;
    public static final int MAX_USER_AGE_YEARS = 100;
    public static final int DEFAULT_PAGE_SIZE = 10;

    // Đa ngôn ngữ: chỉ Website công khai & Cổng Võ đường được đổi ngôn ngữ, Back-office luôn giữ tiếng Việt
    public static final String DEFAULT_LANGUAGE = "vi";
    public static final List<String> SUPPORTED_LANGUAGES = List.of("vi", "en");
    public static final String LANGUAGE_PARAM_NAME = "lang";
    public static final String LANGUAGE_COOKIE_NAME = "LACVIET_LANG";
    public static final int LANGUAGE_COOKIE_MAX_AGE_DAYS = 365;
    public static final List<String> BACK_OFFICE_PATH_PREFIXES = List.of("/admin", "/staff", "/api/v1/admin");

    private AppConstants() {
    }
}

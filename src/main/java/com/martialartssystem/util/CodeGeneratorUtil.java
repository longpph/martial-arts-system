package com.martialartssystem.util;

import com.martialartssystem.constant.AppConstants;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Tiện ích sinh mã nghiệp vụ chuẩn (HV, HLV, NV, INV, CERT) dùng chung cho các Service.
 */
public final class CodeGeneratorUtil {

    private static final DateTimeFormatter YEAR_MONTH_FORMATTER = DateTimeFormatter.ofPattern("yyyyMM");

    private CodeGeneratorUtil() {
    }

    public static String generateStudentCode(long sequence) {
        int year = LocalDate.now().getYear();
        return String.format("%s%d%04d", AppConstants.STUDENT_CODE_PREFIX, year, sequence);
    }

    public static String generateInstructorCode(long sequence) {
        return String.format("%s%03d", AppConstants.INSTRUCTOR_CODE_PREFIX, sequence);
    }

    public static String generateStaffCode(long sequence) {
        return String.format("%s%03d", AppConstants.STAFF_CODE_PREFIX, sequence);
    }

    public static String generateInvoiceCode(long sequence) {
        String ym = YearMonth.now().format(YEAR_MONTH_FORMATTER);
        return String.format("%s-%s-%04d", AppConstants.INVOICE_CODE_PREFIX, ym, sequence);
    }

    public static String generateRefundCode(long sequence) {
        String ym = YearMonth.now().format(YEAR_MONTH_FORMATTER);
        return String.format("%s-%s-%04d", AppConstants.REFUND_CODE_PREFIX, ym, sequence);
    }

    public static String generateCertificateCode(String martialArtCode) {
        String normalizedArt = martialArtCode == null ? "MA" : martialArtCode.trim().toUpperCase();
        int year = LocalDate.now().getYear();
        int randomSuffix = ThreadLocalRandom.current().nextInt(100000, 999999);
        return String.format("%s-%s-%d-%d", AppConstants.CERTIFICATE_CODE_PREFIX, normalizedArt, year, randomSuffix);
    }
}

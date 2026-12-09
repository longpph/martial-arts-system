package com.martialartssystem.util;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

public final class DateTimeUtil {

    private static final DateTimeFormatter DATE_VN = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME_HM = DateTimeFormatter.ofPattern("HH:mm");

    private DateTimeUtil() {
    }

    public static String dayOfWeekLabel(int dayOfWeek) {
        return switch (dayOfWeek) {
            case 1 -> "Thứ 2";
            case 2 -> "Thứ 3";
            case 3 -> "Thứ 4";
            case 4 -> "Thứ 5";
            case 5 -> "Thứ 6";
            case 6 -> "Thứ 7";
            case 7 -> "Chủ Nhật";
            default -> "Ngày " + dayOfWeek;
        };
    }

    public static String dayOfWeekShortLabel(int dayOfWeek) {
        return switch (dayOfWeek) {
            case 1 -> "T2";
            case 2 -> "T3";
            case 3 -> "T4";
            case 4 -> "T5";
            case 5 -> "T6";
            case 6 -> "T7";
            case 7 -> "CN";
            default -> "D" + dayOfWeek;
        };
    }

    public static Map<Integer, String> allDaysOfWeek() {
        Map<Integer, String> days = new LinkedHashMap<>();
        for (int i = 1; i <= 7; i++) {
            days.put(i, dayOfWeekLabel(i));
        }
        return days;
    }

    public static String formatDate(LocalDate date) {
        return date == null ? "" : date.format(DATE_VN);
    }

    public static String formatTimeRange(LocalTime startTime, LocalTime endTime) {
        if (startTime == null || endTime == null) {
            return "";
        }
        return startTime.format(TIME_HM) + " - " + endTime.format(TIME_HM);
    }
}

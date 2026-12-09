package com.martialartssystem.dto.progression;

/**
 * Thông tin điền sẵn cho form đăng ký học thử khi người dùng đã đăng nhập.
 */
public record TrialRequestPrefillDto(
        boolean authenticated,
        String fullName,
        String phone,
        String email,
        boolean phoneLocked
) {
    public static TrialRequestPrefillDto guest() {
        return new TrialRequestPrefillDto(false, null, null, null, false);
    }
}

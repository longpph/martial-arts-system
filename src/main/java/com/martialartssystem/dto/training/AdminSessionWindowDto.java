package com.martialartssystem.dto.training;

/**
 * Kết quả đánh giá cửa sổ điểm danh lớp nhóm (BR-008) cho màn Quản trị Điểm danh.
 */
public record AdminSessionWindowDto(
        boolean canAttend,
        String windowLabel,
        String badgeVariant
) {
}

package com.martialartssystem.service.progression;

import com.martialartssystem.dto.progression.RatingSummaryDto;
import com.martialartssystem.dto.progression.ReviewDto;
import com.martialartssystem.dto.progression.ReviewForm;
import com.martialartssystem.dto.progression.StudentReviewsViewDto;

import java.util.List;

/**
 * Dịch vụ quản lý Đánh giá trung thực (BR-011, BR-014) và tính động điểm rating chuẩn 3NF (ADR-008).
 */
public interface ReviewService {

    StudentReviewsViewDto getStudentReviewsView(Long studentUserId);

    Long submitReview(Long studentUserId, ReviewForm form);

    List<ReviewDto> findAllForAdmin();

    boolean toggleVisibility(Long reviewId);

    List<ReviewDto> findVisibleReviewsForInstructor(Long instructorProfileId);

    RatingSummaryDto getInstructorRatingSummary(Long instructorProfileId);

    List<ReviewDto> findVisibleReviewsForClass(Long martialClassId);

    RatingSummaryDto getClassRatingSummary(Long martialClassId);
}

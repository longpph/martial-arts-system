package com.martialartssystem.service.progression;

import com.martialartssystem.dto.progression.BeltPromotionDto;
import com.martialartssystem.dto.progression.BeltPromotionGradeForm;
import com.martialartssystem.dto.progression.InstructorPromotionsViewDto;
import com.martialartssystem.dto.progression.StudentBeltsViewDto;
import com.martialartssystem.enums.BeltPromotionStatus;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Dịch vụ quản lý luồng Lên đai cuối buổi tập (miễn phí, 2 cấp duyệt: HLV chấm -> Admin duyệt) theo ADR-011, BR-009, BR-010.
 */
public interface BeltPromotionService {

    InstructorPromotionsViewDto getInstructorPromotionsView(Long instructorUserId);

    Long nominateStudent(Long instructorUserId, Long studentProfileId, Long martialArtId, boolean isAdmin);

    void schedulePromotion(
            Long instructorUserId,
            Long promotionId,
            Long classSessionId,
            Long privateSessionId,
            boolean isAdmin
    );

    BeltPromotionStatus gradePromotion(
            Long instructorUserId,
            Long promotionId,
            BeltPromotionGradeForm form,
            boolean isAdmin
    );

    BeltPromotionStatus gradePromotion(
            Long instructorUserId,
            Long promotionId,
            BeltPromotionGradeForm form,
            boolean isAdmin,
            LocalDateTime now
    );

    void cancelPromotion(Long instructorUserId, Long promotionId, boolean isAdmin);

    List<BeltPromotionDto> findAllForAdmin(BeltPromotionStatus status);

    String approvePromotion(Long adminUserId, Long promotionId, String adminNote);

    void rejectPromotion(Long adminUserId, Long promotionId, String adminNote);

    StudentBeltsViewDto getStudentBeltsView(Long studentUserId);
}

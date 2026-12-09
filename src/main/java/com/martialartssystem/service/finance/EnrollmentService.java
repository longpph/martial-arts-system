package com.martialartssystem.service.finance;

import com.martialartssystem.dto.finance.ClassTransferDto;
import com.martialartssystem.dto.finance.ClassTransferForm;
import com.martialartssystem.dto.finance.EnrollmentSummaryDto;
import com.martialartssystem.dto.finance.GroupEnrollmentForm;
import com.martialartssystem.dto.finance.PauseEnrollmentForm;
import com.martialartssystem.dto.finance.PrivatePackageEnrollmentForm;
import com.martialartssystem.dto.finance.StudentOptionDto;
import com.martialartssystem.enums.EnrollmentStatus;

import java.time.LocalDate;
import java.util.List;

public interface EnrollmentService {

    /**
     * Ghi danh lớp nhóm cố định (1 gói = 1 lớp, Pessimistic Write Lock chống vượt sĩ số).
     * @return invoiceId của hóa đơn vừa sinh.
     */
    Long enrollGroupClass(GroupEnrollmentForm form, Long actorUserId, boolean staffOperation);

    /**
     * Mua gói kèm riêng 1-1 nhiều buổi (lưu Historical Snapshot totalSessions).
     * @return invoiceId của hóa đơn vừa sinh.
     */
    Long enrollPrivatePackage(PrivatePackageEnrollmentForm form, Long actorUserId, boolean staffOperation);

    void pauseEnrollment(Long enrollmentId, PauseEnrollmentForm form);

    void resumeEnrollment(Long enrollmentId, LocalDate resumeDate);

    void transferClass(Long enrollmentId, ClassTransferForm form, Long actorUserId);

    List<EnrollmentSummaryDto> findAllForStaff(EnrollmentStatus status);

    EnrollmentSummaryDto getSummaryForStaff(Long enrollmentId);

    List<EnrollmentSummaryDto> findByStudentUserId(Long studentUserId);

    List<ClassTransferDto> findTransfersByEnrollmentId(Long enrollmentId);

    List<ClassTransferDto> findTransfersByStudentUserId(Long studentUserId);

    List<StudentOptionDto> findActiveStudents();
}

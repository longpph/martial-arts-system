package com.martialartssystem.service.progression.impl;

import com.martialartssystem.constant.AppConstants;
import com.martialartssystem.dto.progression.RatingSummaryDto;
import com.martialartssystem.dto.progression.ReviewDto;
import com.martialartssystem.dto.progression.ReviewForm;
import com.martialartssystem.dto.progression.StudentReviewsViewDto;
import com.martialartssystem.enums.AttendanceStatus;
import com.martialartssystem.enums.EnrollmentStatus;
import com.martialartssystem.enums.PrivateSessionStatus;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.exception.ResourceNotFoundException;
import com.martialartssystem.model.booking.PrivateSession;
import com.martialartssystem.model.finance.Enrollment;
import com.martialartssystem.model.iam.StudentProfile;
import com.martialartssystem.model.progression.Review;
import com.martialartssystem.model.training.MartialClass;
import com.martialartssystem.repository.booking.PrivateSessionRepository;
import com.martialartssystem.repository.finance.EnrollmentRepository;
import com.martialartssystem.repository.iam.StudentProfileRepository;
import com.martialartssystem.repository.progression.ReviewRepository;
import com.martialartssystem.repository.training.AttendanceRepository;
import com.martialartssystem.repository.training.MartialClassRepository;
import com.martialartssystem.service.progression.ReviewService;
import com.martialartssystem.util.DateTimeUtil;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class ReviewServiceImpl implements ReviewService {

    private static final Set<AttendanceStatus> COUNTED_ATTENDANCE_STATUSES =
            EnumSet.of(AttendanceStatus.PRESENT, AttendanceStatus.LATE);
    private static final Set<EnrollmentStatus> ELIGIBLE_ENROLLMENT_STATUSES =
            EnumSet.of(EnrollmentStatus.ACTIVE, EnrollmentStatus.PAUSED, EnrollmentStatus.EXPIRED, EnrollmentStatus.COMPLETED);

    private final ReviewRepository reviewRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final MartialClassRepository martialClassRepository;
    private final PrivateSessionRepository privateSessionRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final AttendanceRepository attendanceRepository;

    public ReviewServiceImpl(
            ReviewRepository reviewRepository,
            StudentProfileRepository studentProfileRepository,
            MartialClassRepository martialClassRepository,
            PrivateSessionRepository privateSessionRepository,
            EnrollmentRepository enrollmentRepository,
            AttendanceRepository attendanceRepository
    ) {
        this.reviewRepository = reviewRepository;
        this.studentProfileRepository = studentProfileRepository;
        this.martialClassRepository = martialClassRepository;
        this.privateSessionRepository = privateSessionRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.attendanceRepository = attendanceRepository;
    }

    @Override
    public StudentReviewsViewDto getStudentReviewsView(Long studentUserId) {
        StudentProfile student = requireStudentProfile(studentUserId);
        List<StudentReviewsViewDto.EligibleTargetDto> targets = new ArrayList<>();

        // 1. Các lớp nhóm đã ghi danh, điểm danh >= 3 buổi (BR-011) và chưa đánh giá
        Set<Long> seenClassIds = new HashSet<>();
        for (Enrollment e : enrollmentRepository.findByStudentProfileIdWithDetails(student.getId())) {
            MartialClass mc = e.getMartialClass();
            if (mc == null || !ELIGIBLE_ENROLLMENT_STATUSES.contains(e.getStatus()) || !seenClassIds.add(mc.getId())) {
                continue;
            }
            if (reviewRepository.existsByStudentProfileIdAndMartialClassId(student.getId(), mc.getId())) {
                continue;
            }
            long attended = attendanceRepository.countAttendedSessionsForClass(
                    student.getId(), mc.getId(), COUNTED_ATTENDANCE_STATUSES);
            if (attended >= AppConstants.MIN_CLASS_ATTENDANCE_FOR_REVIEW) {
                MartialClass detailedClass = martialClassRepository.findByIdWithDetails(mc.getId()).orElse(mc);
                targets.add(new StudentReviewsViewDto.EligibleTargetDto(
                        mc.getId(),
                        null,
                        "Lớp nhóm",
                        mc.getName() + " (" + mc.getMartialArt().getName() + ")",
                        detailedClass.getInstructorProfile().getUser().getFullName(),
                        "Đã điểm danh " + attended + " buổi (đạt ngưỡng ≥ " + AppConstants.MIN_CLASS_ATTENDANCE_FOR_REVIEW + " buổi)"
                ));
            }
        }

        // 2. Các buổi kèm riêng 1-1 đã COMPLETED và chưa đánh giá (BR-011)
        for (PrivateSession ps : privateSessionRepository.findByStudentProfileIdWithDetails(student.getId())) {
            if (ps.getStatus() != PrivateSessionStatus.COMPLETED) {
                continue;
            }
            if (reviewRepository.existsByPrivateSessionId(ps.getId())) {
                continue;
            }
            targets.add(new StudentReviewsViewDto.EligibleTargetDto(
                    null,
                    ps.getId(),
                    "Kèm riêng 1-1",
                    ps.getMartialArt().getName() + " — " + DateTimeUtil.formatDate(ps.getSessionDate())
                            + " " + DateTimeUtil.formatTimeRange(ps.getStartTime(), ps.getEndTime()),
                    ps.getInstructorProfile().getUser().getFullName(),
                    "Buổi kèm 1-1 đã hoàn thành"
            ));
        }

        List<ReviewDto> myReviews = reviewRepository.findByStudentProfileIdWithDetails(student.getId())
                .stream()
                .map(this::toDto)
                .toList();

        return new StudentReviewsViewDto(targets, myReviews);
    }

    @Override
    @Transactional
    public Long submitReview(Long studentUserId, ReviewForm form) {
        StudentProfile student = requireStudentProfile(studentUserId);

        if (form.getRating() == null || form.getRating() < 1 || form.getRating() > 5) {
            throw new BusinessRuleException("INVALID_RATING", "Số sao đánh giá phải nằm trong khoảng từ 1 đến 5.");
        }

        // BR-014 XOR: Đúng 1 trong 2 cột martial_class_id hoặc private_session_id khác NULL
        boolean hasClass = form.getMartialClassId() != null;
        boolean hasPrivate = form.getPrivateSessionId() != null;
        if (hasClass == hasPrivate) {
            throw new BusinessRuleException(
                    "INVALID_REVIEW_TARGET",
                    "Đánh giá phải gắn với đúng 1 đối tượng: hoặc lớp nhóm, hoặc buổi kèm 1-1."
            );
        }

        Review review = new Review(student, form.getRating(), trimToNull(form.getComment()));
        review.setVisible(true);

        if (hasClass) {
            MartialClass mc = martialClassRepository.findByIdWithDetails(form.getMartialClassId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lớp học mã #" + form.getMartialClassId() + "."));

            boolean enrolled = enrollmentRepository.existsByStudentProfileIdAndMartialClassIdAndStatusIn(
                    student.getId(), mc.getId(), ELIGIBLE_ENROLLMENT_STATUSES);
            if (!enrolled) {
                throw new BusinessRuleException(
                        "REVIEW_NOT_ENROLLED",
                        "Bạn chưa có ghi danh hợp lệ tại lớp " + mc.getName() + " để gửi đánh giá."
                );
            }

            long attended = attendanceRepository.countAttendedSessionsForClass(
                    student.getId(), mc.getId(), COUNTED_ATTENDANCE_STATUSES);
            if (attended < AppConstants.MIN_CLASS_ATTENDANCE_FOR_REVIEW) {
                throw new BusinessRuleException(
                        "REVIEW_INSUFFICIENT_ATTENDANCE",
                        "Bạn cần điểm danh tối thiểu " + AppConstants.MIN_CLASS_ATTENDANCE_FOR_REVIEW
                                + " buổi (hiện có " + attended + " buổi) tại lớp " + mc.getName() + " để gửi đánh giá."
                );
            }

            if (reviewRepository.existsByStudentProfileIdAndMartialClassId(student.getId(), mc.getId())) {
                throw new BusinessRuleException("REVIEW_ALREADY_EXISTS", "Bạn đã gửi đánh giá cho lớp học này rồi.");
            }

            review.setMartialClass(mc);
            review.setPrivateSession(null);
        } else {
            PrivateSession ps = privateSessionRepository.findByIdWithDetails(form.getPrivateSessionId())
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy buổi kèm 1-1 mã #" + form.getPrivateSessionId() + "."));

            if (!ps.getStudentProfile().getId().equals(student.getId())) {
                throw new AccessDeniedException("Bạn chỉ được đánh giá buổi kèm riêng 1-1 của chính mình.");
            }
            if (ps.getStatus() != PrivateSessionStatus.COMPLETED) {
                throw new BusinessRuleException(
                        "PRIVATE_SESSION_NOT_COMPLETED",
                        "Chỉ được gửi đánh giá cho buổi kèm riêng 1-1 đã hoàn thành."
                );
            }
            if (reviewRepository.existsByPrivateSessionId(ps.getId())) {
                throw new BusinessRuleException(
                        "REVIEW_ALREADY_EXISTS",
                        "Mỗi buổi kèm riêng 1-1 chỉ được gửi tối đa 1 đánh giá."
                );
            }

            review.setPrivateSession(ps);
            review.setMartialClass(null);
        }

        return reviewRepository.save(review).getId();
    }

    @Override
    public List<ReviewDto> findAllForAdmin() {
        return reviewRepository.findAllWithDetails().stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional
    public boolean toggleVisibility(Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đánh giá mã #" + reviewId + "."));
        review.setVisible(!review.isVisible());
        reviewRepository.save(review);
        return review.isVisible();
    }

    @Override
    public List<ReviewDto> findVisibleReviewsForInstructor(Long instructorProfileId) {
        return reviewRepository.findVisibleByInstructorProfileIdWithDetails(instructorProfileId)
                .stream()
                .map(this::toPublicDto)
                .toList();
    }

    @Override
    public RatingSummaryDto getInstructorRatingSummary(Long instructorProfileId) {
        List<Review> visible = reviewRepository.findVisibleByInstructorProfileIdWithDetails(instructorProfileId);
        return computeRatingSummary(visible);
    }

    @Override
    public List<ReviewDto> findVisibleReviewsForClass(Long martialClassId) {
        return reviewRepository.findVisibleByMartialClassIdWithStudent(martialClassId)
                .stream()
                .map(r -> new ReviewDto(
                        r.getId(),
                        r.getStudentProfile().getUser().getFullName(),
                        r.getStudentProfile().getStudentCode(),
                        "Lớp nhóm",
                        null,
                        null,
                        r.getRating(),
                        r.getComment(),
                        r.isVisible(),
                        r.getCreatedAt()
                ))
                .toList();
    }

    @Override
    public RatingSummaryDto getClassRatingSummary(Long martialClassId) {
        List<Review> visible = reviewRepository.findVisibleByMartialClassIdWithStudent(martialClassId);
        return computeRatingSummary(visible);
    }

    private RatingSummaryDto computeRatingSummary(List<Review> reviews) {
        if (reviews.isEmpty()) {
            return new RatingSummaryDto(null, 0);
        }
        int sum = reviews.stream().mapToInt(Review::getRating).sum();
        BigDecimal avg = BigDecimal.valueOf(sum)
                .divide(BigDecimal.valueOf(reviews.size()), 1, RoundingMode.HALF_UP);
        return new RatingSummaryDto(avg, reviews.size());
    }

    private StudentProfile requireStudentProfile(Long userId) {
        return studentProfileRepository.findByUserIdWithUser(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Tài khoản hiện tại chưa có hồ sơ Học viên."));
    }

    private ReviewDto toDto(Review r) {
        boolean isClass = r.getMartialClass() != null;
        String targetType = isClass ? "Lớp nhóm" : "Kèm riêng 1-1";
        String targetName;
        String instructorName;
        if (isClass) {
            targetName = r.getMartialClass().getName();
            instructorName = r.getMartialClass().getInstructorProfile().getUser().getFullName();
        } else {
            PrivateSession ps = r.getPrivateSession();
            targetName = "1-1 ngày " + DateTimeUtil.formatDate(ps.getSessionDate())
                    + " (" + DateTimeUtil.formatTimeRange(ps.getStartTime(), ps.getEndTime()) + ")";
            instructorName = ps.getInstructorProfile().getUser().getFullName();
        }
        return new ReviewDto(
                r.getId(),
                r.getStudentProfile().getUser().getFullName(),
                r.getStudentProfile().getStudentCode(),
                targetType,
                targetName,
                instructorName,
                r.getRating(),
                r.getComment(),
                r.isVisible(),
                r.getCreatedAt()
        );
    }

    private ReviewDto toPublicDto(Review r) {
        boolean isClass = r.getMartialClass() != null;
        String targetType = isClass ? "Lớp nhóm" : "Kèm riêng 1-1";
        String targetName = isClass
                ? r.getMartialClass().getName() + " (" + r.getMartialClass().getMartialArt().getName() + ")"
                : "Kèm riêng 1-1 " + r.getPrivateSession().getMartialArt().getName();
        return new ReviewDto(
                r.getId(),
                r.getStudentProfile().getUser().getFullName(),
                r.getStudentProfile().getStudentCode(),
                targetType,
                targetName,
                null,
                r.getRating(),
                r.getComment(),
                r.isVisible(),
                r.getCreatedAt()
        );
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}

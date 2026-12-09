package com.martialartssystem.service.dashboard.impl;

import com.martialartssystem.dto.booking.InstructorPrivateSessionsViewDto;
import com.martialartssystem.dto.booking.PrivateSessionDto;
import com.martialartssystem.dto.dashboard.AdminDashboardDto;
import com.martialartssystem.dto.dashboard.InstructorDashboardDto;
import com.martialartssystem.dto.dashboard.RevenueReportDto;
import com.martialartssystem.dto.dashboard.StaffDashboardDto;
import com.martialartssystem.dto.dashboard.StudentDashboardDto;
import com.martialartssystem.dto.finance.InvoiceSummaryDto;
import com.martialartssystem.dto.progression.InstructorPromotionsViewDto;
import com.martialartssystem.dto.progression.PromotionCandidateDto;
import com.martialartssystem.dto.progression.RatingSummaryDto;
import com.martialartssystem.dto.progression.StudentBeltsViewDto;
import com.martialartssystem.dto.progression.TrialRequestDto;
import com.martialartssystem.dto.training.ClassSessionDto;
import com.martialartssystem.dto.training.StudentScheduleViewDto;
import com.martialartssystem.enums.BeltPromotionStatus;
import com.martialartssystem.enums.ClassSessionStatus;
import com.martialartssystem.enums.EnrollmentStatus;
import com.martialartssystem.enums.InvoiceStatus;
import com.martialartssystem.enums.MartialClassStatus;
import com.martialartssystem.enums.PrivateSessionStatus;
import com.martialartssystem.enums.RefundRequestStatus;
import com.martialartssystem.enums.TrialRequestStatus;
import com.martialartssystem.enums.UserStatus;
import com.martialartssystem.exception.ResourceNotFoundException;
import com.martialartssystem.model.finance.Enrollment;
import com.martialartssystem.model.finance.Invoice;
import com.martialartssystem.model.iam.InstructorProfile;
import com.martialartssystem.model.iam.StudentProfile;
import com.martialartssystem.model.training.MartialClass;
import com.martialartssystem.repository.booking.PrivateSessionRepository;
import com.martialartssystem.repository.finance.EnrollmentRepository;
import com.martialartssystem.repository.finance.InvoiceRepository;
import com.martialartssystem.repository.finance.RefundRequestRepository;
import com.martialartssystem.repository.iam.InstructorProfileRepository;
import com.martialartssystem.repository.iam.StudentProfileRepository;
import com.martialartssystem.repository.progression.BeltPromotionRepository;
import com.martialartssystem.repository.progression.TrialRequestRepository;
import com.martialartssystem.repository.training.ClassSessionRepository;
import com.martialartssystem.repository.training.MartialClassRepository;
import com.martialartssystem.service.booking.PrivateSessionService;
import com.martialartssystem.service.dashboard.DashboardService;
import com.martialartssystem.service.finance.InvoiceService;
import com.martialartssystem.service.progression.BeltPromotionService;
import com.martialartssystem.service.progression.ReviewService;
import com.martialartssystem.service.progression.TrialRequestService;
import com.martialartssystem.service.training.AttendanceService;
import com.martialartssystem.service.training.MartialClassService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

@Service
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

        private static final DateTimeFormatter YM_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");
        private static final Set<BeltPromotionStatus> OPEN_PROMOTION_STATUSES = EnumSet.of(
                        BeltPromotionStatus.NOMINATED, BeltPromotionStatus.SCHEDULED,
                        BeltPromotionStatus.PENDING_APPROVAL);

        private final InvoiceRepository invoiceRepository;
        private final RefundRequestRepository refundRequestRepository;
        private final EnrollmentRepository enrollmentRepository;
        private final MartialClassRepository martialClassRepository;
        private final ClassSessionRepository classSessionRepository;
        private final PrivateSessionRepository privateSessionRepository;
        private final StudentProfileRepository studentProfileRepository;
        private final InstructorProfileRepository instructorProfileRepository;
        private final BeltPromotionRepository beltPromotionRepository;
        private final TrialRequestRepository trialRequestRepository;
        private final ReviewService reviewService;
        private final BeltPromotionService beltPromotionService;
        private final AttendanceService attendanceService;
        private final PrivateSessionService privateSessionService;
        private final MartialClassService martialClassService;
        private final InvoiceService invoiceService;
        private final TrialRequestService trialRequestService;

        public DashboardServiceImpl(
                        InvoiceRepository invoiceRepository,
                        RefundRequestRepository refundRequestRepository,
                        EnrollmentRepository enrollmentRepository,
                        MartialClassRepository martialClassRepository,
                        ClassSessionRepository classSessionRepository,
                        PrivateSessionRepository privateSessionRepository,
                        StudentProfileRepository studentProfileRepository,
                        InstructorProfileRepository instructorProfileRepository,
                        BeltPromotionRepository beltPromotionRepository,
                        TrialRequestRepository trialRequestRepository,
                        ReviewService reviewService,
                        BeltPromotionService beltPromotionService,
                        AttendanceService attendanceService,
                        PrivateSessionService privateSessionService,
                        MartialClassService martialClassService,
                        InvoiceService invoiceService,
                        TrialRequestService trialRequestService) {
                this.invoiceRepository = invoiceRepository;
                this.refundRequestRepository = refundRequestRepository;
                this.enrollmentRepository = enrollmentRepository;
                this.martialClassRepository = martialClassRepository;
                this.classSessionRepository = classSessionRepository;
                this.privateSessionRepository = privateSessionRepository;
                this.studentProfileRepository = studentProfileRepository;
                this.instructorProfileRepository = instructorProfileRepository;
                this.beltPromotionRepository = beltPromotionRepository;
                this.trialRequestRepository = trialRequestRepository;
                this.reviewService = reviewService;
                this.beltPromotionService = beltPromotionService;
                this.attendanceService = attendanceService;
                this.privateSessionService = privateSessionService;
                this.martialClassService = martialClassService;
                this.invoiceService = invoiceService;
                this.trialRequestService = trialRequestService;
        }

        @Override
        public RevenueReportDto getRevenueReport() {
                List<Invoice> allInvoices = invoiceRepository.findAllWithDetails();
                YearMonth currentMonth = YearMonth.now();

                BigDecimal totalPaid = BigDecimal.ZERO;
                BigDecimal currentMonthPaid = BigDecimal.ZERO;
                BigDecimal unpaidTotal = BigDecimal.ZERO;

                Map<String, RevenueBucket> monthlyMap = new TreeMap<>();
                Map<String, RevenueBucket> artMap = new HashMap<>();

                for (Invoice inv : allInvoices) {
                        if (inv.getStatus() == InvoiceStatus.PAID) {
                                BigDecimal amount = inv.getTotalAmount();
                                totalPaid = totalPaid.add(amount);

                                YearMonth ym = inv.getCreatedAt() != null
                                                ? YearMonth.from(inv.getCreatedAt())
                                                : currentMonth;
                                if (ym.equals(currentMonth)) {
                                        currentMonthPaid = currentMonthPaid.add(amount);
                                }

                                String ymKey = ym.format(YM_FORMATTER);
                                monthlyMap.computeIfAbsent(ymKey, k -> new RevenueBucket()).add(amount);

                                String artName = resolveInvoiceMartialArtName(inv);
                                artMap.computeIfAbsent(artName, k -> new RevenueBucket()).add(amount);
                        } else if (inv.getStatus() == InvoiceStatus.UNPAID) {
                                unpaidTotal = unpaidTotal.add(inv.getTotalAmount());
                        }
                }

                BigDecimal maxMonthRev = monthlyMap.values().stream()
                                .map(b -> b.total)
                                .max(Comparator.naturalOrder())
                                .orElse(BigDecimal.ZERO);
                List<RevenueReportDto.MonthlyRevenueItem> monthlyBreakdown = monthlyMap.entrySet().stream()
                                .map(e -> new RevenueReportDto.MonthlyRevenueItem(
                                                e.getKey(),
                                                e.getValue().total,
                                                e.getValue().count,
                                                computePercent(e.getValue().total, maxMonthRev)))
                                .toList();

                BigDecimal maxArtRev = artMap.values().stream()
                                .map(b -> b.total)
                                .max(Comparator.naturalOrder())
                                .orElse(BigDecimal.ZERO);
                List<RevenueReportDto.MartialArtRevenueItem> martialArtBreakdown = artMap.entrySet().stream()
                                .sorted(Comparator.comparing((Map.Entry<String, RevenueBucket> e) -> e.getValue().total)
                                                .reversed())
                                .map(e -> new RevenueReportDto.MartialArtRevenueItem(
                                                e.getKey(),
                                                e.getValue().total,
                                                e.getValue().count,
                                                computePercent(e.getValue().total, maxArtRev)))
                                .toList();

                return new RevenueReportDto(
                                totalPaid,
                                currentMonthPaid,
                                unpaidTotal,
                                monthlyBreakdown,
                                martialArtBreakdown);
        }

        @Override
        public AdminDashboardDto getAdminDashboard() {
                long activeStudents = studentProfileRepository
                                .findAllByUserStatusWithUser(UserStatus.ACTIVE).size();
                List<InstructorProfile> activeInstructors = instructorProfileRepository
                                .findAllByUserStatusWithUser(UserStatus.ACTIVE);

                List<MartialClass> allClasses = martialClassRepository.findAllWithDetails();
                List<MartialClass> activeClasses = allClasses.stream()
                                .filter(mc -> mc.getStatus() == MartialClassStatus.OPEN
                                                || mc.getStatus() == MartialClassStatus.IN_PROGRESS)
                                .toList();

                Map<Long, Long> activeCountByClass = new HashMap<>();
                if (!activeClasses.isEmpty()) {
                        List<Long> classIds = activeClasses.stream().map(MartialClass::getId).toList();
                        for (Object[] row : enrollmentRepository.countByMartialClassIdsAndStatus(classIds,
                                        EnrollmentStatus.ACTIVE)) {
                                activeCountByClass.put((Long) row[0], (Long) row[1]);
                        }
                }

                List<AdminDashboardDto.ClassOccupancyItem> occupancies = activeClasses.stream()
                                .map(mc -> {
                                        long count = activeCountByClass.getOrDefault(mc.getId(), 0L);
                                        int pct = mc.getMaxStudents() > 0
                                                        ? (int) Math.min(100,
                                                                        Math.round((count * 100.0)
                                                                                        / mc.getMaxStudents()))
                                                        : 0;
                                        return new AdminDashboardDto.ClassOccupancyItem(
                                                        mc.getId(),
                                                        mc.getClassCode(),
                                                        mc.getName(),
                                                        mc.getMartialArt().getName(),
                                                        count,
                                                        mc.getMaxStudents(),
                                                        pct);
                                })
                                .sorted(Comparator.comparingInt(AdminDashboardDto.ClassOccupancyItem::occupancyPercent)
                                                .reversed())
                                .toList();

                LocalDate windowStart = LocalDate.now().minusDays(30);
                List<AdminDashboardDto.InstructorWorkloadItem> workloads = new ArrayList<>();
                for (InstructorProfile ip : activeInstructors) {
                        long groupCount = classSessionRepository
                                        .findByInstructorProfileIdFromDateWithDetails(ip.getId(), windowStart)
                                        .stream()
                                        .filter(s -> s.getStatus() != ClassSessionStatus.CANCELLED)
                                        .count();
                        long privateCount = privateSessionRepository
                                        .findByInstructorProfileIdWithDetails(ip.getId())
                                        .stream()
                                        .filter(ps -> ps.getStatus() == PrivateSessionStatus.CONFIRMED
                                                        || ps.getStatus() == PrivateSessionStatus.COMPLETED)
                                        .count();
                        RatingSummaryDto rating = reviewService.getInstructorRatingSummary(ip.getId());
                        workloads.add(new AdminDashboardDto.InstructorWorkloadItem(
                                        ip.getId(),
                                        ip.getInstructorCode(),
                                        ip.getUser().getFullName(),
                                        groupCount,
                                        privateCount,
                                        rating.averageRating(),
                                        rating.totalReviews()));
                }

                long pendingPromotions = beltPromotionRepository.countByStatus(BeltPromotionStatus.PENDING_APPROVAL);
                long pendingRefunds = refundRequestRepository.countByStatus(RefundRequestStatus.PENDING);
                long openTrials = trialRequestRepository.findAllWithDetails().stream()
                                .filter(tr -> tr.getStatus() == TrialRequestStatus.NEW
                                                || tr.getStatus() == TrialRequestStatus.CONTACTED)
                                .count();

                return new AdminDashboardDto(
                                activeStudents,
                                activeInstructors.size(),
                                activeClasses.size(),
                                pendingPromotions,
                                pendingRefunds,
                                openTrials,
                                getRevenueReport(),
                                occupancies,
                                workloads);
        }

        @Override
        public StaffDashboardDto getStaffDashboard() {
                LocalDate today = LocalDate.now();
                List<TrialRequestDto> newTrials = trialRequestService.findAll(TrialRequestStatus.NEW);
                List<InvoiceSummaryDto> unpaidInvoices = invoiceService.findAllForStaff(InvoiceStatus.UNPAID);
                BigDecimal unpaidTotal = unpaidInvoices.stream()
                                .map(InvoiceSummaryDto::totalAmount)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                List<ClassSessionDto> todaySessions = martialClassService.findSessionsFromDate(today, null).stream()
                                .filter(s -> today.equals(s.sessionDate())
                                                && s.status() != ClassSessionStatus.CANCELLED)
                                .toList();

                long activeEnrollments = enrollmentRepository.findAllWithDetails().stream()
                                .filter(e -> e.getStatus() == EnrollmentStatus.ACTIVE)
                                .count();

                return new StaffDashboardDto(
                                newTrials.size(),
                                unpaidInvoices.size(),
                                unpaidTotal,
                                todaySessions.size(),
                                activeEnrollments,
                                todaySessions,
                                unpaidInvoices.stream().limit(8).toList(),
                                newTrials.stream().limit(8).toList());
        }

        @Override
        @Transactional
        public InstructorDashboardDto getInstructorDashboard(Long instructorUserId) {
                InstructorProfile instructor = instructorProfileRepository.findByUserIdWithUser(instructorUserId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Tài khoản hiện tại chưa có hồ sơ Huấn luyện viên."));

                LocalDate today = LocalDate.now();
                List<ClassSessionDto> upcomingGroup = attendanceService.findInstructorSessions(instructorUserId, today)
                                .stream()
                                .filter(s -> s.status() == ClassSessionStatus.SCHEDULED)
                                .toList();

                InstructorPrivateSessionsViewDto privateView = privateSessionService
                                .getInstructorPrivateSessionsView(instructorUserId);
                List<PrivateSessionDto> pendingPrivates = privateView.sessions().stream()
                                .filter(ps -> ps.status() == PrivateSessionStatus.PENDING)
                                .toList();
                long confirmedPrivates = privateView.sessions().stream()
                                .filter(ps -> ps.status() == PrivateSessionStatus.CONFIRMED)
                                .count();

                InstructorPromotionsViewDto promotionsView = beltPromotionService
                                .getInstructorPromotionsView(instructorUserId);
                long eligibleCount = promotionsView.candidates().stream()
                                .filter(PromotionCandidateDto::eligible)
                                .count();

                RatingSummaryDto rating = reviewService.getInstructorRatingSummary(instructor.getId());

                return new InstructorDashboardDto(
                                instructor.getUser().getFullName(),
                                instructor.getInstructorCode(),
                                instructor.getUser().getAvatarUrl(),
                                instructor.getPortraitUrl(),
                                upcomingGroup.size(),
                                pendingPrivates.size(),
                                confirmedPrivates,
                                eligibleCount,
                                rating,
                                upcomingGroup.stream().limit(6).toList(),
                                pendingPrivates.stream().limit(6).toList());
        }

        @Override
        public StudentDashboardDto getStudentDashboard(Long studentUserId) {
                StudentProfile student = studentProfileRepository.findByUserIdWithUser(studentUserId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Tài khoản hiện tại chưa có hồ sơ Học viên."));

                List<Enrollment> enrollments = enrollmentRepository.findByStudentProfileIdWithDetails(student.getId());
                long activeEnrollments = enrollments.stream()
                                .filter(e -> e.getStatus() == EnrollmentStatus.ACTIVE)
                                .count();

                List<InvoiceSummaryDto> unpaidInvoices = invoiceService.findByStudentUserId(studentUserId).stream()
                                .filter(i -> i.status() == InvoiceStatus.UNPAID)
                                .toList();
                BigDecimal unpaidTotal = unpaidInvoices.stream()
                                .map(InvoiceSummaryDto::totalAmount)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                StudentScheduleViewDto scheduleView = attendanceService.getStudentScheduleAndAttendance(studentUserId);
                StudentBeltsViewDto beltsView = beltPromotionService.getStudentBeltsView(studentUserId);

                long openPromotions = beltsView.promotions().stream()
                                .filter(p -> OPEN_PROMOTION_STATUSES.contains(p.status()))
                                .count();

                return new StudentDashboardDto(
                                student.getUser().getFullName(),
                                student.getStudentCode(),
                                activeEnrollments,
                                unpaidInvoices.size(),
                                unpaidTotal,
                                scheduleView.upcomingSessions().size(),
                                scheduleView.upcomingPrivateSessions().size(),
                                beltsView.currentBeltsProgress().size(),
                                openPromotions,
                                scheduleView.upcomingSessions().stream().limit(5).toList(),
                                scheduleView.upcomingPrivateSessions().stream().limit(5).toList());
        }

        private String resolveInvoiceMartialArtName(Invoice inv) {
                if (inv.getEnrollment() != null) {
                        Enrollment e = inv.getEnrollment();
                        if (e.getMartialClass() != null) {
                                return e.getMartialClass().getMartialArt().getName();
                        }
                        if (e.getTuitionPackage().getMartialArt() != null) {
                                return e.getTuitionPackage().getMartialArt().getName();
                        }
                        return "Gói 1-1 đa môn";
                }
                if (inv.getPrivateSession() != null) {
                        return inv.getPrivateSession().getMartialArt().getName() + " (Kèm 1-1 lẻ)";
                }
                return "Khác";
        }

        private int computePercent(BigDecimal value, BigDecimal max) {
                if (value == null || max == null || max.compareTo(BigDecimal.ZERO) <= 0) {
                        return 0;
                }
                return value.multiply(BigDecimal.valueOf(100))
                                .divide(max, 0, RoundingMode.HALF_UP)
                                .intValue();
        }

        private static final class RevenueBucket {
                private BigDecimal total = BigDecimal.ZERO;
                private long count = 0;

                private void add(BigDecimal amount) {
                        this.total = this.total.add(amount);
                        this.count++;
                }
        }
}

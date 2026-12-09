package com.martialartssystem.service.catalog.impl;

import com.martialartssystem.dto.catalog.PublicHomeOverviewDto;
import com.martialartssystem.dto.catalog.PublicInstructorCardDto;
import com.martialartssystem.dto.catalog.PublicInstructorDetailDto;
import com.martialartssystem.dto.catalog.PublicMartialArtDetailDto;
import com.martialartssystem.dto.iam.AdminUserDetailDto;
import com.martialartssystem.dto.iam.UserBeltSummaryDto;
import com.martialartssystem.enums.PackageType;
import com.martialartssystem.enums.UserStatus;
import com.martialartssystem.exception.ResourceNotFoundException;
import com.martialartssystem.model.catalog.InstructorSpecialty;
import com.martialartssystem.model.catalog.MartialArt;
import com.martialartssystem.model.finance.TuitionPackage;
import com.martialartssystem.model.iam.InstructorProfile;
import com.martialartssystem.repository.catalog.BeltRankRepository;
import com.martialartssystem.repository.catalog.InstructorCertificationRepository;
import com.martialartssystem.repository.catalog.InstructorSpecialtyRepository;
import com.martialartssystem.repository.catalog.MartialArtRepository;
import com.martialartssystem.repository.finance.TuitionPackageRepository;
import com.martialartssystem.repository.iam.InstructorProfileRepository;
import com.martialartssystem.repository.progression.UserBeltRepository;
import com.martialartssystem.service.catalog.PublicCatalogService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class PublicCatalogServiceImpl implements PublicCatalogService {

    private final MartialArtRepository martialArtRepository;
    private final BeltRankRepository beltRankRepository;
    private final InstructorProfileRepository instructorProfileRepository;
    private final InstructorSpecialtyRepository instructorSpecialtyRepository;
    private final InstructorCertificationRepository instructorCertificationRepository;
    private final UserBeltRepository userBeltRepository;
    private final TuitionPackageRepository tuitionPackageRepository;
    private final ResourceLoader resourceLoader;
    private final String modelsBaseUrl;

    public PublicCatalogServiceImpl(
            MartialArtRepository martialArtRepository,
            BeltRankRepository beltRankRepository,
            InstructorProfileRepository instructorProfileRepository,
            InstructorSpecialtyRepository instructorSpecialtyRepository,
            InstructorCertificationRepository instructorCertificationRepository,
            UserBeltRepository userBeltRepository,
            TuitionPackageRepository tuitionPackageRepository,
            ResourceLoader resourceLoader,
            @Value("${app.assets.models-base-url:}") String modelsBaseUrl
    ) {
        this.martialArtRepository = martialArtRepository;
        this.beltRankRepository = beltRankRepository;
        this.instructorProfileRepository = instructorProfileRepository;
        this.instructorSpecialtyRepository = instructorSpecialtyRepository;
        this.instructorCertificationRepository = instructorCertificationRepository;
        this.userBeltRepository = userBeltRepository;
        this.tuitionPackageRepository = tuitionPackageRepository;
        this.resourceLoader = resourceLoader;
        this.modelsBaseUrl = normalizeBaseUrl(modelsBaseUrl);
    }

    @Override
    @Transactional(readOnly = true)
    public PublicHomeOverviewDto getHomeOverview() {
        List<PublicHomeOverviewDto.MartialArtCardDto> martialArts = getActiveMartialArts();
        long instructorCount = instructorProfileRepository
                .findAllByUserStatusWithUser(UserStatus.ACTIVE).size();
        List<PublicHomeOverviewDto.PackageCardDto> packages = getActivePackages(null);

        return new PublicHomeOverviewDto(
                martialArts.size(),
                instructorCount,
                packages.size(),
                martialArts,
                packages
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<PublicInstructorCardDto> getFeaturedInstructors(int limit) {
        int safeLimit = Math.max(1, limit);
        return instructorProfileRepository.findAllByUserStatusWithUser(UserStatus.ACTIVE).stream()
                .limit(safeLimit)
                .map(this::toInstructorCard)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PublicHomeOverviewDto.MartialArtCardDto> getActiveMartialArts() {
        return martialArtRepository.findByActiveTrueOrderByNameAsc().stream()
                .map(ma -> new PublicHomeOverviewDto.MartialArtCardDto(
                        ma.getId(),
                        ma.getCode(),
                        ma.getName(),
                        ma.isHasBeltSystem(),
                        ma.getDescription(),
                        resolveMartialArtImageUrl(ma),
                        resolveMartialArtModel3dUrl(ma)
                ))
                .toList();
    }

    private String resolveMartialArtImageUrl(MartialArt ma) {
        if (ma.getImageUrl() != null && !ma.getImageUrl().isBlank()) {
            String raw = ma.getImageUrl().trim();
            if (raw.startsWith("/images/martial-arts/") && raw.endsWith(".jpg")) {
                return raw.substring(0, raw.length() - 4) + ".png";
            }
            return raw;
        }
        String slug = resolveDefaultArtSlug(ma.getCode());
        return slug != null ? "/images/martial-arts/" + slug + ".png" : null;
    }

    private String resolveMartialArtModel3dUrl(MartialArt ma) {
        String defaultSlug = resolveDefaultArtSlug(ma.getCode());
        String slug = defaultSlug;
        if (slug == null && ma.getCode() != null && !ma.getCode().isBlank()) {
            slug = ma.getCode().trim().toLowerCase().replaceAll("[^a-z0-9_-]", "");
        }
        if (slug == null || slug.isEmpty()) {
            return null;
        }
        if (!modelsBaseUrl.isEmpty()) {
            // Khi triển khai Cloud (Render/Docker bỏ .glb khỏi JAR), chỉ trả URL CDN cho các bộ môn có mô hình 3D
            return defaultSlug != null ? modelsBaseUrl + "/" + defaultSlug + ".glb" : null;
        }
        String classpathLocation = "classpath:static/models/martial-arts/" + slug + ".glb";
        if (resourceLoader.getResource(classpathLocation).exists()) {
            return "/models/martial-arts/" + slug + ".glb";
        }
        return null;
    }

    private static String normalizeBaseUrl(String rawUrl) {
        if (rawUrl == null || rawUrl.isBlank()) {
            return "";
        }
        String trimmed = rawUrl.trim();
        while (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed;
    }

    private String resolveDefaultArtSlug(String code) {
        if (code == null) {
            return null;
        }
        return switch (code.trim().toUpperCase()) {
            case "TKD" -> "tkd";
            case "VVN" -> "vvn";
            case "BOXING" -> "boxing";
            case "MMA" -> "mma";
            case "SANDA" -> "sanda";
            default -> null;
        };
    }

    @Override
    @Transactional(readOnly = true)
    public PublicMartialArtDetailDto getMartialArtDetail(Long martialArtId) {
        MartialArt art = martialArtRepository.findById(martialArtId)
                .filter(MartialArt::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Bộ môn võ", martialArtId));

        List<PublicMartialArtDetailDto.BeltRankItemDto> beltRanks = art.isHasBeltSystem()
                ? beltRankRepository.findByMartialArtIdOrderByLevelOrderAsc(art.getId()).stream()
                        .map(br -> new PublicMartialArtDetailDto.BeltRankItemDto(
                                br.getId(),
                                br.getName(),
                                br.getColorHex(),
                                br.getLevelOrder(),
                                br.getMinSessionsRequired(),
                                br.getMinMonthsRequired(),
                                br.getDescription()
                        ))
                        .toList()
                : List.of();

        List<PublicInstructorCardDto> instructors = instructorSpecialtyRepository
                .findByMartialArtIdWithInstructor(art.getId()).stream()
                .map(InstructorSpecialty::getInstructorProfile)
                .filter(ip -> ip.getUser().getStatus() == UserStatus.ACTIVE)
                .map(this::toInstructorCard)
                .toList();

        return new PublicMartialArtDetailDto(
                art.getId(),
                art.getCode(),
                art.getName(),
                art.isHasBeltSystem(),
                art.getDescription(),
                resolveMartialArtImageUrl(art),
                resolveMartialArtModel3dUrl(art),
                beltRanks,
                instructors,
                resolveTrainingPhotos(art)
        );
    }

    private List<PublicMartialArtDetailDto.TrainingPhotoDto> resolveTrainingPhotos(MartialArt art) {
        String slug = resolveDefaultArtSlug(art.getCode());
        if (slug == null && art.getCode() != null && !art.getCode().isBlank()) {
            slug = art.getCode().trim().toLowerCase().replaceAll("[^a-z0-9_-]", "");
        }
        if (slug == null || slug.isEmpty()) {
            return List.of();
        }

        List<PublicMartialArtDetailDto.TrainingPhotoDto> photos = new ArrayList<>();
        for (int index = 1; index <= 2; index++) {
            String url = resolveExistingTrainingPhotoUrl(slug, index);
            if (url != null) {
                String[] copy = resolveTrainingPhotoCopy(slug, index, art.getName());
                photos.add(new PublicMartialArtDetailDto.TrainingPhotoDto(url, copy[0], copy[1]));
            }
        }
        return List.copyOf(photos);
    }

    private String resolveExistingTrainingPhotoUrl(String slug, int index) {
        for (String ext : List.of("png", "jpg", "webp")) {
            String relative = "images/martial-arts/training/" + slug + "-training-" + index + "." + ext;
            if (resourceLoader.getResource("classpath:static/" + relative).exists()) {
                return "/" + relative;
            }
        }
        return null;
    }

    private String[] resolveTrainingPhotoCopy(String slug, int index, String artName) {
        return switch (slug) {
            case "tkd" -> index == 1
                    ? new String[]{
                            "Kỹ thuật đá tầm cao tốc độ trên sàn thảm",
                            "Rèn độ dẻo, tầm đá và phản xạ né đòn trong buổi tập đối kháng có đầy đủ giáp thân và mũ bảo hộ."
                    }
                    : new String[]{
                            "HLV trực tiếp chỉnh tư thế đối kháng",
                            "Huấn luyện viên đai đen theo sát từng bước di chuyển bộ pháp, góc phòng thủ và khoảng cách an toàn cho học viên."
                    };
            case "vvn" -> index == 1
                    ? new String[]{
                            "Hướng dẫn tự vệ & khóa gỡ cận chiến",
                            "Võ sư trực tiếp thị phạm và chỉnh thế tấn, kỹ thuật hóa giải tự vệ sát thực tế cùng học viên tại võ đường."
                    }
                    : new String[]{
                            "Đòn chân tấn công đặc trưng Việt Võ Đạo",
                            "Học viên luyện tập nhuần nhuyễn tổ hợp đòn chân kẹp cổ và kiểm soát rơi an toàn trên sàn thảm dưới sự giám sát của HLV."
                    };
            case "boxing" -> index == 1
                    ? new String[]{
                            "Cầm đích đấm (Padwork) 1-1 cùng HLV",
                            "HLV trực tiếp cầm đích rèn tổ hợp đấm thẳng, giữ tay che mặt, chuyển trụ và nhịp thở chuẩn xác."
                    }
                    : new String[]{
                            "Rèn lực đấm & phản xạ trên sàn đài",
                            "Luyện chuỗi đòn áp sát tốc độ cao với đích đấm nhằm nâng cao sức bền và độ chuẩn xác trong từng cú đấm."
                    };
            case "mma" -> index == 1
                    ? new String[]{
                            "Kỹ thuật vật & địa chiến (Grappling)",
                            "HLV trực tiếp quan sát và hiệu chỉnh kỹ thuật kiểm soát cổ – vai, phòng thủ quật ngã an toàn trên sàn thảm."
                    }
                    : new String[]{
                            "Tổ hợp đánh đứng & phòng thủ cự ly gần",
                            "Học viên đeo găng MMA tập phản xạ che chắn, đánh chỏ – đấm phối hợp dưới sự theo dõi sát sao của HLV."
                    };
            case "sanda" -> index == 1
                    ? new String[]{
                            "Kỹ thuật bắt chân & phá trụ Tán thủ",
                            "HLV trực tiếp hướng dẫn kỹ thuật bắt chân đá, kiểm soát thăng bằng và phản đòn đặc trưng của bộ môn Sanda."
                    }
                    : new String[]{
                            "Luyện đòn đá vào đích chịu lực cùng HLV",
                            "Thực hành tổ hợp đá tầm trung – tầm cao vào đích đá (kick pad) giúp tăng uy lực và độ ổn định thân trên."
                    };
            default -> new String[]{
                    "Buổi tập thực tế môn " + artName + " #" + index,
                    "Học viên và Huấn luyện viên trực tiếp tập luyện kỹ thuật chuyên môn tại Võ Đường Lạc Việt."
            };
        };
    }

    @Override
    @Transactional(readOnly = true)
    public List<PublicInstructorCardDto> getActiveInstructors(Long martialArtId, Boolean acceptingPrivate) {
        List<InstructorProfile> candidates;
        if (martialArtId != null) {
            candidates = instructorSpecialtyRepository.findByMartialArtIdWithInstructor(martialArtId).stream()
                    .map(InstructorSpecialty::getInstructorProfile)
                    .filter(ip -> ip.getUser().getStatus() == UserStatus.ACTIVE)
                    .toList();
        } else {
            candidates = instructorProfileRepository.findAllByUserStatusWithUser(UserStatus.ACTIVE);
        }

        return candidates.stream()
                .filter(ip -> acceptingPrivate == null || ip.isAcceptingPrivate() == acceptingPrivate)
                .map(this::toInstructorCard)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PublicInstructorDetailDto getInstructorDetail(Long instructorProfileId) {
        InstructorProfile ip = instructorProfileRepository.findByIdWithUser(instructorProfileId)
                .filter(profile -> profile.getUser().getStatus() == UserStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Huấn luyện viên", instructorProfileId));

        List<AdminUserDetailDto.SpecialtyItemDto> specialties = instructorSpecialtyRepository
                .findByInstructorProfileIdWithMartialArt(ip.getId()).stream()
                .map(s -> new AdminUserDetailDto.SpecialtyItemDto(
                        s.getId(),
                        s.getMartialArt().getCode(),
                        s.getMartialArt().getName(),
                        s.isCanTeachGroup(),
                        s.isCanTeachPrivate(),
                        s.getQualificationNote()
                ))
                .toList();

        List<AdminUserDetailDto.CertificationItemDto> certifications = instructorCertificationRepository
                .findByInstructorProfileIdWithMartialArt(ip.getId()).stream()
                .map(c -> new AdminUserDetailDto.CertificationItemDto(
                        c.getId(),
                        c.getMartialArt() != null ? c.getMartialArt().getName() : "Chung",
                        c.getTitle(),
                        c.getIssuingOrganization(),
                        c.getCertificateCode(),
                        c.getIssuedDate(),
                        c.getExpiryDate()
                ))
                .toList();

        List<UserBeltSummaryDto> currentBelts = loadCurrentBelts(ip.getUser().getId());

        return new PublicInstructorDetailDto(
                ip.getId(),
                ip.getInstructorCode(),
                ip.getUser().getFullName(),
                ip.getYearsOfExperience(),
                ip.getPrivateHourlyRate(),
                ip.isAcceptingPrivate(),
                ip.getBio(),
                ip.getPortraitUrl(),
                specialties,
                certifications,
                currentBelts
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<PublicHomeOverviewDto.PackageCardDto> getActivePackages(PackageType packageType) {
        List<TuitionPackage> list = packageType == null
                ? tuitionPackageRepository.findActiveWithMartialArt()
                : tuitionPackageRepository.findActiveByPackageTypeWithMartialArt(packageType);

        return list.stream()
                .map(tp -> new PublicHomeOverviewDto.PackageCardDto(
                        tp.getId(),
                        tp.getCode(),
                        tp.getName(),
                        tp.getMartialArt() != null ? tp.getMartialArt().getName() : "Áp dụng nhiều môn",
                        tp.getPackageType(),
                        tp.getDurationDays(),
                        tp.getTotalSessions(),
                        tp.getPrice(),
                        tp.getDescription()
                ))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PublicHomeOverviewDto.PackageCardDto> getActiveGroupPackages() {
        return getActivePackages(null).stream()
                .filter(p -> p.packageType() != PackageType.PRIVATE_1ON1)
                .toList();
    }

    private PublicInstructorCardDto toInstructorCard(InstructorProfile ip) {
        List<String> specialtyNames = instructorSpecialtyRepository
                .findByInstructorProfileIdWithMartialArt(ip.getId()).stream()
                .map(s -> s.getMartialArt().getName())
                .toList();

        List<UserBeltSummaryDto> currentBelts = loadCurrentBelts(ip.getUser().getId());

        return new PublicInstructorCardDto(
                ip.getId(),
                ip.getInstructorCode(),
                ip.getUser().getFullName(),
                ip.getYearsOfExperience(),
                ip.getPrivateHourlyRate(),
                ip.isAcceptingPrivate(),
                ip.getBio(),
                ip.getPortraitUrl(),
                specialtyNames,
                currentBelts
        );
    }

    private List<UserBeltSummaryDto> loadCurrentBelts(Long userId) {
        return userBeltRepository.findCurrentBeltsByUserId(userId).stream()
                .map(ub -> new UserBeltSummaryDto(
                        ub.getBeltRank().getMartialArt().getName(),
                        ub.getBeltRank().getName(),
                        ub.getBeltRank().getColorHex(),
                        ub.getAchievedDate(),
                        ub.getCertificateCode(),
                        ub.isCurrent()
                ))
                .toList();
    }
}

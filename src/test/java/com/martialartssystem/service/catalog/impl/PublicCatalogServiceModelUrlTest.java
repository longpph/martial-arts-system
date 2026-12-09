package com.martialartssystem.service.catalog.impl;

import com.martialartssystem.dto.catalog.PublicHomeOverviewDto;
import com.martialartssystem.model.catalog.MartialArt;
import com.martialartssystem.repository.catalog.BeltRankRepository;
import com.martialartssystem.repository.catalog.InstructorCertificationRepository;
import com.martialartssystem.repository.catalog.InstructorSpecialtyRepository;
import com.martialartssystem.repository.catalog.MartialArtRepository;
import com.martialartssystem.repository.finance.TuitionPackageRepository;
import com.martialartssystem.repository.iam.InstructorProfileRepository;
import com.martialartssystem.repository.progression.UserBeltRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.DefaultResourceLoader;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PublicCatalogServiceModelUrlTest {

    @Mock
    private MartialArtRepository martialArtRepository;
    @Mock
    private BeltRankRepository beltRankRepository;
    @Mock
    private InstructorProfileRepository instructorProfileRepository;
    @Mock
    private InstructorSpecialtyRepository instructorSpecialtyRepository;
    @Mock
    private InstructorCertificationRepository instructorCertificationRepository;
    @Mock
    private UserBeltRepository userBeltRepository;
    @Mock
    private TuitionPackageRepository tuitionPackageRepository;

    @Test
    void resolvesCloudModel3dUrlForKnownArtsAndReturnsNullForCustomArtsWithoutModel() {
        MartialArt tkd = new MartialArt("TKD", "Taekwondo", true);
        MartialArt karate = new MartialArt("KARATE", "Karate", true);
        when(martialArtRepository.findByActiveTrueOrderByNameAsc()).thenReturn(List.of(tkd, karate));

        PublicCatalogServiceImpl service = new PublicCatalogServiceImpl(
                martialArtRepository,
                beltRankRepository,
                instructorProfileRepository,
                instructorSpecialtyRepository,
                instructorCertificationRepository,
                userBeltRepository,
                tuitionPackageRepository,
                new DefaultResourceLoader(),
                "https://pub-demo.r2.dev/models/martial-arts/"
        );

        List<PublicHomeOverviewDto.MartialArtCardDto> cards = service.getActiveMartialArts();
        assertThat(cards).hasSize(2);
        assertThat(cards.get(0).model3dUrl()).isEqualTo("https://pub-demo.r2.dev/models/martial-arts/tkd.glb");
        assertThat(cards.get(1).model3dUrl()).isNull();
    }

    @Test
    void fallsBackToClasspathModelWhenCloudBaseUrlIsBlank() {
        MartialArt boxing = new MartialArt("BOXING", "Boxing", false);
        when(martialArtRepository.findByActiveTrueOrderByNameAsc()).thenReturn(List.of(boxing));

        PublicCatalogServiceImpl service = new PublicCatalogServiceImpl(
                martialArtRepository,
                beltRankRepository,
                instructorProfileRepository,
                instructorSpecialtyRepository,
                instructorCertificationRepository,
                userBeltRepository,
                tuitionPackageRepository,
                new DefaultResourceLoader(),
                ""
        );

        List<PublicHomeOverviewDto.MartialArtCardDto> cards = service.getActiveMartialArts();
        assertThat(cards).hasSize(1);
        assertThat(cards.get(0).model3dUrl()).isEqualTo("/models/martial-arts/boxing.glb");
    }
}

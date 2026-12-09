package com.martialartssystem.service.catalog;

import com.martialartssystem.dto.catalog.PublicHomeOverviewDto;
import com.martialartssystem.dto.catalog.PublicInstructorCardDto;
import com.martialartssystem.dto.catalog.PublicInstructorDetailDto;
import com.martialartssystem.dto.catalog.PublicMartialArtDetailDto;
import com.martialartssystem.enums.PackageType;

import java.util.List;

public interface PublicCatalogService {

    PublicHomeOverviewDto getHomeOverview();

    List<PublicInstructorCardDto> getFeaturedInstructors(int limit);

    List<PublicHomeOverviewDto.MartialArtCardDto> getActiveMartialArts();

    PublicMartialArtDetailDto getMartialArtDetail(Long martialArtId);

    List<PublicInstructorCardDto> getActiveInstructors(Long martialArtId, Boolean acceptingPrivate);

    PublicInstructorDetailDto getInstructorDetail(Long instructorProfileId);

    List<PublicHomeOverviewDto.PackageCardDto> getActivePackages(PackageType packageType);

    List<PublicHomeOverviewDto.PackageCardDto> getActiveGroupPackages();
}

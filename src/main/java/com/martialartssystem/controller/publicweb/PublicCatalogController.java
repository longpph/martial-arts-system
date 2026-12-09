package com.martialartssystem.controller.publicweb;

import com.martialartssystem.enums.PackageType;
import com.martialartssystem.service.catalog.PublicCatalogService;
import com.martialartssystem.service.progression.ReviewService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PublicCatalogController {

    private final PublicCatalogService publicCatalogService;
    private final ReviewService reviewService;

    public PublicCatalogController(
            PublicCatalogService publicCatalogService,
            ReviewService reviewService
    ) {
        this.publicCatalogService = publicCatalogService;
        this.reviewService = reviewService;
    }

    @GetMapping("/martial-arts")
    public String martialArts(Model model) {
        model.addAttribute("martialArts", publicCatalogService.getActiveMartialArts());
        return "public/martial-arts";
    }

    @GetMapping("/martial-arts/{id}")
    public String martialArtDetail(@PathVariable Long id, Model model) {
        model.addAttribute("detail", publicCatalogService.getMartialArtDetail(id));
        return "public/martial-art-detail";
    }

    @GetMapping("/instructors")
    public String instructors(
            @RequestParam(required = false) Long martialArtId,
            @RequestParam(required = false) Boolean acceptingPrivate,
            Model model
    ) {
        model.addAttribute("martialArts", publicCatalogService.getActiveMartialArts());
        model.addAttribute("selectedMartialArtId", martialArtId);
        model.addAttribute("acceptingPrivate", acceptingPrivate);
        model.addAttribute("instructors", publicCatalogService.getActiveInstructors(martialArtId, acceptingPrivate));
        return "public/instructors";
    }

    @GetMapping("/instructors/{id}")
    public String instructorDetail(@PathVariable Long id, Model model) {
        model.addAttribute("instructor", publicCatalogService.getInstructorDetail(id));
        model.addAttribute("instructorRating", reviewService.getInstructorRatingSummary(id));
        model.addAttribute("instructorReviews", reviewService.findVisibleReviewsForInstructor(id));
        return "public/instructor-detail";
    }

    @GetMapping("/packages")
    public String packages(@RequestParam(required = false) PackageType type, Model model) {
        model.addAttribute("packageTypes", PackageType.values());
        model.addAttribute("selectedType", type);
        model.addAttribute("packages", publicCatalogService.getActivePackages(type));
        return "public/packages";
    }
}

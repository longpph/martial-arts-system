package com.martialartssystem.controller.publicweb;

import com.martialartssystem.enums.SkillLevel;
import com.martialartssystem.service.catalog.PublicCatalogService;
import com.martialartssystem.service.progression.ReviewService;
import com.martialartssystem.service.training.MartialClassService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PublicClassController {

    private final MartialClassService martialClassService;
    private final PublicCatalogService publicCatalogService;
    private final ReviewService reviewService;

    public PublicClassController(
            MartialClassService martialClassService,
            PublicCatalogService publicCatalogService,
            ReviewService reviewService
    ) {
        this.martialClassService = martialClassService;
        this.publicCatalogService = publicCatalogService;
        this.reviewService = reviewService;
    }

    @GetMapping("/classes")
    public String classes(
            @RequestParam(required = false) Long martialArtId,
            @RequestParam(required = false) SkillLevel skillLevel,
            Model model
    ) {
        model.addAttribute("martialArts", publicCatalogService.getActiveMartialArts());
        model.addAttribute("skillLevels", SkillLevel.values());
        model.addAttribute("selectedMartialArtId", martialArtId);
        model.addAttribute("selectedSkillLevel", skillLevel);
        model.addAttribute("timetable", martialClassService.getPublicClassTimetable(martialArtId, skillLevel));
        return "public/classes";
    }

    @GetMapping("/classes/{id}")
    public String classDetail(@PathVariable Long id, Model model) {
        model.addAttribute("classDetail", martialClassService.getPublicClassDetail(id));
        model.addAttribute("classRating", reviewService.getClassRatingSummary(id));
        model.addAttribute("classReviews", reviewService.findVisibleReviewsForClass(id));
        return "public/class-detail";
    }
}

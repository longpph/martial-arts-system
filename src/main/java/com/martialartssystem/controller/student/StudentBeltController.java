package com.martialartssystem.controller.student;

import com.martialartssystem.security.CustomUserDetails;
import com.martialartssystem.service.progression.BeltPromotionService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/student/belts")
public class StudentBeltController {

    private final BeltPromotionService beltPromotionService;

    public StudentBeltController(BeltPromotionService beltPromotionService) {
        this.beltPromotionService = beltPromotionService;
    }

    @GetMapping
    public String myBelts(
            @AuthenticationPrincipal CustomUserDetails principal,
            Model model
    ) {
        model.addAttribute("beltsView", beltPromotionService.getStudentBeltsView(principal.getId()));
        return "student/belts";
    }
}

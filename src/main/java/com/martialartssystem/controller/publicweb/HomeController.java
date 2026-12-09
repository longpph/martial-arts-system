package com.martialartssystem.controller.publicweb;

import com.martialartssystem.service.catalog.PublicCatalogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final PublicCatalogService publicCatalogService;

    public HomeController(PublicCatalogService publicCatalogService) {
        this.publicCatalogService = publicCatalogService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("overview", publicCatalogService.getHomeOverview());
        model.addAttribute("featuredInstructors", publicCatalogService.getFeaturedInstructors(3));
        return "public/home";
    }
}

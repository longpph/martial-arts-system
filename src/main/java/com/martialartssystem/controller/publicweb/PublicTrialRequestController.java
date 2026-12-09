package com.martialartssystem.controller.publicweb;

import com.martialartssystem.dto.progression.TrialRequestForm;
import com.martialartssystem.dto.progression.TrialRequestPrefillDto;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.security.CustomUserDetails;
import com.martialartssystem.service.catalog.PublicCatalogService;
import com.martialartssystem.service.progression.TrialRequestService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/trial-requests")
public class PublicTrialRequestController {

    private final TrialRequestService trialRequestService;
    private final PublicCatalogService publicCatalogService;

    public PublicTrialRequestController(
            TrialRequestService trialRequestService,
            PublicCatalogService publicCatalogService
    ) {
        this.trialRequestService = trialRequestService;
        this.publicCatalogService = publicCatalogService;
    }

    @GetMapping("/new")
    public String showForm(
            @RequestParam(required = false) Long martialArtId,
            @AuthenticationPrincipal CustomUserDetails currentUser,
            Model model
    ) {
        TrialRequestPrefillDto prefill = trialRequestService.getPrefillForUser(
                currentUser != null ? currentUser.getId() : null);
        populateFormContext(prefill, model);

        if (!model.containsAttribute("trialRequestForm")) {
            TrialRequestForm form = new TrialRequestForm();
            form.setMartialArtId(martialArtId);
            applyPrefill(form, prefill);
            model.addAttribute("trialRequestForm", form);
        }
        return "public/trial-request-form";
    }

    @PostMapping
    public String submit(
            @Valid @ModelAttribute("trialRequestForm") TrialRequestForm form,
            BindingResult bindingResult,
            @AuthenticationPrincipal CustomUserDetails currentUser,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        Long authenticatedUserId = currentUser != null ? currentUser.getId() : null;
        TrialRequestPrefillDto prefill = trialRequestService.getPrefillForUser(authenticatedUserId);

        if (bindingResult.hasErrors()) {
            applyPrefill(form, prefill);
            populateFormContext(prefill, model);
            return "public/trial-request-form";
        }
        try {
            trialRequestService.submitPublicRequest(form, authenticatedUserId);
            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Đã gửi yêu cầu học thử miễn phí thành công! Lễ tân Lạc Việt Võ Đường sẽ liên hệ xếp buổi tập sớm nhất."
            );
            return "redirect:/trial-requests/new";
        } catch (BusinessRuleException ex) {
            applyPrefill(form, prefill);
            bindingResult.reject("trial.error", ex.getMessage());
            populateFormContext(prefill, model);
            return "public/trial-request-form";
        }
    }

    private void populateFormContext(TrialRequestPrefillDto prefill, Model model) {
        model.addAttribute("martialArts", publicCatalogService.getActiveMartialArts());
        model.addAttribute("accountLocked", prefill.authenticated());
        model.addAttribute("phoneLocked", prefill.phoneLocked());
    }

    private void applyPrefill(TrialRequestForm form, TrialRequestPrefillDto prefill) {
        if (!prefill.authenticated()) {
            return;
        }
        form.setFullName(prefill.fullName());
        form.setEmail(prefill.email());
        if (prefill.phoneLocked()) {
            form.setPhone(prefill.phone());
        }
    }
}

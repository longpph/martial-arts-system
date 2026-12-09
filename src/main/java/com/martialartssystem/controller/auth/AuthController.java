package com.martialartssystem.controller.auth;

import com.martialartssystem.dto.auth.RegisterForm;
import com.martialartssystem.exception.BusinessRuleException;
import com.martialartssystem.security.RoleBasedAuthenticationSuccessHandler;
import com.martialartssystem.service.iam.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final AuthService authService;
    private final ObjectProvider<ClientRegistrationRepository> clientRegistrationRepositoryProvider;
    private final RoleBasedAuthenticationSuccessHandler successHandler;

    public AuthController(
            AuthService authService,
            ObjectProvider<ClientRegistrationRepository> clientRegistrationRepositoryProvider,
            RoleBasedAuthenticationSuccessHandler successHandler
    ) {
        this.authService = authService;
        this.clientRegistrationRepositoryProvider = clientRegistrationRepositoryProvider;
        this.successHandler = successHandler;
    }

    @GetMapping("/login")
    public String loginPage(Authentication authentication, Model model) {
        if (isAuthenticated(authentication)) {
            return "redirect:" + successHandler.resolveLandingUrl(authentication);
        }
        model.addAttribute("googleOAuthEnabled", clientRegistrationRepositoryProvider.getIfAvailable() != null);
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(Authentication authentication, Model model) {
        if (isAuthenticated(authentication)) {
            return "redirect:" + successHandler.resolveLandingUrl(authentication);
        }
        if (!model.containsAttribute("registerForm")) {
            model.addAttribute("registerForm", new RegisterForm());
        }
        return "auth/register";
    }

    @PostMapping("/register")
    public String handleRegister(
            @Valid @ModelAttribute("registerForm") RegisterForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            return "auth/register";
        }
        try {
            authService.registerStudent(form);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Đăng ký tài khoản Học viên thành công! Vui lòng đăng nhập để tiếp tục.");
            return "redirect:/login";
        } catch (BusinessRuleException ex) {
            if ("EMAIL_EXISTS".equals(ex.getErrorCode())) {
                bindingResult.rejectValue("email", "email.exists", ex.getMessage());
            } else if ("PASSWORD_MISMATCH".equals(ex.getErrorCode())) {
                bindingResult.rejectValue("confirmPassword", "password.mismatch", ex.getMessage());
            } else {
                bindingResult.reject("register.error", ex.getMessage());
            }
            return "auth/register";
        }
    }

    private boolean isAuthenticated(Authentication authentication) {
        return authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }
}

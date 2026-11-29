package com.slrms.controller;

import com.slrms.dto.PublicRegisterDTO;
import com.slrms.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class HomeController {

    private final UserService userService;

    public HomeController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Root endpoint: Redirects authenticated users to their specific dashboard.
     * Unauthenticated users are redirected to login by Spring Security.
     */
    @GetMapping("/")
    public String home(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        for (GrantedAuthority authority : authentication.getAuthorities()) {
            String role = authority.getAuthority();
            if ("ROLE_SUPER_ADMIN".equals(role)) {
                return "redirect:/admin/dashboard";
            } else if ("ROLE_LAND_OFFICER".equals(role)) {
                return "redirect:/officer/dashboard";
            } else if ("ROLE_APPROVING_OFFICER".equals(role)) {
                return "redirect:/approvals/dashboard";
            } else if ("ROLE_PUBLIC_USER".equals(role)) {
                return "redirect:/public/search";
            }
        }

        return "redirect:/public/search";
    }

    @GetMapping("/login")
    public String loginPage(@RequestParam(value = "error", required = false) String error,
                            @RequestParam(value = "logout", required = false) String logout,
                            @RequestParam(value = "locked", required = false) String locked,
                            @RequestParam(value = "expired", required = false) String expired,
                            @RequestParam(value = "registered", required = false) String registered,
                            Model model) {
        if (error != null) {
            model.addAttribute("errorMessage", "Invalid username or password. Please try again.");
        }
        if (logout != null) {
            model.addAttribute("infoMessage", "You have been securely logged out.");
        }
        if (locked != null) {
            model.addAttribute("errorMessage", "Account locked due to 5 consecutive failed login attempts. Please contact Administrator.");
        }
        if (expired != null) {
            model.addAttribute("warningMessage", "Your session has expired. Please log in again.");
        }
        if (registered != null) {
            model.addAttribute("infoMessage", "Account created successfully! Please sign in with your username and password.");
        }
        return "auth/login";
    }

    /**
     * Fallback for POST /login in case a request bypasses Spring Security filters
     * (e.g. forward from session timeout or stale CSRF) to prevent HTTP 405 errors.
     */
    @PostMapping("/login")
    public String loginPostFallback() {
        return "redirect:/login?expired=true";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        if (!model.containsAttribute("registerDTO")) {
            model.addAttribute("registerDTO", new PublicRegisterDTO());
        }
        return "auth/register";
    }

    @PostMapping("/register")
    public String registerSubmit(
            @Valid @ModelAttribute("registerDTO") PublicRegisterDTO registerDTO,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (bindingResult.hasErrors()) {
            return "auth/register";
        }

        try {
            userService.registerPublicUser(registerDTO);
            redirectAttributes.addFlashAttribute("infoMessage",
                    "Public account created successfully! You can now sign in.");
            return "redirect:/login?registered=true";
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "auth/register";
        }
    }

    @RequestMapping(value = "/error/access-denied", method = {RequestMethod.GET, RequestMethod.POST})
    public String accessDenied(Model model) {
        model.addAttribute("pageTitle", "Access Denied");
        return "error/access-denied";
    }
}

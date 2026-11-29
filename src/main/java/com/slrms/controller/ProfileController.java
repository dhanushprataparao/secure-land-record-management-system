package com.slrms.controller;

import com.slrms.dto.PasswordChangeDTO;
import com.slrms.dto.ProfileUpdateDTO;
import com.slrms.entity.User;
import com.slrms.repository.UserRepository;
import com.slrms.security.CustomUserDetails;
import com.slrms.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/profile")
@PreAuthorize("isAuthenticated()")
public class ProfileController {

    private final UserService userService;
    private final UserRepository userRepository;

    public ProfileController(UserService userService, UserRepository userRepository) {
        this.userService = userService;
        this.userRepository = userRepository;
    }

    private User resolveUser(Authentication authentication) {
        if (authentication == null) return null;
        if (authentication.getPrincipal() instanceof CustomUserDetails cud) {
            return cud.getUser();
        }
        return userRepository.findByUsername(authentication.getName()).orElse(null);
    }

    @GetMapping
    public String viewProfile(Authentication authentication, Model model) {
        User user = resolveUser(authentication);
        if (user == null) {
            return "redirect:/login";
        }

        // Re-read fresh state from database
        user = userService.findById(user.getId());

        if (!model.containsAttribute("profileDTO")) {
            ProfileUpdateDTO profileDTO = new ProfileUpdateDTO();
            profileDTO.setFullName(user.getFullName());
            profileDTO.setPhoneNumber(user.getPhoneNumber());
            model.addAttribute("profileDTO", profileDTO);
        }

        if (!model.containsAttribute("passwordDTO")) {
            model.addAttribute("passwordDTO", new PasswordChangeDTO());
        }

        model.addAttribute("user", user);
        return "profile/view";
    }

    @PostMapping("/update")
    public String updateProfile(
            @Valid @ModelAttribute("profileDTO") ProfileUpdateDTO profileDTO,
            BindingResult bindingResult,
            Authentication authentication,
            RedirectAttributes redirectAttributes,
            Model model) {

        User user = resolveUser(authentication);
        if (user == null) return "redirect:/login";

        if (bindingResult.hasErrors()) {
            model.addAttribute("user", userService.findById(user.getId()));
            model.addAttribute("passwordDTO", new PasswordChangeDTO());
            return "profile/view";
        }

        try {
            userService.updateProfile(user, profileDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Profile details updated successfully!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/profile";
    }

    @PostMapping("/change-password")
    public String changePassword(
            @Valid @ModelAttribute("passwordDTO") PasswordChangeDTO passwordDTO,
            BindingResult bindingResult,
            Authentication authentication,
            RedirectAttributes redirectAttributes,
            Model model) {

        User user = resolveUser(authentication);
        if (user == null) return "redirect:/login";

        if (bindingResult.hasErrors()) {
            model.addAttribute("user", userService.findById(user.getId()));
            ProfileUpdateDTO profileDTO = new ProfileUpdateDTO();
            profileDTO.setFullName(user.getFullName());
            profileDTO.setPhoneNumber(user.getPhoneNumber());
            model.addAttribute("profileDTO", profileDTO);
            return "profile/view";
        }

        try {
            userService.changePassword(user, passwordDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Password changed successfully!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/profile";
    }
}

package com.slrms.controller;

import com.slrms.dto.UserCreateDTO;
import com.slrms.dto.UserEditDTO;
import com.slrms.entity.Role;
import com.slrms.entity.User;
import com.slrms.repository.RoleRepository;
import com.slrms.repository.UserRepository;
import com.slrms.security.CustomUserDetails;
import com.slrms.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/users")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class UserController {

    private final UserService userService;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;

    public UserController(UserService userService,
                          RoleRepository roleRepository,
                          UserRepository userRepository) {
        this.userService = userService;
        this.roleRepository = roleRepository;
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
    public String listUsers(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            Model model) {

        Page<User> usersPage = userService.searchUsers(keyword, PageRequest.of(page, size, Sort.by("id").descending()));

        model.addAttribute("users", usersPage);
        model.addAttribute("keyword", keyword);
        model.addAttribute("activeMenu", "users");
        return "admin/users/list";
    }

    @GetMapping("/create")
    public String createUserForm(Model model) {
        if (!model.containsAttribute("userDTO")) {
            model.addAttribute("userDTO", new UserCreateDTO());
        }
        List<Role> roles = roleRepository.findAll();
        model.addAttribute("roles", roles);
        model.addAttribute("activeMenu", "users");
        return "admin/users/create";
    }

    @PostMapping("/create")
    public String createUser(
            @Valid @ModelAttribute("userDTO") UserCreateDTO userDTO,
            BindingResult bindingResult,
            Authentication authentication,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("roles", roleRepository.findAll());
            model.addAttribute("activeMenu", "users");
            return "admin/users/create";
        }

        try {
            User admin = resolveUser(authentication);
            User created = userService.createUser(userDTO, admin);
            redirectAttributes.addFlashAttribute("successMessage",
                    "User account '" + created.getUsername() + "' successfully created!");
            return "redirect:/admin/users";
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("roles", roleRepository.findAll());
            model.addAttribute("activeMenu", "users");
            return "admin/users/create";
        }
    }

    @GetMapping("/edit/{id}")
    public String editUserForm(@PathVariable Long id, Model model) {
        User user = userService.findById(id);

        UserEditDTO dto = new UserEditDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setFullName(user.getFullName());
        dto.setEmail(user.getEmail());
        dto.setPhoneNumber(user.getPhoneNumber());
        dto.setRole(user.getPrimaryRoleName());
        dto.setEnabled(user.isEnabled());

        model.addAttribute("userDTO", dto);
        model.addAttribute("roles", roleRepository.findAll());
        model.addAttribute("activeMenu", "users");
        return "admin/users/edit";
    }

    @PostMapping("/edit/{id}")
    public String updateUser(
            @PathVariable Long id,
            @Valid @ModelAttribute("userDTO") UserEditDTO userDTO,
            BindingResult bindingResult,
            Authentication authentication,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("roles", roleRepository.findAll());
            model.addAttribute("activeMenu", "users");
            return "admin/users/edit";
        }

        try {
            User admin = resolveUser(authentication);
            User updated = userService.updateUser(id, userDTO, admin);
            redirectAttributes.addFlashAttribute("successMessage",
                    "User account '" + updated.getUsername() + "' updated successfully!");
            return "redirect:/admin/users";
        } catch (IllegalArgumentException | IllegalStateException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("roles", roleRepository.findAll());
            model.addAttribute("activeMenu", "users");
            return "admin/users/edit";
        }
    }

    @PostMapping("/toggle-status/{id}")
    public String toggleUserStatus(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            User admin = resolveUser(authentication);
            userService.toggleUserStatus(id, admin);
            redirectAttributes.addFlashAttribute("successMessage", "User status updated successfully.");
        } catch (IllegalStateException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/admin/users";
    }

    @PostMapping("/reset-password/{id}")
    public String resetPassword(
            @PathVariable Long id,
            @RequestParam("newPassword") String newPassword,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            User admin = resolveUser(authentication);
            userService.resetPassword(id, newPassword, admin);
            redirectAttributes.addFlashAttribute("successMessage", "Password has been successfully reset.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/admin/users";
    }
}

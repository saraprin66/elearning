package com.elearning.elearning.controllers;

import com.elearning.elearning.dto.ChangePasswordDTO;
import com.elearning.elearning.entities.User;
import com.elearning.elearning.services.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/user")
public class PasswordController {
    
    private final UserService userService;
    
    public PasswordController(UserService userService) {
        this.userService = userService;
    }
    
    @GetMapping("/change-password")
    public String showChangePasswordForm(Model model) {
        model.addAttribute("changePasswordDTO", new ChangePasswordDTO());
        return "user/change-password";
    }
    
    @PostMapping("/change-password")
    public String changePassword(@Valid @ModelAttribute ChangePasswordDTO changePasswordDTO,
                                BindingResult result,
                                @AuthenticationPrincipal User user,
                                RedirectAttributes redirectAttributes,
                                Model model) {
        
        if (result.hasErrors()) {
            return "user/change-password";
        }
        
        if (!changePasswordDTO.getNewPassword().equals(changePasswordDTO.getConfirmPassword())) {
            model.addAttribute("error", "Les mots de passe ne correspondent pas");
            return "user/change-password";
        }
        
        try {
            userService.changePassword(user.getId(), 
                                      changePasswordDTO.getOldPassword(), 
                                      changePasswordDTO.getNewPassword());
            
            redirectAttributes.addFlashAttribute("success", "Mot de passe changé avec succès !");
            return "redirect:/user/profile";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "user/change-password";
        }
    }
}
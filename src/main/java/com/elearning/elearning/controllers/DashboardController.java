package com.elearning.elearning.controllers;

import com.elearning.elearning.dto.UserDTO;
import com.elearning.elearning.entities.User;
import com.elearning.elearning.services.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {
    
    private final UserService userService;
    
    // Constructeur avec injection de dépendance
    public DashboardController(UserService userService) {
        this.userService = userService;
    }
    
    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal User user, Model model) {
        if (user == null) {
            return "redirect:/auth/login";
        }
        
        UserDTO userDTO = userService.convertToDTO(user);
        model.addAttribute("user", userDTO);
        
        // Vérification null-safe du rôle
        if (user.getRole() == null) {
            return "redirect:/auth/login";
        }
        
        // Redirection basée sur le rôle
        switch (user.getRole()) {
            case ADMIN:
                return "redirect:/admin/dashboard";
            case TEACHER:
                return "redirect:/teacher/dashboard";
            case STUDENT:
                return "redirect:/student/dashboard";
            default:
                return "redirect:/auth/login";
        }
    }
}
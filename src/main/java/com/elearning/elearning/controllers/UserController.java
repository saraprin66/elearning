package com.elearning.elearning.controllers;

import com.elearning.elearning.dto.UserDTO;
import com.elearning.elearning.entities.User;
import com.elearning.elearning.services.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/user")
public class UserController {
    
    private final UserService userService;
    
    // Constructeur avec injection de dépendance
    public UserController(UserService userService) {
        this.userService = userService;
    }
    
    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal User user, Model model) {
        UserDTO userDTO = userService.convertToDTO(user);
        model.addAttribute("user", userDTO);
        return "user/profile";
    }
    
    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal User user, Model model) {
        UserDTO userDTO = userService.convertToDTO(user);
        model.addAttribute("user", userDTO);
        return "user/dashboard";
    }
}
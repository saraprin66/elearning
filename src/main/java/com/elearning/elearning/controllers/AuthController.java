package com.elearning.elearning.controllers;

import com.elearning.elearning.dto.LoginDTO;
import com.elearning.elearning.dto.RegisterDTO;
import com.elearning.elearning.services.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Collections;
import java.util.Map;

@Controller
@RequestMapping("/auth")
public class AuthController {
    
    private final UserService userService;
    
    // Constructeur avec injection de dépendance
    public AuthController(UserService userService) {
        this.userService = userService;
    }
    
    @GetMapping("/login")
    public String showLoginPage(Model model) {
        model.addAttribute("loginDTO", new LoginDTO());
        return "auth/login";
    }
    
    @GetMapping("/register")
    public String showRegisterPage(Model model) {
        model.addAttribute("registerDTO", new RegisterDTO());
        return "auth/register";
    }
    
    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registerDTO") RegisterDTO registerDTO,
                          BindingResult result,
                          RedirectAttributes redirectAttributes,
                          Model model) {
        
        if (result.hasErrors()) {
            return "auth/register";
        }
        
        try {
            userService.registerStudent(registerDTO);
            
            // Message de succès modifié (pas besoin de vérification email)
            redirectAttributes.addFlashAttribute("success", 
                    "Inscription réussie ! Vous pouvez vous connecter immédiatement.");
            
            return "redirect:/auth/login";
            
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "auth/register";
        }
    }
    
    // Vérification d'email (optionnel, pour compatibilité)
    @GetMapping("/verify-email")
    public String verifyEmail(@RequestParam String token, Model model) {
        try {
            userService.verifyEmail(token);
            model.addAttribute("success", true);
            model.addAttribute("message", "Email vérifié avec succès ! Vous pouvez maintenant vous connecter.");
        } catch (RuntimeException e) {
            model.addAttribute("success", false);
            model.addAttribute("message", e.getMessage());
        }
        return "auth/verify-result";
    }
    
    // Vérification asynchrone d'email
    @GetMapping("/check-email")
    @ResponseBody
    public Map<String, Boolean> checkEmail(@RequestParam String email) {
        boolean exists = userService.emailExists(email);
        return Collections.singletonMap("exists", exists);
    }
}
package com.elearning.elearning.controllers;

import com.elearning.elearning.services.UserService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.util.Base64;

@Controller
public class TeacherActivationController {
    
    private final UserService userService;
    
    public TeacherActivationController(UserService userService) {
        this.userService = userService;
    }
    
    // ============ PAGE D'ACTIVATION ============
    @GetMapping("/auth/activate-teacher")
    public String showActivationPage(@RequestParam String token, Model model) {
        try {
            // Vérifier si le token est valide
            userService.validateActivationToken(token);
            model.addAttribute("token", token);
            model.addAttribute("valid", true);
        } catch (Exception e) {
            model.addAttribute("valid", false);
            model.addAttribute("error", e.getMessage());
        }
        return "auth/teacher-activation";
    }
    
    // ============ TRAITEMENT DE L'ACTIVATION ============
    @PostMapping("/auth/activate-teacher")
    public String activateTeacher(@RequestParam String token,
                                  @RequestParam String password,
                                  @RequestParam String confirmPassword,
                                  Model model) {
        
        // Validation
        if (!password.equals(confirmPassword)) {
            model.addAttribute("token", token);
            model.addAttribute("error", "Les mots de passe ne correspondent pas");
            return "auth/teacher-activation";
        }
        
        if (password.length() < 6) {
            model.addAttribute("token", token);
            model.addAttribute("error", "Le mot de passe doit contenir au moins 6 caractères");
            return "auth/teacher-activation";
        }
        
        try {
            // Activer le compte
            var result = userService.activateTeacherAccount(token, password);
            model.addAttribute("success", true);
            model.addAttribute("message", "Compte activé avec succès ! Vous pouvez maintenant vous connecter.");
            model.addAttribute("teacher", result.get("teacher"));
            
        } catch (Exception e) {
            model.addAttribute("token", token);
            model.addAttribute("error", e.getMessage());
            return "auth/teacher-activation";
        }
        
        return "auth/activation-success";
    }
    
    // ============ TÉLÉCHARGER LES IDENTIFIANTS EN PDF ============
    @GetMapping("/admin/download-full-credentials")
    public void downloadFullCredentials(@RequestParam String pdfBase64,
                                       @RequestParam String teacherCode,
                                       HttpServletResponse response) throws IOException {
        
        byte[] pdfBytes = Base64.getDecoder().decode(pdfBase64);
        
        response.setContentType("application/pdf");
        response.setHeader("Content-Disposition", 
            "attachment; filename=\"identifiants-enseignant-" + teacherCode + ".pdf\"");
        response.setContentLength(pdfBytes.length);
        
        response.getOutputStream().write(pdfBytes);
        response.getOutputStream().flush();
    }
}
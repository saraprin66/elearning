package com.elearning.elearning.controllers;

import com.elearning.elearning.dto.TeacherCreationDTO;
import com.elearning.elearning.dto.UserDTO;
import com.elearning.elearning.entities.User;
import com.elearning.elearning.services.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminController {
    
    private final UserService userService;
    
    public AdminController(UserService userService) {
        this.userService = userService;
    }
    
    // ============ TABLEAU DE BORD ADMIN ============
    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal User user, Model model) {
        // Vérifier que l'utilisateur est connecté
        if (user == null) {
            return "redirect:/auth/login";
        }
        
        // Informations de l'utilisateur connecté
        UserDTO userDTO = userService.convertToDTO(user);
        model.addAttribute("user", userDTO);
        
        // Statistiques
        Map<String, Long> stats = userService.getStatistics();
        if (stats == null) {
            stats = new HashMap<>();
            stats.put("totalUsers", 0L);
            stats.put("totalTeachers", 0L);
            stats.put("totalStudents", 0L);
            stats.put("totalAdmins", 0L);
        }
        model.addAttribute("stats", stats);
        
        // Ajouter des statistiques supplémentaires
        Map<String, Object> additionalStats = new HashMap<>();
        additionalStats.put("newUsersLastMonth", 0L);
        additionalStats.put("activeStudents", 0L);
        model.addAttribute("additionalStats", additionalStats);
        
        // Utilisateurs récents
        List<UserDTO> recentTeachers = new ArrayList<>();
        List<UserDTO> recentStudents = new ArrayList<>();
        
        try {
            recentTeachers = userService.getAllTeachers().stream()
                    .limit(5)
                    .toList();
            recentStudents = userService.getAllStudents().stream()
                    .limit(5)
                    .toList();
        } catch (Exception e) {
            System.err.println("Erreur lors de la récupération des données: " + e.getMessage());
        }
        
        model.addAttribute("recentTeachers", recentTeachers);
        model.addAttribute("recentStudents", recentStudents);
        
        // En attente de vérification
        model.addAttribute("pendingVerifications", 0L);
        
        return "admin/dashboard";
    }
    
    // ============ GESTION DES ENSEIGNANTS ============
    @GetMapping("/teachers")
    public String listTeachers(Model model) {
        List<UserDTO> teachers = userService.getAllTeachers();
        if (teachers == null) {
            teachers = new ArrayList<>();
        }
        model.addAttribute("teachers", teachers);
        return "admin/teachers/list";
    }
    
    @GetMapping("/teachers/create")
    public String showCreateTeacherForm(Model model) {
        model.addAttribute("teacherDTO", new TeacherCreationDTO());
        return "admin/teachers/create";
    }
    
    @PostMapping("/teachers/create")
    public String createTeacher(@Valid @ModelAttribute("teacherDTO") TeacherCreationDTO teacherDTO,
                               BindingResult result,
                               @AuthenticationPrincipal User admin,
                               RedirectAttributes redirectAttributes) {
        
        if (result.hasErrors()) {
            return "admin/teachers/create";
        }
        
        try {
            // Créer l'enseignant avec toutes les options
            Map<String, Object> teacherData = userService.createTeacherWithOptions(teacherDTO, admin.getEmail());
            
            // Stocker toutes les données dans les flash attributes
            redirectAttributes.addFlashAttribute("teacherData", teacherData);
            redirectAttributes.addFlashAttribute("success", true);
            
            return "redirect:/admin/teachers/credentials";
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
            return "redirect:/admin/teachers/create";
        }
    }
    
    @GetMapping("/teachers/credentials")
    public String showTeacherCredentials(@ModelAttribute("teacherData") Map<String, Object> teacherData,
                                        Model model) {
        
        if (teacherData == null || teacherData.isEmpty()) {
            return "redirect:/admin/teachers";
        }
        
        model.addAttribute("teacher", teacherData.get("teacher"));
        model.addAttribute("tempPassword", teacherData.get("tempPassword"));
        model.addAttribute("activationLink", teacherData.get("activationLink"));
        model.addAttribute("qrCodeLogin", teacherData.get("qrCodeLogin"));
        model.addAttribute("qrCodeActivation", teacherData.get("qrCodeActivation"));
        model.addAttribute("pdfBase64", teacherData.get("pdfBase64"));
        model.addAttribute("emailStatus", teacherData.get("emailStatus"));
        
        return "admin/teachers/credentials";
    }
    
    // ============ GESTION DES ÉTUDIANTS ============
    @GetMapping("/students")
    public String listStudents(Model model) {
        List<UserDTO> students = userService.getAllStudents();
        if (students == null) {
            students = new ArrayList<>();
        }
        model.addAttribute("students", students);
        return "admin/students/list";
    }
    
    // ============ GESTION DES UTILISATEURS ============
    @GetMapping("/users")
    public String listAllUsers(Model model) {
        List<UserDTO> users = userService.getAllUsers();
        if (users == null) {
            users = new ArrayList<>();
        }
        model.addAttribute("users", users);
        return "admin/users/list";
    }
    
    // ============ PAGES EN CONSTRUCTION ============
    @GetMapping("/pending-verifications")
    public String pendingVerifications(Model model) {
        return "admin/pending-verifications";
    }
    
    @GetMapping("/reports")
    public String reports(Model model) {
        return "admin/reports";
    }
    
    @GetMapping("/settings")
    public String settings(Model model) {
        return "admin/settings";
    }
}
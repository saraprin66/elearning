package com.elearning.elearning.services;

import com.elearning.elearning.dto.*;
import com.elearning.elearning.entities.Role;
import com.elearning.elearning.entities.User;
import com.elearning.elearning.entities.VerificationToken;
import com.elearning.elearning.repositories.UserRepository;
import com.elearning.elearning.repositories.VerificationTokenRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final VerificationTokenRepository tokenRepository;
    private final QrCodeService qrCodeService;
    private final PdfService pdfService;
    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    
    public UserService(UserRepository userRepository, 
                      PasswordEncoder passwordEncoder, 
                      EmailService emailService,
                      VerificationTokenRepository tokenRepository,
                      QrCodeService qrCodeService,
                      PdfService pdfService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.tokenRepository = tokenRepository;
        this.qrCodeService = qrCodeService;
        this.pdfService = pdfService;
    }
    
    // ============ CRÉATION ENSEIGNANT AVEC MULTIPLES OPTIONS ============
    @Transactional
    public Map<String, Object> createTeacherWithOptions(TeacherCreationDTO request, String adminEmail) {
        log.info("Création enseignant avec options: email={}, admin={}", request.getEmail(), adminEmail);
        
        // Validation
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Un compte existe déjà avec cet email");
        }
        
        // Trouver l'admin créateur
        User adminUser = userRepository.findByEmail(adminEmail)
            .orElseThrow(() -> new RuntimeException("Administrateur non trouvé"));
        
        // Générer mot de passe temporaire sécurisé
        String tempPassword = generateSecurePassword();
        
        // HACHER le mot de passe avant de le stocker
        String hashedPassword = passwordEncoder.encode(tempPassword);
        
        // Créer l'enseignant
        User teacher = User.builder()
                .email(request.getEmail())
                .password(hashedPassword) // Password haché
                .firstName(request.getFirstName().toUpperCase())
                .lastName(request.getLastName().toUpperCase())
                .phoneNumber(request.getPhoneNumber())
                .specialization(request.getSpecialization())
                .role(Role.TEACHER)
                .isEmailVerified(true)
                .isActive(true)
                .mustChangePassword(true) // Force le changement au premier login
                .createdBy(adminUser.getEmail())
                .build();
        
        teacher = userRepository.save(teacher);
        log.info("✅ Enseignant créé: {}, code: {}", teacher.getEmail(), teacher.getTeacherCode());
        
        // 1. Créer un token d'activation
        VerificationToken token = createActivationToken(teacher);
        String activationToken = token.getToken();
        LocalDateTime expiryDate = token.getExpiryDate();
        String activationLink = "http://localhost:8081/auth/activate-teacher?token=" + activationToken;
        
        // 2. Générer QR Code
        String loginUrl = "http://localhost:8081/auth/login";
        String qrCodeLogin = qrCodeService.generateLoginQRCode(teacher.getEmail(), tempPassword, loginUrl);
        String qrCodeActivation = qrCodeService.generateActivationQRCode(activationLink);
        
        // 3. Générer PDF
        byte[] pdfBytes = pdfService.generateCredentialsPdf(
            teacher.getEmail(),
            tempPassword,
            teacher.getTeacherCode(),
            teacher.getFullName(),
            adminEmail,
            expiryDate,
            activationLink,
            qrCodeLogin,
            qrCodeActivation,
            teacher.getSpecialization() != null ? teacher.getSpecialization() : ""
        );
        String pdfBase64 = Base64.getEncoder().encodeToString(pdfBytes);
        
        // 4. Préparer la réponse
        Map<String, Object> result = new HashMap<>();
        result.put("teacher", teacher);
        result.put("tempPassword", tempPassword);
        result.put("activationToken", activationToken);
        result.put("activationLink", activationLink);
        result.put("expiryDate", expiryDate);
        result.put("qrCodeLogin", qrCodeLogin);
        result.put("qrCodeActivation", qrCodeActivation);
        result.put("pdfBase64", pdfBase64);
        
        // 5. Essayer d'envoyer l'email
        try {
            emailService.sendTeacherCredentials(
                teacher.getEmail(),
                teacher.getFullName(),
                tempPassword,
                teacher.getTeacherCode(),
                activationLink,
                expiryDate
            );
            result.put("emailSent", true);
            result.put("emailStatus", "Email envoyé avec succès");
        } catch (Exception e) {
            log.error("❌ Erreur lors de l'envoi de l'email: {}", e.getMessage());
            result.put("emailSent", false);
            result.put("emailStatus", "Email non envoyé: " + e.getMessage());
            
            // Afficher les identifiants en console pour les tests
            logCredentialsForAdmin(teacher, tempPassword, activationLink, expiryDate);
        }
        
        return result;
    }
    
    // ============ INSCRIPTION ÉTUDIANT (SANS VÉRIFICATION EMAIL) ============
    @Transactional
    public User registerStudent(RegisterDTO request) {
        log.info("Tentative d'inscription étudiant: email={}", request.getEmail());
        
        // Validation
        Optional<User> existingUser = userRepository.findByEmail(request.getEmail());
        if (existingUser.isPresent()) {
            log.error("Email déjà existant: {}", request.getEmail());
            throw new RuntimeException("Un compte existe déjà avec cet email");
        }
        
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new RuntimeException("Les mots de passe ne correspondent pas");
        }
        
        if (request.getAcademicYear() == null || request.getAcademicYear().trim().isEmpty()) {
            throw new RuntimeException("L'année académique est obligatoire");
        }
        
        if (request.getPassword().length() < 6) {
            throw new RuntimeException("Le mot de passe doit contenir au moins 6 caractères");
        }
        
        // Création utilisateur avec email VÉRIFIÉ par défaut
        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .phoneNumber(request.getPhoneNumber())
                .dateOfBirth(request.getDateOfBirth())
                .address(request.getAddress())
                .academicYear(request.getAcademicYear())
                .role(Role.STUDENT)
                .isEmailVerified(true)  // ← IMPORTANT: Directement vérifié pour les étudiants
                .isActive(true)
                .mustChangePassword(false)
                .createdBy("SELF_REGISTRATION")
                .build();
        
        user = userRepository.save(user);
        
        log.info("✅ Nouvel étudiant inscrit et activé: {}", user.getEmail());
        
        return user;
    }
    
    // ============ CONNEXION UTILISATEUR ============
    @Transactional
    public User authenticateUser(String email, String password) {
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        
        // Vérifier si le compte est actif
        if (!user.isActive()) {
            throw new RuntimeException("Ce compte est désactivé. Contactez l'administrateur.");
        }
        
        // Vérifier si l'email est vérifié (sauf pour les étudiants)
        if (user.getRole() != Role.STUDENT && !user.isEmailVerified()) {
            throw new RuntimeException("Veuillez vérifier votre email avant de vous connecter");
        }
        
        // Vérifier le mot de passe
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Email ou mot de passe incorrect");
        }
        
        // Mettre à jour la dernière connexion
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);
        
        log.info("✅ Connexion réussie pour l'utilisateur: {}", user.getEmail());
        
        return user;
    }
    
    // ============ VÉRIFICATION EMAIL (pour enseignants) ============
    @Transactional
    public boolean verifyEmail(String token) {
        VerificationToken verificationToken = tokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Token invalide"));
        
        if (!verificationToken.isValid()) {
            throw new RuntimeException("Token expiré ou déjà utilisé");
        }
        
        User user = verificationToken.getUser();
        user.setEmailVerified(true);
        userRepository.save(user);
        
        verificationToken.setUsed(true);
        tokenRepository.save(verificationToken);
        
        log.info("✅ Email vérifié pour l'utilisateur: {}", user.getEmail());
        return true;
    }
    
    // ============ CRÉER UN LIEN D'ACTIVATION ============
    private VerificationToken createActivationToken(User teacher) {
        // Supprimer les anciens tokens d'activation
        List<VerificationToken> oldTokens = tokenRepository.findAll().stream()
                .filter(t -> t.getUser().getId().equals(teacher.getId()) && 
                           t.getTokenType() == VerificationToken.TokenType.TEACHER_INVITATION)
                .collect(Collectors.toList());
        
        if (!oldTokens.isEmpty()) {
            tokenRepository.deleteAll(oldTokens);
        }
        
        // Créer un nouveau token
        VerificationToken token = VerificationToken.builder()
                .user(teacher)
                .tokenType(VerificationToken.TokenType.TEACHER_INVITATION)
                .expiryDate(LocalDateTime.now().plusDays(7))
                .build();
        
        return tokenRepository.save(token);
    }
    
    // ============ ACTIVATION DU COMPTE ENSEIGNANT ============
    @Transactional
    public Map<String, Object> activateTeacherAccount(String token, String newPassword) {
        VerificationToken verificationToken = tokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Token d'activation invalide"));
        
        if (!verificationToken.isValid()) {
            throw new RuntimeException("Ce lien d'activation a expiré ou a déjà été utilisé");
        }
        
        if (verificationToken.getTokenType() != VerificationToken.TokenType.TEACHER_INVITATION) {
            throw new RuntimeException("Type de token invalide");
        }
        
        User teacher = verificationToken.getUser();
        
        // Vérifier la force du mot de passe
        if (newPassword == null || newPassword.length() < 6) {
            throw new RuntimeException("Le mot de passe doit contenir au moins 6 caractères");
        }
        
        // Vérifier que le nouveau mot de passe est différent de l'ancien
        if (passwordEncoder.matches(newPassword, teacher.getPassword())) {
            throw new RuntimeException("Le nouveau mot de passe doit être différent de l'ancien");
        }
        
        // Mettre à jour le mot de passe
        teacher.setPassword(passwordEncoder.encode(newPassword));
        teacher.setMustChangePassword(false);
        teacher.setActive(true);
        teacher.setUpdatedAt(LocalDateTime.now());
        
        userRepository.save(teacher);
        
        // Marquer le token comme utilisé
        verificationToken.setUsed(true);
        tokenRepository.save(verificationToken);
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("teacher", teacher);
        result.put("message", "Compte activé avec succès ! Vous pouvez maintenant vous connecter.");
        
        log.info("✅ Compte enseignant activé: {}", teacher.getEmail());
        
        return result;
    }
    
    // ============ VALIDATION DU TOKEN D'ACTIVATION ============
    public Map<String, Object> validateActivationToken(String token) {
        VerificationToken verificationToken = tokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Token d'activation invalide"));
        
        if (!verificationToken.isValid()) {
            throw new RuntimeException("Ce lien d'activation a expiré ou a déjà été utilisé");
        }
        
        if (verificationToken.getTokenType() != VerificationToken.TokenType.TEACHER_INVITATION) {
            throw new RuntimeException("Type de token invalide");
        }
        
        User teacher = verificationToken.getUser();
        
        Map<String, Object> result = new HashMap<>();
        result.put("valid", true);
        result.put("teacher", teacher);
        result.put("token", verificationToken);
        result.put("message", "Token valide. Veuillez définir votre nouveau mot de passe.");
        
        return result;
    }
    
    // ============ GÉNÉRER UN MOT DE PASSE SÉCURISÉ ============
    private String generateSecurePassword() {
        String upperCase = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String lowerCase = "abcdefghijklmnopqrstuvwxyz";
        String numbers = "0123456789";
        String specialChars = "!@#$%&*";
        
        SecureRandom random = new SecureRandom();
        StringBuilder password = new StringBuilder();
        
        // Au moins un caractère de chaque type
        password.append(upperCase.charAt(random.nextInt(upperCase.length())));
        password.append(lowerCase.charAt(random.nextInt(lowerCase.length())));
        password.append(numbers.charAt(random.nextInt(numbers.length())));
        password.append(specialChars.charAt(random.nextInt(specialChars.length())));
        
        // Remplir avec 4 caractères aléatoires supplémentaires
        String allChars = upperCase + lowerCase + numbers + specialChars;
        for (int i = 0; i < 4; i++) {
            password.append(allChars.charAt(random.nextInt(allChars.length())));
        }
        
        // Mélanger les caractères
        return shuffleString(password.toString());
    }
    
    private String shuffleString(String input) {
        List<Character> characters = new ArrayList<>();
        for (char c : input.toCharArray()) {
            characters.add(c);
        }
        Collections.shuffle(characters);
        StringBuilder result = new StringBuilder();
        for (char c : characters) {
            result.append(c);
        }
        return result.toString();
    }
    
    // ============ LOG DES IDENTIFIANTS POUR L'ADMIN ============
    private void logCredentialsForAdmin(User teacher, String tempPassword, 
                                       String activationLink, LocalDateTime expiryDate) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        String expiryDateStr = expiryDate.format(formatter);
        
        log.info("\n" +
            "════════════════════════════════════════════════════════════════════════════════\n" +
            "📧 IDENTIFIANTS ENSEIGNANT CRÉÉS (pour tests)\n" +
            "════════════════════════════════════════════════════════════════════════════════\n" +
            "👨‍🏫 Nom complet : {}\n" +
            "📧 Email : {}\n" +
            "🔐 Mot de passe temporaire (clair) : {}\n" +
            "🔐 Mot de passe haché : {}\n" +
            "🏫 Code enseignant : {}\n" +
            "🔗 Lien d'activation : {}\n" +
            "⏱️ Valide jusqu'au : {}\n" +
            "════════════════════════════════════════════════════════════════════════════════",
            teacher.getFullName(),
            teacher.getEmail(),
            tempPassword,
            teacher.getPassword(),
            teacher.getTeacherCode(),
            activationLink,
            expiryDateStr
        );
    }
    
    // ============ VÉRIFIER LE MOT DE PASSE ============
    public boolean checkPassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }
    
    // ============ CONVERSION USER -> USERDTO ============
    public UserDTO convertToDTO(User user) {
        if (user == null) {
            return null;
        }
        
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setFullName(user.getFullName());
        dto.setRole(user.getRole());
        dto.setPhoneNumber(user.getPhoneNumber());
        dto.setDateOfBirth(user.getDateOfBirth());
        dto.setAddress(user.getAddress());
        dto.setProfilePicture(user.getProfilePicture());
        dto.setEmailVerified(user.isEmailVerified());
        dto.setActive(user.isActive());
        dto.setLastLogin(user.getLastLogin());
        dto.setStudentId(user.getStudentId());
        dto.setTeacherCode(user.getTeacherCode());
        dto.setSpecialization(user.getSpecialization());
        dto.setAcademicYear(user.getAcademicYear());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setCreatedBy(user.getCreatedBy());
        dto.setUpdatedAt(user.getUpdatedAt());
        dto.setMustChangePassword(user.isMustChangePassword());
        dto.setFailedLoginAttempts(user.getFailedLoginAttempts());
        dto.setAccountLockedUntil(user.getAccountLockedUntil());
        
        return dto;
    }
    
    // ============ RÉCUPÉRER TOUS LES ENSEIGNANTS ============
    public List<UserDTO> getAllTeachers() {
        try {
            List<User> teachers = userRepository.findByRole(Role.TEACHER);
            if (teachers == null) {
                return new ArrayList<>();
            }
            return teachers.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Erreur getAllTeachers: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    // ============ RÉCUPÉRER TOUS LES ÉTUDIANTS ============
    public List<UserDTO> getAllStudents() {
        try {
            List<User> students = userRepository.findByRole(Role.STUDENT);
            if (students == null) {
                return new ArrayList<>();
            }
            return students.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Erreur getAllStudents: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    // ============ RÉCUPÉRER TOUS LES UTILISATEURS ============
    public List<UserDTO> getAllUsers() {
        try {
            List<User> users = userRepository.findAll();
            if (users == null) {
                return new ArrayList<>();
            }
            return users.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("Erreur getAllUsers: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    // ============ MÉTHODES DE STATISTIQUES ============
    public Map<String, Long> getStatistics() {
        Map<String, Long> stats = new HashMap<>();
        
        try {
            log.info("Calcul des statistiques...");
            
            if (userRepository == null) {
                log.error("userRepository est null dans getStatistics()");
                stats.put("totalUsers", 0L);
                stats.put("totalTeachers", 0L);
                stats.put("totalStudents", 0L);
                stats.put("totalAdmins", 0L);
                return stats;
            }
            
            long totalUsers = userRepository.count();
            log.info("Total users dans DB: {}", totalUsers);
            
            // Récupérer tous les utilisateurs et filtrer par rôle
            List<User> allUsers = userRepository.findAll();
            long totalTeachers = allUsers.stream()
                    .filter(u -> u.getRole() == Role.TEACHER)
                    .count();
            long totalStudents = allUsers.stream()
                    .filter(u -> u.getRole() == Role.STUDENT)
                    .count();
            long totalAdmins = allUsers.stream()
                    .filter(u -> u.getRole() == Role.ADMIN)
                    .count();
            
            stats.put("totalUsers", totalUsers);
            stats.put("totalTeachers", totalTeachers);
            stats.put("totalStudents", totalStudents);
            stats.put("totalAdmins", totalAdmins);
            
            log.info("Statistiques calculées: {}", stats);
            
        } catch (Exception e) {
            log.error("Erreur lors du calcul des statistiques: {}", e.getMessage());
            // Retourner des valeurs par défaut
            stats.put("totalUsers", 0L);
            stats.put("totalTeachers", 0L);
            stats.put("totalStudents", 0L);
            stats.put("totalAdmins", 0L);
        }
        
        return stats;
    }
    
    // ============ AUTRES MÉTHODES EXISTANTES ============
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
    }
    
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
    }
    
    @Transactional
    public User updateUserProfile(Long userId, UserProfileUpdateDTO updateDTO) {
        User user = getUserById(userId);
        
        if (updateDTO.getFirstName() != null) {
            user.setFirstName(updateDTO.getFirstName());
        }
        if (updateDTO.getLastName() != null) {
            user.setLastName(updateDTO.getLastName());
        }
        if (updateDTO.getPhoneNumber() != null) {
            user.setPhoneNumber(updateDTO.getPhoneNumber());
        }
        if (updateDTO.getDateOfBirth() != null) {
            user.setDateOfBirth(updateDTO.getDateOfBirth());
        }
        if (updateDTO.getAddress() != null) {
            user.setAddress(updateDTO.getAddress());
        }
        if (user.getRole() == Role.TEACHER && updateDTO.getSpecialization() != null) {
            user.setSpecialization(updateDTO.getSpecialization());
        }
        if (user.getRole() == Role.STUDENT && updateDTO.getAcademicYear() != null) {
            user.setAcademicYear(updateDTO.getAcademicYear());
        }
        
        user.setUpdatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }
    
    @Transactional
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = getUserById(userId);
        
        // Vérifier l'ancien mot de passe
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("L'ancien mot de passe est incorrect");
        }
        
        // Vérifier que le nouveau mot de passe est différent
        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            throw new RuntimeException("Le nouveau mot de passe doit être différent de l'ancien");
        }
        
        // Vérifier la force du mot de passe
        if (newPassword.length() < 6) {
            throw new RuntimeException("Le mot de passe doit contenir au moins 6 caractères");
        }
        
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setMustChangePassword(false);
        user.setUpdatedAt(LocalDateTime.now());
        
        userRepository.save(user);
        log.info("✅ Mot de passe changé pour l'utilisateur: {}", user.getEmail());
    }
    
    @Transactional
    public void toggleUserStatus(Long userId, boolean active) {
        User user = getUserById(userId);
        user.setActive(active);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
        
        log.info("✅ Statut de l'utilisateur {} changé à: {}", user.getEmail(), active ? "actif" : "inactif");
    }
    
    @Transactional
    public void deleteUser(Long userId) {
        User user = getUserById(userId);
        
        // Ne pas supprimer l'admin principal
        if (user.getEmail().equals("admin@elearning.com")) {
            throw new RuntimeException("Impossible de supprimer l'administrateur principal");
        }
        
        // Supprimer les tokens de vérification associés
        List<VerificationToken> tokens = tokenRepository.findAll().stream()
                .filter(token -> token.getUser().getId().equals(userId))
                .collect(Collectors.toList());
        
        tokenRepository.deleteAll(tokens);
        
        // Supprimer l'utilisateur
        userRepository.delete(user);
        
        log.info("✅ Utilisateur supprimé: {}", user.getEmail());
    }
    
    public boolean emailExists(String email) {
        return userRepository.findByEmail(email).isPresent();
    }
    
    @Transactional
    public void updateLastLogin(String email) {
        User user = getUserByEmail(email);
        user.setLastLogin(LocalDateTime.now());
        userRepository.save(user);
    }
    
    // ============ MOT DE PASSE OUBLIÉ ============
    @Transactional
    public void requestPasswordReset(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Aucun compte trouvé avec cet email"));
        
        // Créer token de réinitialisation
        createVerificationToken(user, VerificationToken.TokenType.PASSWORD_RESET);
        
        // Récupérer le token créé
        VerificationToken token = tokenRepository.findAll().stream()
                .filter(t -> t.getUser().getId().equals(user.getId()) && 
                           t.getTokenType() == VerificationToken.TokenType.PASSWORD_RESET &&
                           !t.isUsed())
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Erreur lors de la création du token"));
        
        // Envoyer email de réinitialisation
        try {
            emailService.sendPasswordResetEmail(user, token.getToken());
        } catch (Exception e) {
            log.error("Erreur envoi email réinitialisation: {}", e.getMessage());
            throw new RuntimeException("Erreur lors de l'envoi de l'email de réinitialisation");
        }
    }
    
    @Transactional
    public void resetPassword(String token, String newPassword) {
        VerificationToken verificationToken = tokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Token invalide"));
        
        if (!verificationToken.isValid()) {
            throw new RuntimeException("Token expiré ou déjà utilisé");
        }
        
        if (verificationToken.getTokenType() != VerificationToken.TokenType.PASSWORD_RESET) {
            throw new RuntimeException("Type de token invalide");
        }
        
        User user = verificationToken.getUser();
        
        // Vérifier la force du mot de passe
        if (newPassword.length() < 6) {
            throw new RuntimeException("Le mot de passe doit contenir au moins 6 caractères");
        }
        
        // Mettre à jour le mot de passe
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
        
        // Marquer le token comme utilisé
        verificationToken.setUsed(true);
        tokenRepository.save(verificationToken);
        
        log.info("✅ Mot de passe réinitialisé pour l'utilisateur: {}", user.getEmail());
    }
    
    // ============ CRÉER UN TOKEN DE VÉRIFICATION ============
    private void createVerificationToken(User user, VerificationToken.TokenType tokenType) {
        // Supprimer les anciens tokens du même type
        List<VerificationToken> oldTokens = tokenRepository.findAll().stream()
                .filter(t -> t.getUser().getId().equals(user.getId()) && 
                           t.getTokenType() == tokenType)
                .collect(Collectors.toList());
        
        if (!oldTokens.isEmpty()) {
            tokenRepository.deleteAll(oldTokens);
        }
        
        // Créer un nouveau token
        VerificationToken token = VerificationToken.builder()
                .user(user)
                .tokenType(tokenType)
                .expiryDate(LocalDateTime.now().plusHours(24))
                .build();
        
        tokenRepository.save(token);
    }
    
    // ============ MÉTHODE DE DÉBUGAGE POUR VÉRIFIER LES MOTS DE PASSE ============
    public void debugUserPassword(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        
        log.info("\n=== DÉBUGAGE UTILISATEUR ===");
        log.info("Email: {}", user.getEmail());
        log.info("Mot de passe stocké (haché): {}", user.getPassword());
        log.info("Longueur du hash: {}", user.getPassword().length());
        log.info("Commence par $2a$? {}", user.getPassword().startsWith("$2a$"));
        log.info("Rôle: {}", user.getRole());
        log.info("Actif: {}", user.isActive());
        log.info("Email vérifié: {}", user.isEmailVerified());
        log.info("Doit changer mdp: {}", user.isMustChangePassword());
        log.info("===========================\n");
    }
}
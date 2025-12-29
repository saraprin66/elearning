package com.elearning.elearning.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "verification_tokens")
@Getter
@Setter
public class VerificationToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String token;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 255)  // Ajoutez length ici
    private TokenType tokenType;

    @Column(name = "expiry_date", nullable = false)
    private LocalDateTime expiryDate;

    @Column(name = "is_used", nullable = false)
    private boolean isUsed = false;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public VerificationToken() {
        // Constructeur par défaut requis par JPA
    }

    private VerificationToken(Builder builder) {
        this.id = builder.id;
        this.token = builder.token;
        this.user = builder.user;
        this.tokenType = builder.tokenType;
        this.expiryDate = builder.expiryDate;
        this.isUsed = builder.isUsed;
        this.createdAt = builder.createdAt;
        
        // Appliquer les valeurs par défaut si nécessaires
        if (this.token == null) {
            this.token = UUID.randomUUID().toString();
        }
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.expiryDate == null) {
            this.expiryDate = LocalDateTime.now().plusHours(24);
        }
    }

    public boolean isValid() {
        return !isUsed && LocalDateTime.now().isBefore(expiryDate);
    }

    @PrePersist
    protected void onCreate() {
        if (token == null) {
            token = UUID.randomUUID().toString();
        }
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (expiryDate == null) {
            expiryDate = LocalDateTime.now().plusHours(24);
        }
    }

    public enum TokenType {
        EMAIL_VERIFICATION,
        PASSWORD_RESET,
        ACCOUNT_ACTIVATION,
        TEACHER_INVITATION
    }

    // Méthode statique pour créer un builder
    public static Builder builder() {
        return new Builder();
    }

    // Builder manuel
    public static class Builder {
        private Long id;
        private String token;
        private User user;
        private TokenType tokenType;
        private LocalDateTime expiryDate;
        private boolean isUsed = false;
        private LocalDateTime createdAt;

        private Builder() {
            // Constructeur privé
        }

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder token(String token) {
            this.token = token;
            return this;
        }

        public Builder user(User user) {
            this.user = user;
            return this;
        }

        public Builder tokenType(TokenType tokenType) {
            this.tokenType = tokenType;
            return this;
        }

        public Builder expiryDate(LocalDateTime expiryDate) {
            this.expiryDate = expiryDate;
            return this;
        }

        public Builder isUsed(boolean isUsed) {
            this.isUsed = isUsed;
            return this;
        }

        public Builder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public VerificationToken build() {
            return new VerificationToken(this);
        }
    }

    // Getters et Setters (générés par Lombok @Getter et @Setter)
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public TokenType getTokenType() {
        return tokenType;
    }

    public void setTokenType(TokenType tokenType) {
        this.tokenType = tokenType;
    }

    public LocalDateTime getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDateTime expiryDate) {
        this.expiryDate = expiryDate;
    }

    public boolean isUsed() {
        return isUsed;
    }

    public void setUsed(boolean isUsed) {
        this.isUsed = isUsed;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
package com.elearning.elearning.entities;

public enum Role {
    ADMIN("Administrateur"),
    TEACHER("Enseignant"),
    STUDENT("Étudiant");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
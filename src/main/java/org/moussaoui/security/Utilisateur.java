package org.moussaoui.security;

import java.util.Objects;

public final class Utilisateur {

    private final String nom;
    private final Role role;

    public Utilisateur(String nom, Role role) {

        this.nom = Objects.requireNonNull(nom);
        this.role = Objects.requireNonNull(role);
    }

    public String getNom() {
        return nom;
    }

    public Role getRole() {
        return role;
    }
}
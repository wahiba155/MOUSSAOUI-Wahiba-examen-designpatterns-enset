package org.moussaoui.model;

import java.util.Objects;

public class Site {

    private final String code;
    private final String nom;
    private final TypeSite type;

    public Site(String code, String nom, TypeSite type) {

        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException(
                    "Le code est obligatoire");
        }

        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException(
                    "Le nom est obligatoire");
        }

        this.code = code;
        this.nom = nom;
        this.type = Objects.requireNonNull(type);
    }

    public String getCode() {
        return code;
    }

    public String getNom() {
        return nom;
    }

    public TypeSite getType() {
        return type;
    }

    @Override
    public String toString() {
        return code + " - " + nom + " (" + type + ")";
    }
}
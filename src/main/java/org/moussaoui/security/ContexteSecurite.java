package org.moussaoui.security;

import java.util.Objects;

public final class ContexteSecurite {

    private static final ThreadLocal<Utilisateur>
            utilisateurCourant = new ThreadLocal<>();

    private ContexteSecurite() {
    }

    public static void setUtilisateur(
            Utilisateur utilisateur) {

        utilisateurCourant.set(
                Objects.requireNonNull(utilisateur));
    }

    public static Utilisateur getUtilisateur() {

        return utilisateurCourant.get();
    }

    public static void clear() {

        utilisateurCourant.remove();
    }
}
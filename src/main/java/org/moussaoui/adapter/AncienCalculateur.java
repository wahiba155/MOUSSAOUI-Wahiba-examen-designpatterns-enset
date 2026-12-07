package org.moussaoui.adapter;

public class AncienCalculateur {

    public int prixCentimes(
            int poidsGrammes, double distanceKm) {

        // Simulation de l'ancien calculateur

        return Math.toIntExact(Math.round(
                500 + 10 * distanceKm
                        + 0.20 * poidsGrammes
        ));
    }
}
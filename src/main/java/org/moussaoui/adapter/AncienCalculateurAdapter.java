package org.moussaoui.adapter;

import org.moussaoui.strategy.PolitiqueTarifaire;

import java.util.Objects;

public class AncienCalculateurAdapter
        implements PolitiqueTarifaire {

    private final AncienCalculateur calculateur;

    public AncienCalculateurAdapter(
            AncienCalculateur calculateur) {

        this.calculateur =
                Objects.requireNonNull(calculateur);
    }

    @Override
    public double calculerCout(
            double poidsKg, double distanceKm) {

        if (!Double.isFinite(poidsKg) || poidsKg <= 0
                || !Double.isFinite(distanceKm)
                || distanceKm <= 0) {

            throw new IllegalArgumentException(
                    "Poids ou distance invalide");
        }

        // Conversion kilogrammes vers grammes
        int poidsGrammes = Math.toIntExact(
                Math.round(poidsKg * 1000)
        );

        // Appel de l'ancien calculateur
        int prixCentimes = calculateur.prixCentimes(
                poidsGrammes, distanceKm
        );

        // Conversion centimes vers dirhams
        return prixCentimes / 100.0;
    }
}
package org.moussaoui.model;

import org.moussaoui.strategy.PolitiqueTarifaire;
import java.util.Objects;

public class Troncon {

    private final Site depart;
    private final Site arrivee;
    private final double distanceKm;
    private final PolitiqueTarifaire politique;

    public Troncon(
            Site depart,
            Site arrivee,
            double distanceKm,
            PolitiqueTarifaire politique) {

        if (!Double.isFinite(distanceKm) || distanceKm <= 0) {
            throw new IllegalArgumentException(
                    "La distance doit etre strictement positive");
        }

        this.depart = Objects.requireNonNull(depart);
        this.arrivee = Objects.requireNonNull(arrivee);
        this.distanceKm = distanceKm;
        this.politique = Objects.requireNonNull(politique);
    }

    public double calculerCout(double poidsKg) {

        if (!Double.isFinite(poidsKg) || poidsKg <= 0) {
            throw new IllegalArgumentException(
                    "Poids invalide");
        }

        return politique.calculerCout(poidsKg, distanceKm);
    }

    public Troncon avecPolitique(PolitiqueTarifaire p) {

        return new Troncon(
                depart, arrivee, distanceKm, p);
    }

    public Site getDepart() {
        return depart;
    }

    public Site getArrivee() {
        return arrivee;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public PolitiqueTarifaire getPolitique() {
        return politique;
    }

    @Override
    public String toString() {
        return depart.getNom() + " -> "
                + arrivee.getNom()
                + " (" + distanceKm + " km)";
    }
}
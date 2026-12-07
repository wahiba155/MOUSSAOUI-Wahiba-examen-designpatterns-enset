package org.moussaoui.model;

public class Colis {

    private final String reference;
    private final double poids;

    public Colis(String reference, double poids) {

        if (reference == null || reference.isBlank()) {
            throw new IllegalArgumentException(
                    "La reference est obligatoire");
        }

        if (!Double.isFinite(poids) || poids <= 0) {
            throw new IllegalArgumentException(
                    "Le poids doit etre strictement positif");
        }

        this.reference = reference;
        this.poids = poids;
    }

    public String getReference() {
        return reference;
    }

    public double getPoids() {
        return poids;
    }

    @Override
    public String toString() {
        return "Colis{reference=" + reference
                + ", poids=" + poids + " kg}";
    }
}
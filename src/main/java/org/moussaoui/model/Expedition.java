
package org.moussaoui.model;

import java.util.List;
import java.util.Objects;

public class Expedition {

    private final Colis colis;

    private List<Troncon> itineraire;

    public Expedition(Colis colis) {

        this.colis = Objects.requireNonNull(colis);

        this.itineraire = List.of();
    }

    public Colis getColis() {
        return colis;
    }

    public List<Troncon> getItineraire() {
        return List.copyOf(itineraire);
    }

    // Modification de l'itineraire

    public void modifierItineraire(
            List<Troncon> troncons) {

        if (!verifierItineraire(troncons)) {

            throw new IllegalArgumentException(
                    "Itineraire invalide");
        }

        this.itineraire = List.copyOf(troncons);
    }

    // Verification de l'itineraire actuel

    public boolean itineraireValide() {

        return verifierItineraire(itineraire);
    }

    // Verification de la continuite des troncons

    private boolean verifierItineraire(
            List<Troncon> troncons) {

        if (troncons == null || troncons.isEmpty()) {
            return false;
        }

        for (Troncon troncon : troncons) {

            if (troncon == null) {
                return false;
            }
        }

        for (int i = 0; i < troncons.size() - 1; i++) {

            Troncon actuel = troncons.get(i);

            Troncon suivant = troncons.get(i + 1);

            String codeArrivee =
                    actuel.getArrivee().getCode();

            String codeDepart =
                    suivant.getDepart().getCode();

            if (!codeArrivee.equals(codeDepart)) {
                return false;
            }
        }

        return true;
    }

    // Calcul du cout total

    public double estimerCout() {

        if (!itineraireValide()) {

            throw new IllegalStateException(
                    "Impossible d'estimer un itineraire invalide");
        }

        double total = 0;

        for (Troncon troncon : itineraire) {

            total += troncon.calculerCout(
                    colis.getPoids());
        }

        return total;
    }
}

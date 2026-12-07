
package org.moussaoui.model;

import java.util.List;
import java.util.Objects;
import org.moussaoui.observer.ObservateurExpedition;
import java.util.ArrayList;

public class Expedition {

    private final Colis colis;

    private List<Troncon> itineraire;

    private EtatExpedition etat;

    private final List<ObservateurExpedition> observateurs =
            new ArrayList<>();

    public Expedition(Colis colis) {

        this.colis = Objects.requireNonNull(colis);

        this.itineraire = List.of();

        // Etat initial
        this.etat = new EtatPreparation();
    }
    public void abonner(ObservateurExpedition observateur) {

        Objects.requireNonNull(observateur);

        if (!observateurs.contains(observateur)) {

            observateurs.add(observateur);
        }
    }
    public void desabonner(
            ObservateurExpedition observateur) {

        observateurs.remove(observateur);
    }
    private void notifier(
            String ancienEtat, String nouvelEtat) {

        for (ObservateurExpedition observateur
                : List.copyOf(observateurs)) {

            try {

                observateur.actualiser(
                        this,
                        ancienEtat,
                        nouvelEtat
                );

            } catch (RuntimeException e) {

                System.err.println(
                        "Erreur de notification : "
                                + e.getMessage()
                );
            }
        }
    }

    public Colis getColis() {
        return colis;
    }

    public List<Troncon> getItineraire() {
        return List.copyOf(itineraire);
    }

    public String getEtat() {
        return etat.nom();
    }

    // Delegation au State courant

    public void modifierItineraire(
            List<Troncon> troncons) {

        etat.modifierItineraire(this, troncons);
    }

    public void expedier() {

        etat.expedier(this);
    }

    public void confirmerLivraison() {

        etat.confirmerLivraison(this);
    }

    // Methode interne de changement d'etat

    void changerEtat(EtatExpedition nouvelEtat) {

        Objects.requireNonNull(nouvelEtat);

        String ancienEtat = this.etat.nom();

        this.etat = nouvelEtat;

        String nouveau = this.etat.nom();

        if (!ancienEtat.equals(nouveau)) {

            notifier(ancienEtat, nouveau);
        }
    }

    // Methode interne de modification

    void remplacerItineraire(
            List<Troncon> troncons) {

        if (!verifierItineraire(troncons)) {

            throw new IllegalArgumentException(
                    "Itineraire invalide");
        }

        this.itineraire = List.copyOf(troncons);
    }

    public boolean itineraireValide() {

        return verifierItineraire(itineraire);
    }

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

package org.moussaoui.model;

import java.util.List;

public class EtatPreparation extends EtatExpedition {

    @Override
    void modifierItineraire(
            Expedition expedition,
            List<Troncon> troncons) {

        expedition.remplacerItineraire(troncons);
    }

    @Override
    void expedier(Expedition expedition) {

        if (!expedition.itineraireValide()) {

            throw new IllegalStateException(
                    "Impossible d'expedier : itineraire invalide");
        }

        expedition.changerEtat(new EtatEnTransit());
    }

    @Override
    String nom() {
        return "PREPARATION";
    }
}
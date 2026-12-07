package org.moussaoui.model;

import java.util.List;

public abstract class EtatExpedition {

    void modifierItineraire(
            Expedition expedition,
            List<Troncon> troncons) {

        throw new IllegalStateException(
                "Modification interdite : " + nom());
    }
    void expedier(Expedition expedition) {

        throw new IllegalStateException(
                "Expedition interdite : " + nom());
    }
    void confirmerLivraison(Expedition expedition) {

        throw new IllegalStateException(
                "Livraison interdite : " + nom());
    }

    abstract String nom();
}
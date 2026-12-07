package org.moussaoui.model;

public class EtatEnTransit extends EtatExpedition {

    @Override
    void confirmerLivraison(Expedition expedition) {

        expedition.changerEtat(new EtatLivree());
    }

    @Override
    String nom() {
        return "EN_TRANSIT";
    }
}
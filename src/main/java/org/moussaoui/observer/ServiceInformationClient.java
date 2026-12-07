package org.moussaoui.observer;

import org.moussaoui.model.Expedition;

public class ServiceInformationClient
        implements ObservateurExpedition {

    private int nombreNotifications = 0;

    @Override
    public void actualiser(
            Expedition expedition,
            String ancienEtat,
            String nouvelEtat) {

        nombreNotifications++;

        System.out.println(
                "[INFORMATION CLIENT] Votre colis "
                        + expedition.getColis().getReference()
                        + " est maintenant : "
                        + nouvelEtat
        );
    }
    public int getNombreNotifications() {
        return nombreNotifications;
    }
}
package org.moussaoui.observer;
import org.moussaoui.model.Expedition;
public class TableauDeBord
        implements ObservateurExpedition {

    private int nombreNotifications = 0;
    @Override
    public void actualiser(
            Expedition expedition,
            String ancienEtat,
            String nouvelEtat) {

        nombreNotifications++;

        System.out.println(
                "[TABLEAU DE BORD] Colis "
                        + expedition.getColis().getReference()
                        + " : " + ancienEtat
                        + " -> " + nouvelEtat
        );
    }
    public int getNombreNotifications() {
        return nombreNotifications;
    }
}
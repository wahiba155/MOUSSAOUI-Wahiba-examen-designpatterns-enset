package org.moussaoui.observer;

import org.moussaoui.model.Expedition;

public interface ObservateurExpedition {

    void actualiser(
            Expedition expedition,
            String ancienEtat,
            String nouvelEtat
    );
}
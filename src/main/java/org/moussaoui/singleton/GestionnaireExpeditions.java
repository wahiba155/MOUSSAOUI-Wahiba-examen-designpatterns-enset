package org.moussaoui.singleton;

import org.moussaoui.model.Expedition;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class GestionnaireExpeditions {

    // Instance unique

    private static final GestionnaireExpeditions instance =
            new GestionnaireExpeditions();

    private final List<Expedition> expeditions =
            new ArrayList<>();

    // Constructeur prive

    private GestionnaireExpeditions() {
    }

    // Point d'acces global

    public static GestionnaireExpeditions getInstance() {

        return instance;
    }

    public synchronized void enregistrer(
            Expedition expedition) {

        Objects.requireNonNull(expedition);

        if (!expeditions.contains(expedition)) {

            expeditions.add(expedition);
        }
    }

    public synchronized List<Expedition> getExpeditions() {

        return List.copyOf(expeditions);
    }
}
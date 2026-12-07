package org.moussaoui.builder;

import org.moussaoui.model.Colis;
import org.moussaoui.model.Expedition;
import org.moussaoui.model.Troncon;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ExpeditionBuilder {

    private Colis colis;

    private final List<Troncon> troncons =
            new ArrayList<>();

    public ExpeditionBuilder avecColis(Colis colis) {

        this.colis = Objects.requireNonNull(colis);

        return this;
    }

    public ExpeditionBuilder ajouterTroncon(
            Troncon troncon) {

        troncons.add(Objects.requireNonNull(troncon));

        return this;
    }

    public Expedition build() {

        if (colis == null) {

            throw new IllegalArgumentException(
                    "Le colis est obligatoire");
        }

        Expedition expedition = new Expedition(colis);

        expedition.modifierItineraire(troncons);

        return expedition;
    }
}
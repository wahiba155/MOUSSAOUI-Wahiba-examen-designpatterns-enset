package org.moussaoui.decorator;

import org.moussaoui.strategy.PolitiqueTarifaire;
import java.util.Objects;

public abstract class OptionDecorateur
        implements PolitiqueTarifaire {

    protected final PolitiqueTarifaire politique;

    public OptionDecorateur(PolitiqueTarifaire politique) {

        this.politique = Objects.requireNonNull(politique);
    }

    @Override
    public double calculerCout(
            double poidsKg, double distanceKm) {

        return politique.calculerCout(
                poidsKg, distanceKm);
    }
}
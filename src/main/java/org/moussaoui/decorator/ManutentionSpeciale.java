package org.moussaoui.decorator;

import org.moussaoui.strategy.PolitiqueTarifaire;

public class ManutentionSpeciale
        extends OptionDecorateur {

    public ManutentionSpeciale(
            PolitiqueTarifaire politique) {

        super(politique);
    }

    @Override
    public double calculerCout(
            double poidsKg, double distanceKm) {

        return super.calculerCout(
                poidsKg, distanceKm) + 7;
    }
}
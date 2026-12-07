package org.moussaoui.decorator;

import org.moussaoui.strategy.PolitiqueTarifaire;

public class SuiviRenforce extends OptionDecorateur {

    public SuiviRenforce(PolitiqueTarifaire politique) {
        super(politique);
    }

    @Override
    public double calculerCout(
            double poidsKg, double distanceKm) {

        return super.calculerCout(
                poidsKg, distanceKm) + 3;
    }
}
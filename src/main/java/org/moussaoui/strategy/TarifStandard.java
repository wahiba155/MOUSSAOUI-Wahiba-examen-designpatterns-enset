package org.moussaoui.strategy;

public class TarifStandard implements PolitiqueTarifaire {

    @Override
    public double calculerCout(
            double poidsKg, double distanceKm) {

        return 5 + 0.08 * distanceKm + 1.50 * poidsKg;
    }
}
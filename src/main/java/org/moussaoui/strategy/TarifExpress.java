package org.moussaoui.strategy;

public class TarifExpress implements PolitiqueTarifaire {

    @Override
    public double calculerCout(
            double poidsKg, double distanceKm) {

        return 10 + 0.12 * distanceKm + 2 * poidsKg;
    }
}
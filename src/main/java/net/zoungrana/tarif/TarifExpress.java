package net.zoungrana.tarif;


public final class TarifExpress implements PolitiqueTarifaire {
    @Override
    public double calculerCout(double poidsKg, double distanceKm) {
        ValidationTarifaire.verifierParametres(poidsKg, distanceKm);
        return 10 + 0.12 * distanceKm + 2 * poidsKg;
    }
}

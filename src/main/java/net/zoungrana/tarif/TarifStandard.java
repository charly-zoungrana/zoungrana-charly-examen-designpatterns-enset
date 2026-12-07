package net.zoungrana.tarif;


public final class TarifStandard implements PolitiqueTarifaire {
    @Override
    public double calculerCout(double poidsKg, double distanceKm) {
        ValidationTarifaire.verifierParametres(poidsKg, distanceKm);
        return 5 + 0.08 * distanceKm + 1.50 * poidsKg;
    }
}

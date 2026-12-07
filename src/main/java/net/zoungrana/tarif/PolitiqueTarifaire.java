package net.zoungrana.tarif;


@FunctionalInterface
public interface PolitiqueTarifaire {
    double calculerCout(double poidsKg, double distanceKm);
}

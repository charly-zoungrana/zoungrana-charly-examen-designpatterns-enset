package net.zoungrana.tarif;


@FunctionalInterface
public interface AncienCalculateur {
    int prixCentimes(int poidsGrammes, double distanceKm);
}

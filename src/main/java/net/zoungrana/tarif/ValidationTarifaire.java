package net.zoungrana.tarif;

final class ValidationTarifaire {
    private ValidationTarifaire() {
    }

    static void verifierParametres(double poidsKg, double distanceKm) {
        if (!Double.isFinite(poidsKg) || poidsKg <= 0) {
            throw new IllegalArgumentException("Le poids doit être strictement positif et fini");
        }
        if (!Double.isFinite(distanceKm) || distanceKm <= 0) {
            throw new IllegalArgumentException("La distance doit être strictement positive et finie");
        }
    }
}

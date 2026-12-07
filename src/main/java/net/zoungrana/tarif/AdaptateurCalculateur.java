package net.zoungrana.tarif;

import java.util.Objects;


public final class AdaptateurCalculateur implements PolitiqueTarifaire {
    private final AncienCalculateur ancienCalculateur;

    public AdaptateurCalculateur(AncienCalculateur ancienCalculateur) {
        this.ancienCalculateur = Objects.requireNonNull(ancienCalculateur,
                "L'ancien calculateur est obligatoire");
    }

    @Override
    public double calculerCout(double poidsKg, double distanceKm) {
        ValidationTarifaire.verifierParametres(poidsKg, distanceKm);
        long poidsGrammes = Math.round(poidsKg * 1000.0);
        if (poidsGrammes < 1 || poidsGrammes > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Le poids converti en grammes dépasse la plage d'un entier");
        }
        int prixEnCentimes = ancienCalculateur.prixCentimes((int) poidsGrammes, distanceKm);
        return prixEnCentimes / 100.0;
    }
}

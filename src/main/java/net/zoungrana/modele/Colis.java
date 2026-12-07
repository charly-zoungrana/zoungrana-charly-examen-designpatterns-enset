package net.zoungrana.modele;

import java.util.Objects;

public final class Colis {
    private final String reference;
    private final double poids;

    public Colis(String reference, double poids) {
        Objects.requireNonNull(reference, "La référence du colis est obligatoire");
        if (reference.isBlank()) {
            throw new IllegalArgumentException("La référence du colis ne peut pas être vide");
        }
        if (!Double.isFinite(poids) || poids <= 0) {
            throw new IllegalArgumentException("Le poids du colis doit être un nombre strictement positif");
        }
        this.reference = reference;
        this.poids = poids;
    }

    public String getReference() {
        return reference;
    }

    public double getPoids() {
        return poids;
    }
}

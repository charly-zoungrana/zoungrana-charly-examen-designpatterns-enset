package net.zoungrana.modele;

import java.util.Objects;


public final class Troncon implements ITroncon {
    private final Site depart;
    private final Site arrivee;
    private final double distance;

    public Troncon(Site depart, Site arrivee, double distance) {
        this.depart = Objects.requireNonNull(depart, "Le site de départ est obligatoire");
        this.arrivee = Objects.requireNonNull(arrivee, "Le site d'arrivée est obligatoire");
        if (!Double.isFinite(distance) || distance <= 0) {
            throw new IllegalArgumentException("La distance doit être un nombre strictement positif");
        }
        this.distance = distance;
    }

    @Override
    public Site getDepart() {
        return depart;
    }

    @Override
    public Site getArrivee() {
        return arrivee;
    }

    @Override
    public double getDistance() {
        return distance;
    }
}

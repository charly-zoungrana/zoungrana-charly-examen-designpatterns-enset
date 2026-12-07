package net.zoungrana.modele;

import java.util.Objects;
import net.zoungrana.tarif.PolitiqueTarifaire;
import net.zoungrana.tarif.TarifStandard;


public final class Troncon implements ITroncon {
    private final Site depart;
    private final Site arrivee;
    private final double distance;
    private PolitiqueTarifaire politiqueTarifaire;

    public Troncon(Site depart, Site arrivee, double distance) {
        this(depart, arrivee, distance, new TarifStandard());
    }

    public Troncon(Site depart, Site arrivee, double distance, PolitiqueTarifaire politiqueTarifaire) {
        this.depart = Objects.requireNonNull(depart, "Le site de départ est obligatoire");
        this.arrivee = Objects.requireNonNull(arrivee, "Le site d'arrivée est obligatoire");
        if (!Double.isFinite(distance) || distance <= 0) {
            throw new IllegalArgumentException("La distance doit être un nombre strictement positif");
        }
        this.distance = distance;
        this.politiqueTarifaire = Objects.requireNonNull(politiqueTarifaire,
                "La politique tarifaire est obligatoire");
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

    public PolitiqueTarifaire getPolitiqueTarifaire() {
        return politiqueTarifaire;
    }

    public void setPolitiqueTarifaire(PolitiqueTarifaire politiqueTarifaire) {
        this.politiqueTarifaire = Objects.requireNonNull(politiqueTarifaire,
                "La politique tarifaire est obligatoire");
    }

    @Override
    public double calculerCout(double poidsKg) {
        return politiqueTarifaire.calculerCout(poidsKg, distance);
    }
}

package net.zoungrana.option;

import net.zoungrana.modele.ITroncon;
import net.zoungrana.modele.Site;

import java.util.Objects;


public abstract class OptionDecorator implements ITroncon {
    protected final ITroncon troncon;

    protected OptionDecorator(ITroncon troncon) {
        this.troncon = Objects.requireNonNull(troncon, "Le tronçon à décorer est obligatoire");
    }

    @Override
    public final Site getDepart() {
        return troncon.getDepart();
    }

    @Override
    public final Site getArrivee() {
        return troncon.getArrivee();
    }

    @Override
    public final double getDistance() {
        return troncon.getDistance();
    }
}

package net.zoungrana.option;

import net.zoungrana.modele.ITroncon;


public final class OptionManutentionSpeciale extends OptionDecorator {
    public static final double SURCOUT_DH = 7.0;

    public OptionManutentionSpeciale(ITroncon troncon) {
        super(troncon);
    }

    @Override
    public double calculerCout(double poidsKg) {
        return troncon.calculerCout(poidsKg) + SURCOUT_DH;
    }
}

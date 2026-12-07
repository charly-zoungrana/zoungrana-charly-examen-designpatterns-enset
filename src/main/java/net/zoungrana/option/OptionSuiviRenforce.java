package net.zoungrana.option;

import net.zoungrana.modele.ITroncon;


public final class OptionSuiviRenforce extends OptionDecorator {
    public static final double SURCOUT_DH = 3.0;

    public OptionSuiviRenforce(ITroncon troncon) {
        super(troncon);
    }

    @Override
    public double calculerCout(double poidsKg) {
        return troncon.calculerCout(poidsKg) + SURCOUT_DH;
    }
}

package net.zoungrana.observation;

import net.zoungrana.modele.Expedition;


@FunctionalInterface
public interface Observateur {
    void mettreAJour(Expedition expedition);
}

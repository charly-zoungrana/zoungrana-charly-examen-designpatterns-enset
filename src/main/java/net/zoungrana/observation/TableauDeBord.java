package net.zoungrana.observation;

import net.zoungrana.modele.Expedition;


public final class TableauDeBord implements Observateur {
    @Override
    public void mettreAJour(Expedition expedition) {
        System.out.printf("[TABLEAU DE BORD] Expedition %s : nouvel etat = %s%n",
                expedition.getColis().getReference(), expedition.getEtat().getNom());
    }
}

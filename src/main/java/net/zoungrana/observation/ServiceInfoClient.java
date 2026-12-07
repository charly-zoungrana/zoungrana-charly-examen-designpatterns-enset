package net.zoungrana.observation;

import net.zoungrana.modele.Expedition;


public final class ServiceInfoClient implements Observateur {
    @Override
    public void mettreAJour(Expedition expedition) {
        System.out.printf("[SERVICE CLIENT] Mise a jour pour %s : statut %s%n",
                expedition.getColis().getReference(), expedition.getEtat().getNom());
    }
}

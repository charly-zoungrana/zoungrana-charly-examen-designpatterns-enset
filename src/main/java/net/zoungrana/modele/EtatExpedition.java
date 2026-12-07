package net.zoungrana.modele;

/** Comportements disponibles selon l'état courant d'une expédition. */
public interface EtatExpedition {
    String getNom();

    void ajouterTroncon(Expedition expedition, ITroncon troncon);

    void retirerTroncon(Expedition expedition, int index);

    EtatExpedition expedier(Expedition expedition);

    EtatExpedition confirmerLivraison(Expedition expedition);
}

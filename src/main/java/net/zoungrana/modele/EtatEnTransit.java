package net.zoungrana.modele;

/** En transit, l'itinéraire est figé et seule la confirmation de livraison est permise. */
public final class EtatEnTransit implements EtatExpedition {
    @Override
    public String getNom() {
        return "EnTransit";
    }

    @Override
    public void ajouterTroncon(Expedition expedition, ITroncon troncon) {
        throw new IllegalStateException("L'itinéraire ne peut plus être modifié pendant le transit");
    }

    @Override
    public void retirerTroncon(Expedition expedition, int index) {
        throw new IllegalStateException("L'itinéraire ne peut plus être modifié pendant le transit");
    }

    @Override
    public EtatExpedition expedier(Expedition expedition) {
        throw new IllegalStateException("L'expédition a déjà été expédiée");
    }

    @Override
    public EtatExpedition confirmerLivraison(Expedition expedition) {
        return new EtatLivree();
    }
}

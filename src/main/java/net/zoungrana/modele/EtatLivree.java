package net.zoungrana.modele;

/** État final : aucune modification ni transition supplémentaire n'est autorisée. */
public final class EtatLivree implements EtatExpedition {
    @Override
    public String getNom() {
        return "Livree";
    }

    @Override
    public void ajouterTroncon(Expedition expedition, ITroncon troncon) {
        throw new IllegalStateException("Une expédition livrée ne peut plus être modifiée");
    }

    @Override
    public void retirerTroncon(Expedition expedition, int index) {
        throw new IllegalStateException("Une expédition livrée ne peut plus être modifiée");
    }

    @Override
    public EtatExpedition expedier(Expedition expedition) {
        throw new IllegalStateException("Une expédition livrée ne peut pas être expédiée à nouveau");
    }

    @Override
    public EtatExpedition confirmerLivraison(Expedition expedition) {
        throw new IllegalStateException("La livraison a déjà été confirmée");
    }
}

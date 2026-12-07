package net.zoungrana.etat;


public final class EtatLivree implements EtatExpedition {
    @Override
    public String getNom() {
        return "Livree";
    }

    @Override
    public void verifierModificationItineraire() {
        throw new IllegalStateException("Une expédition livrée ne peut plus être modifiée");
    }

    @Override
    public EtatExpedition expedier(boolean itineraireValide) {
        throw new IllegalStateException("Une expédition livrée ne peut pas être expédiée à nouveau");
    }

    @Override
    public EtatExpedition confirmerLivraison() {
        throw new IllegalStateException("La livraison a déjà été confirmée");
    }
}

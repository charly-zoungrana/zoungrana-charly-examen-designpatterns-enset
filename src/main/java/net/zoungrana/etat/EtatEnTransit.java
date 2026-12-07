package net.zoungrana.etat;


public final class EtatEnTransit implements EtatExpedition {
    @Override
    public String getNom() {
        return "EnTransit";
    }

    @Override
    public void verifierModificationItineraire() {
        throw new IllegalStateException("L'itinéraire ne peut plus être modifié pendant le transit");
    }

    @Override
    public EtatExpedition expedier(boolean itineraireValide) {
        throw new IllegalStateException("L'expédition a déjà été expédiée");
    }

    @Override
    public EtatExpedition confirmerLivraison() {
        return new EtatLivree();
    }
}

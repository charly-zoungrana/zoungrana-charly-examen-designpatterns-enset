package net.zoungrana.etat;


public final class EtatPreparation implements EtatExpedition {
    @Override
    public String getNom() {
        return "Preparation";
    }

    @Override
    public void verifierModificationItineraire() {
        // Les modifications d'itinéraire sont autorisées pendant la préparation.
    }

    @Override
    public EtatExpedition expedier(boolean itineraireValide) {
        if (!itineraireValide) {
            throw new IllegalStateException("Impossible d'expédier sans itinéraire valide");
        }
        return new EtatEnTransit();
    }

    @Override
    public EtatExpedition confirmerLivraison() {
        throw new IllegalStateException("La livraison ne peut être confirmée qu'en transit");
    }
}

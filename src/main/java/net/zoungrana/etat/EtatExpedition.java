package net.zoungrana.etat;


public interface EtatExpedition {
    String getNom();

    void verifierModificationItineraire();

    EtatExpedition expedier(boolean itineraireValide);

    EtatExpedition confirmerLivraison();
}

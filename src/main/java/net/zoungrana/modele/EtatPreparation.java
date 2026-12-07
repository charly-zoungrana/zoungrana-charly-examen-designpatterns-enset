package net.zoungrana.modele;

/** En préparation, l'itinéraire est modifiable et l'expédition peut partir s'il est valide. */
public final class EtatPreparation implements EtatExpedition {
    @Override
    public String getNom() {
        return "Preparation";
    }

    @Override
    public void ajouterTroncon(Expedition expedition, ITroncon troncon) {
        expedition.ajouterTronconEnPreparation(troncon);
    }

    @Override
    public void retirerTroncon(Expedition expedition, int index) {
        expedition.retirerTronconEnPreparation(index);
    }

    @Override
    public EtatExpedition expedier(Expedition expedition) {
        if (!expedition.itineraireValide()) {
            throw new IllegalStateException("Impossible d'expédier sans itinéraire valide");
        }
        return new EtatEnTransit();
    }

    @Override
    public EtatExpedition confirmerLivraison(Expedition expedition) {
        throw new IllegalStateException("La livraison ne peut être confirmée qu'en transit");
    }
}

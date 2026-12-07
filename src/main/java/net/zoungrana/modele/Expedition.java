package net.zoungrana.modele;

import net.zoungrana.etat.EtatExpedition;
import net.zoungrana.etat.EtatPreparation;
import net.zoungrana.observation.Observateur;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;


public final class Expedition {
    private final Colis colis;
    private final List<ITroncon> itineraire = new ArrayList<>();
    private final List<Observateur> abonnes = new ArrayList<>();
    private EtatExpedition etat = new EtatPreparation();

    public Expedition(Colis colis) {
        this.colis = Objects.requireNonNull(colis, "Le colis de l'expédition est obligatoire");
    }

    public Colis getColis() {
        return colis;
    }

    public EtatExpedition getEtat() {
        return etat;
    }

    public void abonner(Observateur observateur) {
        Objects.requireNonNull(observateur, "L'observateur est obligatoire");
        if (!abonnes.contains(observateur)) {
            abonnes.add(observateur);
        }
    }

    public void desabonner(Observateur observateur) {
        Objects.requireNonNull(observateur, "L'observateur est obligatoire");
        abonnes.remove(observateur);
    }

    public List<ITroncon> getItineraire() {
        return Collections.unmodifiableList(new ArrayList<>(itineraire));
    }

    public void ajouterTroncon(ITroncon troncon) {
        etat.verifierModificationItineraire();
        ajouterTronconEnPreparation(troncon);
    }

    void ajouterTronconEnPreparation(ITroncon troncon) {
        Objects.requireNonNull(troncon, "Le tronçon à ajouter est obligatoire");
        if (!itineraire.isEmpty()) {
            Site derniereArrivee = itineraire.get(itineraire.size() - 1).getArrivee();
            if (!memeSite(derniereArrivee, troncon.getDepart())) {
                throw new IllegalArgumentException("Le départ du tronçon doit correspondre à l'arrivée précédente");
            }
        }
        itineraire.add(troncon);
    }


    public void retirerTroncon(int index) {
        etat.verifierModificationItineraire();
        retirerTronconEnPreparation(index);
    }

    void retirerTronconEnPreparation(int index) {
        List<ITroncon> itineraireCandidat = new ArrayList<>(itineraire);
        itineraireCandidat.remove(index);
        verifierContinuite(itineraireCandidat);
        itineraire.clear();
        itineraire.addAll(itineraireCandidat);
    }

    public void expedier() {
        EtatExpedition nouvelEtat = etat.expedier(itineraireValide());
        appliquerTransition(nouvelEtat);
    }

    public void confirmerLivraison() {
        EtatExpedition nouvelEtat = etat.confirmerLivraison();
        appliquerTransition(nouvelEtat);
    }

    public boolean itineraireValide() {
        return !itineraire.isEmpty() && estContinu(itineraire);
    }

    public double estimerCout() {
        if (!itineraireValide()) {
            throw new IllegalStateException("L'expédition doit posséder un itinéraire valide avant l'estimation");
        }
        double total = 0;
        for (ITroncon troncon : itineraire) {
            total += troncon.calculerCout(colis.getPoids());
        }
        if (!Double.isFinite(total)) {
            throw new IllegalStateException("Le coût total de l'expédition n'est pas fini");
        }
        return total;
    }

    private static void verifierContinuite(List<ITroncon> troncons) {
        if (!estContinu(troncons)) {
            throw new IllegalArgumentException("La suppression rendrait l'itinéraire discontinu");
        }
    }

    private static boolean estContinu(List<ITroncon> troncons) {
        for (int i = 1; i < troncons.size(); i++) {
            if (!memeSite(troncons.get(i - 1).getArrivee(), troncons.get(i).getDepart())) {
                return false;
            }
        }
        return true;
    }

    private static boolean memeSite(Site premier, Site second) {
        return premier.getCode().equals(second.getCode());
    }

    private void appliquerTransition(EtatExpedition nouvelEtat) {
        if (nouvelEtat != etat) {
            etat = nouvelEtat;
            for (Observateur observateur : List.copyOf(abonnes)) {
                observateur.mettreAJour(this);
            }
        }
    }
}

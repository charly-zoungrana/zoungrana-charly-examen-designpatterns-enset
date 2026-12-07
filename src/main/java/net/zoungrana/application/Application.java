package net.zoungrana.application;

import net.zoungrana.modele.Colis;
import net.zoungrana.modele.Expedition;
import net.zoungrana.modele.ITroncon;
import net.zoungrana.modele.Site;
import net.zoungrana.modele.Troncon;
import net.zoungrana.modele.TypeSite;
import net.zoungrana.etat.EtatEnTransit;
import net.zoungrana.etat.EtatLivree;
import net.zoungrana.etat.EtatPreparation;
import net.zoungrana.option.OptionManutentionSpeciale;
import net.zoungrana.option.OptionSuiviRenforce;
import net.zoungrana.observation.Observateur;
import net.zoungrana.observation.ServiceInfoClient;
import net.zoungrana.observation.TableauDeBord;
import net.zoungrana.securite.RoleUtilisateur;
import net.zoungrana.securite.SecuriteContext;
import net.zoungrana.tarif.AdaptateurCalculateur;
import net.zoungrana.tarif.AncienCalculateur;
import net.zoungrana.tarif.TarifExpress;
import net.zoungrana.tarif.TarifStandard;

import java.util.Locale;

public final class Application {
    private Application() {
    }

    public static void main(String[] args) {
        System.out.println("====================Verification du  modele de base =========================");

        Colis colis = new Colis("COL-001", 2.5);
        verifier("creation et lecture du colis", "COL-001".equals(colis.getReference())
                && Double.compare(2.5, colis.getPoids()) == 0);

        Site depart = new Site("CAS", "Casablanca", TypeSite.DEPOT);
        Site arrivee = new Site("RAB", "Rabat", TypeSite.CENTRE_TRI);
        Troncon troncon = new Troncon(depart, arrivee, 95.5);
        verifier("creation et lecture du site", "CAS".equals(depart.getCode())
                && "Casablanca".equals(depart.getNom()) && depart.getType() == TypeSite.DEPOT);
        verifier("creation du troncon et lecture de ses extremites", troncon.getDepart() == depart
                && troncon.getArrivee() == arrivee && Double.compare(95.5, troncon.getDistance()) == 0);

        verifierException("poids nul refuse", IllegalArgumentException.class,
                () -> new Colis("COL-002", 0));
        verifierException("poids negatif refuse", IllegalArgumentException.class,
                () -> new Colis("COL-003", -1));
        verifierException("poids non numerique refuse", IllegalArgumentException.class,
                () -> new Colis("COL-004", Double.NaN));
        verifierException("reference vide refusee", IllegalArgumentException.class,
                () -> new Colis(" ", 1));
        verifierException("code de site vide refuse", IllegalArgumentException.class,
                () -> new Site(" ", "Fès", TypeSite.POINT_RELAIS));
        verifierException("nom de site vide refuse", IllegalArgumentException.class,
                () -> new Site("FES", "", TypeSite.POINT_RELAIS));
        verifierException("distance nulle refusee", IllegalArgumentException.class,
                () -> new Troncon(depart, arrivee, 0));
        verifierException("distance infinie refusee", IllegalArgumentException.class,
                () -> new Troncon(depart, arrivee, Double.POSITIVE_INFINITY));

        System.out.println("=== Fin des verifications ===");

        System.out.println("============================================================================");
        System.out.println("=== Test des calculs de tarif : Strategy et Adapter ===");

        TarifStandard tarifStandard = new TarifStandard();
        TarifExpress tarifExpress = new TarifExpress();
        verifierMontant("calcul du tarif standard", 16.0,
                tarifStandard.calculerCout(2.0, 100.0));
        verifierMontant("calcul du tarif express", 26.0,
                tarifExpress.calculerCout(2.0, 100.0));
        verifierException("poids invalide refuse par le tarif", IllegalArgumentException.class,
                () -> tarifStandard.calculerCout(0, 100));
        verifierException("distance non finie refusee par le tarif", IllegalArgumentException.class,
                () -> tarifExpress.calculerCout(2, Double.NaN));

        Troncon tronconTarife = new Troncon(depart, arrivee, 100.0, tarifStandard);
        afficherEtVerifierCout("Tarif standard", tronconTarife, 2.0,
                "TarifStandard.calculerCout(poidsKg, distanceKm)",
                "5 + (0.08 x 100 km) + (1.50 x 2 kg)", 16.0);
        tronconTarife.setPolitiqueTarifaire(tarifExpress);
        afficherEtVerifierCout("Apres remplacement par le tarif express", tronconTarife, 2.0,
                "TarifExpress.calculerCout(poidsKg, distanceKm)",
                "10 + (0.12 x 100 km) + (2 x 2 kg)", 26.0);
        verifier("la politique du troncon a bien ete remplacee",
                tronconTarife.getPolitiqueTarifaire() == tarifExpress);
        verifierException("politique tarifaire nulle refusee", NullPointerException.class,
                () -> tronconTarife.setPolitiqueTarifaire(null));

        int[] poidsGrammesRecus = {-1};
        double[] distanceRecue = {-1};
        AncienCalculateur ancienCalculateur = (poidsGrammes, distanceKm) -> {
            poidsGrammesRecus[0] = poidsGrammes;
            distanceRecue[0] = distanceKm;
            return 1875;
        };
        AdaptateurCalculateur adaptateur = new AdaptateurCalculateur(ancienCalculateur);
        Troncon tronconAdapte = new Troncon(depart, arrivee, 42.0, adaptateur);
        afficherEtVerifierCout("Calcul via l'ancien calculateur adapte", tronconAdapte, 1.2346,
                "AdaptateurCalculateur.calculerCout() -> AncienCalculateur.prixCentimes()",
                "round(1.2346 x 1000) g; prixCentimes(...) = 1875; conversion: 1875 / 100",
                18.75);
        verifier("arrondi du poids au gramme le plus proche", poidsGrammesRecus[0] == 1235);
        verifier("transmission de la distance a l'ancien calculateur",
                Double.compare(distanceRecue[0], 42.0) == 0);
        verifierException("poids hors plage des grammes refuse", IllegalArgumentException.class,
                () -> adaptateur.calculerCout(3_000_000.0, 42.0));
        verifierException("ancien calculateur nul refuse", NullPointerException.class,
                () -> new AdaptateurCalculateur(null));

        System.out.println("=== ================== Fin Strategy et Adapter================================================= ===");

        System.out.println("====================================================================================================");
        System.out.println("=== Test des options cumulables : Decorator ===");

        Troncon tronconAvecOptions = new Troncon(depart, arrivee, 100.0, tarifStandard);
        afficherEtVerifierCout("Cout de base avant les options", tronconAvecOptions, 2.0,
                "Troncon.calculerCout() -> TarifStandard.calculerCout()",
                "5 + (0.08 x 100 km) + (1.50 x 2 kg)", 16.0);

        ITroncon suiviRenforce = new OptionSuiviRenforce(tronconAvecOptions);
        System.out.println("[OPTION AJOUTEE] Suivi renforce: +3.00 DH");
        afficherEtVerifierCout("Cout avec suivi renforce", suiviRenforce, 2.0,
                "OptionSuiviRenforce.calculerCout() -> Troncon.calculerCout() -> TarifStandard.calculerCout()",
                "5 + (0.08 x 100 km) + (1.50 x 2 kg) + 3 DH", 19.0);

        ITroncon optionsCumulees = new OptionManutentionSpeciale(suiviRenforce);
        System.out.println("[OPTION AJOUTEE] Manutention speciale: +7.00 DH");
        afficherEtVerifierCout("Cout avec suivi et manutention", optionsCumulees, 2.0,
                "OptionManutentionSpeciale -> OptionSuiviRenforce -> Troncon -> TarifStandard",
                "5 + (0.08 x 100 km) + (1.50 x 2 kg) + 3 DH + 7 DH", 26.0);
        verifierMontant("les options n'ont pas modifie le troncon de base", 16.0,
                tronconAvecOptions.calculerCout(2.0));
        verifier("les options conservent le trajet du troncon enveloppe",
                optionsCumulees.getDepart() == depart && optionsCumulees.getArrivee() == arrivee
                        && Double.compare(optionsCumulees.getDistance(), 100.0) == 0);
        verifierException("decorateur sans troncon refuse", NullPointerException.class,
                () -> new OptionSuiviRenforce(null));

        System.out.println("====================================== Fin Decorator ======================================");

        System.out.println("====================================================================================================");
        System.out.println("=== Test d'une expedition avec plusieurs troncons ===");

        Site fes = new Site("FEZ", "Fes", TypeSite.CENTRE_TRI);
        ITroncon etapeCasablancaRabat = new OptionSuiviRenforce(
                new Troncon(depart, arrivee, 100.0, tarifStandard));
        ITroncon etapeRabatFes = new OptionManutentionSpeciale(
                new Troncon(arrivee, fes, 200.0, tarifExpress));
        Expedition expedition = new Expedition(new Colis("EXP-2026-0042", 2.0));

        verifierException("estimation sans itineraire refusee", IllegalStateException.class,
                expedition::estimerCout);
        expedition.ajouterTroncon(etapeCasablancaRabat);
        ITroncon tronconDiscontinu = new Troncon(fes, depart, 300.0, tarifStandard);
        verifierException("troncon non connecte refuse", IllegalArgumentException.class,
                () -> expedition.ajouterTroncon(tronconDiscontinu));
        verifier("l'ajout refuse ne modifie pas l'itineraire", expedition.getItineraire().size() == 1);
        expedition.ajouterTroncon(etapeRabatFes);

        System.out.println("[EXPEDITION] Reference: " + expedition.getColis().getReference()
                + " | Poids: " + expedition.getColis().getPoids() + " kg");
        afficherEtapeExpedition(1, etapeCasablancaRabat,
                "OptionSuiviRenforce -> Troncon -> TarifStandard", 2.0);
        afficherEtapeExpedition(2, etapeRabatFes,
                "OptionManutentionSpeciale -> Troncon -> TarifExpress", 2.0);
        System.out.println("[METHODE TOTAL] Expedition.estimerCout() additionne les couts des troncons");
        double coutTotal = expedition.estimerCout();
        System.out.printf(Locale.ROOT, "[COUT TOTAL DE L'EXPEDITION] %.2f DH%n", coutTotal);
        verifierMontant("total des deux troncons avec options", 64.0, coutTotal);
        verifier("itineraire ordonne et valide", expedition.itineraireValide()
                && expedition.getItineraire().get(0) == etapeCasablancaRabat
                && expedition.getItineraire().get(1) == etapeRabatFes);

        Site marrakech = new Site("RAK", "Marrakech", TypeSite.POINT_RELAIS);
        Expedition expeditionSuppression = new Expedition(new Colis("EXP-2026-0043", 1.0));
        expeditionSuppression.ajouterTroncon(new Troncon(depart, arrivee, 100.0, tarifStandard));
        expeditionSuppression.ajouterTroncon(new Troncon(arrivee, fes, 200.0, tarifStandard));
        expeditionSuppression.ajouterTroncon(new Troncon(fes, marrakech, 300.0, tarifStandard));
        verifierException("suppression qui casse la continuite refusee", IllegalArgumentException.class,
                () -> expeditionSuppression.retirerTroncon(1));
        verifier("la suppression refusee conserve l'itineraire",
                expeditionSuppression.getItineraire().size() == 3
                        && expeditionSuppression.itineraireValide());
        verifierException("expedition sans colis refusee", NullPointerException.class,
                () -> new Expedition(null));

        System.out.println("====================================== Fin d'une expedition avec plusieurs troncons ======================================");
        System.out.println("====================================================================================================");
        System.out.println("=== Test du cycle de vie : State ===");

        Expedition expeditionSuivie = new Expedition(new Colis("EXP-2026-0050", 2.0));
        SecuriteContext.definirRole(RoleUtilisateur.AGENT);
        TableauDeBord tableauDeBord = new TableauDeBord();
        ServiceInfoClient serviceInfoClient = new ServiceInfoClient();
        int[] nombreNotifications = {0};
        Observateur observateurCompteur = expeditionNotifiee -> nombreNotifications[0]++;
        expeditionSuivie.abonner(tableauDeBord);
        expeditionSuivie.abonner(tableauDeBord); // Un abonné inscrit deux fois ne reçoit qu'une notification.
        expeditionSuivie.abonner(serviceInfoClient);
        expeditionSuivie.abonner(observateurCompteur);
        System.out.println("[ETAT INITIAL] " + expeditionSuivie.getEtat().getNom());
        verifier("une expedition commence en preparation",
                expeditionSuivie.getEtat() instanceof EtatPreparation);
        verifierException("confirmation avant depart refusee", IllegalStateException.class,
                expeditionSuivie::confirmerLivraison);
        verifierException("expedition sans itineraire valide refusee", IllegalStateException.class,
                expeditionSuivie::expedier);
        verifier("les refus en preparation conservent l'etat",
                expeditionSuivie.getEtat() instanceof EtatPreparation);

        expeditionSuivie.ajouterTroncon(etapeCasablancaRabat);
        expeditionSuivie.ajouterTroncon(etapeRabatFes);
        verifier("aucune notification pendant la preparation de l'itineraire", nombreNotifications[0] == 0);
        System.out.printf(Locale.ROOT, "[PREPARATION] Itineraire valide: %d troncons | Cout: %.2f DH%n",
                expeditionSuivie.getItineraire().size(), expeditionSuivie.estimerCout());
        SecuriteContext.definirRole(RoleUtilisateur.AGENT);
        afficherTransition(expeditionSuivie, "expedier()", expeditionSuivie::expedier);
        verifier("l'expedition passe en transit", expeditionSuivie.getEtat() instanceof EtatEnTransit);
        verifier("les observateurs ont recu la notification de depart", nombreNotifications[0] == 1);

        int nombreEtapesEnTransit = expeditionSuivie.getItineraire().size();
        verifierException("ajout de troncon refuse en transit", IllegalStateException.class,
                () -> expeditionSuivie.ajouterTroncon(new Troncon(fes, marrakech, 300, tarifStandard)));
        verifierException("retrait de troncon refuse en transit", IllegalStateException.class,
                () -> expeditionSuivie.retirerTroncon(0));
        verifier("les refus en transit laissent l'etat et l'itineraire inchanges",
                expeditionSuivie.getEtat() instanceof EtatEnTransit
                        && expeditionSuivie.getItineraire().size() == nombreEtapesEnTransit);
        verifier("les operations refusees ne notifient pas les abonnes", nombreNotifications[0] == 1);

        expeditionSuivie.desabonner(serviceInfoClient);
        System.out.println("[ABONNEMENT] ServiceInfoClient desabonne avant la confirmation de livraison");
        afficherTransition(expeditionSuivie, "confirmerLivraison()", expeditionSuivie::confirmerLivraison);
        verifier("l'expedition est livree", expeditionSuivie.getEtat() instanceof EtatLivree);
        verifier("les abonnes restants sont notifies apres livraison", nombreNotifications[0] == 2);
        verifierException("seconde confirmation refusee", IllegalStateException.class,
                expeditionSuivie::confirmerLivraison);
        verifierException("modification refusee apres livraison", IllegalStateException.class,
                () -> expeditionSuivie.ajouterTroncon(new Troncon(fes, marrakech, 300, tarifStandard)));
        verifier("l'etat Livree reste inchange apres les refus",
                expeditionSuivie.getEtat() instanceof EtatLivree
                        && expeditionSuivie.getItineraire().size() == nombreEtapesEnTransit);
        verifier("les refus apres livraison ne declenchent pas de notification", nombreNotifications[0] == 2);

        System.out.println("====================================== Fin du test du cycle de vie : State ======================================");

        System.out.println("====================================================================================================");
        System.out.println("=== Test du journal && controle d'acces : AspectJ ===");
        Expedition expeditionSecurisee = new Expedition(new Colis("EXP-2026-0070", 2.0));
        expeditionSecurisee.ajouterTroncon(etapeCasablancaRabat);
        expeditionSecurisee.ajouterTroncon(etapeRabatFes);

        SecuriteContext.definirRole(RoleUtilisateur.CLIENT);
        System.out.println("[ACTEUR] role courant = " + SecuriteContext.getRoleCourant());
        verifierException("un client ne peut pas expedier", SecurityException.class,
                expeditionSecurisee::expedier);
        verifier("le refus client ne change pas l'etat", expeditionSecurisee.getEtat() instanceof EtatPreparation);

        SecuriteContext.definirRole(RoleUtilisateur.AGENT);
        System.out.println("[ACTEUR] role courant = " + SecuriteContext.getRoleCourant());
        afficherTransition(expeditionSecurisee, "expedier() avec role AGENT", expeditionSecurisee::expedier);
        verifier("l'agent peut expedier", expeditionSecurisee.getEtat() instanceof EtatEnTransit);

        SecuriteContext.definirRole(RoleUtilisateur.CLIENT);
        System.out.println("[ACTEUR] role courant = " + SecuriteContext.getRoleCourant());
        verifierException("un client ne peut pas confirmer la livraison", SecurityException.class,
                expeditionSecurisee::confirmerLivraison);
        verifier("le refus client conserve l'etat EnTransit",
                expeditionSecurisee.getEtat() instanceof EtatEnTransit);

        SecuriteContext.definirRole(RoleUtilisateur.AGENT);
        afficherTransition(expeditionSecurisee, "confirmerLivraison() avec role AGENT",
                expeditionSecurisee::confirmerLivraison);
        verifier("l'agent peut confirmer la livraison", expeditionSecurisee.getEtat() instanceof EtatLivree);

        SecuriteContext.effacerRole();
        Expedition expeditionSansRole = new Expedition(new Colis("EXP-2026-0071", 1.0));
        expeditionSansRole.ajouterTroncon(etapeCasablancaRabat);
        System.out.println("[ACTEUR] aucun role defini");
        verifierException("un appel sans role est refuse", SecurityException.class,
                expeditionSansRole::expedier);
        verifier("un appel sans role laisse l'expedition en preparation",
                expeditionSansRole.getEtat() instanceof EtatPreparation);
        SecuriteContext.effacerRole();

        System.out.println("====================================== Fin du test journal && controle d'acces : AspectJ ======================================");
    }

    private static void verifier(String nom, boolean condition) {
        if (!condition) {
            throw new AssertionError("ÉCHEC : " + nom);
        }
        System.out.println("[OK] " + nom);
    }

    private static void verifierMontant(String nom, double montantAttendu, double montantObtenu) {
        verifier(nom, Math.abs(montantAttendu - montantObtenu) < 1e-9);
    }

    private static void afficherEtVerifierCout(String scenario, ITroncon troncon, double poidsKg,
                                               String methode, String formule, double coutAttendu) {
        double cout = troncon.calculerCout(poidsKg);
        System.out.printf(Locale.ROOT, "%n[EXPEDITION] %s (%s) -> %s (%s)%n",
                troncon.getDepart().getCode(), troncon.getDepart().getNom(),
                troncon.getArrivee().getCode(), troncon.getArrivee().getNom());
        System.out.printf(Locale.ROOT, "[COLIS] Poids: %.4f kg | Distance du troncon: %.2f km%n",
                poidsKg, troncon.getDistance());
        System.out.println("[METHODE] " + methode);
        System.out.println("[FORMULE] " + formule);
        System.out.printf(Locale.ROOT, "[COUT ESTIME] %.2f DH%n", cout);
        verifierMontant(scenario, coutAttendu, cout);
    }

    private static void verifierException(String nom, Class<? extends RuntimeException> typeAttendu,
                                          Runnable operation) {
        try {
            operation.run();
        } catch (RuntimeException exception) {
            if (typeAttendu.isInstance(exception)) {
                System.out.println("[OK] " + nom);
                return;
            }
            throw new AssertionError("ÉCHEC : " + nom + " (exception inattendue)", exception);
        }
        throw new AssertionError("ÉCHEC : " + nom + " (aucune exception)");
    }

    private static void afficherEtapeExpedition(int numero, ITroncon troncon, String chaineCalcul, double poidsKg) {
        double cout = troncon.calculerCout(poidsKg);
        System.out.printf(Locale.ROOT, "[ETAPE %d] %s (%s) -> %s (%s) | %.2f km%n",
                numero, troncon.getDepart().getCode(), troncon.getDepart().getNom(),
                troncon.getArrivee().getCode(), troncon.getArrivee().getNom(), troncon.getDistance());
        System.out.printf(Locale.ROOT, "         Methode: %s | Poids colis: %.2f kg | Cout etape: %.2f DH%n",
                chaineCalcul, poidsKg, cout);
    }

    private static void afficherTransition(Expedition expedition, String methode, Runnable action) {
        String etatAvant = expedition.getEtat().getNom();
        action.run();
        System.out.println("[TRANSITION] " + methode + ": " + etatAvant + " -> "
                + expedition.getEtat().getNom());
    }
}

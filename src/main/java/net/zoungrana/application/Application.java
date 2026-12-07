package net.zoungrana.application;

import net.zoungrana.modele.Colis;
import net.zoungrana.modele.ITroncon;
import net.zoungrana.modele.Site;
import net.zoungrana.modele.Troncon;
import net.zoungrana.modele.TypeSite;
import net.zoungrana.option.OptionManutentionSpeciale;
import net.zoungrana.option.OptionSuiviRenforce;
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
}

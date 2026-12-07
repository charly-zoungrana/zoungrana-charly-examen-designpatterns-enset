package net.zoungrana.application;

import net.zoungrana.modele.Colis;
import net.zoungrana.modele.Site;
import net.zoungrana.modele.Troncon;
import net.zoungrana.modele.TypeSite;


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
    }

    private static void verifier(String nom, boolean condition) {
        if (!condition) {
            throw new AssertionError("ÉCHEC : " + nom);
        }
        System.out.println("[OK] " + nom);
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

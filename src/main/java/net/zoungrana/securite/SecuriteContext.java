package net.zoungrana.securite;

import java.util.Objects;

/** Rôle de l'utilisateur courant pour le thread qui exécute l'opération. */
public final class SecuriteContext {
    private static final ThreadLocal<RoleUtilisateur> ROLE_COURANT = new ThreadLocal<>();

    private SecuriteContext() {
    }

    public static void definirRole(RoleUtilisateur role) {
        ROLE_COURANT.set(Objects.requireNonNull(role, "Le rôle utilisateur est obligatoire"));
    }

    public static RoleUtilisateur getRoleCourant() {
        return ROLE_COURANT.get();
    }

    public static boolean estAgent() {
        return ROLE_COURANT.get() == RoleUtilisateur.AGENT;
    }

    public static void effacerRole() {
        ROLE_COURANT.remove();
    }
}

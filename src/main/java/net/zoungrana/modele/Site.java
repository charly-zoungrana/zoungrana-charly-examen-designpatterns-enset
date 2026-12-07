package net.zoungrana.modele;

import java.util.Objects;


public final class Site {
    private final String code;
    private final String nom;
    private final TypeSite type;

    public Site(String code, String nom, TypeSite type) {
        this.code = texteObligatoire(code, "Le code du site");
        this.nom = texteObligatoire(nom, "Le nom du site");
        this.type = Objects.requireNonNull(type, "Le type du site est obligatoire");
    }

    private static String texteObligatoire(String valeur, String message) {
        Objects.requireNonNull(valeur, message + " est obligatoire");
        if (valeur.isBlank()) {
            throw new IllegalArgumentException(message + " ne peut pas être vide");
        }
        return valeur;
    }

    public String getCode() {
        return code;
    }

    public String getNom() {
        return nom;
    }

    public TypeSite getType() {
        return type;
    }
}

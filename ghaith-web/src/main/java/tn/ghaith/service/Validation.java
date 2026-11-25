package tn.ghaith.service;

import java.util.regex.Pattern;

/** Petites verifications de saisie reutilisees par les servlets et l'API. */
public final class Validation {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    /** Numero tunisien : 8 chiffres, avec ou sans +216 / 00216 devant, espaces toleres. */
    private static final Pattern TELEPHONE = Pattern.compile("^(\\+216|00216)?[2-9]\\d{7}$");

    private Validation() { }

    public static String obligatoire(String valeur, String champ, int max) {
        if (valeur == null || valeur.isBlank()) throw new MetierException("Le champ « " + champ + " » est obligatoire.");
        String v = valeur.trim();
        if (v.length() > max) throw new MetierException("Le champ « " + champ + " » dépasse " + max + " caractères.");
        return v;
    }

    public static String optionnel(String valeur, String champ, int max) {
        if (valeur == null || valeur.isBlank()) return null;
        String v = valeur.trim();
        if (v.length() > max) throw new MetierException("Le champ « " + champ + " » dépasse " + max + " caractères.");
        return v;
    }

    public static String email(String valeur) {
        String v = obligatoire(valeur, "Email", 120).toLowerCase();
        if (!EMAIL.matcher(v).matches()) throw new MetierException("Adresse email invalide.");
        return v;
    }

    public static String telephone(String valeur, String champ) {
        String v = obligatoire(valeur, champ, 20).replaceAll("[\\s.-]", "");
        if (!TELEPHONE.matcher(v).matches()) {
            throw new MetierException("Numéro de téléphone invalide (8 chiffres, ex : 22 123 456).");
        }
        return v;
    }

    public static <E extends Enum<E>> E enumeration(Class<E> type, String valeur, String champ) {
        if (valeur == null || valeur.isBlank()) throw new MetierException("Le champ « " + champ + " » est obligatoire.");
        try {
            return Enum.valueOf(type, valeur.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new MetierException("Valeur invalide pour « " + champ + " » : " + valeur);
        }
    }

    public static <E extends Enum<E>> E enumerationOptionnelle(Class<E> type, String valeur) {
        if (valeur == null || valeur.isBlank()) return null;
        try {
            return Enum.valueOf(type, valeur.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public static Long id(String valeur) {
        if (valeur == null || valeur.isBlank()) return null;
        try {
            return Long.valueOf(valeur.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}

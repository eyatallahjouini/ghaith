package tn.ghaith.service;

import tn.ghaith.model.Gouvernorat;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Petites verifications de saisie reutilisees par les servlets et l'API. */
public final class Validation {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    /** Numero tunisien : 8 chiffres, avec ou sans +216 / 00216 devant, espaces toleres. */
    private static final Pattern TELEPHONE = Pattern.compile("^(\\+216|00216)?[2-9]\\d{7}$");
    /** Plaque tunisienne : 1 a 3 chiffres, "TU" (ou "تونس"), 1 a 4 chiffres. Ex : 123 TU 4567. */
    private static final Pattern IMMATRICULATION = Pattern.compile("^(\\d{1,3}) ?(TU|تونس) ?(\\d{1,4})$");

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

    /**
     * Verifie le format tunisien et renvoie la plaque normalisee "123 TU 4567"
     * (meme ecriture pour "123TU4567" ou "123 تونس 4567" : l'unicite en base fonctionne donc toujours).
     */
    public static String immatriculation(String valeur) {
        String v = obligatoire(valeur, "Immatriculation", 20).toUpperCase().replaceAll("\\s+", " ");
        Matcher m = IMMATRICULATION.matcher(v);
        if (!m.matches()) {
            throw new MetierException("Immatriculation invalide : format tunisien attendu, ex : 123 TU 4567.");
        }
        return m.group(1) + " TU " + m.group(3);
    }

    /** Gouvernorat obligatoire, parmi les 24 de la liste. */
    public static Gouvernorat gouvernorat(String valeur) {
        if (valeur == null || valeur.isBlank()) throw new MetierException("Choisissez un gouvernorat.");
        Gouvernorat g = Gouvernorat.depuisTexte(valeur);
        if (g == null) throw new MetierException("Gouvernorat inconnu : " + valeur);
        return g;
    }

    /** Nombre entier obligatoire compris entre min et max (poids, capacite...). */
    public static int entier(String valeur, String champ, int min, int max) {
        if (valeur == null || valeur.isBlank()) throw new MetierException("Le champ « " + champ + " » est obligatoire.");
        try {
            return entier(Integer.valueOf(valeur.trim()), champ, min, max);
        } catch (NumberFormatException e) {
            throw new MetierException("Le champ « " + champ + " » doit être un nombre entier.");
        }
    }

    /** Lecture d'un nombre saisi dans un formulaire ; null si vide ou pas un nombre (la validation dira pourquoi). */
    public static Integer entierOptionnel(String valeur) {
        if (valeur == null || valeur.isBlank()) return null;
        try {
            return Integer.valueOf(valeur.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static int entier(Integer n, String champ, int min, int max) {
        if (n == null) throw new MetierException("Le champ « " + champ + " » est obligatoire.");
        if (n < min || n > max) {
            throw new MetierException("Le champ « " + champ + " » doit être compris entre " + min + " et " + max + ".");
        }
        return n;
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

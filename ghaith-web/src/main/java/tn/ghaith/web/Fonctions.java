package tn.ghaith.web;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.Temporal;

/**
 * Fonctions EL utilisables dans les JSP (declarees dans WEB-INF/ghaith.tld) :
 * ${g:date(don.dateCreation)} -> 25/11/2026 19:30
 * (la balise fmt:formatDate de JSTL ne sait pas formater java.time).
 */
public final class Fonctions {

    private static final DateTimeFormatter DATE_HEURE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter JOUR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Fonctions() { }

    public static String date(Object valeur) {
        if (valeur == null) return "";
        if (valeur instanceof LocalDateTime) return DATE_HEURE.format((Temporal) valeur);
        if (valeur instanceof LocalDate) return JOUR.format((Temporal) valeur);
        return valeur.toString();
    }

    /** Valeur pour un champ <input type="date"> (format ISO). */
    public static String iso(Object valeur) {
        return valeur == null ? "" : valeur.toString();
    }
}

package tn.ghaith.service;

/**
 * Erreur "normale" : une regle metier n'est pas respectee (champ manquant, action interdite...).
 * Le message est affiche tel quel a l'utilisateur.
 */
public class MetierException extends RuntimeException {

    private final int codeHttp;

    public MetierException(String message) {
        this(message, 400);
    }

    public MetierException(String message, int codeHttp) {
        super(message);
        this.codeHttp = codeHttp;
    }

    public int getCodeHttp() {
        return codeHttp;
    }

    public static MetierException introuvable(String quoi) {
        return new MetierException(quoi + " introuvable", 404);
    }

    public static MetierException interdit(String message) {
        return new MetierException(message, 403);
    }
}

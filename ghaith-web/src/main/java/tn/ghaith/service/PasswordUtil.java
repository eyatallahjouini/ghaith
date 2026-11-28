package tn.ghaith.service;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Hachage des mots de passe avec BCrypt (librairie jBCrypt).
 *
 * - BCrypt.gensalt(12) tire un sel aleatoire : deux mots de passe identiques donnent deux hash differents.
 * - Le "cout" 12 = 2^12 tours de calcul : lent expres, pour rendre les attaques par force brute tres couteuses.
 * - Le hash stocke contient tout (version, cout, sel, hash), ex : $2a$12$Nq3...  (60 caracteres).
 * - checkpw recalcule le hash avec le sel lu dans la valeur stockee et compare.
 * On ne stocke jamais le mot de passe en clair, et on ne peut pas le "dechiffrer".
 */
public final class PasswordUtil {

    private static final int COUT = 12;

    private PasswordUtil() { }

    public static String hacher(String motDePasse) {
        return BCrypt.hashpw(motDePasse, BCrypt.gensalt(COUT));
    }

    public static boolean verifier(String motDePasse, String stocke) {
        if (motDePasse == null || stocke == null || !stocke.startsWith("$2")) return false;
        try {
            return BCrypt.checkpw(motDePasse, stocke);
        } catch (IllegalArgumentException e) { // valeur stockee mal formee
            return false;
        }
    }
}

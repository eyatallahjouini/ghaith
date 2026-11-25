package tn.ghaith.service;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Hachage des mots de passe avec PBKDF2 (inclus dans le JDK, aucune librairie externe).
 * Format stocke : pbkdf2$iterations$sel$hash  (sel et hash en Base64).
 * Un sel aleatoire different par utilisateur : deux mots de passe identiques donnent deux hash differents.
 */
public final class PasswordUtil {

    private static final int ITERATIONS = 120_000;
    private static final int TAILLE_SEL = 16;
    private static final int TAILLE_HASH_BITS = 256;
    private static final SecureRandom ALEA = new SecureRandom();

    private PasswordUtil() { }

    public static String hacher(String motDePasse) {
        byte[] sel = new byte[TAILLE_SEL];
        ALEA.nextBytes(sel);
        byte[] hash = pbkdf2(motDePasse.toCharArray(), sel, ITERATIONS);
        Base64.Encoder b64 = Base64.getEncoder();
        return "pbkdf2$" + ITERATIONS + "$" + b64.encodeToString(sel) + "$" + b64.encodeToString(hash);
    }

    public static boolean verifier(String motDePasse, String stocke) {
        if (motDePasse == null || stocke == null) return false;
        String[] parties = stocke.split("\\$");
        if (parties.length != 4 || !"pbkdf2".equals(parties[0])) return false;
        int iterations = Integer.parseInt(parties[1]);
        byte[] sel = Base64.getDecoder().decode(parties[2]);
        byte[] attendu = Base64.getDecoder().decode(parties[3]);
        byte[] calcule = pbkdf2(motDePasse.toCharArray(), sel, iterations);
        return MessageDigest.isEqual(attendu, calcule); // comparaison en temps constant
    }

    private static byte[] pbkdf2(char[] motDePasse, byte[] sel, int iterations) {
        try {
            PBEKeySpec spec = new PBEKeySpec(motDePasse, sel, iterations, TAILLE_HASH_BITS);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("PBKDF2 indisponible", e);
        }
    }
}

package tn.ghaith.service;

import java.security.SecureRandom;
import java.util.Base64;

/** Jetons aleatoires (lien secret du beneficiaire, QR code de livraison). */
public final class TokenUtil {

    private static final SecureRandom ALEA = new SecureRandom();

    private TokenUtil() { }

    /** 32 octets aleatoires = 256 bits : impossible a deviner. Encodage URL-safe (pas de + ni /). */
    public static String nouveau() {
        byte[] octets = new byte[32];
        ALEA.nextBytes(octets);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(octets);
    }
}

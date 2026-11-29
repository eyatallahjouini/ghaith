package tn.ghaith.service;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SecuriteTest {

    @Test
    void motDePasseHacheAvecBCrypt() {
        String hache = PasswordUtil.hacher("Ghaith@2026");
        assertTrue(hache.startsWith("$2"));
        assertNotEquals("Ghaith@2026", hache);
        assertTrue(PasswordUtil.verifier("Ghaith@2026", hache));
        assertFalse(PasswordUtil.verifier("ghaith@2026", hache));
        assertFalse(PasswordUtil.verifier("Ghaith@2026", "pas-un-hash"));
    }

    @Test
    void codeCourtSurSixChiffres() {
        for (int i = 0; i < 200; i++) {
            assertTrue(TokenUtil.codeCourt().matches("[0-9]{6}"));
        }
    }

    @Test
    void jetonsDifferentsEtUtilisablesDansUneUrl() {
        Set<String> vus = new HashSet<>();
        for (int i = 0; i < 100; i++) {
            String t = TokenUtil.nouveau();
            assertTrue(t.matches("[A-Za-z0-9_-]{43}"), t);
            assertTrue(vus.add(t));
        }
    }
}

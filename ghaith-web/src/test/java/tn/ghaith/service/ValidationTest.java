package tn.ghaith.service;

import org.junit.jupiter.api.Test;
import tn.ghaith.model.Gouvernorat;

import static org.junit.jupiter.api.Assertions.*;

class ValidationTest {

    @Test
    void telephoneTunisienAccepte() {
        assertEquals("22123456", Validation.telephone("22 123 456", "Téléphone"));
        assertEquals("+21698765432", Validation.telephone("+216 98 765 432", "Téléphone"));
    }

    @Test
    void telephoneTropCourtRefuse() {
        assertThrows(MetierException.class, () -> Validation.telephone("2212345", "Téléphone"));
        assertThrows(MetierException.class, () -> Validation.telephone("12345678", "Téléphone"));
    }

    @Test
    void plaqueNormalisee() {
        assertEquals("215 TU 4521", Validation.immatriculation("215tu4521"));
        assertEquals("215 TU 4521", Validation.immatriculation("215 تونس 4521"));
        assertThrows(MetierException.class, () -> Validation.immatriculation("AB-123-CD"));
    }

    @Test
    void email() {
        assertEquals("sarra@ghaith.tn", Validation.email(" Sarra@Ghaith.tn "));
        assertThrows(MetierException.class, () -> Validation.email("sarra.ghaith.tn"));
    }

    @Test
    void gouvernorat() {
        assertEquals(Gouvernorat.SFAX, Validation.gouvernorat("SFAX"));
        assertThrows(MetierException.class, () -> Validation.gouvernorat(""));
        assertThrows(MetierException.class, () -> Validation.gouvernorat("Paris"));
    }

    @Test
    void entierDansLesBornes() {
        assertEquals(75, Validation.entier("75", "Poids", 1, 5000));
        assertThrows(MetierException.class, () -> Validation.entier("0", "Poids", 1, 5000));
        assertThrows(MetierException.class, () -> Validation.entier("douze", "Poids", 1, 5000));
    }
}

package tn.ghaith.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Regles simples de l'attribution d'un don et du code de livraison (sans base de donnees). */
class DonTest {

    @Test
    void unDonValideSansBeneficiairePeutEtreDemandeMaisPasTransporte() {
        Don don = new Don();
        don.setStatut(StatutDon.VALIDE);
        assertTrue(don.isOuvertAuxDemandes());
        assertFalse(don.isPretATransporter());

        don.setBeneficiaire(new Beneficiaire());
        assertFalse(don.isOuvertAuxDemandes());
        assertTrue(don.isPretATransporter());
    }

    @Test
    void unDonProposeNePeutPasEtreDemande() {
        assertFalse(new Don().isOuvertAuxDemandes());
    }

    @Test
    void leCodeEstBloqueApresCinqErreurs() {
        Mission mission = new Mission();
        mission.setEssaisCode(Mission.ESSAIS_MAX - 1);
        assertFalse(mission.isCodeBloque());
        mission.setEssaisCode(Mission.ESSAIS_MAX);
        assertTrue(mission.isCodeBloque());
    }
}

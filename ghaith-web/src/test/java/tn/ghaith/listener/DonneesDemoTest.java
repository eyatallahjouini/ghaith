package tn.ghaith.listener;

import org.junit.jupiter.api.Test;
import tn.ghaith.model.CategorieDon;

import static org.junit.jupiter.api.Assertions.*;

class DonneesDemoTest {

    @Test
    void nomDeFichierSansAccents() {
        assertEquals("machine-a-laver", DonneesDemo.nomFichier("Machine à laver"));
        assertEquals("refrigerateur-en-bon-etat", DonneesDemo.nomFichier("Réfrigérateur en bon état"));
        assertEquals("vetements-d-hiver-enfants", DonneesDemo.nomFichier("Vêtements d'hiver enfants"));
    }

    @Test
    void imageDeRemplacementEnPng() {
        byte[] png = DonneesDemo.image("Cuisinière à gaz", CategorieDon.ELECTROMENAGER);
        assertTrue(png.length > 1000);
        assertEquals((byte) 0x89, png[0]);
        assertEquals('P', png[1]);
    }
}

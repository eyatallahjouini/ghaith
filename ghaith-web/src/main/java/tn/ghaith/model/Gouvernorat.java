package tn.ghaith.model;

/**
 * Les 24 gouvernorats de Tunisie : c'est la "zone" d'un utilisateur et d'un don.
 * Regle metier : un benevole ne voit et n'accepte que les dons de SON gouvernorat
 * (verifie dans DonDao.disponiblesPour et dans DonService.accepterMission).
 * Les noms Java sont sans accents (stockes en base), le libelle garde les accents.
 */
public enum Gouvernorat {
    ARIANA("Ariana"),
    BEJA("Béja"),
    BEN_AROUS("Ben Arous"),
    BIZERTE("Bizerte"),
    GABES("Gabès"),
    GAFSA("Gafsa"),
    JENDOUBA("Jendouba"),
    KAIROUAN("Kairouan"),
    KASSERINE("Kasserine"),
    KEBILI("Kébili"),
    KEF("Le Kef"),
    MAHDIA("Mahdia"),
    MANOUBA("La Manouba"),
    MEDENINE("Médenine"),
    MONASTIR("Monastir"),
    NABEUL("Nabeul"),
    SFAX("Sfax"),
    SIDI_BOUZID("Sidi Bouzid"),
    SILIANA("Siliana"),
    SOUSSE("Sousse"),
    TATAOUINE("Tataouine"),
    TOZEUR("Tozeur"),
    TUNIS("Tunis"),
    ZAGHOUAN("Zaghouan");

    private final String libelle;

    Gouvernorat(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() { return libelle; }

    /** Accepte le nom ("BEN_AROUS") ou le libelle ("Ben Arous"), sans tenir compte des majuscules. Sinon null. */
    public static Gouvernorat depuisTexte(String texte) {
        if (texte == null || texte.isBlank()) return null;
        String t = texte.trim();
        for (Gouvernorat g : values()) {
            if (g.name().equalsIgnoreCase(t.replace(' ', '_')) || g.libelle.equalsIgnoreCase(t)) return g;
        }
        return null;
    }
}

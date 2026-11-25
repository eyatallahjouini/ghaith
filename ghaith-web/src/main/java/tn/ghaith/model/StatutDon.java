package tn.ghaith.model;

import java.util.EnumSet;
import java.util.Set;

/**
 * Cycle de vie d'un don.
 *
 * PROPOSE -> VALIDE -> AFFECTE -> RECUPERE -> LIVRE -> CONFIRME
 *         \-> REFUSE                            \-> LITIGE -> CONFIRME
 * PROPOSE / VALIDE -> EXPIRE (personne ne s'en est occupe a temps)
 * AFFECTE -> VALIDE (le benevole abandonne la mission)
 *
 * Les noms Java sont sans accents (plus sur en base et dans les URLs),
 * le libelle affiche garde les accents.
 */
public enum StatutDon {
    PROPOSE("Proposé", "info"),
    VALIDE("Validé", "ok"),
    REFUSE("Refusé", "ko"),
    AFFECTE("Affecté", "info"),
    RECUPERE("Récupéré", "info"),
    LIVRE("Livré", "ok"),
    CONFIRME("Confirmé", "ok"),
    LITIGE("Litige", "ko"),
    EXPIRE("Expiré", "neutre");

    private final String libelle;
    private final String couleur;

    StatutDon(String libelle, String couleur) {
        this.libelle = libelle;
        this.couleur = couleur;
    }

    public String getLibelle() { return libelle; }
    public String getCouleur() { return couleur; }

    /** Transitions autorisees : c'est la regle metier centrale du projet. */
    public Set<StatutDon> suivantsPossibles() {
        switch (this) {
            case PROPOSE:  return EnumSet.of(VALIDE, REFUSE, EXPIRE);
            case VALIDE:   return EnumSet.of(AFFECTE, EXPIRE);
            case AFFECTE:  return EnumSet.of(RECUPERE, VALIDE);
            case RECUPERE: return EnumSet.of(LIVRE);
            case LIVRE:    return EnumSet.of(CONFIRME, LITIGE);
            case LITIGE:   return EnumSet.of(CONFIRME);
            default:       return EnumSet.noneOf(StatutDon.class); // REFUSE, CONFIRME, EXPIRE : etats finaux
        }
    }

    public boolean peutPasserA(StatutDon cible) {
        return suivantsPossibles().contains(cible);
    }

    public boolean isFinal() {
        return suivantsPossibles().isEmpty();
    }
}

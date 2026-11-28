package tn.ghaith.stats.modele;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

import java.time.LocalDateTime;

/**
 * Vue en lecture seule de la table "don" (creee par l'application web).
 * @Immutable : Hibernate refuse toute modification de cette entite.
 * On ne mappe que les colonnes utiles aux statistiques.
 */
@Entity
@Immutable
@Table(name = "don")
public class DonLecture {

    @Id
    private Long id;

    private String titre;

    /** Stocke en texte par l'application web (PROPOSE, VALIDE, ..., CONFIRME). */
    private String statut;

    private String categorie;

    /** Gouvernorat (TUNIS, SFAX...) : colonne renommee dans l'application web. */
    private String gouvernorat;

    private LocalDateTime dateCreation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "association_id")
    private AssociationLecture association;

    public Long getId() { return id; }
    public String getTitre() { return titre; }
    public String getStatut() { return statut; }
    public String getCategorie() { return categorie; }
    public String getGouvernorat() { return gouvernorat; }
    public LocalDateTime getDateCreation() { return dateCreation; }
    public AssociationLecture getAssociation() { return association; }
}

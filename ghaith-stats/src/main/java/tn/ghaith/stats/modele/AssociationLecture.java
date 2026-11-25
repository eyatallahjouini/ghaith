package tn.ghaith.stats.modele;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

/** Vue en lecture seule de la table "association_partenaire". */
@Entity
@Immutable
@Table(name = "association_partenaire")
public class AssociationLecture {

    @Id
    private Long id;

    private String nom;

    private String ville;

    private boolean active;

    public Long getId() { return id; }
    public String getNom() { return nom; }
    public String getVille() { return ville; }
    public boolean isActive() { return active; }
}

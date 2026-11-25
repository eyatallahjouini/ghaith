package tn.ghaith.stats.modele;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

/** Vue en lecture seule de la table "utilisateur" (sans email ni mot de passe : inutiles ici). */
@Entity
@Immutable
@Table(name = "utilisateur")
public class UtilisateurLecture {

    @Id
    private Long id;

    private String nom;

    private String prenom;

    private String ville;

    public Long getId() { return id; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getVille() { return ville; }
}

package tn.ghaith.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Personne ou famille qui recoit un don. Pas de compte : elle accede a ses dons
 * grace a un lien secret qui contient un jeton aleatoire impossible a deviner.
 */
@Entity
@Table(name = "beneficiaire")
public class Beneficiaire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nom;

    @Column(length = 20)
    private String telephone;

    @Column(length = 200)
    private String adresse;

    @Column(nullable = false, length = 60)
    private String ville;

    /** Jeton du lien secret : /beneficiaire?t=... */
    @Column(nullable = false, unique = true, length = 64)
    private String token;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "association_id")
    private AssociationPartenaire association;

    @Column(nullable = false)
    private LocalDateTime dateCreation = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
    public String getVille() { return ville; }
    public void setVille(String ville) { this.ville = ville; }
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public AssociationPartenaire getAssociation() { return association; }
    public void setAssociation(AssociationPartenaire association) { this.association = association; }
    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }
}

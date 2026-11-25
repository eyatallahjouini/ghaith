package tn.ghaith.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/** Association qui recoit les dons et suit ses beneficiaires. */
@Entity
@Table(name = "association_partenaire")
public class AssociationPartenaire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 120)
    private String nom;

    @Column(nullable = false, length = 60)
    private String ville;

    @Column(length = 200)
    private String adresse;

    @Column(length = 20)
    private String telephone;

    @Column(length = 120)
    private String email;

    @Column(length = 500)
    private String description;

    @Column(nullable = false)
    private boolean active = true;

    @OneToMany(mappedBy = "association")
    @OrderBy("nom")
    private List<Beneficiaire> beneficiaires = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getVille() { return ville; }
    public void setVille(String ville) { this.ville = ville; }
    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public List<Beneficiaire> getBeneficiaires() { return beneficiaires; }
    public void setBeneficiaires(List<Beneficiaire> beneficiaires) { this.beneficiaires = beneficiaires; }
}

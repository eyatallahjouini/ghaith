package tn.ghaith.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Un compte de la plateforme. Un UTILISATEUR peut etre donateur ET transporteur
 * (il devient transporteur des qu'il declare un vehicule). L'ADMIN valide les dons.
 */
@Entity
@Table(name = "utilisateur")
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String nom;

    @Column(nullable = false, length = 60)
    private String prenom;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(length = 20)
    private String telephone;

    /** Zone de l'utilisateur : un benevole ne transporte que les dons de son gouvernorat. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Gouvernorat gouvernorat;

    /** Jamais le mot de passe en clair : hachage BCrypt avec sel (voir PasswordUtil). */
    @Column(name = "mot_de_passe", nullable = false, length = 200)
    private String motDePasse;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role = Role.UTILISATEUR;

    @Column(nullable = false)
    private boolean actif = true;

    /**
     * Transporteur suspendu : un beneficiaire a signale "Non recu" (LITIGE) sur une de ses livraisons.
     * Il ne peut plus accepter de mission tant que l'administrateur n'a pas resolu le litige.
     */
    @Column(nullable = false)
    private boolean suspendu = false;

    @Column(nullable = false)
    private LocalDateTime dateInscription = LocalDateTime.now();

    @OneToMany(mappedBy = "proprietaire")
    @OrderBy("id")
    private List<Vehicule> vehicules = new ArrayList<>();

    public Utilisateur() { }

    public String getNomComplet() { return prenom + " " + nom; }
    public boolean isAdmin() { return role == Role.ADMIN; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public Gouvernorat getGouvernorat() { return gouvernorat; }
    public void setGouvernorat(Gouvernorat gouvernorat) { this.gouvernorat = gouvernorat; }
    public boolean isSuspendu() { return suspendu; }
    public void setSuspendu(boolean suspendu) { this.suspendu = suspendu; }
    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }
    public LocalDateTime getDateInscription() { return dateInscription; }
    public void setDateInscription(LocalDateTime dateInscription) { this.dateInscription = dateInscription; }
    public List<Vehicule> getVehicules() { return vehicules; }
    public void setVehicules(List<Vehicule> vehicules) { this.vehicules = vehicules; }
}

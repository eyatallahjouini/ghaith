package tn.ghaith.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Entite centrale : un don en nature declare par un donateur. */
@Entity
@Table(name = "don")
public class Don {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Verrou optimiste : Hibernate incremente ce numero a chaque modification.
     * Si deux personnes modifient le meme don en meme temps, la seconde ecriture
     * echoue (OptimisticLockException -> message "modifie entre-temps", code 409).
     */
    @Version
    private Long version;

    @Column(nullable = false, length = 120)
    private String titre;

    @Column(length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private CategorieDon categorie;

    /** Texte libre : "3 sacs", "1 armoire"... */
    @Column(length = 60)
    private String quantite;

    /** Poids estime en kg (obligatoire) : compare a la capacite du vehicule du benevole. */
    @Column(name = "poids_kg", nullable = false)
    private Integer poidsKg;

    @Column(nullable = false, length = 250)
    private String adresseRecuperation;

    /** Zone du don : seuls les benevoles du meme gouvernorat peuvent le transporter. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Gouvernorat gouvernorat;

    @Column(nullable = false, length = 20)
    private String telephoneContact;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutDon statut = StatutDon.PROPOSE;

    @Column(nullable = false)
    private LocalDateTime dateCreation = LocalDateTime.now();

    private LocalDateTime dateMaj;

    /** Le don n'est plus disponible apres cette date : il passe en EXPIRE s'il n'a pas ete pris en charge. */
    private LocalDate dateLimite;

    @Column(length = 500)
    private String motifRefus;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "donateur_id")
    private Utilisateur donateur;

    /** Association choisie par l'admin a la validation. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "association_id")
    private AssociationPartenaire association;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "beneficiaire_id")
    private Beneficiaire beneficiaire;

    @OneToMany(mappedBy = "don", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<Photo> photos = new ArrayList<>();

    @OneToMany(mappedBy = "don", cascade = CascadeType.REMOVE)
    @OrderBy("dateAcceptation DESC")
    private List<Mission> missions = new ArrayList<>();

    @OneToMany(mappedBy = "don", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("date")
    private List<Historique> historique = new ArrayList<>();

    /** Demandes recues pour ce don (supprimees avec lui). */
    @OneToMany(mappedBy = "don", cascade = CascadeType.REMOVE)
    private List<Demande> demandes = new ArrayList<>();

    /** Valide mais sans beneficiaire : les utilisateurs du gouvernorat peuvent le demander. */
    public boolean isOuvertAuxDemandes() {
        return statut == StatutDon.VALIDE && beneficiaire == null;
    }

    /** Valide et attribue a quelqu'un : un benevole peut le transporter. */
    public boolean isPretATransporter() {
        return statut == StatutDon.VALIDE && beneficiaire != null;
    }

    /** Vrai si cet utilisateur est la personne qui recoit le don. */
    public boolean estDestineA(Utilisateur u) {
        return beneficiaire != null && beneficiaire.getUtilisateur() != null
                && beneficiaire.getUtilisateur().getId().equals(u.getId());
    }

    public void ajouterPhoto(Photo p) {
        p.setDon(this);
        photos.add(p);
    }

    /** La mission en cours ou terminee (une mission annulee ne compte plus). */
    public Mission getMission() {
        for (Mission m : missions) {
            if (m.getStatut() != StatutMission.ANNULEE) return m;
        }
        return null;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public CategorieDon getCategorie() { return categorie; }
    public void setCategorie(CategorieDon categorie) { this.categorie = categorie; }
    public String getQuantite() { return quantite; }
    public void setQuantite(String quantite) { this.quantite = quantite; }
    public Integer getPoidsKg() { return poidsKg; }
    public void setPoidsKg(Integer poidsKg) { this.poidsKg = poidsKg; }
    public String getAdresseRecuperation() { return adresseRecuperation; }
    public void setAdresseRecuperation(String adresseRecuperation) { this.adresseRecuperation = adresseRecuperation; }
    public Gouvernorat getGouvernorat() { return gouvernorat; }
    public void setGouvernorat(Gouvernorat gouvernorat) { this.gouvernorat = gouvernorat; }
    public Long getVersion() { return version; }
    public String getTelephoneContact() { return telephoneContact; }
    public void setTelephoneContact(String telephoneContact) { this.telephoneContact = telephoneContact; }
    public StatutDon getStatut() { return statut; }
    public void setStatut(StatutDon statut) { this.statut = statut; }
    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }
    public LocalDateTime getDateMaj() { return dateMaj; }
    public void setDateMaj(LocalDateTime dateMaj) { this.dateMaj = dateMaj; }
    public LocalDate getDateLimite() { return dateLimite; }
    public void setDateLimite(LocalDate dateLimite) { this.dateLimite = dateLimite; }
    public String getMotifRefus() { return motifRefus; }
    public void setMotifRefus(String motifRefus) { this.motifRefus = motifRefus; }
    public Utilisateur getDonateur() { return donateur; }
    public void setDonateur(Utilisateur donateur) { this.donateur = donateur; }
    public AssociationPartenaire getAssociation() { return association; }
    public void setAssociation(AssociationPartenaire association) { this.association = association; }
    public Beneficiaire getBeneficiaire() { return beneficiaire; }
    public void setBeneficiaire(Beneficiaire beneficiaire) { this.beneficiaire = beneficiaire; }
    public List<Photo> getPhotos() { return photos; }
    public void setPhotos(List<Photo> photos) { this.photos = photos; }
    public List<Mission> getMissions() { return missions; }
    public void setMissions(List<Mission> missions) { this.missions = missions; }
    public List<Historique> getHistorique() { return historique; }
    public void setHistorique(List<Historique> historique) { this.historique = historique; }
}

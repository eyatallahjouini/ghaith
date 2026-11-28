package tn.ghaith.model;

import jakarta.persistence.*;

/** Vehicule declare par un utilisateur benevole : il peut alors accepter des missions. */
@Entity
@Table(name = "vehicule")
public class Vehicule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TypeVehicule type;

    @Column(length = 60)
    private String marque;

    /** Format tunisien normalise "123 TU 4567" (voir Validation.immatriculation), unique. */
    @Column(nullable = false, unique = true, length = 20)
    private String immatriculation;

    /** Charge maximale transportable, en kg. */
    @Column(name = "capacite_kg", nullable = false)
    private Integer capaciteKg;

    @Column(nullable = false)
    private boolean actif = true;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "proprietaire_id")
    private Utilisateur proprietaire;

    public String getLibelle() {
        return type.getLibelle() + (marque == null || marque.isBlank() ? "" : " " + marque)
                + " (" + immatriculation + ", " + capaciteKg + " kg max)";
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public TypeVehicule getType() { return type; }
    public void setType(TypeVehicule type) { this.type = type; }
    public String getMarque() { return marque; }
    public void setMarque(String marque) { this.marque = marque; }
    public String getImmatriculation() { return immatriculation; }
    public void setImmatriculation(String immatriculation) { this.immatriculation = immatriculation; }
    public Integer getCapaciteKg() { return capaciteKg; }
    public void setCapaciteKg(Integer capaciteKg) { this.capaciteKg = capaciteKg; }
    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }
    public Utilisateur getProprietaire() { return proprietaire; }
    public void setProprietaire(Utilisateur proprietaire) { this.proprietaire = proprietaire; }
}

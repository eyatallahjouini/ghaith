package tn.ghaith.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Transport d'un don par un benevole. Contient le QR code de livraison :
 * jeton a usage unique, avec une date d'expiration, et le code court a 6 chiffres equivalent.
 * Un don peut avoir plusieurs missions dans le temps (si un benevole abandonne),
 * mais une seule mission non annulee.
 */
@Entity
@Table(name = "mission")
public class Mission {

    /** Nombre de codes faux autorises. */
    public static final int ESSAIS_MAX = 5;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "don_id")
    private Don don;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "transporteur_id")
    private Utilisateur transporteur;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicule_id")
    private Vehicule vehicule;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutMission statut = StatutMission.EN_COURS;

    @Column(nullable = false)
    private LocalDateTime dateAcceptation = LocalDateTime.now();

    private LocalDateTime dateRecuperation;
    private LocalDateTime dateLivraison;
    private LocalDateTime dateConfirmation;

    /** Jeton du QR code de livraison (null tant que le don n'est pas recupere). */
    @Column(unique = true, length = 64)
    private String qrToken;

    /**
     * Code court a 6 chiffres, genere en meme temps que le QR code (meme expiration, meme usage unique).
     * Seul le beneficiaire les voit ; il les montre au benevole, qui scanne ou saisit le code.
     */
    @Column(length = 6)
    private String codeCourt;

    private LocalDateTime qrExpiration;

    @Column(nullable = false)
    private boolean qrUtilise = false;

    /** Nombre de codes faux saisis par le benevole (null = aucun). Remis a zero avec un nouveau code. */
    private Integer essaisCode;

    /** Trop de codes faux : seul l'administrateur peut generer un nouveau code. */
    public boolean isCodeBloque() {
        return getEssaisCode() >= ESSAIS_MAX;
    }

    public boolean isQrValide() {
        return qrToken != null && !qrUtilise && qrExpiration != null && qrExpiration.isAfter(LocalDateTime.now());
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Don getDon() { return don; }
    public void setDon(Don don) { this.don = don; }
    public Utilisateur getTransporteur() { return transporteur; }
    public void setTransporteur(Utilisateur transporteur) { this.transporteur = transporteur; }
    public Vehicule getVehicule() { return vehicule; }
    public void setVehicule(Vehicule vehicule) { this.vehicule = vehicule; }
    public StatutMission getStatut() { return statut; }
    public void setStatut(StatutMission statut) { this.statut = statut; }
    public LocalDateTime getDateAcceptation() { return dateAcceptation; }
    public void setDateAcceptation(LocalDateTime dateAcceptation) { this.dateAcceptation = dateAcceptation; }
    public LocalDateTime getDateRecuperation() { return dateRecuperation; }
    public void setDateRecuperation(LocalDateTime dateRecuperation) { this.dateRecuperation = dateRecuperation; }
    public LocalDateTime getDateLivraison() { return dateLivraison; }
    public void setDateLivraison(LocalDateTime dateLivraison) { this.dateLivraison = dateLivraison; }
    public LocalDateTime getDateConfirmation() { return dateConfirmation; }
    public void setDateConfirmation(LocalDateTime dateConfirmation) { this.dateConfirmation = dateConfirmation; }
    public String getQrToken() { return qrToken; }
    public void setQrToken(String qrToken) { this.qrToken = qrToken; }
    public String getCodeCourt() { return codeCourt; }
    public void setCodeCourt(String codeCourt) { this.codeCourt = codeCourt; }
    public LocalDateTime getQrExpiration() { return qrExpiration; }
    public void setQrExpiration(LocalDateTime qrExpiration) { this.qrExpiration = qrExpiration; }
    public int getEssaisCode() { return essaisCode == null ? 0 : essaisCode; }
    public void setEssaisCode(int essaisCode) { this.essaisCode = essaisCode; }
    public boolean isQrUtilise() { return qrUtilise; }
    public void setQrUtilise(boolean qrUtilise) { this.qrUtilise = qrUtilise; }
}

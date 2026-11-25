package tn.ghaith.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Trace de chaque changement de statut d'un don : qui, quand, de quoi vers quoi. */
@Entity
@Table(name = "historique")
public class Historique {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "don_id")
    private Don don;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private StatutDon ancienStatut;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutDon nouveauStatut;

    /** Utilisateur connecte qui a fait l'action (null si beneficiaire ou systeme). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "auteur_id")
    private Utilisateur auteur;

    /** Nom lisible de l'acteur : "Admin Ghaith", "Bénéficiaire", "Système"... */
    @Column(nullable = false, length = 120)
    private String acteur;

    @Column(length = 500)
    private String commentaire;

    @Column(name = "date_action", nullable = false)
    private LocalDateTime date = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Don getDon() { return don; }
    public void setDon(Don don) { this.don = don; }
    public StatutDon getAncienStatut() { return ancienStatut; }
    public void setAncienStatut(StatutDon ancienStatut) { this.ancienStatut = ancienStatut; }
    public StatutDon getNouveauStatut() { return nouveauStatut; }
    public void setNouveauStatut(StatutDon nouveauStatut) { this.nouveauStatut = nouveauStatut; }
    public Utilisateur getAuteur() { return auteur; }
    public void setAuteur(Utilisateur auteur) { this.auteur = auteur; }
    public String getActeur() { return acteur; }
    public void setActeur(String acteur) { this.acteur = acteur; }
    public String getCommentaire() { return commentaire; }
    public void setCommentaire(String commentaire) { this.commentaire = commentaire; }
    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }
}

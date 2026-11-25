package tn.ghaith.stats.modele;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

import java.time.LocalDateTime;

/** Vue en lecture seule de la table "mission". */
@Entity
@Immutable
@Table(name = "mission")
public class MissionLecture {

    @Id
    private Long id;

    private String statut;

    private LocalDateTime dateAcceptation;

    private LocalDateTime dateConfirmation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "don_id")
    private DonLecture don;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transporteur_id")
    private UtilisateurLecture transporteur;

    public Long getId() { return id; }
    public String getStatut() { return statut; }
    public LocalDateTime getDateAcceptation() { return dateAcceptation; }
    public LocalDateTime getDateConfirmation() { return dateConfirmation; }
    public DonLecture getDon() { return don; }
    public UtilisateurLecture getTransporteur() { return transporteur; }
}

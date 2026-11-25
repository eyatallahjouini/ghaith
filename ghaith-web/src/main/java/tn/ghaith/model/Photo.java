package tn.ghaith.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/** Image stockee en base (colonne bytea) : la base contient tout, pratique pour la demo. */
@Entity
@Table(name = "photo")
public class Photo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TypePhoto type;

    @Column(length = 150)
    private String nomFichier;

    @Column(nullable = false, length = 60)
    private String contentType;

    @Basic(fetch = FetchType.LAZY)
    @Column(nullable = false)
    private byte[] donnees;

    @Column(nullable = false)
    private LocalDateTime dateAjout = LocalDateTime.now();

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "don_id")
    private Don don;

    public Photo() { }

    public Photo(TypePhoto type, String nomFichier, String contentType, byte[] donnees) {
        this.type = type;
        this.nomFichier = nomFichier;
        this.contentType = contentType;
        this.donnees = donnees;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public TypePhoto getType() { return type; }
    public void setType(TypePhoto type) { this.type = type; }
    public String getNomFichier() { return nomFichier; }
    public void setNomFichier(String nomFichier) { this.nomFichier = nomFichier; }
    public String getContentType() { return contentType; }
    public void setContentType(String contentType) { this.contentType = contentType; }
    public byte[] getDonnees() { return donnees; }
    public void setDonnees(byte[] donnees) { this.donnees = donnees; }
    public LocalDateTime getDateAjout() { return dateAjout; }
    public void setDateAjout(LocalDateTime dateAjout) { this.dateAjout = dateAjout; }
    public Don getDon() { return don; }
    public void setDon(Don don) { this.don = don; }
}

package tn.ghaith.web.api;

import com.fasterxml.jackson.annotation.JsonInclude;
import tn.ghaith.model.Don;
import tn.ghaith.model.Mission;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Representation JSON d'un don (objet de transfert, "DTO"), en sortie ET en entree (POST / PUT).
 * On n'envoie jamais l'entite JPA directement : on choisit les champs exposes
 * et on evite les boucles infinies (don -> mission -> don -> ...).
 * Jackson (via Jersey) convertit automatiquement cet objet en JSON et inversement.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DonDto {

    public Long id;
    public String titre;
    public String description;
    public String categorie;
    public String quantite;
    /** Poids en kg (obligatoire a la creation). */
    public Integer poidsKg;
    public String adresseRecuperation;
    /** Gouvernorat : TUNIS, SFAX, SOUSSE... (le libelle "Ben Arous" est aussi accepte en entree). */
    public String gouvernorat;
    public String gouvernoratLibelle;
    public String telephoneContact;
    public String statut;
    public String statutLibelle;
    public LocalDateTime dateCreation;
    public LocalDateTime dateMaj;
    public LocalDate dateLimite;
    public String motifRefus;
    public Ref donateur;
    public Ref association;
    public Ref beneficiaire;
    public Ref transporteur;
    public Integer nbPhotos;

    /** Petite reference {id, nom} vers une entite liee. */
    public static class Ref {
        public Long id;
        public String nom;

        public Ref() { }

        public Ref(Long id, String nom) {
            this.id = id;
            this.nom = nom;
        }
    }

    public static DonDto de(Don d) {
        DonDto dto = new DonDto();
        dto.id = d.getId();
        dto.titre = d.getTitre();
        dto.description = d.getDescription();
        dto.categorie = d.getCategorie().name();
        dto.quantite = d.getQuantite();
        dto.poidsKg = d.getPoidsKg();
        dto.adresseRecuperation = d.getAdresseRecuperation();
        dto.gouvernorat = d.getGouvernorat().name();
        dto.gouvernoratLibelle = d.getGouvernorat().getLibelle();
        dto.telephoneContact = d.getTelephoneContact();
        dto.statut = d.getStatut().name();
        dto.statutLibelle = d.getStatut().getLibelle();
        dto.dateCreation = d.getDateCreation();
        dto.dateMaj = d.getDateMaj();
        dto.dateLimite = d.getDateLimite();
        dto.motifRefus = d.getMotifRefus();
        dto.donateur = new Ref(d.getDonateur().getId(), d.getDonateur().getNomComplet());
        if (d.getAssociation() != null) dto.association = new Ref(d.getAssociation().getId(), d.getAssociation().getNom());
        if (d.getBeneficiaire() != null) dto.beneficiaire = new Ref(d.getBeneficiaire().getId(), d.getBeneficiaire().getNom());
        Mission m = d.getMission();
        if (m != null) dto.transporteur = new Ref(m.getTransporteur().getId(), m.getTransporteur().getNomComplet());
        dto.nbPhotos = d.getPhotos().size();
        return dto;
    }
}

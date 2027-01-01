package tn.ghaith.dao;

import jakarta.persistence.TypedQuery;
import tn.ghaith.model.CategorieDon;
import tn.ghaith.model.Don;
import tn.ghaith.model.Gouvernorat;
import tn.ghaith.model.StatutDon;
import tn.ghaith.model.Utilisateur;

import java.time.LocalDate;
import java.util.*;

/**
 * Requetes JPQL sur les dons. Toutes les valeurs passent par des parametres nommes (:param),
 * jamais par concatenation : c'est ce qui protege contre l'injection SQL.
 */
public class DonDao extends GenericDao<Don> {

    public DonDao() {
        super(Don.class);
    }

    /** Requete parametree n°1 : les dons d'un statut donne. */
    public List<Don> parStatut(StatutDon statut) {
        return em().createQuery(
                "SELECT d FROM Don d WHERE d.statut = :statut ORDER BY d.dateCreation DESC", Don.class)
            .setParameter("statut", statut)
            .getResultList();
    }

    /** Requete parametree n°2 : les dons declares par un donateur. */
    public List<Don> parDonateur(Long donateurId) {
        return em().createQuery(
                "SELECT d FROM Don d WHERE d.donateur.id = :id ORDER BY d.dateCreation DESC", Don.class)
            .setParameter("id", donateurId)
            .getResultList();
    }

    /**
     * Requete parametree n°3, AVEC JOINTURE : les dons recus par une association
     * (JOIN sur l'association, filtre sur une liste de statuts).
     */
    public List<Don> parAssociation(Long associationId, Collection<StatutDon> statuts) {
        return em().createQuery(
                "SELECT d FROM Don d JOIN d.association a " +
                "WHERE a.id = :assoc AND d.statut IN :statuts ORDER BY d.dateMaj DESC", Don.class)
            .setParameter("assoc", associationId)
            .setParameter("statuts", statuts)
            .getResultList();
    }

    /** Jointure : les dons destines a un beneficiaire, retrouve par le jeton de son lien secret. */
    public List<Don> parTokenBeneficiaire(String token) {
        return em().createQuery(
                "SELECT d FROM Don d JOIN d.beneficiaire b WHERE b.token = :token ORDER BY d.dateCreation DESC", Don.class)
            .setParameter("token", token)
            .getResultList();
    }

    /**
     * Les dons valides et attribues a un beneficiaire qu'un benevole peut transporter : pas les siens,
     * et UNIQUEMENT ceux de son gouvernorat (regle de zone, appliquee ici dans la requete
     * et revérifiee dans DonService.accepterMission).
     */
    public List<Don> disponiblesPour(Long utilisateurId, Gouvernorat gouvernorat) {
        return em().createQuery(
                "SELECT d FROM Don d JOIN FETCH d.association a JOIN d.beneficiaire b " +
                "WHERE d.statut = :statut AND d.donateur.id <> :moi AND d.gouvernorat = :gouvernorat " +
                "AND (b.utilisateur.id IS NULL OR b.utilisateur.id <> :moi) " +
                "ORDER BY d.dateLimite ASC NULLS LAST, d.dateCreation ASC", Don.class)
            .setParameter("statut", StatutDon.VALIDE)
            .setParameter("moi", utilisateurId)
            .setParameter("gouvernorat", gouvernorat)
            .getResultList();
    }

    /**
     * Les dons encore sans beneficiaire, dans toute la Tunisie (filtre = null) ou dans un gouvernorat.
     * Ceux du gouvernorat de l'utilisateur viennent en premier : ce sont les seuls qu'il peut demander.
     */
    public List<Don> aDemander(Utilisateur moi, Gouvernorat filtre) {
        TypedQuery<Don> requete = em().createQuery(
                "SELECT d FROM Don d WHERE d.statut = :statut AND d.beneficiaire IS NULL " +
                "AND d.donateur.id <> :moi " + (filtre == null ? "" : "AND d.gouvernorat = :filtre ") +
                "AND NOT EXISTS (SELECT x FROM Demande x WHERE x.don = d AND x.demandeur.id = :moi) " +
                "ORDER BY CASE WHEN d.gouvernorat = :chezMoi THEN 0 ELSE 1 END, d.dateCreation DESC", Don.class)
            .setParameter("statut", StatutDon.VALIDE)
            .setParameter("moi", moi.getId())
            .setParameter("chezMoi", moi.getGouvernorat());
        if (filtre != null) requete.setParameter("filtre", filtre);
        return requete.getResultList();
    }

    /** Jointure : les dons attribues a la personne qui a ce compte. */
    public List<Don> destinesA(Long utilisateurId) {
        return em().createQuery(
                "SELECT d FROM Don d JOIN d.beneficiaire b WHERE b.utilisateur.id = :id ORDER BY d.dateMaj DESC", Don.class)
            .setParameter("id", utilisateurId)
            .getResultList();
    }

    /** Recherche multi-criteres de l'administrateur (chaque critere est optionnel). */
    public List<Don> rechercher(StatutDon statut, CategorieDon categorie, Gouvernorat gouvernorat, String motCle) {
        StringBuilder jpql = new StringBuilder("SELECT d FROM Don d JOIN FETCH d.donateur u WHERE 1 = 1");
        Map<String, Object> params = new HashMap<>();
        if (statut != null) { jpql.append(" AND d.statut = :statut"); params.put("statut", statut); }
        if (categorie != null) { jpql.append(" AND d.categorie = :categorie"); params.put("categorie", categorie); }
        if (gouvernorat != null) { jpql.append(" AND d.gouvernorat = :gouvernorat"); params.put("gouvernorat", gouvernorat); }
        if (motCle != null && !motCle.isBlank()) {
            jpql.append(" AND (LOWER(d.titre) LIKE :mot OR LOWER(d.description) LIKE :mot OR LOWER(u.nom) LIKE :mot)");
            params.put("mot", "%" + motCle.trim().toLowerCase() + "%");
        }
        jpql.append(" ORDER BY d.dateCreation DESC");
        TypedQuery<Don> q = em().createQuery(jpql.toString(), Don.class);
        params.forEach(q::setParameter);
        return q.getResultList();
    }

    /** Dons encore en attente dont la date limite est depassee. */
    public List<Don> aExpirer(LocalDate aujourdhui) {
        return em().createQuery(
                "SELECT d FROM Don d WHERE d.statut IN :statuts AND d.dateLimite < :jour", Don.class)
            .setParameter("statuts", EnumSet.of(StatutDon.PROPOSE, StatutDon.VALIDE))
            .setParameter("jour", aujourdhui)
            .getResultList();
    }

    /** Nombre de dons par statut (tableau de bord admin). */
    public Map<StatutDon, Long> compterParStatut() {
        Map<StatutDon, Long> resultat = new EnumMap<>(StatutDon.class);
        for (StatutDon s : StatutDon.values()) resultat.put(s, 0L);
        List<Object[]> lignes = em().createQuery(
                "SELECT d.statut, COUNT(d) FROM Don d GROUP BY d.statut", Object[].class)
            .getResultList();
        for (Object[] l : lignes) resultat.put((StatutDon) l[0], (Long) l[1]);
        return resultat;
    }

    /** Pour l'API REST : liste filtrable par statut et par gouvernorat. */
    public List<Don> lister(StatutDon statut, Gouvernorat gouvernorat) {
        return rechercher(statut, null, gouvernorat, null);
    }
}

package tn.ghaith.dao;

import tn.ghaith.model.AssociationPartenaire;
import tn.ghaith.model.Beneficiaire;

import java.util.List;
import java.util.Optional;

public class BeneficiaireDao extends GenericDao<Beneficiaire> {

    public BeneficiaireDao() {
        super(Beneficiaire.class);
    }

    public Optional<Beneficiaire> parToken(String token) {
        if (token == null || token.isBlank()) return Optional.empty();
        return em().createQuery("SELECT b FROM Beneficiaire b JOIN FETCH b.association WHERE b.token = :token",
                Beneficiaire.class)
            .setParameter("token", token)
            .getResultStream()
            .findFirst();
    }

    /** La fiche beneficiaire d'un compte dans une association. */
    public Optional<Beneficiaire> parCompte(Long utilisateurId, Long associationId) {
        return em().createQuery("SELECT b FROM Beneficiaire b WHERE b.utilisateur.id = :compte AND b.association.id = :assoc",
                Beneficiaire.class)
            .setParameter("compte", utilisateurId)
            .setParameter("assoc", associationId)
            .getResultStream()
            .findFirst();
    }

    /** La fiche qui represente l'association elle-meme (meme nom, sans compte), quand c'est elle qui recoit le don. */
    public Optional<Beneficiaire> associationElleMeme(AssociationPartenaire association) {
        return em().createQuery("SELECT b FROM Beneficiaire b WHERE b.association.id = :assoc AND b.nom = :nom "
                + "AND b.utilisateur IS NULL", Beneficiaire.class)
            .setParameter("assoc", association.getId())
            .setParameter("nom", association.getNom())
            .getResultStream()
            .findFirst();
    }

    public List<Beneficiaire> tousAvecAssociation() {
        return em().createQuery(
                "SELECT b FROM Beneficiaire b JOIN FETCH b.association a ORDER BY a.nom, b.nom", Beneficiaire.class)
            .getResultList();
    }
}

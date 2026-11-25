package tn.ghaith.dao;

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

    public List<Beneficiaire> tousAvecAssociation() {
        return em().createQuery(
                "SELECT b FROM Beneficiaire b JOIN FETCH b.association a ORDER BY a.nom, b.nom", Beneficiaire.class)
            .getResultList();
    }
}

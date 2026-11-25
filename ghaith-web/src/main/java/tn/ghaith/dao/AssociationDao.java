package tn.ghaith.dao;

import tn.ghaith.model.AssociationPartenaire;

import java.util.List;

public class AssociationDao extends GenericDao<AssociationPartenaire> {

    public AssociationDao() {
        super(AssociationPartenaire.class);
    }

    public List<AssociationPartenaire> actives() {
        return em().createQuery(
                "SELECT a FROM AssociationPartenaire a WHERE a.active = true ORDER BY a.ville, a.nom",
                AssociationPartenaire.class)
            .getResultList();
    }

    public List<AssociationPartenaire> toutesTriees() {
        return em().createQuery("SELECT a FROM AssociationPartenaire a ORDER BY a.nom", AssociationPartenaire.class)
            .getResultList();
    }
}

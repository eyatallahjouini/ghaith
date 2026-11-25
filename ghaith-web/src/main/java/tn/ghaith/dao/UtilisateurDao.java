package tn.ghaith.dao;

import tn.ghaith.model.Utilisateur;

import java.util.List;
import java.util.Optional;

public class UtilisateurDao extends GenericDao<Utilisateur> {

    public UtilisateurDao() {
        super(Utilisateur.class);
    }

    public Optional<Utilisateur> parEmail(String email) {
        if (email == null) return Optional.empty();
        return em().createQuery("SELECT u FROM Utilisateur u WHERE LOWER(u.email) = LOWER(:email)", Utilisateur.class)
            .setParameter("email", email.trim())
            .getResultStream()
            .findFirst();
    }

    public List<Utilisateur> tousTries() {
        return em().createQuery("SELECT u FROM Utilisateur u ORDER BY u.role, u.nom, u.prenom", Utilisateur.class)
            .getResultList();
    }

    public List<Utilisateur> admins() {
        return em().createQuery("SELECT u FROM Utilisateur u WHERE u.role = tn.ghaith.model.Role.ADMIN AND u.actif = true",
                Utilisateur.class)
            .getResultList();
    }
}

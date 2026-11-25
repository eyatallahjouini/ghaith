package tn.ghaith.web;

import tn.ghaith.model.Role;
import tn.ghaith.model.Utilisateur;

import java.io.Serializable;

/**
 * Ce qu'on garde en session apres la connexion : juste l'identite, pas l'entite JPA
 * (une entite detachee en session poserait des problemes de chargement paresseux).
 * L'entite complete est rechargee a chaque requete par AuthFilter (attribut "moi").
 */
public class UtilisateurSession implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Long id;
    private final String prenom;
    private final String nom;
    private final Role role;

    public UtilisateurSession(Utilisateur u) {
        this.id = u.getId();
        this.prenom = u.getPrenom();
        this.nom = u.getNom();
        this.role = u.getRole();
    }

    public Long getId() { return id; }
    public String getPrenom() { return prenom; }
    public String getNom() { return nom; }
    public Role getRole() { return role; }
    public boolean isAdmin() { return role == Role.ADMIN; }
}

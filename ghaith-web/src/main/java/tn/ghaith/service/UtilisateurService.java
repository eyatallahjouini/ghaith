package tn.ghaith.service;

import tn.ghaith.dao.JpaUtil;
import tn.ghaith.dao.UtilisateurDao;
import tn.ghaith.dao.VehiculeDao;
import tn.ghaith.model.Gouvernorat;
import tn.ghaith.model.Role;
import tn.ghaith.model.TypeVehicule;
import tn.ghaith.model.Utilisateur;
import tn.ghaith.model.Vehicule;

import java.util.Optional;

/** Comptes, connexion et vehicules. */
public class UtilisateurService {

    private final UtilisateurDao utilisateurDao = new UtilisateurDao();
    private final VehiculeDao vehiculeDao = new VehiculeDao();

    public Utilisateur inscrire(String nom, String prenom, String email, String telephone, String gouvernorat,
                                String motDePasse, String confirmation) {
        Utilisateur u = new Utilisateur();
        u.setNom(Validation.obligatoire(nom, "Nom", 60));
        u.setPrenom(Validation.obligatoire(prenom, "Prénom", 60));
        u.setEmail(Validation.email(email));
        u.setTelephone(Validation.telephone(telephone, "Téléphone"));
        u.setGouvernorat(Validation.gouvernorat(gouvernorat));
        verifierMotDePasse(motDePasse, confirmation);
        if (utilisateurDao.parEmail(u.getEmail()).isPresent()) {
            throw new MetierException("Un compte existe déjà avec cet email.", 409);
        }
        u.setMotDePasse(PasswordUtil.hacher(motDePasse));
        u.setRole(Role.UTILISATEUR); // on ne peut jamais s'inscrire comme admin
        return JpaUtil.tx(() -> utilisateurDao.ajouter(u));
    }

    /** Retourne l'utilisateur si email + mot de passe sont corrects et le compte actif. */
    public Optional<Utilisateur> authentifier(String email, String motDePasse) {
        return utilisateurDao.parEmail(email)
                .filter(Utilisateur::isActif)
                .filter(u -> PasswordUtil.verifier(motDePasse, u.getMotDePasse()));
    }

    public void modifierProfil(Utilisateur u, String telephone, String gouvernorat) {
        String tel = Validation.telephone(telephone, "Téléphone");
        Gouvernorat g = Validation.gouvernorat(gouvernorat);
        JpaUtil.tx(() -> {
            u.setTelephone(tel);
            u.setGouvernorat(g);
        });
    }

    public void changerMotDePasse(Utilisateur u, String actuel, String nouveau, String confirmation) {
        if (!PasswordUtil.verifier(actuel, u.getMotDePasse())) throw new MetierException("Mot de passe actuel incorrect.");
        verifierMotDePasse(nouveau, confirmation);
        JpaUtil.tx(() -> u.setMotDePasse(PasswordUtil.hacher(nouveau)));
    }

    /**
     * Declarer un vehicule (= devenir benevole). Regles : plaque au format tunisien et unique,
     * capacite en kg plausible pour le type (1 a 50 kg pour une moto, etc.).
     */
    public Vehicule ajouterVehicule(Utilisateur proprietaire, String type, String marque, String immatriculation,
                                    String capaciteKg) {
        Vehicule v = new Vehicule();
        v.setType(Validation.enumeration(TypeVehicule.class, type, "Type de véhicule"));
        v.setMarque(Validation.optionnel(marque, "Marque", 60));
        v.setImmatriculation(Validation.immatriculation(immatriculation));
        v.setCapaciteKg(Validation.entier(capaciteKg, "Capacité (kg) pour un(e) " + v.getType().getLibelle().toLowerCase(),
                1, v.getType().getCapaciteMax()));
        if (vehiculeDao.immatriculationExiste(v.getImmatriculation())) {
            throw new MetierException("Ce véhicule est déjà enregistré.", 409);
        }
        v.setProprietaire(proprietaire);
        return JpaUtil.tx(() -> {
            vehiculeDao.ajouter(v);
            proprietaire.getVehicules().add(v);
            return v;
        });
    }

    /** On desactive au lieu de supprimer : les anciennes missions gardent leur vehicule. */
    public void retirerVehicule(Utilisateur proprietaire, Long vehiculeId) {
        Vehicule v = vehiculeDao.trouver(vehiculeId).orElseThrow(() -> MetierException.introuvable("Véhicule"));
        if (!v.getProprietaire().getId().equals(proprietaire.getId())) throw MetierException.interdit("Ce véhicule n'est pas le vôtre.");
        JpaUtil.tx(() -> v.setActif(false));
    }

    public void changerActivation(Utilisateur admin, Long utilisateurId) {
        if (!admin.isAdmin()) throw MetierException.interdit("Action réservée à l'administrateur.");
        Utilisateur u = utilisateurDao.trouver(utilisateurId).orElseThrow(() -> MetierException.introuvable("Utilisateur"));
        if (u.getId().equals(admin.getId())) throw new MetierException("Vous ne pouvez pas désactiver votre propre compte.");
        JpaUtil.tx(() -> u.setActif(!u.isActif()));
    }

    private static void verifierMotDePasse(String mdp, String confirmation) {
        if (mdp == null || mdp.length() < 8) throw new MetierException("Le mot de passe doit contenir au moins 8 caractères.");
        if (!mdp.equals(confirmation)) throw new MetierException("Les deux mots de passe ne correspondent pas.");
    }
}

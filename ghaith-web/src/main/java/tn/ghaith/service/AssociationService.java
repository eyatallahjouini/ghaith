package tn.ghaith.service;

import tn.ghaith.dao.AssociationDao;
import tn.ghaith.dao.BeneficiaireDao;
import tn.ghaith.dao.JpaUtil;
import tn.ghaith.model.AssociationPartenaire;
import tn.ghaith.model.Beneficiaire;

/** Gestion des associations partenaires et de leurs beneficiaires (admin). */
public class AssociationService {

    private final AssociationDao associationDao = new AssociationDao();
    private final BeneficiaireDao beneficiaireDao = new BeneficiaireDao();

    public AssociationPartenaire enregistrer(Long id, String nom, String ville, String adresse, String telephone,
                                             String email, String description) {
        AssociationPartenaire a = id == null ? new AssociationPartenaire()
                : associationDao.trouver(id).orElseThrow(() -> MetierException.introuvable("Association"));
        String n = Validation.obligatoire(nom, "Nom", 120);
        String v = Validation.obligatoire(ville, "Ville", 60);
        String ad = Validation.optionnel(adresse, "Adresse", 200);
        String tel = telephone == null || telephone.isBlank() ? null : Validation.telephone(telephone, "Téléphone");
        String mail = email == null || email.isBlank() ? null : Validation.email(email);
        String desc = Validation.optionnel(description, "Description", 500);
        return JpaUtil.tx(() -> {
            a.setNom(n);
            a.setVille(v);
            a.setAdresse(ad);
            a.setTelephone(tel);
            a.setEmail(mail);
            a.setDescription(desc);
            if (a.getId() == null) associationDao.ajouter(a);
            return a;
        });
    }

    public void changerActivation(Long id) {
        AssociationPartenaire a = associationDao.trouver(id).orElseThrow(() -> MetierException.introuvable("Association"));
        JpaUtil.tx(() -> a.setActive(!a.isActive()));
    }

    /** Le jeton du lien secret est cree ici, une seule fois. */
    public Beneficiaire ajouterBeneficiaire(Long associationId, String nom, String telephone, String adresse, String ville) {
        AssociationPartenaire a = associationDao.trouver(associationId)
                .orElseThrow(() -> MetierException.introuvable("Association"));
        Beneficiaire b = new Beneficiaire();
        b.setNom(Validation.obligatoire(nom, "Nom du bénéficiaire", 120));
        b.setTelephone(telephone == null || telephone.isBlank() ? null : Validation.telephone(telephone, "Téléphone"));
        b.setAdresse(Validation.optionnel(adresse, "Adresse", 200));
        b.setVille(Validation.obligatoire(ville, "Ville", 60));
        b.setAssociation(a);
        b.setToken(TokenUtil.nouveau());
        return JpaUtil.tx(() -> beneficiaireDao.ajouter(b));
    }

    /**
     * Le don peut aller a l'association elle-meme (elle le distribue ensuite) : elle a alors sa propre fiche
     * beneficiaire, avec un lien secret ou elle trouve le code de livraison. La fiche est creee une seule fois.
     */
    public Beneficiaire associationCommeBeneficiaire(AssociationPartenaire a) {
        return beneficiaireDao.associationElleMeme(a).orElseGet(() ->
                ajouterBeneficiaire(a.getId(), a.getNom(), a.getTelephone(), a.getAdresse(), a.getVille()));
    }

    /** Si le lien a fuite, l'admin en genere un nouveau : l'ancien ne marche plus. */
    public void regenererLien(Long beneficiaireId) {
        Beneficiaire b = beneficiaireDao.trouver(beneficiaireId).orElseThrow(() -> MetierException.introuvable("Bénéficiaire"));
        JpaUtil.tx(() -> b.setToken(TokenUtil.nouveau()));
    }
}

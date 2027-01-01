package tn.ghaith.service;

import tn.ghaith.dao.BeneficiaireDao;
import tn.ghaith.dao.DemandeDao;
import tn.ghaith.dao.JpaUtil;
import tn.ghaith.model.*;

/**
 * Demandes de dons : un utilisateur demande un don, l'administrateur accepte ou refuse.
 * Accepter une demande fait du demandeur le beneficiaire du don.
 */
public class DemandeService {

    /** Une personne ne peut pas demander trop de dons a la fois. */
    public static final int MAX_DEMANDES_EN_ATTENTE = 3;

    private final DemandeDao demandeDao = new DemandeDao();
    private final BeneficiaireDao beneficiaireDao = new BeneficiaireDao();
    private final DonService donService = new DonService();
    private final NotificationService notifications = new NotificationService();

    public Demande demander(Utilisateur demandeur, Don don, String raison, String adresse) {
        if (demandeur.isAdmin()) throw MetierException.interdit("L'administrateur ne peut pas demander un don.");
        if (don.getDonateur().getId().equals(demandeur.getId())) {
            throw new MetierException("Vous ne pouvez pas demander votre propre don.");
        }
        if (!don.isOuvertAuxDemandes()) throw new MetierException("Ce don n'est plus disponible.", 409);
        if (don.getGouvernorat() != demandeur.getGouvernorat()) {
            throw MetierException.interdit("Vous ne pouvez demander que les dons de votre gouvernorat ("
                    + demandeur.getGouvernorat().getLibelle() + ").");
        }
        long enAttente = 0;
        for (Demande d : demandeDao.parDemandeur(demandeur.getId())) {
            if (d.getDon().getId().equals(don.getId())) throw new MetierException("Vous avez déjà demandé ce don.", 409);
            if (d.getStatut() == StatutDemande.EN_ATTENTE) enAttente++;
        }
        if (enAttente >= MAX_DEMANDES_EN_ATTENTE) {
            throw new MetierException("Vous avez déjà " + MAX_DEMANDES_EN_ATTENTE + " demandes en attente. Attendez une réponse.");
        }
        Demande demande = new Demande();
        demande.setDon(don);
        demande.setDemandeur(demandeur);
        demande.setRaison(Validation.obligatoire(raison, "Raison de la demande", 500));
        demande.setAdresse(Validation.obligatoire(adresse, "Adresse de livraison", 200));
        return JpaUtil.tx(() -> {
            demandeDao.ajouter(demande);
            notifications.notifierAdmins(demandeur.getNomComplet() + " demande le don « " + don.getTitre() + " ».",
                    "/dons/detail?id=" + don.getId());
            return demande;
        });
    }

    /** L'admin accepte apres verification avec l'association. Les autres demandes du meme don sont refusees. */
    public void accepter(Utilisateur admin, Demande demande) {
        exigerAdminEtAttente(admin, demande);
        Don don = demande.getDon();
        Utilisateur demandeur = demande.getDemandeur();
        JpaUtil.tx(() -> {
            demande.setStatut(StatutDemande.ACCEPTEE);
            Beneficiaire b = beneficiaireDao.parCompte(demandeur.getId(), don.getAssociation().getId()).orElse(null);
            if (b == null) {
                b = new Beneficiaire();
                b.setUtilisateur(demandeur);
                b.setAssociation(don.getAssociation());
                b.setToken(TokenUtil.nouveau());
            }
            b.setNom(demandeur.getNomComplet());
            b.setTelephone(demandeur.getTelephone());
            b.setAdresse(demande.getAdresse());
            b.setVille(demandeur.getGouvernorat().getLibelle());
            if (b.getId() == null) beneficiaireDao.ajouter(b);
            donService.attribuer(admin, don, b);
        });
    }

    public void refuser(Utilisateur admin, Demande demande, String motif) {
        exigerAdminEtAttente(admin, demande);
        String m = Validation.obligatoire(motif, "Motif du refus", 500);
        JpaUtil.tx(() -> {
            demande.setStatut(StatutDemande.REFUSEE);
            demande.setMotifRefus(m);
            notifications.notifier(demande.getDemandeur(),
                    "Votre demande pour « " + demande.getDon().getTitre() + " » n'a pas été retenue : " + m, "/demandes");
        });
    }

    private static void exigerAdminEtAttente(Utilisateur admin, Demande demande) {
        if (admin == null || !admin.isAdmin()) throw MetierException.interdit("Action réservée à l'administrateur.");
        if (demande.getStatut() != StatutDemande.EN_ATTENTE) {
            throw new MetierException("Cette demande a déjà été traitée.", 409);
        }
    }
}

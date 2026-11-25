package tn.ghaith.service;

import tn.ghaith.dao.*;
import tn.ghaith.model.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Toute la logique metier du cycle de vie d'un don.
 * Les servlets et l'API REST appellent ce service : les regles ne sont ecrites qu'a un seul endroit.
 * Chaque methode publique s'execute dans une transaction (JpaUtil.tx).
 */
public class DonService {

    /** Duree de validite du QR code de livraison. */
    public static final int QR_VALIDITE_HEURES = 48;
    /** Un benevole ne peut pas bloquer trop de dons a la fois. */
    public static final int MAX_MISSIONS_EN_COURS = 3;
    /** Sans date limite saisie, un don reste disponible 30 jours. */
    public static final int DUREE_DISPONIBILITE_JOURS = 30;

    private final DonDao donDao = new DonDao();
    private final MissionDao missionDao = new MissionDao();
    private final NotificationService notifications = new NotificationService();

    // ------------------------------------------------------------------ Donateur

    /** Le donateur declare un nouveau don (statut PROPOSE). */
    public Don declarer(Utilisateur donateur, Don don, List<Photo> photos) {
        verifierChamps(don);
        if (don.getDateLimite() == null) {
            don.setDateLimite(LocalDate.now().plusDays(DUREE_DISPONIBILITE_JOURS));
        } else if (don.getDateLimite().isBefore(LocalDate.now())) {
            throw new MetierException("La date limite de disponibilité est déjà passée.");
        }
        return JpaUtil.tx(() -> {
            don.setDonateur(donateur);
            don.setStatut(StatutDon.PROPOSE);
            don.setDateCreation(LocalDateTime.now());
            don.setDateMaj(LocalDateTime.now());
            if (photos != null) photos.forEach(don::ajouterPhoto);
            donDao.ajouter(don);
            tracer(don, null, StatutDon.PROPOSE, donateur, donateur.getNomComplet(), "Don déclaré");
            notifications.notifierAdmins("Nouveau don à valider : « " + don.getTitre() + " » (" + don.getVille() + ")",
                    "/admin/dons?statut=PROPOSE");
            return don;
        });
    }

    /** Modification par le donateur, seulement tant que l'admin n'a pas traite le don. */
    public Don modifier(Utilisateur auteur, Don don, Don nouvellesValeurs) {
        if (!auteur.isAdmin() && !don.getDonateur().getId().equals(auteur.getId())) {
            throw MetierException.interdit("Vous ne pouvez modifier que vos propres dons.");
        }
        if (!auteur.isAdmin() && don.getStatut() != StatutDon.PROPOSE) {
            throw new MetierException("Un don ne peut plus être modifié après sa validation.", 409);
        }
        verifierChamps(nouvellesValeurs);
        return JpaUtil.tx(() -> {
            don.setTitre(nouvellesValeurs.getTitre());
            don.setDescription(nouvellesValeurs.getDescription());
            don.setCategorie(nouvellesValeurs.getCategorie());
            don.setQuantite(nouvellesValeurs.getQuantite());
            don.setVehiculeMinimum(nouvellesValeurs.getVehiculeMinimum());
            don.setAdresseRecuperation(nouvellesValeurs.getAdresseRecuperation());
            don.setVille(nouvellesValeurs.getVille());
            don.setTelephoneContact(nouvellesValeurs.getTelephoneContact());
            if (nouvellesValeurs.getDateLimite() != null) don.setDateLimite(nouvellesValeurs.getDateLimite());
            don.setDateMaj(LocalDateTime.now());
            return don;
        });
    }

    /** Suppression : le donateur tant que rien n'est engage, l'admin sauf pendant un transport. */
    public void supprimer(Utilisateur auteur, Don don) {
        boolean proprietaire = don.getDonateur().getId().equals(auteur.getId());
        if (!auteur.isAdmin() && !proprietaire) {
            throw MetierException.interdit("Vous ne pouvez supprimer que vos propres dons.");
        }
        StatutDon s = don.getStatut();
        boolean enTransport = s == StatutDon.AFFECTE || s == StatutDon.RECUPERE || s == StatutDon.LIVRE || s == StatutDon.LITIGE;
        if (enTransport) {
            throw new MetierException("Ce don est en cours de transport : il ne peut pas être supprimé.", 409);
        }
        if (!auteur.isAdmin() && s != StatutDon.PROPOSE && s != StatutDon.REFUSE && s != StatutDon.EXPIRE) {
            throw new MetierException("Ce don a déjà été validé : contactez l'administrateur pour le retirer.", 409);
        }
        JpaUtil.tx(() -> donDao.supprimer(don));
    }

    // ------------------------------------------------------------------ Administrateur

    /** L'admin valide le don et choisit l'association (et eventuellement le beneficiaire). */
    public void valider(Utilisateur admin, Don don, AssociationPartenaire association, Beneficiaire beneficiaire) {
        exigerAdmin(admin);
        if (association == null || !association.isActive()) {
            throw new MetierException("Choisissez une association partenaire active.");
        }
        if (beneficiaire != null && !beneficiaire.getAssociation().getId().equals(association.getId())) {
            throw new MetierException("Ce bénéficiaire n'est pas suivi par l'association choisie.");
        }
        JpaUtil.tx(() -> {
            don.setAssociation(association);
            don.setBeneficiaire(beneficiaire);
            changerStatut(don, StatutDon.VALIDE, admin, admin.getNomComplet(),
                    "Validé pour " + association.getNom());
            notifications.notifier(don.getDonateur(),
                    "Votre don « " + don.getTitre() + " » a été validé. Il attend maintenant un bénévole.",
                    "/dons/detail?id=" + don.getId());
        });
    }

    public void refuser(Utilisateur admin, Don don, String motif) {
        exigerAdmin(admin);
        String m = Validation.obligatoire(motif, "Motif du refus", 500);
        JpaUtil.tx(() -> {
            don.setMotifRefus(m);
            changerStatut(don, StatutDon.REFUSE, admin, admin.getNomComplet(), m);
            notifications.notifier(don.getDonateur(),
                    "Votre don « " + don.getTitre() + " » a été refusé : " + m,
                    "/dons/detail?id=" + don.getId());
        });
    }

    /** Le litige est examine par l'admin, qui le clot. */
    public void resoudreLitige(Utilisateur admin, Don don, String commentaire) {
        exigerAdmin(admin);
        String c = Validation.obligatoire(commentaire, "Décision", 500);
        JpaUtil.tx(() -> {
            changerStatut(don, StatutDon.CONFIRME, admin, admin.getNomComplet(), "Litige résolu : " + c);
            Mission m = don.getMission();
            if (m != null) {
                m.setStatut(StatutMission.TERMINEE);
                m.setDateConfirmation(LocalDateTime.now());
                notifications.notifier(m.getTransporteur(), "Le litige sur « " + don.getTitre() + " » est clos : " + c,
                        "/missions/detail?id=" + m.getId());
            }
            notifications.notifier(don.getDonateur(), "Le litige sur votre don « " + don.getTitre() + " » est clos.",
                    "/dons/detail?id=" + don.getId());
        });
    }

    // ------------------------------------------------------------------ Benevole transporteur

    public Mission accepterMission(Utilisateur transporteur, Don don, Vehicule vehicule) {
        if (don.getStatut() != StatutDon.VALIDE) {
            throw new MetierException("Ce don n'est plus disponible (statut : " + don.getStatut().getLibelle() + ").", 409);
        }
        if (don.getDonateur().getId().equals(transporteur.getId())) {
            throw new MetierException("Vous ne pouvez pas transporter votre propre don.");
        }
        if (vehicule == null || !vehicule.isActif() || !vehicule.getProprietaire().getId().equals(transporteur.getId())) {
            throw new MetierException("Choisissez un de vos véhicules actifs.");
        }
        if (!vehicule.getType().peutTransporter(don.getVehiculeMinimum())) {
            throw new MetierException("Ce don demande au minimum : " + don.getVehiculeMinimum().getLibelle()
                    + ". Votre " + vehicule.getType().getLibelle().toLowerCase() + " ne suffit pas.");
        }
        long enCours = missionDao.parTransporteur(transporteur.getId()).stream()
                .filter(m -> m.getStatut() == StatutMission.EN_COURS).count();
        if (enCours >= MAX_MISSIONS_EN_COURS) {
            throw new MetierException("Vous avez déjà " + MAX_MISSIONS_EN_COURS + " missions en cours. Terminez-en une d'abord.");
        }
        return JpaUtil.tx(() -> {
            Mission m = new Mission();
            m.setDon(don);
            m.setTransporteur(transporteur);
            m.setVehicule(vehicule);
            missionDao.ajouter(m);
            don.getMissions().add(0, m);
            changerStatut(don, StatutDon.AFFECTE, transporteur, transporteur.getNomComplet(),
                    "Mission acceptée avec " + vehicule.getLibelle());
            notifications.notifier(don.getDonateur(),
                    transporteur.getNomComplet() + " va récupérer votre don « " + don.getTitre() + " ». Tél : "
                            + nonNul(transporteur.getTelephone()),
                    "/dons/detail?id=" + don.getId());
            return m;
        });
    }

    public void abandonnerMission(Utilisateur transporteur, Mission mission, String raison) {
        exigerTransporteur(transporteur, mission);
        Don don = mission.getDon();
        if (don.getStatut() != StatutDon.AFFECTE) {
            throw new MetierException("Le don a déjà été récupéré : la mission ne peut plus être abandonnée.", 409);
        }
        JpaUtil.tx(() -> {
            mission.setStatut(StatutMission.ANNULEE);
            changerStatut(don, StatutDon.VALIDE, transporteur, transporteur.getNomComplet(),
                    "Mission abandonnée" + (raison == null || raison.isBlank() ? "" : " : " + raison.trim()));
            notifications.notifier(don.getDonateur(),
                    "Le bénévole a abandonné le transport de « " + don.getTitre() + " ». Le don redevient disponible.",
                    "/dons/detail?id=" + don.getId());
        });
    }

    /** Le benevole a recupere le don chez le donateur : photo obligatoire, generation du QR code. */
    public void confirmerRecuperation(Utilisateur transporteur, Mission mission, Photo preuve) {
        exigerTransporteur(transporteur, mission);
        if (preuve == null) throw new MetierException("Ajoutez une photo du don au moment de la récupération.");
        Don don = mission.getDon();
        JpaUtil.tx(() -> {
            preuve.setType(TypePhoto.RECUPERATION);
            don.ajouterPhoto(preuve);
            mission.setDateRecuperation(LocalDateTime.now());
            genererQr(mission);
            changerStatut(don, StatutDon.RECUPERE, transporteur, transporteur.getNomComplet(), "Don récupéré chez le donateur");
            notifications.notifier(don.getDonateur(), "Votre don « " + don.getTitre() + " » a été récupéré. Merci !",
                    "/dons/detail?id=" + don.getId());
        });
    }

    /** Le benevole a depose le don : photo obligatoire. Le beneficiaire doit ensuite scanner le QR code. */
    public void confirmerLivraison(Utilisateur transporteur, Mission mission, Photo preuve) {
        exigerTransporteur(transporteur, mission);
        if (preuve == null) throw new MetierException("Ajoutez une photo de la livraison.");
        Don don = mission.getDon();
        JpaUtil.tx(() -> {
            preuve.setType(TypePhoto.LIVRAISON);
            don.ajouterPhoto(preuve);
            mission.setDateLivraison(LocalDateTime.now());
            if (!mission.isQrValide()) genererQr(mission);
            changerStatut(don, StatutDon.LIVRE, transporteur, transporteur.getNomComplet(),
                    "Livré, en attente de la confirmation du bénéficiaire");
            notifications.notifierAdmins("Don « " + don.getTitre() + " » livré, en attente de confirmation.",
                    "/admin/dons?statut=LIVRE");
        });
    }

    /** Nouveau QR code si l'ancien a expire (le jeton precedent devient inutilisable). */
    public void regenererQr(Utilisateur transporteur, Mission mission) {
        exigerTransporteur(transporteur, mission);
        StatutDon s = mission.getDon().getStatut();
        if (s != StatutDon.RECUPERE && s != StatutDon.LIVRE) {
            throw new MetierException("Le QR code n'est utile qu'entre la récupération et la confirmation.", 409);
        }
        JpaUtil.tx(() -> genererQr(mission));
    }

    // ------------------------------------------------------------------ Beneficiaire (sans compte)

    /**
     * Le beneficiaire a scanne le QR code : il confirme la reception, ou signale un probleme.
     * Le jeton est a usage unique et expire : on verifie les deux.
     */
    public Don confirmerParQr(String qrToken, boolean recu, String commentaire) {
        Mission mission = missionDao.parQrToken(qrToken)
                .orElseThrow(() -> new MetierException("QR code inconnu.", 404));
        if (mission.isQrUtilise()) throw new MetierException("Ce QR code a déjà été utilisé.", 410);
        if (!mission.isQrValide()) throw new MetierException("Ce QR code a expiré. Demandez au bénévole d'en générer un nouveau.", 410);
        Don don = mission.getDon();
        if (don.getStatut() != StatutDon.LIVRE) {
            throw new MetierException("Le bénévole doit d'abord enregistrer la livraison (photo) avant votre confirmation.", 409);
        }
        String acteur = don.getBeneficiaire() != null ? "Bénéficiaire : " + don.getBeneficiaire().getNom() : "Bénéficiaire";
        return JpaUtil.tx(() -> {
            mission.setQrUtilise(true);
            if (recu) {
                mission.setStatut(StatutMission.TERMINEE);
                mission.setDateConfirmation(LocalDateTime.now());
                changerStatut(don, StatutDon.CONFIRME, null, acteur,
                        commentaire == null || commentaire.isBlank() ? "Réception confirmée par QR code" : commentaire.trim());
                notifications.notifier(don.getDonateur(), "Votre don « " + don.getTitre() + " » est bien arrivé. Merci pour votre générosité !",
                        "/dons/detail?id=" + don.getId());
                notifications.notifier(mission.getTransporteur(), "Livraison de « " + don.getTitre() + " » confirmée. Bravo !",
                        "/missions/detail?id=" + mission.getId());
            } else {
                String motif = Validation.obligatoire(commentaire, "Description du problème", 500);
                changerStatut(don, StatutDon.LITIGE, null, acteur, motif);
                notifications.notifierAdmins("Litige signalé sur « " + don.getTitre() + " » : " + motif,
                        "/dons/detail?id=" + don.getId());
            }
            return don;
        });
    }

    /** Depuis son lien secret, le beneficiaire peut signaler un probleme sur un don livre. */
    public void signalerLitige(Beneficiaire beneficiaire, Don don, String description) {
        if (don.getBeneficiaire() == null || !don.getBeneficiaire().getId().equals(beneficiaire.getId())) {
            throw MetierException.interdit("Ce don ne vous est pas destiné.");
        }
        if (don.getStatut() != StatutDon.LIVRE) {
            throw new MetierException("On ne peut signaler un problème que sur un don marqué « Livré ».", 409);
        }
        String d = Validation.obligatoire(description, "Description du problème", 500);
        JpaUtil.tx(() -> {
            Mission m = don.getMission();
            if (m != null) m.setQrUtilise(true); // le QR ne doit plus permettre de confirmer
            changerStatut(don, StatutDon.LITIGE, null, "Bénéficiaire : " + beneficiaire.getNom(), d);
            notifications.notifierAdmins("Litige signalé sur « " + don.getTitre() + " » : " + d,
                    "/dons/detail?id=" + don.getId());
        });
    }

    // ------------------------------------------------------------------ Systeme

    /** Passe en EXPIRE les dons dont la date limite est depassee. Retourne le nombre de dons expires. */
    public int expirerDons() {
        List<Don> dons = donDao.aExpirer(LocalDate.now());
        if (dons.isEmpty()) return 0;
        JpaUtil.tx(() -> {
            for (Don d : dons) {
                changerStatut(d, StatutDon.EXPIRE, null, "Système", "Date limite dépassée (" + d.getDateLimite() + ")");
                notifications.notifier(d.getDonateur(),
                        "Votre don « " + d.getTitre() + " » a expiré : personne n'a pu s'en charger à temps.",
                        "/dons/detail?id=" + d.getId());
            }
        });
        return dons.size();
    }

    // ------------------------------------------------------------------ Outils internes

    /** Seul point du code qui change le statut d'un don : verifie la transition et ecrit l'historique. */
    private void changerStatut(Don don, StatutDon nouveau, Utilisateur auteur, String acteur, String commentaire) {
        StatutDon ancien = don.getStatut();
        if (!ancien.peutPasserA(nouveau)) {
            throw new MetierException("Action impossible : un don « " + ancien.getLibelle()
                    + " » ne peut pas passer à « " + nouveau.getLibelle() + " ».", 409);
        }
        don.setStatut(nouveau);
        don.setDateMaj(LocalDateTime.now());
        tracer(don, ancien, nouveau, auteur, acteur, commentaire);
    }

    private void tracer(Don don, StatutDon ancien, StatutDon nouveau, Utilisateur auteur, String acteur, String commentaire) {
        Historique h = new Historique();
        h.setDon(don);
        h.setAncienStatut(ancien);
        h.setNouveauStatut(nouveau);
        h.setAuteur(auteur);
        h.setActeur(acteur);
        h.setCommentaire(commentaire == null ? null : (commentaire.length() > 500 ? commentaire.substring(0, 500) : commentaire));
        h.setDate(LocalDateTime.now());
        don.getHistorique().add(h);
        JpaUtil.em().persist(h);
    }

    private void genererQr(Mission mission) {
        mission.setQrToken(TokenUtil.nouveau());
        mission.setQrExpiration(LocalDateTime.now().plusHours(QR_VALIDITE_HEURES));
        mission.setQrUtilise(false);
    }

    private void verifierChamps(Don d) {
        d.setTitre(Validation.obligatoire(d.getTitre(), "Titre", 120));
        d.setDescription(Validation.optionnel(d.getDescription(), "Description", 1000));
        if (d.getCategorie() == null) throw new MetierException("Choisissez une catégorie.");
        d.setQuantite(Validation.optionnel(d.getQuantite(), "Quantité", 60));
        if (d.getVehiculeMinimum() == null) d.setVehiculeMinimum(TypeVehicule.VOITURE);
        d.setAdresseRecuperation(Validation.obligatoire(d.getAdresseRecuperation(), "Adresse de récupération", 250));
        d.setVille(Validation.obligatoire(d.getVille(), "Ville", 60));
        d.setTelephoneContact(Validation.telephone(d.getTelephoneContact(), "Téléphone"));
    }

    private static void exigerAdmin(Utilisateur u) {
        if (u == null || !u.isAdmin()) throw MetierException.interdit("Action réservée à l'administrateur.");
    }

    private static void exigerTransporteur(Utilisateur u, Mission m) {
        if (!m.getTransporteur().getId().equals(u.getId())) {
            throw MetierException.interdit("Cette mission n'est pas la vôtre.");
        }
        if (m.getStatut() != StatutMission.EN_COURS) {
            throw new MetierException("Cette mission est " + m.getStatut().getLibelle().toLowerCase() + ".", 409);
        }
    }

    private static String nonNul(String s) {
        return s == null ? "-" : s;
    }
}

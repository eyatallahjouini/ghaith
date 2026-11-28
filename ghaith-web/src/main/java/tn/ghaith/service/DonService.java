package tn.ghaith.service;

import jakarta.persistence.LockModeType;
import jakarta.persistence.OptimisticLockException;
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

    /** Duree de validite du QR code (et du code court) de livraison. */
    public static final int QR_VALIDITE_HEURES = 48;
    /** Un benevole ne peut pas bloquer trop de dons a la fois. */
    public static final int MAX_MISSIONS_EN_COURS = 3;
    /** Sans date limite saisie, un don reste disponible 30 jours. */
    public static final int DUREE_DISPONIBILITE_JOURS = 30;
    /** Poids maximal d'un don (kg). */
    public static final int POIDS_MAX_KG = 5000;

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
            notifications.notifierAdmins("Nouveau don à valider : « " + don.getTitre() + " » ("
                            + don.getGouvernorat().getLibelle() + ", " + don.getPoidsKg() + " kg)",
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
            don.setPoidsKg(nouvellesValeurs.getPoidsKg());
            don.setAdresseRecuperation(nouvellesValeurs.getAdresseRecuperation());
            don.setGouvernorat(nouvellesValeurs.getGouvernorat());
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

    /**
     * Le litige est examine par l'admin, qui le clot.
     * Le transporteur suspendu a cause de ce litige retrouve le droit d'accepter des missions
     * (sauf s'il a encore un autre litige ouvert).
     */
    public void resoudreLitige(Utilisateur admin, Don don, String commentaire) {
        exigerAdmin(admin);
        String c = Validation.obligatoire(commentaire, "Décision", 500);
        JpaUtil.tx(() -> {
            changerStatut(don, StatutDon.CONFIRME, admin, admin.getNomComplet(), "Litige résolu : " + c);
            Mission m = don.getMission();
            if (m != null) {
                m.setStatut(StatutMission.TERMINEE);
                m.setDateConfirmation(LocalDateTime.now());
                Utilisateur transporteur = m.getTransporteur();
                String suite = "";
                if (transporteur.isSuspendu() && missionDao.nombreLitigesOuverts(transporteur.getId()) == 0) {
                    transporteur.setSuspendu(false);
                    suite = " Votre suspension est levée : vous pouvez de nouveau accepter des missions.";
                }
                notifications.notifier(transporteur, "Le litige sur « " + don.getTitre() + " » est clos : " + c + suite,
                        "/missions/detail?id=" + m.getId());
            }
            notifications.notifier(don.getDonateur(), "Le litige sur votre don « " + don.getTitre() + " » est clos.",
                    "/dons/detail?id=" + don.getId());
        });
    }

    // ------------------------------------------------------------------ Benevole transporteur

    /**
     * Le benevole accepte de transporter un don. Regles :
     *  - il n'est pas suspendu (litige en cours sur une de ses livraisons) ;
     *  - le don est dans SON gouvernorat ;
     *  - le poids du don ne depasse pas la capacite (kg) du vehicule choisi ;
     *  - pas plus de MAX_MISSIONS_EN_COURS missions a la fois.
     *
     * Concurrence : deux benevoles peuvent cliquer "J'accepte" au meme moment. Dans la transaction,
     * on relit le don en base avec un VERROU (SELECT ... FOR UPDATE) : le second attend que le premier
     * ait fini, relit le statut (devenu AFFECTE) et recoit une erreur 409. Il n'y a donc jamais deux missions.
     */
    public Mission accepterMission(Utilisateur transporteur, Don don, Vehicule vehicule) {
        if (transporteur.isSuspendu()) {
            throw MetierException.interdit("Votre compte transporteur est suspendu : un bénéficiaire a signalé un problème "
                    + "sur une de vos livraisons. Vous pourrez accepter des missions dès que l'administrateur aura clos le litige.");
        }
        if (don.getDonateur().getId().equals(transporteur.getId())) {
            throw new MetierException("Vous ne pouvez pas transporter votre propre don.");
        }
        if (don.getGouvernorat() != transporteur.getGouvernorat()) {
            throw MetierException.interdit("Ce don se trouve dans le gouvernorat de " + don.getGouvernorat().getLibelle()
                    + " : vous ne pouvez transporter que les dons de votre gouvernorat ("
                    + transporteur.getGouvernorat().getLibelle() + ").");
        }
        if (vehicule == null || !vehicule.isActif() || !vehicule.getProprietaire().getId().equals(transporteur.getId())) {
            throw new MetierException("Choisissez un de vos véhicules actifs.");
        }
        if (!peutPorter(vehicule, don)) {
            throw new MetierException("Ce don pèse " + don.getPoidsKg() + " kg : votre "
                    + vehicule.getType().getLibelle().toLowerCase() + " ne peut porter que " + vehicule.getCapaciteKg() + " kg.");
        }
        long enCours = missionDao.parTransporteur(transporteur.getId()).stream()
                .filter(m -> m.getStatut() == StatutMission.EN_COURS).count();
        if (enCours >= MAX_MISSIONS_EN_COURS) {
            throw new MetierException("Vous avez déjà " + MAX_MISSIONS_EN_COURS + " missions en cours. Terminez-en une d'abord.");
        }
        return JpaUtil.tx(() -> {
            // VERROU PESSIMISTE : relit la ligne du don en base et la bloque jusqu'a la fin de la transaction.
            // Si la ligne a change pendant l'attente, Hibernate le voit grace a @Version (OptimisticLockException).
            try {
                JpaUtil.em().refresh(don, LockModeType.PESSIMISTIC_WRITE);
            } catch (OptimisticLockException | org.hibernate.StaleStateException e) {
                throw new MetierException("Trop tard : un autre bénévole vient d'accepter ce don.", 409);
            }
            // On reverifie APRES le verrou : un autre benevole a peut-etre accepte pendant qu'on attendait.
            if (don.getStatut() != StatutDon.VALIDE) {
                throw new MetierException("Trop tard : ce don n'est plus disponible (statut : "
                        + don.getStatut().getLibelle() + "). Un autre bénévole l'a sans doute accepté.", 409);
            }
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

    /** Regle de capacite : le poids du don doit tenir dans le vehicule. */
    public static boolean peutPorter(Vehicule vehicule, Don don) {
        return don.getPoidsKg() != null && vehicule.getCapaciteKg() != null && don.getPoidsKg() <= vehicule.getCapaciteKg();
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

    /** Le benevole a recupere le don chez le donateur : photo obligatoire, generation du QR code et du code court. */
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

    /** Le benevole a depose le don : photo obligatoire. Le beneficiaire doit ensuite scanner le QR code (ou saisir le code). */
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

    /** Nouveau QR code (et nouveau code court) si l'ancien a expire : les anciens deviennent inutilisables. */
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
        String motif = recu ? null : Validation.obligatoire(commentaire, "Description du problème", 500);
        return JpaUtil.tx(() -> {
            mission.setQrUtilise(true);
            if (recu) {
                confirmerReception(mission, don, acteur,
                        commentaire == null || commentaire.isBlank() ? "Réception confirmée par QR code" : commentaire.trim());
            } else {
                ouvrirLitige(mission, don, acteur, motif);
            }
            return don;
        });
    }

    /**
     * Variante sans scanner : le beneficiaire saisit, sur la page de son lien secret, le code a 6 chiffres
     * que lui montre le benevole. Memes regles que le QR code : usage unique et expiration.
     * Il faut a la fois le lien secret ET le code : impossible de deviner le code depuis l'exterieur.
     */
    public Don confirmerParCode(Beneficiaire beneficiaire, Don don, String code) {
        if (don.getBeneficiaire() == null || !don.getBeneficiaire().getId().equals(beneficiaire.getId())) {
            throw MetierException.interdit("Ce don ne vous est pas destiné.");
        }
        Mission mission = don.getMission();
        if (mission == null || mission.getCodeCourt() == null) {
            throw new MetierException("Aucun code de livraison n'existe encore pour ce don.", 409);
        }
        if (mission.isQrUtilise()) throw new MetierException("Ce code a déjà été utilisé.", 410);
        if (!mission.isQrValide()) throw new MetierException("Ce code a expiré. Demandez au bénévole d'en générer un nouveau.", 410);
        String saisi = code == null ? "" : code.replace(" ", "").trim();
        if (!mission.getCodeCourt().equals(saisi)) {
            throw new MetierException("Code incorrect : vérifiez les 6 chiffres affichés par le bénévole.");
        }
        if (don.getStatut() != StatutDon.LIVRE) {
            throw new MetierException("Le bénévole doit d'abord enregistrer la livraison (photo) avant votre confirmation.", 409);
        }
        return JpaUtil.tx(() -> {
            mission.setQrUtilise(true); // le QR code et le code court sont consommes ensemble
            confirmerReception(mission, don, "Bénéficiaire : " + beneficiaire.getNom(), "Réception confirmée par code à 6 chiffres");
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
            ouvrirLitige(m, don, "Bénéficiaire : " + beneficiaire.getNom(), d);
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

    /** Reception confirmee (QR code ou code court) : don CONFIRME, mission terminee, remerciements. */
    private void confirmerReception(Mission mission, Don don, String acteur, String commentaire) {
        mission.setStatut(StatutMission.TERMINEE);
        mission.setDateConfirmation(LocalDateTime.now());
        changerStatut(don, StatutDon.CONFIRME, null, acteur, commentaire);
        notifications.notifier(don.getDonateur(), "Votre don « " + don.getTitre() + " » est bien arrivé. Merci pour votre générosité !",
                "/dons/detail?id=" + don.getId());
        notifications.notifier(mission.getTransporteur(), "Livraison de « " + don.getTitre() + " » confirmée. Bravo !",
                "/missions/detail?id=" + mission.getId());
    }

    /**
     * "Non recu" : le don passe en LITIGE et le transporteur est SUSPENDU (il ne peut plus accepter
     * de nouvelle mission) jusqu'a la decision de l'administrateur. L'admin et le transporteur sont prevenus.
     */
    private void ouvrirLitige(Mission mission, Don don, String acteur, String motif) {
        changerStatut(don, StatutDon.LITIGE, null, acteur, motif);
        if (mission != null) mission.getTransporteur().setSuspendu(true);
        notifications.notifierAdmins("Litige signalé sur « " + don.getTitre() + " » : " + motif
                        + (mission == null ? "" : " (" + mission.getTransporteur().getNomComplet() + " est suspendu)"),
                "/dons/detail?id=" + don.getId());
        if (mission != null) {
            notifications.notifier(mission.getTransporteur(),
                    "Le bénéficiaire signale un problème sur « " + don.getTitre() + " » : " + motif
                            + ". Votre compte transporteur est suspendu jusqu'à la décision de l'administrateur.",
                    "/missions/detail?id=" + mission.getId());
        }
    }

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

    /** QR code (jeton long) + code court a 6 chiffres : meme expiration, meme usage unique. */
    private void genererQr(Mission mission) {
        mission.setQrToken(TokenUtil.nouveau());
        mission.setCodeCourt(TokenUtil.codeCourt());
        mission.setQrExpiration(LocalDateTime.now().plusHours(QR_VALIDITE_HEURES));
        mission.setQrUtilise(false);
    }

    private void verifierChamps(Don d) {
        d.setTitre(Validation.obligatoire(d.getTitre(), "Titre", 120));
        d.setDescription(Validation.optionnel(d.getDescription(), "Description", 1000));
        if (d.getCategorie() == null) throw new MetierException("Choisissez une catégorie.");
        d.setQuantite(Validation.optionnel(d.getQuantite(), "Quantité", 60));
        d.setPoidsKg(Validation.entier(d.getPoidsKg(), "Poids (kg)", 1, POIDS_MAX_KG));
        d.setAdresseRecuperation(Validation.obligatoire(d.getAdresseRecuperation(), "Adresse de récupération", 250));
        if (d.getGouvernorat() == null) throw new MetierException("Choisissez le gouvernorat du don.");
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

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
    private final DemandeDao demandeDao = new DemandeDao();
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

    /**
     * L'admin valide le don et choisit l'association. S'il connait deja le beneficiaire, il l'indique ;
     * sinon le don est propose a tous les comptes, de toute la Tunisie, qui peuvent le demander.
     */
    public void valider(Utilisateur admin, Don don, AssociationPartenaire association, Beneficiaire beneficiaire) {
        exigerAdmin(admin);
        if (association == null || !association.isActive()) {
            throw new MetierException("Choisissez une association partenaire active.");
        }
        if (beneficiaire != null) verifierBeneficiaire(don, association, beneficiaire);
        JpaUtil.tx(() -> {
            don.setAssociation(association);
            don.setBeneficiaire(beneficiaire);
            changerStatut(don, StatutDon.VALIDE, admin, admin.getNomComplet(),
                    "Validé pour " + association.getNom());
            notifications.notifier(don.getDonateur(),
                    "Votre don « " + don.getTitre() + " » a été validé. "
                            + (beneficiaire == null ? "Les familles peuvent maintenant le demander." : "Il attend maintenant un bénévole."),
                    "/dons/detail?id=" + don.getId());
            notifierBeneficiaire(don, "Le don « " + don.getTitre() + " » vous est attribué. Un bénévole va bientôt le prendre en charge.");
        });
    }

    /**
     * L'admin attribue a un beneficiaire un don valide qui n'en a pas encore (demande acceptee, ou famille
     * sans compte). Les autres demandes en attente sont refusees.
     */
    public void attribuer(Utilisateur admin, Don don, Beneficiaire beneficiaire) {
        exigerAdmin(admin);
        if (beneficiaire == null) throw new MetierException("Choisissez un bénéficiaire.");
        if (!don.isOuvertAuxDemandes()) throw new MetierException("Ce don a déjà un bénéficiaire ou n'est plus disponible.", 409);
        verifierBeneficiaire(don, don.getAssociation(), beneficiaire);
        JpaUtil.tx(() -> {
            don.setBeneficiaire(beneficiaire);
            don.setDateMaj(LocalDateTime.now());
            tracer(don, StatutDon.VALIDE, StatutDon.VALIDE, admin, admin.getNomComplet(), "Attribué à " + beneficiaire.getNom());
            refuserDemandesRestantes(don, "Ce don a été attribué à une autre personne.");
            notifierBeneficiaire(don, "Bonne nouvelle : le don « " + don.getTitre()
                    + " » vous est attribué. Un bénévole va bientôt le prendre en charge.");
            notifications.notifier(don.getDonateur(),
                    "Votre don « " + don.getTitre() + " » a trouvé un bénéficiaire. Il attend maintenant un bénévole.",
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
        if (don.estDestineA(transporteur)) {
            throw new MetierException("Ce don vous est destiné : c'est un autre bénévole qui doit vous l'apporter.");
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
            if (don.getBeneficiaire() == null) {
                throw new MetierException("Ce don n'a pas encore de bénéficiaire : il ne peut pas être transporté.", 409);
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
            notifierBeneficiaire(don, transporteur.getPrenom() + " va vous apporter « " + don.getTitre() + " ».");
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
            notifierBeneficiaire(don, "« " + don.getTitre() + " » est en route. Votre code de livraison est prêt : "
                    + "donnez-le au bénévole seulement quand vous avez reçu le don.");
        });
    }

    /** Le benevole a depose le don : photo obligatoire. Il doit ensuite scanner le QR code du beneficiaire (ou saisir son code). */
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
                    "Livré, en attente du code du bénéficiaire");
            notifications.notifierAdmins("Don « " + don.getTitre() + " » livré, en attente de confirmation.",
                    "/admin/dons?statut=LIVRE");
        });
    }

    /**
     * Nouveau QR code et nouveau code court : les anciens deviennent inutilisables.
     * Le benevole peut le demander si le code a expire ; si le code est bloque, seul l'admin le peut.
     */
    public void regenererQr(Utilisateur auteur, Mission mission) {
        if (!auteur.isAdmin()) exigerTransporteur(auteur, mission);
        StatutDon s = mission.getDon().getStatut();
        if (s != StatutDon.RECUPERE && s != StatutDon.LIVRE) {
            throw new MetierException("Le code n'est utile qu'entre la récupération et la confirmation.", 409);
        }
        if (!auteur.isAdmin() && mission.isCodeBloque()) {
            throw MetierException.interdit("Code bloqué : seul l'administrateur peut en générer un nouveau.");
        }
        JpaUtil.tx(() -> {
            genererQr(mission);
            notifierBeneficiaire(mission.getDon(), "Nouveau code de livraison pour « " + mission.getDon().getTitre() + " ».");
        });
    }

    // ------------------------------------------------------------------ Confirmation de la livraison

    /*
     * Le QR code et le code a 6 chiffres sont affiches SEULEMENT chez le beneficiaire (son compte ou son lien secret).
     * Le benevole ne les voit pas : s'il peut les donner au site, c'est que le beneficiaire les lui a montres.
     * C'est la preuve que le don est arrive.
     */

    /** Le benevole a scanne le QR code affiche chez le beneficiaire. */
    public Don confirmerParQr(Utilisateur transporteur, String qrToken) {
        Mission mission = missionDao.parQrToken(qrToken)
                .orElseThrow(() -> new MetierException("QR code inconnu.", 404));
        exigerTransporteur(transporteur, mission);
        verifierCodeUtilisable(mission);
        return JpaUtil.tx(() -> confirmerReception(mission, "Réception confirmée par QR code"));
    }

    /** Variante sans scanner : le benevole saisit le code a 6 chiffres que lui donne le beneficiaire. */
    public Don confirmerParCode(Utilisateur transporteur, Mission mission, String code) {
        exigerTransporteur(transporteur, mission);
        String saisi = code == null ? "" : code.replace(" ", "").trim();
        boolean bon = JpaUtil.tx(() -> {
            // Verrou sur la mission : deux essais envoyes en meme temps sont bien comptes tous les deux
            JpaUtil.em().refresh(mission, LockModeType.PESSIMISTIC_WRITE);
            verifierCodeUtilisable(mission);
            if (mission.getCodeCourt().equals(saisi)) {
                confirmerReception(mission, "Réception confirmée par code à 6 chiffres");
                return true;
            }
            mission.setEssaisCode(mission.getEssaisCode() + 1);
            if (mission.isCodeBloque()) {
                notifications.notifierAdmins("Code de livraison bloqué sur « " + mission.getDon().getTitre() + " » : "
                                + transporteur.getNomComplet() + " a saisi " + Mission.ESSAIS_MAX + " codes faux.",
                        "/missions/detail?id=" + mission.getId());
            }
            return false; // pas d'exception ici : elle annulerait le comptage de l'essai
        });
        if (!bon) {
            throw new MetierException(mission.isCodeBloque()
                    ? "Trop de codes faux : le code est bloqué. L'administrateur a été prévenu."
                    : "Code incorrect. Il vous reste " + (Mission.ESSAIS_MAX - mission.getEssaisCode()) + " essai(s).");
        }
        return mission.getDon();
    }

    /** Regles communes au QR code et au code court : usage unique, expiration, livraison deja enregistree. */
    private static void verifierCodeUtilisable(Mission mission) {
        if (mission.isQrUtilise()) throw new MetierException("Ce code a déjà été utilisé.", 410);
        if (mission.isCodeBloque()) throw MetierException.interdit("Code bloqué : contactez l'administrateur.");
        if (mission.getDon().getStatut() != StatutDon.LIVRE) {
            throw new MetierException("Enregistrez d'abord la livraison avec une photo.", 409);
        }
        if (!mission.isQrValide()) throw new MetierException("Ce code a expiré. Générez-en un nouveau.", 410);
    }

    /** Depuis son compte ou son lien secret, le beneficiaire peut signaler un probleme sur un don livre. */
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
            if (m != null) m.setQrUtilise(true); // le code ne doit plus permettre de confirmer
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
                refuserDemandesRestantes(d, "Ce don a expiré.");
            }
        });
        return dons.size();
    }

    // ------------------------------------------------------------------ Outils internes

    /** Reception confirmee (QR code ou code court) : don CONFIRME, mission terminee, remerciements. */
    private Don confirmerReception(Mission mission, String commentaire) {
        Don don = mission.getDon();
        String acteur = don.getBeneficiaire() == null ? "Bénéficiaire" : "Bénéficiaire : " + don.getBeneficiaire().getNom();
        mission.setQrUtilise(true); // le QR code et le code court sont consommes ensemble
        mission.setStatut(StatutMission.TERMINEE);
        mission.setDateConfirmation(LocalDateTime.now());
        changerStatut(don, StatutDon.CONFIRME, null, acteur, commentaire);
        notifications.notifier(don.getDonateur(), "Votre don « " + don.getTitre() + " » est bien arrivé. Merci pour votre générosité !",
                "/dons/detail?id=" + don.getId());
        notifications.notifier(mission.getTransporteur(), "Livraison de « " + don.getTitre() + " » confirmée. Bravo !",
                "/missions/detail?id=" + mission.getId());
        notifierBeneficiaire(don, "Vous avez bien reçu « " + don.getTitre() + " ». Merci d'avoir confirmé.");
        return don;
    }

    /** Le beneficiaire doit etre suivi par l'association du don, et ne peut pas etre le donateur. */
    private static void verifierBeneficiaire(Don don, AssociationPartenaire association, Beneficiaire b) {
        if (!b.getAssociation().getId().equals(association.getId())) {
            throw new MetierException("Ce bénéficiaire n'est pas suivi par l'association choisie.");
        }
        if (b.getUtilisateur() != null && b.getUtilisateur().getId().equals(don.getDonateur().getId())) {
            throw new MetierException("Le donateur ne peut pas recevoir son propre don.");
        }
    }

    private void refuserDemandesRestantes(Don don, String motif) {
        for (Demande x : demandeDao.parDon(don.getId())) {
            if (x.getStatut() != StatutDemande.EN_ATTENTE) continue;
            x.setStatut(StatutDemande.REFUSEE);
            x.setMotifRefus(motif);
            notifications.notifier(x.getDemandeur(), "Votre demande pour « " + don.getTitre() + " » n'a pas été retenue : " + motif,
                    "/demandes");
        }
    }

    /** Notification au beneficiaire, s'il a un compte. */
    private void notifierBeneficiaire(Don don, String message) {
        if (don.getBeneficiaire() != null) notifications.notifier(don.getBeneficiaire().getUtilisateur(), message, "/demandes");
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
        mission.setEssaisCode(0);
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

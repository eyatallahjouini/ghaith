package tn.ghaith.listener;

import jakarta.persistence.EntityManager;
import tn.ghaith.dao.JpaUtil;
import tn.ghaith.dao.UtilisateurDao;
import tn.ghaith.model.*;
import tn.ghaith.service.PasswordUtil;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Donnees de demonstration, chargees automatiquement au premier demarrage (base vide).
 * Les dates sont calculees par rapport a aujourd'hui : la demo a toujours l'air "recente".
 *
 * Comptes (mots de passe de test, uniquement pour la demo, haches avec BCrypt au chargement) :
 *   admin@ghaith.tn      / Admin@2026    (ADMIN)
 *   sarra@ghaith.tn      / Ghaith@2026   donatrice, Tunis
 *   youssef@ghaith.tn    / Ghaith@2026   benevole (camionnette 1000 kg), Tunis
 *   karim@ghaith.tn      / Ghaith@2026   benevole (moto 30 kg), Tunis
 *   amira@ghaith.tn      / Ghaith@2026   donatrice + benevole (voiture 250 kg), Sfax
 *   walid@ghaith.tn      / Ghaith@2026   benevole (camionnette 1200 kg), Sfax
 *   ines@ghaith.tn       / Ghaith@2026   donatrice, Sousse
 *   mehdi@ghaith.tn      / Ghaith@2026   benevole (voiture 350 kg), Sousse, SUSPENDU (litige "Deambulateur")
 *   salma@ghaith.tn      / Ghaith@2026   beneficiaire (Famille Hamdi), Tunis : elle a le code de la machine a laver
 *   nadia@ghaith.tn      / Ghaith@2026   demande un don, Sousse
 */
public final class DonneesDemo {

    public static final String MDP_ADMIN = "Admin@2026";
    public static final String MDP_UTILISATEURS = "Ghaith@2026";

    private DonneesDemo() { }

    public static void chargerSiVide() {
        if (new UtilisateurDao().compter() > 0) return;
        JpaUtil.tx(DonneesDemo::charger);
    }

    private static EntityManager em() {
        return JpaUtil.em();
    }

    private static void charger() {
        LocalDateTime maintenant = LocalDateTime.now();

        // ------------------------------------------------ Comptes (zone = gouvernorat)
        Utilisateur admin = utilisateur("Ghaith", "Admin", "admin@ghaith.tn", "71000000", Gouvernorat.TUNIS, MDP_ADMIN, Role.ADMIN);
        Utilisateur sarra = utilisateur("Ben Salah", "Sarra", "sarra@ghaith.tn", "22111222", Gouvernorat.TUNIS, MDP_UTILISATEURS, Role.UTILISATEUR);
        Utilisateur youssef = utilisateur("Trabelsi", "Youssef", "youssef@ghaith.tn", "98222333", Gouvernorat.TUNIS, MDP_UTILISATEURS, Role.UTILISATEUR);
        Utilisateur amira = utilisateur("Jaziri", "Amira", "amira@ghaith.tn", "55333444", Gouvernorat.SFAX, MDP_UTILISATEURS, Role.UTILISATEUR);
        Utilisateur mehdi = utilisateur("Gharbi", "Mehdi", "mehdi@ghaith.tn", "24444555", Gouvernorat.SOUSSE, MDP_UTILISATEURS, Role.UTILISATEUR);
        Utilisateur ines = utilisateur("Mansouri", "Inès", "ines@ghaith.tn", "29555666", Gouvernorat.SOUSSE, MDP_UTILISATEURS, Role.UTILISATEUR);
        Utilisateur karim = utilisateur("Bouaziz", "Karim", "karim@ghaith.tn", "50666777", Gouvernorat.TUNIS, MDP_UTILISATEURS, Role.UTILISATEUR);
        Utilisateur walid = utilisateur("Hammami", "Walid", "walid@ghaith.tn", "97777888", Gouvernorat.SFAX, MDP_UTILISATEURS, Role.UTILISATEUR);
        Utilisateur salma = utilisateur("Hamdi", "Salma", "salma@ghaith.tn", "20123456", Gouvernorat.TUNIS, MDP_UTILISATEURS, Role.UTILISATEUR);
        Utilisateur nadia = utilisateur("Chebbi", "Nadia", "nadia@ghaith.tn", "23666111", Gouvernorat.SOUSSE, MDP_UTILISATEURS, Role.UTILISATEUR);

        // Vehicules : plaques au format tunisien, capacite en kg
        Vehicule vYoussef = vehicule(youssef, TypeVehicule.CAMIONNETTE, "Isuzu D-Max", "215 TU 4521", 1000);
        vehicule(amira, TypeVehicule.VOITURE, "Kia Picanto", "198 TU 7730", 250);
        Vehicule vMehdi = vehicule(mehdi, TypeVehicule.VOITURE, "Peugeot 301", "221 TU 1204", 350);
        Vehicule vKarim = vehicule(karim, TypeVehicule.MOTO, "Yamaha", "88 TU 5502", 30);
        Vehicule vWalid = vehicule(walid, TypeVehicule.CAMIONNETTE, "Renault Master", "176 TU 3318", 1200);

        // ------------------------------------------------ Associations et beneficiaires
        AssociationPartenaire aTunis = association("Association Tunisienne de Solidarité", "Tunis",
                "12 rue de Marseille, Tunis", "71234567", "contact@ats.tn", "Aide alimentaire et vestimentaire aux familles du Grand Tunis.");
        AssociationPartenaire aSfax = association("Sfax Entraide", "Sfax",
                "Avenue Habib Bourguiba, Sfax", "74222333", "contact@sfax-entraide.tn", "Équipement des familles et des écoles rurales.");
        AssociationPartenaire aSousse = association("Croissant du Sahel", "Sousse",
                "Rue Ibn Khaldoun, Sousse", "73444555", "contact@croissant-sahel.tn", "Soutien aux personnes âgées et matériel médical.");
        AssociationPartenaire aBizerte = association("Bizerte Cœur Ouvert", "Bizerte",
                "Corniche, Bizerte", "72555666", null, "Fournitures scolaires et jouets pour enfants.");

        Beneficiaire bFamilleH = beneficiaire("Famille Hamdi", "Tunis", "Cité Ettadhamen", "20123456", aTunis,
                "demo-famille-hamdi-7Qm2xL9pR4vT8sK1");
        bFamilleH.setUtilisateur(salma);
        Beneficiaire bFoyer = beneficiaire("Foyer des jeunes d'El Omrane", "Tunis", "El Omrane", "71888999", aTunis,
                "demo-foyer-el-omrane-3Hc6nW1yZ5bJ2dF0");
        Beneficiaire bEcole = beneficiaire("École primaire de Agareb", "Sfax", "Agareb", "74777888", aSfax,
                "demo-ecole-agareb-8Ut4kP7eM2qR6wN3");
        Beneficiaire bFamilleK = beneficiaire("Famille Kefi", "Sfax", "Sakiet Ezzit", "26777111", aSfax,
                "demo-famille-kefi-5Lr9tB3vX7cH1mQ8");
        Beneficiaire bAines = beneficiaire("Maison des aînés de Hammam Sousse", "Sousse", "Hammam Sousse", "73999000", aSousse,
                "demo-maison-aines-2Ws7dG4jK9nV5pY6");
        beneficiaire("Mme Bensaid", "Bizerte", "Menzel Bourguiba", "27999888", aBizerte,
                "demo-mme-bensaid-6Fx1hT8qL3zR7cE4");

        // ------------------------------------------------ Dons termines (pour les statistiques)
        // Chaque don est transporte par un benevole DU MEME gouvernorat, avec un vehicule assez grand.
        Don d;
        d = don(sarra, "Couffin alimentaire du mois", CategorieDon.ALIMENTAIRE, "4 cartons", 25,
                "14 rue de Palestine, Lafayette, Tunis", Gouvernorat.TUNIS, maintenant.minusDays(140));
        cheminComplet(d, admin, aTunis, bFamilleH, youssef, vYoussef, StatutDon.CONFIRME);

        d = don(sarra, "Vêtements d'hiver enfants", CategorieDon.VETEMENTS, "3 sacs", 8,
                "14 rue de Palestine, Lafayette, Tunis", Gouvernorat.TUNIS, maintenant.minusDays(118));
        cheminComplet(d, admin, aTunis, bFoyer, karim, vKarim, StatutDon.CONFIRME);

        d = don(amira, "Cartables et cahiers", CategorieDon.FOURNITURES_SCOLAIRES, "25 cartables", 60,
                "Route de Gremda km 4, Sfax", Gouvernorat.SFAX, maintenant.minusDays(95));
        cheminComplet(d, admin, aSfax, bEcole, walid, vWalid, StatutDon.CONFIRME);

        d = don(ines, "Fauteuil roulant", CategorieDon.MATERIEL_MEDICAL, "1 fauteuil", 18,
                "Rue de Monastir, Sahloul, Sousse", Gouvernorat.SOUSSE, maintenant.minusDays(80));
        cheminComplet(d, admin, aSousse, bAines, mehdi, vMehdi, StatutDon.CONFIRME);

        d = don(sarra, "Réfrigérateur en bon état", CategorieDon.ELECTROMENAGER, "1 réfrigérateur", 70,
                "14 rue de Palestine, Lafayette, Tunis", Gouvernorat.TUNIS, maintenant.minusDays(64));
        cheminComplet(d, admin, aTunis, bFamilleH, youssef, vYoussef, StatutDon.CONFIRME);

        d = don(amira, "Lot de jouets", CategorieDon.JOUETS, "2 cartons", 12,
                "Route de Gremda km 4, Sfax", Gouvernorat.SFAX, maintenant.minusDays(50));
        cheminComplet(d, admin, aSfax, bFamilleK, walid, vWalid, StatutDon.CONFIRME);

        d = don(ines, "Couvertures et draps", CategorieDon.VETEMENTS, "10 couvertures", 20,
                "Rue de Monastir, Sahloul, Sousse", Gouvernorat.SOUSSE, maintenant.minusDays(33));
        cheminComplet(d, admin, aSousse, bAines, mehdi, vMehdi, StatutDon.CONFIRME);

        d = don(sarra, "Armoire deux portes", CategorieDon.MEUBLES, "1 armoire", 90,
                "14 rue de Palestine, Lafayette, Tunis", Gouvernorat.TUNIS, maintenant.minusDays(21));
        cheminComplet(d, admin, aTunis, bFoyer, youssef, vYoussef, StatutDon.CONFIRME);

        // Litige : le beneficiaire a signale un probleme -> Mehdi (transporteur) est suspendu
        d = don(ines, "Déambulateur", CategorieDon.MATERIEL_MEDICAL, "1 déambulateur", 6,
                "Rue de Monastir, Sahloul, Sousse", Gouvernorat.SOUSSE, maintenant.minusDays(12));
        cheminComplet(d, admin, aSousse, bAines, mehdi, vMehdi, StatutDon.LITIGE);
        mehdi.setSuspendu(true);

        // ------------------------------------------------ Dons en cours (pour la demo en direct)
        d = don(sarra, "Machine à laver", CategorieDon.ELECTROMENAGER, "1 machine", 75,
                "14 rue de Palestine, Lafayette, Tunis", Gouvernorat.TUNIS, maintenant.minusDays(4));
        cheminComplet(d, admin, aTunis, bFamilleH, youssef, vYoussef, StatutDon.LIVRE);

        d = don(amira, "Manuels scolaires", CategorieDon.FOURNITURES_SCOLAIRES, "40 livres", 35,
                "Route de Gremda km 4, Sfax", Gouvernorat.SFAX, maintenant.minusDays(3));
        cheminComplet(d, admin, aSfax, bEcole, walid, vWalid, StatutDon.RECUPERE);

        d = don(ines, "Table et quatre chaises", CategorieDon.MEUBLES, "1 table, 4 chaises", 45,
                "Rue de Monastir, Sahloul, Sousse", Gouvernorat.SOUSSE, maintenant.minusDays(2));
        cheminComplet(d, admin, aSousse, bAines, mehdi, vMehdi, StatutDon.AFFECTE);

        d = don(sarra, "Pâtes, riz et huile", CategorieDon.ALIMENTAIRE, "3 cartons", 25,
                "14 rue de Palestine, Lafayette, Tunis", Gouvernorat.TUNIS, maintenant.minusDays(2));
        cheminComplet(d, admin, aTunis, bFoyer, null, null, StatutDon.VALIDE);

        // 120 kg : Youssef (camionnette 1000 kg) peut le prendre, pas Karim (moto 30 kg) -> regle de capacite
        d = don(sarra, "Sacs de semoule et de farine", CategorieDon.ALIMENTAIRE, "8 sacs de 15 kg", 120,
                "14 rue de Palestine, Lafayette, Tunis", Gouvernorat.TUNIS, maintenant.minusDays(1));
        cheminComplet(d, admin, aTunis, bFamilleH, null, null, StatutDon.VALIDE);

        d = don(ines, "Vêtements femme", CategorieDon.VETEMENTS, "2 sacs", 6,
                "Rue de Monastir, Sahloul, Sousse", Gouvernorat.SOUSSE, maintenant.minusDays(1));
        cheminComplet(d, admin, aSousse, null, null, null, StatutDon.VALIDE);
        // Ce don n'a pas encore de beneficiaire : Nadia le demande, l'admin doit repondre
        Demande demande = new Demande();
        demande.setDon(d);
        demande.setDemandeur(nadia);
        demande.setRaison("Je cherche un travail et je n'ai pas de vêtements corrects pour les entretiens.");
        demande.setAdresse("Cité Riadh, Sousse");
        em().persist(demande);

        d = don(amira, "Cuisinière à gaz", CategorieDon.ELECTROMENAGER, "1 cuisinière", 40,
                "Route de Gremda km 4, Sfax", Gouvernorat.SFAX, maintenant.minusDays(1));
        cheminComplet(d, admin, aSfax, bFamilleK, null, null, StatutDon.VALIDE);

        d = don(sarra, "Poussette bébé", CategorieDon.AUTRE, "1 poussette", 9,
                "14 rue de Palestine, Lafayette, Tunis", Gouvernorat.TUNIS, maintenant.minusHours(20));
        cheminComplet(d, admin, null, null, null, null, StatutDon.PROPOSE);

        d = don(ines, "Carton de livres pour enfants", CategorieDon.FOURNITURES_SCOLAIRES, "1 carton", 10,
                "Rue de Monastir, Sahloul, Sousse", Gouvernorat.SOUSSE, maintenant.minusHours(5));
        cheminComplet(d, admin, null, null, null, null, StatutDon.PROPOSE);

        d = don(amira, "Médicaments périmés", CategorieDon.MATERIEL_MEDICAL, "1 sac", 3,
                "Route de Gremda km 4, Sfax", Gouvernorat.SFAX, maintenant.minusDays(9));
        d.setMotifRefus("Les médicaments périmés ne peuvent pas être redistribués.");
        cheminComplet(d, admin, null, null, null, null, StatutDon.REFUSE);

        d = don(sarra, "Canapé trois places", CategorieDon.MEUBLES, "1 canapé", 80,
                "14 rue de Palestine, Lafayette, Tunis", Gouvernorat.TUNIS, maintenant.minusDays(45));
        d.setDateLimite(LocalDate.now().minusDays(5));
        cheminComplet(d, admin, aTunis, null, null, null, StatutDon.EXPIRE);

        // ------------------------------------------------ Quelques notifications
        notifier(sarra, "Votre don « Machine à laver » a été livré. En attente de la confirmation du bénéficiaire.", "/dons");
        notifier(salma, "« Machine à laver » a été livrée. Donnez votre code de livraison au bénévole.", "/demandes");
        notifier(admin, "Nadia Chebbi demande le don « Vêtements femme ».", "/admin");
        notifier(youssef, "Nouvelles missions disponibles à Tunis : « Pâtes, riz et huile », « Sacs de semoule et de farine ».", "/missions");
        notifier(admin, "2 dons attendent votre validation.", "/admin/dons?statut=PROPOSE");
        notifier(admin, "Litige signalé sur « Déambulateur » (Mehdi Gharbi est suspendu).", "/admin/dons?statut=LITIGE");
        notifier(mehdi, "Le bénéficiaire signale un problème sur « Déambulateur ». Votre compte transporteur est suspendu "
                + "jusqu'à la décision de l'administrateur.", "/missions");
    }

    // ================================================================== Fabriques

    private static Utilisateur utilisateur(String nom, String prenom, String email, String tel, Gouvernorat gouvernorat,
                                           String mdp, Role role) {
        Utilisateur u = new Utilisateur();
        u.setNom(nom);
        u.setPrenom(prenom);
        u.setEmail(email);
        u.setTelephone(tel);
        u.setGouvernorat(gouvernorat);
        u.setMotDePasse(PasswordUtil.hacher(mdp));
        u.setRole(role);
        u.setDateInscription(LocalDateTime.now().minusDays(160));
        em().persist(u);
        return u;
    }

    private static Vehicule vehicule(Utilisateur proprietaire, TypeVehicule type, String marque, String immat, int capaciteKg) {
        Vehicule v = new Vehicule();
        v.setProprietaire(proprietaire);
        v.setType(type);
        v.setMarque(marque);
        v.setImmatriculation(immat);
        v.setCapaciteKg(capaciteKg);
        em().persist(v);
        proprietaire.getVehicules().add(v);
        return v;
    }

    private static AssociationPartenaire association(String nom, String ville, String adresse, String tel,
                                                     String email, String description) {
        AssociationPartenaire a = new AssociationPartenaire();
        a.setNom(nom);
        a.setVille(ville);
        a.setAdresse(adresse);
        a.setTelephone(tel);
        a.setEmail(email);
        a.setDescription(description);
        em().persist(a);
        return a;
    }

    /** Jeton fixe et lisible pour la demo (en vrai : TokenUtil.nouveau()). */
    private static Beneficiaire beneficiaire(String nom, String ville, String adresse, String tel,
                                             AssociationPartenaire a, String token) {
        Beneficiaire b = new Beneficiaire();
        b.setNom(nom);
        b.setVille(ville);
        b.setAdresse(adresse);
        b.setTelephone(tel);
        b.setAssociation(a);
        b.setToken(token);
        em().persist(b);
        return b;
    }

    private static Don don(Utilisateur donateur, String titre, CategorieDon cat, String quantite, int poidsKg,
                           String adresse, Gouvernorat gouvernorat, LocalDateTime creation) {
        Don d = new Don();
        d.setDonateur(donateur);
        d.setTitre(titre);
        d.setDescription(DESCRIPTIONS.getOrDefault(titre, "En bon état."));
        d.setCategorie(cat);
        d.setQuantite(quantite);
        d.setPoidsKg(poidsKg);
        d.setAdresseRecuperation(adresse);
        d.setGouvernorat(gouvernorat);
        d.setTelephoneContact(donateur.getTelephone());
        d.setDateCreation(creation);
        d.setDateMaj(creation);
        d.setDateLimite(creation.toLocalDate().plusDays(30));
        d.ajouterPhoto(photo(TypePhoto.DON, titre, cat));
        return d;
    }

    /**
     * Fait avancer le don jusqu'au statut cible en ecrivant l'historique et la mission,
     * avec des dates coherentes (validation le lendemain, transport le surlendemain...).
     */
    private static void cheminComplet(Don d, Utilisateur admin, AssociationPartenaire asso, Beneficiaire benef,
                                      Utilisateur transporteur, Vehicule vehicule, StatutDon cible) {
        LocalDateTime t = d.getDateCreation();
        d.setStatut(StatutDon.PROPOSE);
        em().persist(d);
        trace(d, null, StatutDon.PROPOSE, d.getDonateur(), d.getDonateur().getNomComplet(), "Don déclaré", t);
        if (cible == StatutDon.PROPOSE) return;

        if (cible == StatutDon.REFUSE) {
            trace(d, StatutDon.PROPOSE, StatutDon.REFUSE, admin, admin.getNomComplet(), d.getMotifRefus(), t.plusHours(18));
            return;
        }

        t = t.plusHours(20);
        d.setAssociation(asso);
        d.setBeneficiaire(benef);
        trace(d, StatutDon.PROPOSE, StatutDon.VALIDE, admin, admin.getNomComplet(), "Validé pour " + asso.getNom(), t);
        if (cible == StatutDon.VALIDE) return;

        if (cible == StatutDon.EXPIRE) {
            trace(d, StatutDon.VALIDE, StatutDon.EXPIRE, null, "Système", "Date limite dépassée (" + d.getDateLimite() + ")",
                    d.getDateLimite().plusDays(1).atTime(3, 0));
            return;
        }

        t = t.plusHours(26);
        Mission m = new Mission();
        m.setDon(d);
        m.setTransporteur(transporteur);
        m.setVehicule(vehicule);
        m.setDateAcceptation(t);
        em().persist(m);
        d.getMissions().add(m);
        trace(d, StatutDon.VALIDE, StatutDon.AFFECTE, transporteur, transporteur.getNomComplet(),
                "Mission acceptée avec " + vehicule.getLibelle(), t);
        if (cible == StatutDon.AFFECTE) return;

        t = t.plusHours(3);
        m.setDateRecuperation(t);
        m.setQrToken(tn.ghaith.service.TokenUtil.nouveau());
        m.setCodeCourt(tn.ghaith.service.TokenUtil.codeCourt());
        m.setQrExpiration(cible.isFinal() || cible == StatutDon.LITIGE ? t.plusHours(48) : LocalDateTime.now().plusHours(48));
        d.ajouterPhoto(photo(TypePhoto.RECUPERATION, d.getTitre(), d.getCategorie()));
        trace(d, StatutDon.AFFECTE, StatutDon.RECUPERE, transporteur, transporteur.getNomComplet(), "Don récupéré chez le donateur", t);
        if (cible == StatutDon.RECUPERE) return;

        t = t.plusHours(2);
        m.setDateLivraison(t);
        d.ajouterPhoto(photo(TypePhoto.LIVRAISON, d.getTitre(), d.getCategorie()));
        trace(d, StatutDon.RECUPERE, StatutDon.LIVRE, transporteur, transporteur.getNomComplet(),
                "Livré, en attente de la confirmation du bénéficiaire", t);
        if (cible == StatutDon.LIVRE) return;

        t = t.plusMinutes(10);
        m.setQrUtilise(true);
        String acteur = "Bénéficiaire : " + benef.getNom();
        if (cible == StatutDon.LITIGE) {
            trace(d, StatutDon.LIVRE, StatutDon.LITIGE, null, acteur, "Le déambulateur livré a une roue cassée.", t);
            return;
        }
        m.setStatut(StatutMission.TERMINEE);
        m.setDateConfirmation(t);
        trace(d, StatutDon.LIVRE, StatutDon.CONFIRME, null, acteur, "Réception confirmée par QR code", t);
    }

    private static void trace(Don d, StatutDon ancien, StatutDon nouveau, Utilisateur auteur, String acteur,
                              String commentaire, LocalDateTime date) {
        Historique h = new Historique();
        h.setDon(d);
        h.setAncienStatut(ancien);
        h.setNouveauStatut(nouveau);
        h.setAuteur(auteur);
        h.setActeur(acteur);
        h.setCommentaire(commentaire);
        h.setDate(date);
        em().persist(h);
        d.getHistorique().add(h);
        d.setStatut(nouveau);
        d.setDateMaj(date);
    }

    private static void notifier(Utilisateur u, String message, String lien) {
        em().persist(new Notification(u, message, lien));
    }

    /** Description saisie par le donateur. */
    private static final Map<String, String> DESCRIPTIONS = Map.ofEntries(
        Map.entry("Couffin alimentaire du mois", "Huile, sucre, pâtes, conserves de tomate et de thon. Les dates sont encore loin."),
        Map.entry("Vêtements d'hiver enfants", "Manteaux, pulls et bonnets pour enfants de 4 à 10 ans. Lavés et pliés."),
        Map.entry("Cartables et cahiers", "Cartables neufs achetés en lot avec des cahiers et des trousses, pour la rentrée."),
        Map.entry("Fauteuil roulant", "Fauteuil pliable de mon grand-père, peu utilisé. Les freins marchent bien."),
        Map.entry("Réfrigérateur en bon état", "Grand frigo deux portes gris, on déménage dans plus petit. Il marche très bien. Il faut deux personnes pour le porter."),
        Map.entry("Lot de jouets", "Jeux de construction, peluches et puzzles. Rien ne manque, tout est propre."),
        Map.entry("Couvertures et draps", "Couvertures épaisses et draps deux places, lavés."),
        Map.entry("Armoire deux portes", "Armoire en bois avec deux portes et un tiroir. Je la démonte avant le transport, les vis seront dans un sachet."),
        Map.entry("Déambulateur", "Déambulateur à quatre roues, réglable en hauteur."),
        Map.entry("Machine à laver", "Machine 7 kg, elle a 4 ans. On déménage et on ne peut pas l'emmener. 2e étage sans ascenseur."),
        Map.entry("Manuels scolaires", "Livres du primaire, de la 3e à la 6e année, programme actuel."),
        Map.entry("Table et quatre chaises", "Table ronde en bois avec 4 chaises blanches. Une chaise est un peu rayée."),
        Map.entry("Pâtes, riz et huile", "Trois cartons : pâtes, riz et huile végétale 5 L."),
        Map.entry("Sacs de semoule et de farine", "8 sacs de 15 kg, semoule fine et farine. À récupérer avant la fin de la semaine si possible."),
        Map.entry("Vêtements femme", "Robes, pantalons et vestes, taille M et L, propres."),
        Map.entry("Cuisinière à gaz", "Cuisinière 4 feux avec four, au gaz butane. La bouteille n'est pas fournie."),
        Map.entry("Poussette bébé", "Poussette pliable avec la protection pluie."),
        Map.entry("Carton de livres pour enfants", "Albums et petits romans illustrés, pour les 6-12 ans."),
        Map.entry("Médicaments périmés", "Boîtes de médicaments retrouvées en rangeant l'armoire."),
        Map.entry("Canapé trois places", "Canapé en tissu gris clair, l'assise est un peu usée mais il est solide.")
    );

    // ================================================================== Photos

    /**
     * Photo du don : fichier de resources/photos-demo s'il existe
     * (nom = titre sans accents, ex. machine-a-laver.jpg ou machine-a-laver-livraison.jpg),
     * sinon une image simple dessinee en Java 2D.
     */
    private static Photo photo(TypePhoto type, String titre, CategorieDon cat) {
        String base = nomFichier(titre);
        String suffixe = type == TypePhoto.DON ? "" : "-" + type.name().toLowerCase();
        for (String nom : new String[] { base + suffixe + ".jpg", base + ".jpg" }) {
            try (InputStream in = DonneesDemo.class.getResourceAsStream("/photos-demo/" + nom)) {
                if (in != null) return new Photo(type, nom, "image/jpeg", in.readAllBytes());
            } catch (IOException e) {
                // on passe a l'image dessinee
            }
        }
        return new Photo(type, base + ".png", "image/png", image(titre, cat));
    }

    static String nomFichier(String titre) {
        String s = Normalizer.normalize(titre.toLowerCase(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return s.replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
    }


    private static final Color[] COULEURS = {
        new Color(0x9E, 0xD2, 0xD6), new Color(0xF5, 0xBF, 0xA1), new Color(0xB8, 0xD8, 0xBA),
        new Color(0xF2, 0xD4, 0x8F), new Color(0xC9, 0xB6, 0xE4), new Color(0xA7, 0xC7, 0xE7),
        new Color(0xF4, 0xA6, 0xA6), new Color(0xCF, 0xD8, 0xDC)
    };

    /** Image de remplacement (fond colore + titre) quand aucune photo n'est fournie. */
    static byte[] image(String titre, CategorieDon cat) {
        int w = 640, h = 420;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        Color fond = COULEURS[cat.ordinal() % COULEURS.length];
        g.setPaint(new GradientPaint(0, 0, fond, w, h, fond.brighter()));
        g.fillRect(0, 0, w, h);

        g.setColor(new Color(255, 255, 255, 110));
        g.fillOval(w - 260, -80, 340, 340);
        g.fillOval(-90, h - 170, 260, 260);

        g.setColor(new Color(0x2B, 0x3A, 0x42));
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 22));
        g.drawString(cat.getLibelle().toUpperCase(), 36, 60);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 40));
        int y = 200;
        for (String ligne : couper(titre, 22)) {
            g.drawString(ligne, 36, y);
            y += 50;
        }
        g.dispose();
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            ImageIO.write(img, "png", out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static List<String> couper(String texte, int max) {
        List<String> lignes = new ArrayList<>();
        StringBuilder courante = new StringBuilder();
        for (String mot : texte.split(" ")) {
            if (courante.length() + mot.length() + 1 > max && courante.length() > 0) {
                lignes.add(courante.toString());
                courante.setLength(0);
            }
            if (courante.length() > 0) courante.append(' ');
            courante.append(mot);
        }
        if (courante.length() > 0) lignes.add(courante.toString());
        return lignes;
    }
}

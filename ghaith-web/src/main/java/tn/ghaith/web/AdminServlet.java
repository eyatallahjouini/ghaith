package tn.ghaith.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.ghaith.dao.*;
import tn.ghaith.model.*;
import tn.ghaith.service.*;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Espace administrateur (protege par AuthFilter : profil ADMIN obligatoire).
 *  /admin                  tableau de bord
 *  /admin/dons             recherche, validation, refus, litiges
 *  /admin/associations     associations partenaires
 *  /admin/beneficiaires    beneficiaires et liens secrets
 *  /admin/utilisateurs     comptes (activer / desactiver)
 *  /admin/statistiques     chiffres fournis par le service Spring Boot
 */
@WebServlet(name = "AdminServlet", urlPatterns = {"/admin", "/admin/*"})
public class AdminServlet extends BaseServlet {

    private final DonDao donDao = new DonDao();
    private final HistoriqueDao historiqueDao = new HistoriqueDao();
    private final AssociationDao associationDao = new AssociationDao();
    private final BeneficiaireDao beneficiaireDao = new BeneficiaireDao();
    private final UtilisateurDao utilisateurDao = new UtilisateurDao();
    private final DemandeDao demandeDao = new DemandeDao();
    private final DonService donService = new DonService();
    private final DemandeService demandeService = new DemandeService();
    private final AssociationService associationService = new AssociationService();
    private final UtilisateurService utilisateurService = new UtilisateurService();
    private final StatsClient statsClient = new StatsClient();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getPathInfo() == null ? "/" : req.getPathInfo();
        switch (action) {
            case "/":
                req.setAttribute("parStatut", donDao.compterParStatut());
                req.setAttribute("aValider", donDao.parStatut(StatutDon.PROPOSE));
                req.setAttribute("litiges", donDao.parStatut(StatutDon.LITIGE));
                req.setAttribute("demandes", demandeDao.enAttente());
                req.setAttribute("journal", historiqueDao.derniers(15));
                req.setAttribute("nbUtilisateurs", utilisateurDao.compter());
                vue(req, resp, "admin/tableau-de-bord");
                break;
            case "/dons": {
                StatutDon statut = Validation.enumerationOptionnelle(StatutDon.class, req.getParameter("statut"));
                CategorieDon categorie = Validation.enumerationOptionnelle(CategorieDon.class, req.getParameter("categorie"));
                Gouvernorat gouvernorat = Gouvernorat.depuisTexte(req.getParameter("gouvernorat"));
                req.setAttribute("dons", donDao.rechercher(statut, categorie, gouvernorat, req.getParameter("q")));
                req.setAttribute("statuts", StatutDon.values());
                req.setAttribute("categories", CategorieDon.values());
                vue(req, resp, "admin/dons");
                break;
            }
            case "/associations":
                req.setAttribute("associations", associationDao.toutesTriees());
                req.setAttribute("edition", associationDao.trouver(Validation.id(req.getParameter("id"))).orElse(null));
                vue(req, resp, "admin/associations");
                break;
            case "/beneficiaires":
                req.setAttribute("beneficiaires", beneficiaireDao.tousAvecAssociation());
                req.setAttribute("associations", associationDao.actives());
                req.setAttribute("baseUrl", baseUrl(req));
                vue(req, resp, "admin/beneficiaires");
                break;
            case "/utilisateurs":
                req.setAttribute("utilisateurs", utilisateurDao.tousTries());
                vue(req, resp, "admin/utilisateurs");
                break;
            case "/statistiques": {
                int mois = 12;
                String m = req.getParameter("mois");
                if (m != null && m.matches("[0-9]{1,2}")) mois = Math.max(1, Math.min(24, Integer.parseInt(m)));
                Object parStatut = statsClient.lire("dons-par-statut");
                req.setAttribute("serviceDisponible", parStatut != null);
                req.setAttribute("serviceUrl", statsClient.getBaseUrl());
                req.setAttribute("mois", mois);
                if (parStatut != null) {
                    req.setAttribute("parStatut", parStatut);
                    req.setAttribute("topTransporteurs", statsClient.lire("top-transporteurs?limite=5"));
                    req.setAttribute("parAssociation", statsClient.lire("livraisons-par-association?mois=" + mois));
                    req.setAttribute("resume", statsClient.lire("resume"));
                }
                vue(req, resp, "admin/statistiques");
                break;
            }
            default:
                introuvable(resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        verifierCsrf(req);
        Utilisateur admin = moi(req);
        String action = req.getPathInfo() == null ? "/" : req.getPathInfo();
        switch (action) {
            case "/dons/valider": {
                Don don = chargerDon(req);
                AssociationPartenaire a = associationDao.trouver(Validation.id(req.getParameter("associationId"))).orElse(null);
                Beneficiaire b = lireBeneficiaire(req, a);
                donService.valider(admin, don, a, b);
                succes(req, b == null ? "Don validé : les familles du gouvernorat peuvent maintenant le demander."
                        : "Don validé : il est maintenant visible par les bénévoles.");
                rediriger(req, resp, "/dons/detail?id=" + don.getId());
                break;
            }
            case "/dons/attribuer": {
                Don don = chargerDon(req);
                donService.attribuer(admin, don, lireBeneficiaire(req, don.getAssociation()));
                succes(req, "Don attribué : il est maintenant visible par les bénévoles.");
                rediriger(req, resp, "/dons/detail?id=" + don.getId());
                break;
            }
            case "/demandes/accepter": {
                Demande d = chargerDemande(req);
                demandeService.accepter(admin, d);
                succes(req, "Demande acceptée : le don est maintenant visible par les bénévoles.");
                rediriger(req, resp, "/dons/detail?id=" + d.getDon().getId());
                break;
            }
            case "/demandes/refuser": {
                Demande d = chargerDemande(req);
                demandeService.refuser(admin, d, req.getParameter("motif"));
                succes(req, "Demande refusée, la personne est prévenue.");
                rediriger(req, resp, "/dons/detail?id=" + d.getDon().getId());
                break;
            }
            case "/dons/refuser": {
                Don don = chargerDon(req);
                donService.refuser(admin, don, req.getParameter("motif"));
                succes(req, "Don refusé, le donateur est prévenu.");
                rediriger(req, resp, "/dons/detail?id=" + don.getId());
                break;
            }
            case "/dons/litige": {
                Don don = chargerDon(req);
                donService.resoudreLitige(admin, don, req.getParameter("decision"));
                succes(req, "Litige clos.");
                rediriger(req, resp, "/dons/detail?id=" + don.getId());
                break;
            }
            case "/expirer": {
                int n = donService.expirerDons();
                succes(req, n == 0 ? "Aucun don à expirer." : n + " don(s) passé(s) en « Expiré ».");
                rediriger(req, resp, "/admin");
                break;
            }
            case "/associations": {
                if ("activer".equals(req.getParameter("action"))) {
                    associationService.changerActivation(Validation.id(req.getParameter("id")));
                    succes(req, "Statut de l'association modifié.");
                } else {
                    associationService.enregistrer(Validation.id(req.getParameter("id")), req.getParameter("nom"),
                            req.getParameter("ville"), req.getParameter("adresse"), req.getParameter("telephone"),
                            req.getParameter("email"), req.getParameter("description"));
                    succes(req, "Association enregistrée.");
                }
                rediriger(req, resp, "/admin/associations");
                break;
            }
            case "/beneficiaires": {
                if ("regenerer".equals(req.getParameter("action"))) {
                    associationService.regenererLien(Validation.id(req.getParameter("id")));
                    succes(req, "Nouveau lien généré : l'ancien ne fonctionne plus.");
                } else {
                    associationService.ajouterBeneficiaire(Validation.id(req.getParameter("associationId")),
                            req.getParameter("nom"), req.getParameter("telephone"), req.getParameter("adresse"),
                            req.getParameter("ville"));
                    succes(req, "Bénéficiaire ajouté. Envoyez-lui son lien secret.");
                }
                rediriger(req, resp, "/admin/beneficiaires");
                break;
            }
            case "/utilisateurs":
                utilisateurService.changerActivation(admin, Validation.id(req.getParameter("id")));
                succes(req, "Compte mis à jour.");
                rediriger(req, resp, "/admin/utilisateurs");
                break;
            default:
                introuvable(resp);
        }
    }

    private Don chargerDon(HttpServletRequest req) {
        return donDao.trouver(Validation.id(req.getParameter("id")))
                .orElseThrow(() -> MetierException.introuvable("Don"));
    }

    /** Le beneficiaire choisi dans la liste : une personne, ou l'association elle-meme (valeur "association"). */
    private Beneficiaire lireBeneficiaire(HttpServletRequest req, AssociationPartenaire association) {
        String choix = req.getParameter("beneficiaireId");
        if ("association".equals(choix) && association != null) return associationService.associationCommeBeneficiaire(association);
        return beneficiaireDao.trouver(Validation.id(choix)).orElse(null);
    }

    private Demande chargerDemande(HttpServletRequest req) {
        return demandeDao.trouver(Validation.id(req.getParameter("id")))
                .orElseThrow(() -> MetierException.introuvable("Demande"));
    }

    private static String baseUrl(HttpServletRequest req) {
        String port = (req.getServerPort() == 80 || req.getServerPort() == 443) ? "" : ":" + req.getServerPort();
        return req.getScheme() + "://" + req.getServerName() + port + req.getContextPath();
    }

    /** Utilise par la JSP des beneficiaires pour construire le lien secret. */
    public static String encoder(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}

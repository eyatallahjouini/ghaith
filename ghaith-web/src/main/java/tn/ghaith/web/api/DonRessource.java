package tn.ghaith.web.api;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import tn.ghaith.dao.DonDao;
import tn.ghaith.dao.VehiculeDao;
import tn.ghaith.model.*;
import tn.ghaith.service.DonService;
import tn.ghaith.service.MetierException;
import tn.ghaith.service.Validation;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Ressource REST JAX-RS /api/dons (JSON), securisee par ApiAuthFilter (HTTP Basic ou session).
 *
 *  GET    /api/dons                     liste (filtres ?statut=VALIDE&gouvernorat=TUNIS)   200
 *  GET    /api/dons/{id}                un don                                             200 / 404
 *  POST   /api/dons                     creation                                           201 + en-tete Location
 *  PUT    /api/dons/{id}                modification                                       200
 *  DELETE /api/dons/{id}                suppression                                        204
 *  POST   /api/dons/{id}/mission        un benevole accepte le transport                   201 / 409 si deja pris
 *
 * Les annotations font le travail de routage : @Path (adresse), @GET/@POST... (methode HTTP),
 * @PathParam / @QueryParam (morceaux de l'URL), @Produces/@Consumes (JSON).
 * Jackson convertit automatiquement DonDto <-> JSON.
 * Les erreurs metier (MetierException) sont transformees en JSON par MetierExceptionMapper.
 * Les regles sont celles de DonService : les memes que pour le site web.
 */
@Path("/dons")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class DonRessource {

    private final DonDao donDao = new DonDao();
    private final VehiculeDao vehiculeDao = new VehiculeDao();
    private final DonService donService = new DonService();

    /** La requete HTTP courante : ApiAuthFilter y a range l'utilisateur authentifie ("moi"). */
    @Context
    private HttpServletRequest requete;

    // ------------------------------------------------------------------ GET

    @GET
    public List<DonDto> lister(@QueryParam("statut") String statut, @QueryParam("gouvernorat") String gouvernorat) {
        StatutDon s = Validation.enumerationOptionnelle(StatutDon.class, statut);
        if (statut != null && !statut.isBlank() && s == null) throw new MetierException("Statut inconnu : " + statut);
        Gouvernorat g = gouvernorat == null || gouvernorat.isBlank() ? null : Validation.gouvernorat(gouvernorat);
        Utilisateur moi = moi();
        return donDao.lister(s, g).stream()
                .filter(d -> peutVoir(moi, d))
                .map(DonDto::de)
                .collect(Collectors.toList());
    }

    @GET
    @Path("/{id}")
    public DonDto lire(@PathParam("id") Long id) {
        Don don = charger(id);
        if (!peutVoir(moi(), don)) throw MetierException.interdit("Ce don n'est pas visible pour vous.");
        return DonDto.de(don);
    }

    // ------------------------------------------------------------------ POST

    @POST
    public Response creer(DonDto corps, @Context UriInfo uriInfo) {
        Don don = versEntite(corps);
        donService.declarer(moi(), don, null);
        URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(don.getId())).build();
        return Response.created(location).entity(DonDto.de(don)).build(); // 201 + Location
    }

    // ------------------------------------------------------------------ PUT

    @PUT
    @Path("/{id}")
    public DonDto modifier(@PathParam("id") Long id, DonDto corps) {
        Don don = charger(id);
        donService.modifier(moi(), don, versEntite(corps));
        return DonDto.de(don);
    }

    // ------------------------------------------------------------------ DELETE

    @DELETE
    @Path("/{id}")
    public Response supprimer(@PathParam("id") Long id) {
        donService.supprimer(moi(), charger(id));
        return Response.noContent().build(); // 204
    }

    // ------------------------------------------------------------------ Acceptation d'une mission

    /**
     * Le benevole connecte accepte de transporter le don. Corps facultatif : {"vehiculeId": 3}
     * (sans vehiculeId, on prend son premier vehicule assez grand).
     * Deux appels simultanes sur le meme don : le premier recoit 201, le second 409 (verrou dans DonService).
     */
    @POST
    @Path("/{id}/mission")
    public Response accepter(@PathParam("id") Long id, AcceptationDto corps) {
        Utilisateur moi = moi();
        Don don = charger(id);
        Vehicule vehicule;
        if (corps != null && corps.vehiculeId != null) {
            vehicule = vehiculeDao.trouver(corps.vehiculeId).orElse(null);
        } else {
            vehicule = vehiculeDao.actifsDe(moi.getId()).stream()
                    .filter(v -> DonService.peutPorter(v, don)).findFirst()
                    .orElse(vehiculeDao.actifsDe(moi.getId()).stream().findFirst().orElse(null));
        }
        donService.accepterMission(moi, don, vehicule);
        return Response.status(Response.Status.CREATED).entity(DonDto.de(don)).build();
    }

    /** Corps JSON de POST /api/dons/{id}/mission. */
    public static class AcceptationDto {
        public Long vehiculeId;
    }

    // ------------------------------------------------------------------ Outils

    private Utilisateur moi() {
        return (Utilisateur) requete.getAttribute("moi");
    }

    /**
     * Un admin voit tout ; un utilisateur voit ses dons, ceux qu'il transporte
     * et les dons valides de SON gouvernorat qui ont deja un beneficiaire (regle de zone).
     */
    private static boolean peutVoir(Utilisateur moi, Don d) {
        if (moi.isAdmin()) return true;
        if (d.isPretATransporter() && d.getGouvernorat() == moi.getGouvernorat()) return true;
        if (d.getDonateur().getId().equals(moi.getId())) return true;
        return d.getMissions().stream().anyMatch(m -> m.getTransporteur().getId().equals(moi.getId()));
    }

    private Don charger(Long id) {
        return donDao.trouver(id).orElseThrow(() -> MetierException.introuvable("Don n°" + id));
    }

    /** JSON recu -> objet Don (non enregistre) ; DonService fait les verifications. */
    private static Don versEntite(DonDto c) {
        if (c == null) throw new MetierException("Le corps doit être un objet JSON.");
        Don d = new Don();
        d.setTitre(c.titre);
        d.setDescription(c.description);
        d.setCategorie(Validation.enumeration(CategorieDon.class, c.categorie, "categorie"));
        d.setQuantite(c.quantite);
        d.setPoidsKg(c.poidsKg);
        d.setAdresseRecuperation(c.adresseRecuperation);
        d.setGouvernorat(Validation.gouvernorat(c.gouvernorat));
        d.setTelephoneContact(c.telephoneContact);
        d.setDateLimite(c.dateLimite);
        return d;
    }
}

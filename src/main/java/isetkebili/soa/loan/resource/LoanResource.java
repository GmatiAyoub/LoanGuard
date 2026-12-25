package isetkebili.soa.loan.resource;

import isetkebili.soa.loan.dao.LoanDAO;
import isetkebili.soa.loan.model.LoanDecision;
import isetkebili.soa.loan.model.LoanRecord;
import isetkebili.soa.loan.model.LoanRequest;
import isetkebili.soa.loan.service.ExchangeRateService;
import isetkebili.soa.loan.service.LoanEvaluator;

import java.sql.SQLException;
import java.util.Collections;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.DELETE;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.QueryParam;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

@Path("/loan")
@Produces(MediaType.APPLICATION_JSON + ";charset=UTF-8")
public class LoanResource {
    private final LoanEvaluator evaluator = new LoanEvaluator();
    private final ExchangeRateService exchange = new ExchangeRateService();
    private final LoanDAO dao = new LoanDAO();

    /** Flux : validation -> appel externe -> évaluation -> persistance -> réponse. */
    @POST
    @Path("/request")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response submit(LoanRequest req) throws SQLException {
        String erreur = validate(req);
        if (erreur != null) {
            return error(400, erreur);
        }
        ExchangeRateService.Rate rate = exchange.getRate();
        LoanDecision decision = evaluator.evaluate(req);

        LoanRecord r = new LoanRecord();
        r.nom = req.getNom().trim();
        r.prenom = req.getPrenom().trim();
        r.sexe = req.getSexe();
        r.age = req.getAge();
        r.salaire = req.getSalaire();
        r.montant = req.getMontant();
        r.typePret = req.getTypePret();
        r.dureeMois = req.getDureeMois();
        r.accepted = decision.isAccepted();
        r.mensualite = r.accepted
                ? r.montant / r.dureeMois
                : 0;
        r.statut = r.accepted ? "ACCEPTEE" : "REFUSEE";
        r.reason = decision.getReason();
        r.limit = decision.getLimit();
        r.exchangeRate = rate.value;
        r.rateFallback = rate.fallback;

        return Response.status(201).entity(dao.save(r)).build(); // 201 : demande créée
    }

    @GET
    @Path("/history")
    public Response history() throws SQLException {
        return Response.ok(dao.findAll()).build();
    }

    @GET
    @Path("/history/filter")
    public Response filter(@QueryParam("status") String status,
                          @QueryParam("type") String type) throws SQLException {
        return Response.ok(dao.findFiltered(status, type)).build();
    }

    @GET
    @Path("/history/{id}")
    public Response detail(@PathParam("id") long id) throws SQLException {
        LoanRecord r = dao.findById(id);
        return r == null ? error(404, "Demande introuvable.") : Response.ok(r).build();
    }

    @PUT
    @Path("/history/{id}/status")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response updateStatus(@PathParam("id") long id,
                                 LoanRecord body) throws SQLException {
        if (body == null || body.statut == null) {
            return error(400, "Champ statut obligatoire.");
        }
        String statut = body.statut.trim().toUpperCase();
        if (!statut.matches("EN_COURS|ACCEPTEE|REFUSEE|ANNULEE")) {
            return error(400, "Statut invalide.");
        }
        LoanRecord updated = dao.updateStatus(id, statut);
        return updated == null ? error(404, "Demande introuvable.") : Response.ok(updated).build();
    }

    @DELETE
    @Path("/history/{id}")
    public Response delete(@PathParam("id") long id) throws SQLException {
        boolean deleted = dao.delete(id);
        return deleted ? Response.noContent().build() : error(404, "Demande introuvable.");
    }

    @GET
    @Path("/stats")
    public Response stats() throws SQLException {
        return Response.ok(dao.stats()).build();
    }

    // Validation du format (400). Les règles d'éligibilité sont dans LoanEvaluator.
    private String validate(LoanRequest r) {
        if (r == null) return "Corps de requête manquant.";
        if (isBlank(r.getNom()) || isBlank(r.getPrenom())) return "Nom et prénom obligatoires.";
        if (!"M".equals(r.getSexe()) && !"F".equals(r.getSexe())) return "Sexe : M ou F.";
        if (r.getAge() == null || r.getAge() <= 0) return "Âge invalide.";
        if (r.getSalaire() == null || r.getSalaire() < 0) return "Salaire invalide.";
        if (r.getMontant() == null || r.getMontant() <= 0) return "Montant invalide.";
        if (isBlank(r.getTypePret())) return "Type de prêt obligatoire.";
        if (!r.getTypePret().matches("PERSONNEL|IMMOBILIER|AUTOMOBILE")) {
            return "Type de prêt invalide.";
        }
        if (r.getDureeMois() == null || r.getDureeMois() < 6 || r.getDureeMois() > 360) {
            return "Durée invalide (entre 6 et 360 mois).";
        }
        return null;
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private Response error(int status, String message) {
        return Response.status(status).entity(Collections.singletonMap("error", message)).build();
    }
}

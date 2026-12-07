package com.isgt.app.commerciale.servlets;

import com.isgt.app.commerciale.beans.AvoirClient;
import com.isgt.app.commerciale.beans.Client;
import com.isgt.app.commerciale.beans.MoyenPaiement;
import com.isgt.app.commerciale.beans.Remboursement;
import com.isgt.app.commerciale.beans.Utilisateur;
import com.isgt.app.commerciale.utils.SecurityUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;

@WebServlet("/remboursements")
public class RemboursementServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("remboursements", Remboursement.lister(SecurityUtil.trimOrNull(req.getParameter("statut"))));
            req.setAttribute("clients", Client.listerActifs());
            req.setAttribute("avoirsEmis", AvoirClient.lister(null, AvoirClient.STATUT_EMIS));
            req.setAttribute("moyensPaiement", MoyenPaiement.lister(true));
            req.getRequestDispatcher("/WEB-INF/views/finance/remboursements.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Utilisateur u = SecurityUtil.getUtilisateurConnecte(req);
        String action = req.getParameter("action");
        String ip = SecurityUtil.getClientIp(req);
        try {
            if ("creer".equals(action)) {
                if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_COMPTABLE)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                int idClient = SecurityUtil.parseIntOrDefault(req.getParameter("idClient"), 0);
                int idFacture = SecurityUtil.parseIntOrDefault(req.getParameter("idFacture"), 0);
                int idAvoir = SecurityUtil.parseIntOrDefault(req.getParameter("idAvoir"), 0);
                BigDecimal montant = SecurityUtil.parseBigDecimalOrDefault(req.getParameter("montant"), BigDecimal.ZERO);
                Remboursement.creerDemande(idClient, idFacture > 0 ? idFacture : null, idAvoir > 0 ? idAvoir : null,
                        montant, req.getParameter("motif"), u, ip);
                req.getSession().setAttribute("flashSucces", "Demande de remboursement créée et soumise à l'Administrateur.");
            } else if ("decider".equals(action)) {
                if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_ADMINISTRATEUR)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                int idRmb = SecurityUtil.parseIntOrDefault(req.getParameter("idRemboursement"), 0);
                boolean approuver = "approuver".equals(req.getParameter("decision"));
                Remboursement.decider(idRmb, approuver, req.getParameter("motifDecision"), u, ip);
                req.getSession().setAttribute("flashSucces", approuver
                        ? "Remboursement approuvé ; le Comptable peut enregistrer son exécution."
                        : "Demande de remboursement refusée.");
            } else if ("executer".equals(action)) {
                if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_COMPTABLE)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                int idRmb = SecurityUtil.parseIntOrDefault(req.getParameter("idRemboursement"), 0);
                int idMoyen = SecurityUtil.parseIntOrDefault(req.getParameter("idMoyenPaiement"), 0);
                Remboursement.executer(idRmb, idMoyen, req.getParameter("referenceExecution"),
                        req.getParameter("preuveNote"), u, ip);
                req.getSession().setAttribute("flashSucces", "Exécution du remboursement enregistrée (O05).");
            }
        } catch (SecurityException e) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, e.getMessage());
            return;
        } catch (IllegalArgumentException | IllegalStateException e) {
            req.getSession().setAttribute("flashErreur", e.getMessage());
        } catch (SQLException e) {
            req.getSession().setAttribute("flashErreur", "Erreur SQL : " + e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/remboursements");
    }
}

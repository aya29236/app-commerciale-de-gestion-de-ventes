package com.isgt.app.commerciale.servlets;

import com.isgt.app.commerciale.beans.Client;
import com.isgt.app.commerciale.beans.FactureClient;
import com.isgt.app.commerciale.beans.MoyenPaiement;
import com.isgt.app.commerciale.beans.PaiementClient;
import com.isgt.app.commerciale.beans.Utilisateur;
import com.isgt.app.commerciale.utils.SecurityUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@WebServlet("/paiements")
public class PaiementServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            String idParam = req.getParameter("id");
            if (idParam != null) {
                int id = SecurityUtil.parseIntOrDefault(idParam, 0);
                PaiementClient p = PaiementClient.trouverAvecDetails(id);
                if (p == null) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                req.setAttribute("paiement", p);
                req.setAttribute("facturesImpayees", FactureClient.rechercher(
                        null, p.getIdClient(), null, FactureClient.STATUT_DOC_EMISE, 1, 100));
                req.getRequestDispatcher("/WEB-INF/views/finance/paiement-detail.jsp").forward(req, resp);
                return;
            }

            int idClient = SecurityUtil.parseIntOrDefault(req.getParameter("idClient"), 0);
            String stAff = SecurityUtil.trimOrNull(req.getParameter("statutAffectation"));
            req.setAttribute("paiements", PaiementClient.rechercher(idClient > 0 ? idClient : null, stAff, 1, 50));
            req.setAttribute("clients", Client.listerActifs());
            req.setAttribute("moyensPaiement", MoyenPaiement.lister(true));
            req.setAttribute("facturesImpayees", FactureClient.rechercher(
                    null, idClient > 0 ? idClient : null, null, FactureClient.STATUT_DOC_EMISE, 1, 100));
            req.getRequestDispatcher("/WEB-INF/views/finance/paiements.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Utilisateur u = SecurityUtil.getUtilisateurConnecte(req);
        String action = req.getParameter("action");
        String ip = SecurityUtil.getClientIp(req);
        int idPaiement = SecurityUtil.parseIntOrDefault(req.getParameter("idPaiement"), 0);

        try {
            if ("enregistrer".equals(action)) {
                if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_COMPTABLE)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                int idClient = SecurityUtil.parseIntOrDefault(req.getParameter("idClient"), 0);
                String dStr = SecurityUtil.trimOrNull(req.getParameter("datePaiement"));
                Date datePay = dStr != null ? Date.valueOf(dStr) : Date.valueOf(LocalDate.now());
                int idMoyen = SecurityUtil.parseIntOrDefault(req.getParameter("idMoyenPaiement"), 0);
                String refExt = req.getParameter("referenceExterne");
                BigDecimal montantTotal = SecurityUtil.parseBigDecimalOrDefault(req.getParameter("montantTotal"), BigDecimal.ZERO);
                String mode = req.getParameter("modeAffectation");

                Map<Integer, BigDecimal> manuel = lireAffectationsManuelles(req);
                idPaiement = PaiementClient.enregistrer(idClient, datePay, idMoyen, refExt, montantTotal, mode, manuel, u, ip);
                req.getSession().setAttribute("flashSucces", "Règlement enregistré avec succès.");
                resp.sendRedirect(req.getContextPath() + "/paiements?id=" + idPaiement);
                return;
            } else if ("affecter".equals(action)) {
                if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_COMPTABLE)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                String mode = req.getParameter("modeAffectation");
                PaiementClient.affecterExistant(idPaiement, mode, lireAffectationsManuelles(req), u, ip);
                req.getSession().setAttribute("flashSucces", "Affectation du solde effectuée.");
            } else if ("annuler".equals(action)) {
                if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_ADMINISTRATEUR)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                PaiementClient.annuler(idPaiement, req.getParameter("motifAnnulation"), u, ip);
                req.getSession().setAttribute("flashSucces", "Paiement annulé par l'Administrateur et soldes recalculés (D059).");
            }
        } catch (SecurityException e) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, e.getMessage());
            return;
        } catch (IllegalArgumentException | IllegalStateException e) {
            req.getSession().setAttribute("flashErreur", e.getMessage());
        } catch (SQLException e) {
            req.getSession().setAttribute("flashErreur", "Erreur SQL : " + e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + (idPaiement > 0 ? "/paiements?id=" + idPaiement : "/paiements"));
    }

    private Map<Integer, BigDecimal> lireAffectationsManuelles(HttpServletRequest req) {
        Map<Integer, BigDecimal> map = new LinkedHashMap<>();
        String[] facIds = req.getParameterValues("idFactureAffect");
        String[] mnts = req.getParameterValues("montantAffect");
        if (facIds != null && mnts != null) {
            for (int i = 0; i < Math.min(facIds.length, mnts.length); i++) {
                int idF = SecurityUtil.parseIntOrDefault(facIds[i], 0);
                BigDecimal m = SecurityUtil.parseBigDecimalOrDefault(mnts[i], BigDecimal.ZERO);
                if (idF > 0 && m.compareTo(BigDecimal.ZERO) > 0) {
                    map.merge(idF, m, BigDecimal::add);
                }
            }
        }
        return map;
    }
}

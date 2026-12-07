package com.isgt.app.commerciale.servlets;

import com.isgt.app.commerciale.beans.AvoirClient;
import com.isgt.app.commerciale.beans.BonLivraison;
import com.isgt.app.commerciale.beans.Client;
import com.isgt.app.commerciale.beans.FactureClient;
import com.isgt.app.commerciale.beans.PaiementClient;
import com.isgt.app.commerciale.beans.Utilisateur;
import com.isgt.app.commerciale.utils.SecurityUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;

@WebServlet("/factures")
public class FactureServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            String idParam = req.getParameter("id");
            if (idParam != null) {
                int id = SecurityUtil.parseIntOrDefault(idParam, 0);
                FactureClient f = FactureClient.trouverAvecDetails(id);
                if (f == null) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                req.setAttribute("facture", f);
                req.setAttribute("avoirsFacture", AvoirClient.listerParFacture(id));
                req.setAttribute("paiementsFacture", PaiementClient.listerParFacture(id));
                req.getRequestDispatcher("/WEB-INF/views/finance/facture-detail.jsp").forward(req, resp);
                return;
            }

            String motCle = SecurityUtil.trimOrNull(req.getParameter("q"));
            int idClient = SecurityUtil.parseIntOrDefault(req.getParameter("idClient"), 0);
            String statutPaiement = SecurityUtil.trimOrNull(req.getParameter("statutPaiement"));
            String statutDoc = SecurityUtil.trimOrNull(req.getParameter("statutDocument"));
            int page = SecurityUtil.parseIntOrDefault(req.getParameter("page"), 1);
            int taille = 15;
            int total = FactureClient.compter(motCle, idClient > 0 ? idClient : null, statutPaiement, statutDoc);

            req.setAttribute("factures", FactureClient.rechercher(motCle, idClient > 0 ? idClient : null, statutPaiement, statutDoc, page, taille));
            req.setAttribute("blFacturables", BonLivraison.rechercher(null, null, true, null, 1, 50));
            req.setAttribute("clients", Client.listerActifs());
            req.setAttribute("total", total);
            req.setAttribute("page", page);
            req.setAttribute("totalPages", Math.max(1, (int) Math.ceil(total / (double) taille)));
            req.getRequestDispatcher("/WEB-INF/views/finance/factures.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Utilisateur comptable = SecurityUtil.getUtilisateurConnecte(req);
        if (!SecurityUtil.hasRole(comptable, Utilisateur.ROLE_COMPTABLE)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        String action = req.getParameter("action");
        String ip = SecurityUtil.getClientIp(req);
        int idFacture = SecurityUtil.parseIntOrDefault(req.getParameter("idFacture"), 0);

        try {
            if ("generer".equals(action)) {
                int idBl = SecurityUtil.parseIntOrDefault(req.getParameter("idBl"), 0);
                String dStr = SecurityUtil.trimOrNull(req.getParameter("dateFacture"));
                Date dateFac = dStr != null ? Date.valueOf(dStr) : Date.valueOf(LocalDate.now());
                idFacture = FactureClient.genererDepuisBl(idBl, dateFac, comptable, ip);
                req.getSession().setAttribute("flashSucces", "Facture générée et émise avec succès depuis le BL (D001, D004).");
                resp.sendRedirect(req.getContextPath() + "/factures?id=" + idFacture);
                return;
            } else if ("annuler".equals(action)) {
                FactureClient.annuler(idFacture, req.getParameter("motifAnnulation"), comptable, ip);
                req.getSession().setAttribute("flashSucces", "Facture annulée avec motif conservé (W07).");
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            req.getSession().setAttribute("flashErreur", e.getMessage());
        } catch (SQLException e) {
            req.getSession().setAttribute("flashErreur", "Erreur SQL : " + e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + (idFacture > 0 ? "/factures?id=" + idFacture : "/factures"));
    }
}

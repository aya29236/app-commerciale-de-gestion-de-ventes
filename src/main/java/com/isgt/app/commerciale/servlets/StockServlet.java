package com.isgt.app.commerciale.servlets;

import com.isgt.app.commerciale.beans.DemandeCorrectionStock;
import com.isgt.app.commerciale.beans.MouvementStock;
import com.isgt.app.commerciale.beans.Produit;
import com.isgt.app.commerciale.beans.ReservationStock;
import com.isgt.app.commerciale.beans.Utilisateur;
import com.isgt.app.commerciale.utils.SecurityUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;

@WebServlet("/stock")
public class StockServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            int idProduit = SecurityUtil.parseIntOrDefault(req.getParameter("idProduit"), 0);
            String typeMvt = SecurityUtil.trimOrNull(req.getParameter("typeMouvement"));
            String d1 = SecurityUtil.trimOrNull(req.getParameter("dateDebut"));
            String d2 = SecurityUtil.trimOrNull(req.getParameter("dateFin"));
            LocalDate dateDebut = d1 != null ? LocalDate.parse(d1) : null;
            LocalDate dateFin = d2 != null ? LocalDate.parse(d2) : null;
            int page = SecurityUtil.parseIntOrDefault(req.getParameter("page"), 1);
            int taille = 20;

            req.setAttribute("produits", Produit.listerActifs());
            req.setAttribute("alertesStock", Produit.listerAlertesStockFaible());
            req.setAttribute("mouvements", MouvementStock.rechercher(idProduit > 0 ? idProduit : null, typeMvt, dateDebut, dateFin, page, taille));
            req.setAttribute("totalMvt", MouvementStock.compter(idProduit > 0 ? idProduit : null, typeMvt, dateDebut, dateFin));
            req.setAttribute("reservations", ReservationStock.lister(SecurityUtil.trimOrNull(req.getParameter("statutRes")), 1, 50));
            req.setAttribute("corrections", DemandeCorrectionStock.lister(null, 1, 50));
            req.setAttribute("page", page);
            req.getRequestDispatcher("/WEB-INF/views/stock/gestion.jsp").forward(req, resp);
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
            if ("expirations".equals(action)) {
                if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_MAGASINIER, Utilisateur.ROLE_ADMINISTRATEUR)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                int nb = ReservationStock.traiterExpirations(u, ip);
                req.getSession().setAttribute("flashSucces", nb + " réservation(s) expirée(s) traitée(s) (règle 7 jours D084).");
            } else if ("demande-correction".equals(action)) {
                if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_MAGASINIER, Utilisateur.ROLE_ADMINISTRATEUR)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                int idProd = SecurityUtil.parseIntOrDefault(req.getParameter("idProduit"), 0);
                String typeDemande = req.getParameter("typeDemande");
                int qte = SecurityUtil.parseIntOrDefault(req.getParameter("quantite"), 0);
                String justification = req.getParameter("justification");
                boolean directe = "true".equals(req.getParameter("validerDirectement"))
                        && Utilisateur.ROLE_ADMINISTRATEUR.equals(u.getRole());
                DemandeCorrectionStock.creerDemande(idProd, typeDemande, qte, justification, directe, u, ip);
                req.getSession().setAttribute("flashSucces", directe
                        ? "Correction/décision quarantaine appliquée directement par l'Administrateur."
                        : "Demande transmise pour approbation de l'Administrateur.");
            } else if ("decider-correction".equals(action)) {
                if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_ADMINISTRATEUR)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                int idCorr = SecurityUtil.parseIntOrDefault(req.getParameter("idCorrection"), 0);
                boolean approuver = "approuver".equals(req.getParameter("decision"));
                DemandeCorrectionStock.decider(idCorr, approuver, req.getParameter("motifDecision"), u, ip);
                req.getSession().setAttribute("flashSucces", approuver
                        ? "Demande approuvée et stock mis à jour."
                        : "Demande rejetée (historique conservé).");
            }
        } catch (SecurityException e) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, e.getMessage());
            return;
        } catch (IllegalArgumentException | IllegalStateException e) {
            req.getSession().setAttribute("flashErreur", e.getMessage());
        } catch (SQLException e) {
            req.getSession().setAttribute("flashErreur", "Erreur SQL : " + e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/stock");
    }
}

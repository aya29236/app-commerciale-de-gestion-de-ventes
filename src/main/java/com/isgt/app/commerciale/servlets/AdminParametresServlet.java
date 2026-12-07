package com.isgt.app.commerciale.servlets;

import com.isgt.app.commerciale.beans.MoyenPaiement;
import com.isgt.app.commerciale.beans.TauxTva;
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

@WebServlet("/admin/parametres")
public class AdminParametresServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("tauxTvaListe", TauxTva.lister(false));
            req.setAttribute("historiqueTva", TauxTva.listerHistorique());
            req.setAttribute("moyensPaiement", MoyenPaiement.lister(false));
            req.getRequestDispatcher("/WEB-INF/views/admin/parametres.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Utilisateur admin = SecurityUtil.getUtilisateurConnecte(req);
        if (!SecurityUtil.hasRole(admin, Utilisateur.ROLE_ADMINISTRATEUR)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        String action = req.getParameter("action");
        String ip = SecurityUtil.getClientIp(req);
        try {
            if ("creer-tva".equals(action)) {
                TauxTva t = new TauxTva();
                t.setCode(req.getParameter("code"));
                t.setLibelle(req.getParameter("libelle"));
                t.setTaux(SecurityUtil.parseBigDecimalOrDefault(req.getParameter("taux"), BigDecimal.ZERO));
                t.setActif(true);
                TauxTva.creer(t, admin, ip);
                req.getSession().setAttribute("flashSucces", "Taux de TVA ajouté.");
            } else if ("modifier-tva".equals(action)) {
                TauxTva t = new TauxTva();
                t.setIdTva(SecurityUtil.parseIntOrDefault(req.getParameter("idTva"), 0));
                t.setLibelle(req.getParameter("libelle"));
                t.setTaux(SecurityUtil.parseBigDecimalOrDefault(req.getParameter("taux"), BigDecimal.ZERO));
                t.setActif("true".equals(req.getParameter("actif")) || "on".equals(req.getParameter("actif")));
                TauxTva.modifier(t, admin, ip);
                req.getSession().setAttribute("flashSucces", "Taux de TVA mis à jour (historique conservé).");
            } else if ("creer-moyen".equals(action)) {
                MoyenPaiement m = new MoyenPaiement();
                m.setCode(req.getParameter("code"));
                m.setLibelle(req.getParameter("libelle"));
                m.setActif(true);
                MoyenPaiement.creer(m, admin, ip);
                req.getSession().setAttribute("flashSucces", "Moyen de paiement ajouté.");
            } else if ("toggle-moyen".equals(action)) {
                MoyenPaiement.toggleActif(SecurityUtil.parseIntOrDefault(req.getParameter("idMoyen"), 0), admin, ip);
                req.getSession().setAttribute("flashSucces", "Statut du moyen de paiement mis à jour.");
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            req.getSession().setAttribute("flashErreur", e.getMessage());
        } catch (SQLException e) {
            req.getSession().setAttribute("flashErreur", "Erreur SQL : " + e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/admin/parametres");
    }
}

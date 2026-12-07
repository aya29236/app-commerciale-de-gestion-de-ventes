package com.isgt.app.commerciale.servlets;

import com.isgt.app.commerciale.beans.Fournisseur;
import com.isgt.app.commerciale.beans.Utilisateur;
import com.isgt.app.commerciale.utils.SecurityUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/fournisseurs")
public class FournisseurServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String motCle = SecurityUtil.trimOrNull(req.getParameter("q"));
        String actifStr = SecurityUtil.trimOrNull(req.getParameter("actif"));
        Boolean actif = actifStr == null ? null : Boolean.valueOf(actifStr);
        int page = SecurityUtil.parseIntOrDefault(req.getParameter("page"), 1);
        int taille = 15;
        try {
            int total = Fournisseur.compter(motCle, actif);
            req.setAttribute("fournisseurs", Fournisseur.rechercher(motCle, actif, page, taille));
            req.setAttribute("total", total);
            req.setAttribute("page", page);
            req.setAttribute("totalPages", Math.max(1, (int) Math.ceil(total / (double) taille)));
            String editId = req.getParameter("edit");
            if (editId != null) {
                req.setAttribute("edition", Fournisseur.trouverParId(SecurityUtil.parseIntOrDefault(editId, 0)));
            }
            req.getRequestDispatcher("/WEB-INF/views/achats/fournisseurs.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Utilisateur u = SecurityUtil.getUtilisateurConnecte(req);
        if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_COMMERCIAL, Utilisateur.ROLE_ADMINISTRATEUR)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        String action = req.getParameter("action");
        String ip = SecurityUtil.getClientIp(req);
        try {
            Fournisseur f = new Fournisseur();
            f.setRaisonSociale(req.getParameter("raisonSociale"));
            f.setPersonneContact(req.getParameter("personneContact"));
            f.setTelephone(req.getParameter("telephone"));
            f.setEmail(req.getParameter("email"));
            f.setAdresse(req.getParameter("adresse"));
            f.setIdentifiantFiscal(req.getParameter("identifiantFiscal"));
            f.setActif("true".equals(req.getParameter("actif")) || "on".equals(req.getParameter("actif")));
            if ("creer".equals(action)) {
                Fournisseur.creer(f, u, ip);
                req.getSession().setAttribute("flashSucces", "Fournisseur créé.");
            } else if ("modifier".equals(action)) {
                f.setIdFournisseur(SecurityUtil.parseIntOrDefault(req.getParameter("idFournisseur"), 0));
                Fournisseur.modifier(f, u, ip);
                req.getSession().setAttribute("flashSucces", "Fournisseur mis à jour.");
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            req.getSession().setAttribute("flashErreur", e.getMessage());
        } catch (SQLException e) {
            req.getSession().setAttribute("flashErreur", "Erreur SQL : " + e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/fournisseurs");
    }
}

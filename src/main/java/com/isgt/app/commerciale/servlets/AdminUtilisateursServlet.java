package com.isgt.app.commerciale.servlets;

import com.isgt.app.commerciale.beans.Utilisateur;
import com.isgt.app.commerciale.utils.SecurityUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/admin/utilisateurs")
public class AdminUtilisateursServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String motCle = SecurityUtil.trimOrNull(req.getParameter("q"));
        String role = SecurityUtil.trimOrNull(req.getParameter("role"));
        String actifStr = SecurityUtil.trimOrNull(req.getParameter("actif"));
        Boolean actif = actifStr == null ? null : Boolean.valueOf(actifStr);
        int page = SecurityUtil.parseIntOrDefault(req.getParameter("page"), 1);
        int taille = 15;

        try {
            int total = Utilisateur.compter(motCle, role, actif);
            req.setAttribute("utilisateurs", Utilisateur.rechercher(motCle, role, actif, page, taille));
            req.setAttribute("total", total);
            req.setAttribute("page", page);
            req.setAttribute("totalPages", Math.max(1, (int) Math.ceil(total / (double) taille)));
            req.setAttribute("roles", Utilisateur.ROLES_VALIDES);
            String editId = req.getParameter("edit");
            if (editId != null) {
                req.setAttribute("edition", Utilisateur.trouverParId(SecurityUtil.parseIntOrDefault(editId, 0)));
            }
            req.getRequestDispatcher("/WEB-INF/views/admin/utilisateurs.jsp").forward(req, resp);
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
            if ("creer".equals(action)) {
                Utilisateur u = new Utilisateur();
                u.setNom(req.getParameter("nom"));
                u.setPrenom(req.getParameter("prenom"));
                u.setEmail(req.getParameter("email"));
                u.setRole(req.getParameter("role"));
                u.setActif("true".equals(req.getParameter("actif")) || "on".equals(req.getParameter("actif")));
                Utilisateur.creer(u, req.getParameter("motDePasse"), admin, ip);
                req.getSession().setAttribute("flashSucces", "Compte utilisateur créé avec succès.");
            } else if ("modifier".equals(action)) {
                Utilisateur u = new Utilisateur();
                u.setIdUtilisateur(SecurityUtil.parseIntOrDefault(req.getParameter("idUtilisateur"), 0));
                u.setNom(req.getParameter("nom"));
                u.setPrenom(req.getParameter("prenom"));
                u.setEmail(req.getParameter("email"));
                u.setRole(req.getParameter("role"));
                u.setActif("true".equals(req.getParameter("actif")) || "on".equals(req.getParameter("actif")));
                Utilisateur.modifier(u, admin, ip);
                req.getSession().setAttribute("flashSucces", "Compte utilisateur mis à jour.");
            } else if ("reset-token".equals(action)) {
                String emailCible = req.getParameter("emailCible");
                String token = Utilisateur.creerJetonReinitialisation(emailCible, admin, ip);
                if (token != null) {
                    req.getSession().setAttribute("flashSucces",
                            "Jeton de réinitialisation généré (valable 30 min) pour " + emailCible + " : " + token);
                } else {
                    req.getSession().setAttribute("flashErreur", "Compte introuvable ou inactif.");
                }
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            req.getSession().setAttribute("flashErreur", e.getMessage());
        } catch (SQLException e) {
            req.getSession().setAttribute("flashErreur", "Erreur SQL : " + e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/admin/utilisateurs");
    }
}

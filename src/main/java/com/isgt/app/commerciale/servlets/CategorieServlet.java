package com.isgt.app.commerciale.servlets;

import com.isgt.app.commerciale.beans.Categorie;
import com.isgt.app.commerciale.beans.Utilisateur;
import com.isgt.app.commerciale.utils.SecurityUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/categories")
public class CategorieServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("categories", Categorie.lister(false));
            String editId = req.getParameter("edit");
            if (editId != null) {
                req.setAttribute("edition", Categorie.trouverParId(SecurityUtil.parseIntOrDefault(editId, 0)));
            }
            req.getRequestDispatcher("/WEB-INF/views/catalogue/categories.jsp").forward(req, resp);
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
            Categorie c = new Categorie();
            c.setNom(req.getParameter("nom"));
            c.setDescription(req.getParameter("description"));
            c.setActif("true".equals(req.getParameter("actif")) || "on".equals(req.getParameter("actif")));
            if ("creer".equals(action)) {
                Categorie.creer(c, admin, ip);
                req.getSession().setAttribute("flashSucces", "Catégorie créée.");
            } else if ("modifier".equals(action)) {
                c.setIdCategorie(SecurityUtil.parseIntOrDefault(req.getParameter("idCategorie"), 0));
                Categorie.modifier(c, admin, ip);
                req.getSession().setAttribute("flashSucces", "Catégorie modifiée.");
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            req.getSession().setAttribute("flashErreur", e.getMessage());
        } catch (SQLException e) {
            req.getSession().setAttribute("flashErreur", "Erreur SQL : " + e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/categories");
    }
}

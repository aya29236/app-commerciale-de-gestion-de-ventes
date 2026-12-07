package com.isgt.app.commerciale.servlets;

import com.isgt.app.commerciale.beans.Utilisateur;
import com.isgt.app.commerciale.utils.SecurityUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/connexion")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (SecurityUtil.getUtilisateurConnecte(req) != null) {
            resp.sendRedirect(req.getContextPath() + "/tableau-de-bord");
            return;
        }
        if ("1".equals(req.getParameter("inactif"))) {
            req.setAttribute("erreur", "Votre session a été fermée car votre compte est désactivé.");
        }
        req.getRequestDispatcher("/WEB-INF/views/auth/connexion.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = req.getParameter("email");
        String mdp = req.getParameter("motDePasse");
        try {
            Utilisateur u = Utilisateur.authentifier(email, mdp, SecurityUtil.getClientIp(req));
            if (u == null) {
                req.setAttribute("erreur", "Identifiants invalides.");
                req.setAttribute("emailSaisi", email);
                req.getRequestDispatcher("/WEB-INF/views/auth/connexion.jsp").forward(req, resp);
                return;
            }
            HttpSession old = req.getSession(false);
            if (old != null) {
                old.invalidate();
            }
            HttpSession session = req.getSession(true);
            session.setAttribute(SecurityUtil.SESSION_USER, u);
            resp.sendRedirect(req.getContextPath() + "/tableau-de-bord");
        } catch (IllegalStateException e) {
            req.setAttribute("erreur", e.getMessage());
            req.setAttribute("emailSaisi", email);
            req.getRequestDispatcher("/WEB-INF/views/auth/connexion.jsp").forward(req, resp);
        } catch (SQLException e) {
            req.setAttribute("erreur", "Erreur de connexion à la base de données PostgreSQL : " + e.getMessage());
            req.getRequestDispatcher("/WEB-INF/views/auth/connexion.jsp").forward(req, resp);
        }
    }
}

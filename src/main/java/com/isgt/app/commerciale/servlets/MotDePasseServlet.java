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

@WebServlet({"/mot-de-passe-oublie", "/mon-compte"})
public class MotDePasseServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        if ("/mon-compte".equals(path)) {
            req.getRequestDispatcher("/WEB-INF/views/auth/mon-compte.jsp").forward(req, resp);
        } else {
            req.getRequestDispatcher("/WEB-INF/views/auth/mot-de-passe-oublie.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        String action = req.getParameter("action");
        String ip = SecurityUtil.getClientIp(req);

        try {
            if ("/mon-compte".equals(path)) {
                Utilisateur u = SecurityUtil.getUtilisateurConnecte(req);
                String ancien = req.getParameter("ancienMotDePasse");
                String nouveau = req.getParameter("nouveauMotDePasse");
                String confirm = req.getParameter("confirmationMotDePasse");
                if (nouveau == null || !nouveau.equals(confirm)) {
                    throw new IllegalArgumentException("La confirmation ne correspond pas au nouveau mot de passe.");
                }
                Utilisateur.changerMotDePasse(u.getIdUtilisateur(), ancien, nouveau, ip);
                req.setAttribute("succes", "Votre mot de passe a été modifié avec succès.");
                req.getRequestDispatcher("/WEB-INF/views/auth/mon-compte.jsp").forward(req, resp);
            } else if ("demander".equals(action)) {
                String email = req.getParameter("email");
                // D023 : ne jamais révéler si l'email existe dans la réponse publique
                String tokenGenere = Utilisateur.creerJetonReinitialisation(email, null, ip);
                if (tokenGenere != null) {
                    getServletContext().log("[INFO] Jeton de récupération généré pour " + email + " : " + tokenGenere);
                }
                req.setAttribute("succes", "Si cette adresse correspond à un compte actif, un jeton temporaire de réinitialisation a été généré (valable 30 minutes).");
                req.getRequestDispatcher("/WEB-INF/views/auth/mot-de-passe-oublie.jsp").forward(req, resp);
            } else if ("reinitialiser".equals(action)) {
                String jeton = req.getParameter("jeton");
                String nouveau = req.getParameter("nouveauMotDePasse");
                String confirm = req.getParameter("confirmationMotDePasse");
                if (nouveau == null || !nouveau.equals(confirm)) {
                    throw new IllegalArgumentException("La confirmation ne correspond pas au nouveau mot de passe.");
                }
                Utilisateur.reinitialiserAvecJeton(jeton, nouveau, ip);
                req.setAttribute("succes", "Mot de passe réinitialisé avec succès. Vous pouvez vous connecter.");
                req.getRequestDispatcher("/WEB-INF/views/auth/connexion.jsp").forward(req, resp);
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            req.setAttribute("erreur", e.getMessage());
            req.getRequestDispatcher("/mon-compte".equals(path)
                    ? "/WEB-INF/views/auth/mon-compte.jsp"
                    : "/WEB-INF/views/auth/mot-de-passe-oublie.jsp").forward(req, resp);
        } catch (SQLException e) {
            req.setAttribute("erreur", "Erreur base de données : " + e.getMessage());
            req.getRequestDispatcher("/mon-compte".equals(path)
                    ? "/WEB-INF/views/auth/mon-compte.jsp"
                    : "/WEB-INF/views/auth/mot-de-passe-oublie.jsp").forward(req, resp);
        }
    }
}

package com.isgt.app.commerciale.servlets;

import com.isgt.app.commerciale.beans.Utilisateur;
import com.isgt.app.commerciale.utils.SecurityUtil;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

/**
 * Filtre transversal d'authentification et de contrôle RBAC serveur (Section 3.1 & 3.2).
 * Re-vérifie l'état actif et le rôle de l'utilisateur à chaque requête protégée.
 */
@WebFilter("/*")
public class AuthFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");

        String ctx = req.getContextPath();
        String uri = req.getRequestURI().substring(ctx.length());

        if (uri.equals("/") || uri.equals("/index.html")
                || uri.equals("/connexion")
                || uri.equals("/mot-de-passe-oublie")
                || uri.startsWith("/assets/")) {
            chain.doFilter(request, response);
            return;
        }

        Utilisateur sessionUser = SecurityUtil.getUtilisateurConnecte(req);
        if (sessionUser == null) {
            resp.sendRedirect(ctx + "/connexion");
            return;
        }

        // Contrôle en base de l'état actif et du rôle courant (Section 3.2)
        try {
            Utilisateur fresh = Utilisateur.trouverParId(sessionUser.getIdUtilisateur());
            if (fresh == null || !fresh.isActif()) {
                HttpSession session = req.getSession(false);
                if (session != null) {
                    session.invalidate();
                }
                resp.sendRedirect(ctx + "/connexion?inactif=1");
                return;
            }
            req.getSession(false).setAttribute(SecurityUtil.SESSION_USER, fresh);
            sessionUser = fresh;
        } catch (SQLException e) {
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Erreur d'accès à la base de données.");
            return;
        }

        if (!estRouteAutorisee(uri, sessionUser.getRole())) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        chain.doFilter(request, response);
    }

    private boolean estRouteAutorisee(String uri, String role) {
        if (uri.startsWith("/admin/")) {
            return Utilisateur.ROLE_ADMINISTRATEUR.equals(role);
        }
        if (uri.startsWith("/audit")) {
            return Utilisateur.ROLE_ADMINISTRATEUR.equals(role) || Utilisateur.ROLE_COMPTABLE.equals(role);
        }
        if (uri.startsWith("/paiements") || uri.startsWith("/remboursements") || uri.startsWith("/factures-fournisseurs")) {
            return Utilisateur.ROLE_ADMINISTRATEUR.equals(role) || Utilisateur.ROLE_COMPTABLE.equals(role);
        }
        if (uri.startsWith("/factures") || uri.startsWith("/avoirs")) {
            return Utilisateur.ROLE_ADMINISTRATEUR.equals(role)
                    || Utilisateur.ROLE_COMPTABLE.equals(role)
                    || Utilisateur.ROLE_COMMERCIAL.equals(role);
        }
        if (uri.startsWith("/coupons")) {
            return Utilisateur.ROLE_ADMINISTRATEUR.equals(role)
                    || Utilisateur.ROLE_COMMERCIAL.equals(role)
                    || Utilisateur.ROLE_COMPTABLE.equals(role);
        }
        if (uri.startsWith("/clients")) {
            return Utilisateur.ROLE_ADMINISTRATEUR.equals(role)
                    || Utilisateur.ROLE_COMMERCIAL.equals(role)
                    || Utilisateur.ROLE_COMPTABLE.equals(role);
        }
        return true;
    }
}

package com.isgt.app.commerciale.servlets;

import com.isgt.app.commerciale.beans.AvoirClient;
import com.isgt.app.commerciale.beans.BonRetour;
import com.isgt.app.commerciale.beans.FactureClient;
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
import java.util.ArrayList;
import java.util.List;

@WebServlet("/avoirs")
public class AvoirServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            String idFacParam = req.getParameter("nouveauPourFacture");
            if (idFacParam != null) {
                Utilisateur u = SecurityUtil.getUtilisateurConnecte(req);
                if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_COMPTABLE)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                req.setAttribute("facture", FactureClient.trouverAvecDetails(SecurityUtil.parseIntOrDefault(idFacParam, 0)));
                req.setAttribute("retoursValides", BonRetour.lister(BonRetour.STATUT_VALIDE, 1, 50));
                req.getRequestDispatcher("/WEB-INF/views/finance/avoir-nouveau.jsp").forward(req, resp);
                return;
            }

            req.setAttribute("avoirs", AvoirClient.lister(null, SecurityUtil.trimOrNull(req.getParameter("statut"))));
            req.setAttribute("facturesEmises", FactureClient.rechercher(null, null, null, FactureClient.STATUT_DOC_EMISE, 1, 50));
            req.getRequestDispatcher("/WEB-INF/views/finance/avoirs.jsp").forward(req, resp);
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
            if ("creer".equals(action)) {
                if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_COMPTABLE)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                int idFacture = SecurityUtil.parseIntOrDefault(req.getParameter("idFacture"), 0);
                int idRetour = SecurityUtil.parseIntOrDefault(req.getParameter("idRetour"), 0);
                String dStr = SecurityUtil.trimOrNull(req.getParameter("dateAvoir"));
                Date dateAvoir = dStr != null ? Date.valueOf(dStr) : Date.valueOf(LocalDate.now());
                String motif = req.getParameter("motif");
                boolean emettre = "true".equals(req.getParameter("emettreDirectement"));

                String[] lfIds = req.getParameterValues("idLigneFacture");
                String[] qtes = req.getParameterValues("quantiteCreditee");
                List<int[]> lignes = new ArrayList<>();
                if (lfIds != null && qtes != null) {
                    for (int i = 0; i < Math.min(lfIds.length, qtes.length); i++) {
                        int idLf = SecurityUtil.parseIntOrDefault(lfIds[i], 0);
                        int q = SecurityUtil.parseIntOrDefault(qtes[i], 0);
                        if (idLf > 0 && q > 0) {
                            lignes.add(new int[]{idLf, q, 0});
                        }
                    }
                }
                AvoirClient.creer(idFacture, idRetour > 0 ? idRetour : null, dateAvoir, motif, lignes, emettre, u, ip);
                req.getSession().setAttribute("flashSucces", emettre ? "Avoir client créé et émis." : "Avoir client enregistré en brouillon.");
            } else if ("emettre".equals(action)) {
                if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_COMPTABLE)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                AvoirClient.emettre(SecurityUtil.parseIntOrDefault(req.getParameter("idAvoir"), 0), u, ip);
                req.getSession().setAttribute("flashSucces", "Avoir émis et appliqué au solde de la facture.");
            } else if ("annuler".equals(action)) {
                if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_ADMINISTRATEUR)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                AvoirClient.annuler(SecurityUtil.parseIntOrDefault(req.getParameter("idAvoir"), 0),
                        req.getParameter("motifAnnulation"), u, ip);
                req.getSession().setAttribute("flashSucces", "Avoir annulé par l'Administrateur (O02).");
            }
        } catch (SecurityException e) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, e.getMessage());
            return;
        } catch (IllegalArgumentException | IllegalStateException e) {
            req.getSession().setAttribute("flashErreur", e.getMessage());
        } catch (SQLException e) {
            req.getSession().setAttribute("flashErreur", "Erreur SQL : " + e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/avoirs");
    }
}

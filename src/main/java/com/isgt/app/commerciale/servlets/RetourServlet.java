package com.isgt.app.commerciale.servlets;

import com.isgt.app.commerciale.beans.BonLivraison;
import com.isgt.app.commerciale.beans.BonRetour;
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

@WebServlet("/retours")
public class RetourServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            String idParam = req.getParameter("id");
            if (idParam != null) {
                int id = SecurityUtil.parseIntOrDefault(idParam, 0);
                BonRetour br = BonRetour.trouverAvecDetails(id);
                if (br == null) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                req.setAttribute("retour", br);
                req.getRequestDispatcher("/WEB-INF/views/livraisons/retour-detail.jsp").forward(req, resp);
                return;
            }

            String idBlParam = req.getParameter("nouveauPourBl");
            if (idBlParam != null) {
                Utilisateur u = SecurityUtil.getUtilisateurConnecte(req);
                if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_MAGASINIER)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                req.setAttribute("bl", BonLivraison.trouverAvecDetails(SecurityUtil.parseIntOrDefault(idBlParam, 0)));
                req.getRequestDispatcher("/WEB-INF/views/livraisons/retour-nouveau.jsp").forward(req, resp);
                return;
            }

            req.setAttribute("retours", BonRetour.lister(SecurityUtil.trimOrNull(req.getParameter("statut")), 1, 50));
            req.setAttribute("blsConfirmes", BonLivraison.rechercher(null, BonLivraison.STATUT_CONFIRME, false, null, 1, 50));
            req.getRequestDispatcher("/WEB-INF/views/livraisons/retours.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Utilisateur magasinier = SecurityUtil.getUtilisateurConnecte(req);
        if (!SecurityUtil.hasRole(magasinier, Utilisateur.ROLE_MAGASINIER)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        String action = req.getParameter("action");
        String ip = SecurityUtil.getClientIp(req);
        int idRetour = SecurityUtil.parseIntOrDefault(req.getParameter("idRetour"), 0);

        try {
            if ("creer".equals(action)) {
                int idBl = SecurityUtil.parseIntOrDefault(req.getParameter("idBl"), 0);
                String dStr = SecurityUtil.trimOrNull(req.getParameter("dateRetour"));
                Date dateRet = dStr != null ? Date.valueOf(dStr) : Date.valueOf(LocalDate.now());
                String motif = req.getParameter("motif");

                String[] lblIds = req.getParameterValues("idLigneBl");
                String[] qtes = req.getParameterValues("quantiteRetournee");
                String[] classes = req.getParameterValues("classification");
                List<BonRetour.LigneRetour> lignes = new ArrayList<>();
                if (lblIds != null && qtes != null && classes != null) {
                    for (int i = 0; i < lblIds.length; i++) {
                        int q = SecurityUtil.parseIntOrDefault(qtes[i], 0);
                        if (q > 0) {
                            BonRetour.LigneRetour lr = new BonRetour.LigneRetour();
                            lr.setIdLigneBl(SecurityUtil.parseIntOrDefault(lblIds[i], 0));
                            lr.setQuantiteRetournee(q);
                            lr.setClassification(classes[i]);
                            lignes.add(lr);
                        }
                    }
                }
                idRetour = BonRetour.creerBrouillon(idBl, dateRet, motif, lignes, magasinier, ip);
                req.getSession().setAttribute("flashSucces", "Bon de retour créé en brouillon pour inspection.");
                resp.sendRedirect(req.getContextPath() + "/retours?id=" + idRetour);
                return;
            } else if ("decider".equals(action)) {
                boolean valider = "valider".equals(req.getParameter("decision"));
                BonRetour.decider(idRetour, valider, req.getParameter("motifDecision"), magasinier, ip);
                req.getSession().setAttribute("flashSucces", valider
                        ? "Retour validé : produits aptes réintégrés au stock, quarantaine isolée (W03/W04)."
                        : "Retour rejeté avec motif conservé.");
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            req.getSession().setAttribute("flashErreur", e.getMessage());
        } catch (SQLException e) {
            req.getSession().setAttribute("flashErreur", "Erreur SQL : " + e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + (idRetour > 0 ? "/retours?id=" + idRetour : "/retours"));
    }
}

package com.isgt.app.commerciale.servlets;

import com.isgt.app.commerciale.beans.BonLivraison;
import com.isgt.app.commerciale.beans.Commande;
import com.isgt.app.commerciale.beans.Utilisateur;
import com.isgt.app.commerciale.utils.SecurityUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/bons-livraison")
public class BonLivraisonServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            String idParam = req.getParameter("id");
            if (idParam != null) {
                int id = SecurityUtil.parseIntOrDefault(idParam, 0);
                BonLivraison bl = BonLivraison.trouverAvecDetails(id);
                if (bl == null) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                req.setAttribute("bl", bl);
                req.setAttribute("commande", Commande.trouverAvecDetails(bl.getIdCommande()));
                req.getRequestDispatcher("/WEB-INF/views/livraisons/bl-detail.jsp").forward(req, resp);
                return;
            }

            String editParam = req.getParameter("edit");
            if (editParam != null) {
                Utilisateur u = SecurityUtil.getUtilisateurConnecte(req);
                if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_MAGASINIER)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                BonLivraison ed = BonLivraison.trouverAvecDetails(SecurityUtil.parseIntOrDefault(editParam, 0));
                if (ed == null) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                if (!BonLivraison.STATUT_BROUILLON.equals(ed.getStatut())) {
                    req.getSession().setAttribute("flashErreur", "Seul un BL brouillon peut être modifié.");
                    resp.sendRedirect(req.getContextPath() + "/bons-livraison?id=" + ed.getIdBl());
                    return;
                }
                req.setAttribute("edition", ed);
                req.setAttribute("commande", Commande.trouverAvecDetails(ed.getIdCommande()));
                req.getRequestDispatcher("/WEB-INF/views/livraisons/bl-nouveau.jsp").forward(req, resp);
                return;
            }

            String idCmdParam = req.getParameter("nouveauPourCommande");
            if (idCmdParam != null) {
                Utilisateur u = SecurityUtil.getUtilisateurConnecte(req);
                if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_MAGASINIER)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                int idCmd = SecurityUtil.parseIntOrDefault(idCmdParam, 0);
                Commande cmd = Commande.trouverAvecDetails(idCmd);
                if (cmd == null) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                req.setAttribute("commande", cmd);
                req.getRequestDispatcher("/WEB-INF/views/livraisons/bl-nouveau.jsp").forward(req, resp);
                return;
            }

            String motCle = SecurityUtil.trimOrNull(req.getParameter("q"));
            String statut = SecurityUtil.trimOrNull(req.getParameter("statut"));
            boolean facturables = "1".equals(req.getParameter("facturables"));
            int page = SecurityUtil.parseIntOrDefault(req.getParameter("page"), 1);

            req.setAttribute("bls", BonLivraison.rechercher(motCle, statut, facturables, null, page, 20));
            req.setAttribute("commandesLivrables", Commande.rechercher(null, null, Commande.STATUT_VALIDEE, null, null, 1, 50));
            req.setAttribute("commandesEnCours", Commande.rechercher(null, null, Commande.STATUT_EN_COURS_LIVRAISON, null, null, 1, 50));
            req.getRequestDispatcher("/WEB-INF/views/livraisons/bl-liste.jsp").forward(req, resp);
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
        int idBl = SecurityUtil.parseIntOrDefault(req.getParameter("idBl"), 0);

        try {
            if ("creer".equals(action) || "modifier".equals(action)) {
                int idCommande = SecurityUtil.parseIntOrDefault(req.getParameter("idCommande"), 0);
                String dStr = SecurityUtil.trimOrNull(req.getParameter("dateBl"));
                Date dateBl = dStr != null ? Date.valueOf(dStr) : Date.valueOf(LocalDate.now());
                BigDecimal frais = SecurityUtil.parseBigDecimalOrDefault(req.getParameter("fraisLivraisonHt"), BigDecimal.ZERO);

                String[] ligneIds = req.getParameterValues("idLigneCommande");
                String[] qtes = req.getParameterValues("quantiteLivree");
                List<int[]> lignes = new ArrayList<>();
                if (ligneIds != null && qtes != null) {
                    for (int i = 0; i < Math.min(ligneIds.length, qtes.length); i++) {
                        int idLc = SecurityUtil.parseIntOrDefault(ligneIds[i], 0);
                        int q = SecurityUtil.parseIntOrDefault(qtes[i], 0);
                        if (idLc > 0 && q > 0) {
                            lignes.add(new int[]{idLc, q});
                        }
                    }
                }

                if ("creer".equals(action)) {
                    idBl = BonLivraison.creerBrouillon(idCommande, dateBl, frais, lignes, magasinier, ip);
                    req.getSession().setAttribute("flashSucces", "Bon de livraison brouillon créé.");
                } else {
                    BonLivraison.modifierBrouillon(idBl, dateBl, frais, lignes, magasinier, ip);
                    req.getSession().setAttribute("flashSucces", "Bon de livraison brouillon mis à jour.");
                }
                resp.sendRedirect(req.getContextPath() + "/bons-livraison?id=" + idBl);
                return;
            } else if ("confirmer".equals(action)) {
                boolean fait = BonLivraison.confirmer(idBl, magasinier, ip);
                req.getSession().setAttribute("flashSucces", fait
                        ? "Bon de livraison confirmé et stock physique déduit atomiquement."
                        : "Ce bon de livraison était déjà confirmé (aucune double déduction).");
            } else if ("supprimer".equals(action)) {
                BonLivraison.supprimerBrouillon(idBl, magasinier, ip);
                req.getSession().setAttribute("flashSucces", "Bon de livraison brouillon supprimé.");
                resp.sendRedirect(req.getContextPath() + "/bons-livraison");
                return;
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            req.getSession().setAttribute("flashErreur", e.getMessage());
        } catch (SQLException e) {
            req.getSession().setAttribute("flashErreur", "Erreur SQL : " + e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + (idBl > 0 ? "/bons-livraison?id=" + idBl : "/bons-livraison"));
    }
}

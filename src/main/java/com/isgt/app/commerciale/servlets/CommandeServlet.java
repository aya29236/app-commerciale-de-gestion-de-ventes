package com.isgt.app.commerciale.servlets;

import com.isgt.app.commerciale.beans.BonLivraison;
import com.isgt.app.commerciale.beans.Client;
import com.isgt.app.commerciale.beans.Commande;
import com.isgt.app.commerciale.beans.Coupon;
import com.isgt.app.commerciale.beans.Produit;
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
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/commandes")
public class CommandeServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            String idParam = req.getParameter("id");
            if (idParam != null) {
                int id = SecurityUtil.parseIntOrDefault(idParam, 0);
                Commande cmd = Commande.trouverAvecDetails(id);
                if (cmd == null) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                req.setAttribute("commande", cmd);
                req.setAttribute("exposition", Client.calculerExposition(cmd.getIdClient()));
                req.setAttribute("blsCommande", BonLivraison.rechercher(null, null, false, id, 1, 50));
                req.getRequestDispatcher("/WEB-INF/views/ventes/commande-detail.jsp").forward(req, resp);
                return;
            }

            String editParam = req.getParameter("edit");
            if ("1".equals(req.getParameter("nouveau")) || editParam != null) {
                Utilisateur u = SecurityUtil.getUtilisateurConnecte(req);
                if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_COMMERCIAL)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                if (editParam != null) {
                    Commande ed = Commande.trouverAvecDetails(SecurityUtil.parseIntOrDefault(editParam, 0));
                    if (ed == null) {
                        resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                        return;
                    }
                    if (!Commande.STATUT_EN_ATTENTE.equals(ed.getStatut())) {
                        req.getSession().setAttribute("flashErreur", "Seule une commande EN_ATTENTE peut être modifiée.");
                        resp.sendRedirect(req.getContextPath() + "/commandes?id=" + ed.getIdCommande());
                        return;
                    }
                    req.setAttribute("edition", ed);
                }
                req.setAttribute("clients", Client.listerActifs());
                req.setAttribute("produits", Produit.listerActifs());
                req.setAttribute("tauxTvaListe", TauxTva.lister(true));
                req.setAttribute("coupons", Coupon.listerActifsEligibles());
                req.getRequestDispatcher("/WEB-INF/views/ventes/commande-nouvelle.jsp").forward(req, resp);
                return;
            }

            String motCle = SecurityUtil.trimOrNull(req.getParameter("q"));
            int idClient = SecurityUtil.parseIntOrDefault(req.getParameter("idClient"), 0);
            String statut = SecurityUtil.trimOrNull(req.getParameter("statut"));
            String d1 = SecurityUtil.trimOrNull(req.getParameter("dateDebut"));
            String d2 = SecurityUtil.trimOrNull(req.getParameter("dateFin"));
            LocalDate dateDebut = d1 != null ? LocalDate.parse(d1) : null;
            LocalDate dateFin = d2 != null ? LocalDate.parse(d2) : null;
            int page = SecurityUtil.parseIntOrDefault(req.getParameter("page"), 1);
            int taille = 15;
            int total = Commande.compter(motCle, idClient > 0 ? idClient : null, statut, dateDebut, dateFin);

            req.setAttribute("commandes", Commande.rechercher(motCle, idClient > 0 ? idClient : null, statut, dateDebut, dateFin, page, taille));
            req.setAttribute("clients", Client.listerActifs());
            req.setAttribute("total", total);
            req.setAttribute("page", page);
            req.setAttribute("totalPages", Math.max(1, (int) Math.ceil(total / (double) taille)));
            req.getRequestDispatcher("/WEB-INF/views/ventes/commandes.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Utilisateur u = SecurityUtil.getUtilisateurConnecte(req);
        String action = req.getParameter("action");
        String ip = SecurityUtil.getClientIp(req);
        int idCommande = SecurityUtil.parseIntOrDefault(req.getParameter("idCommande"), 0);

        try {
            if ("creer".equals(action) || "modifier".equals(action)) {
                if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_COMMERCIAL)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                int idClient = SecurityUtil.parseIntOrDefault(req.getParameter("idClient"), 0);
                String dateStr = SecurityUtil.trimOrNull(req.getParameter("dateCommande"));
                Date dateCmd = dateStr != null ? Date.valueOf(dateStr) : Date.valueOf(LocalDate.now());
                BigDecimal frais = SecurityUtil.parseBigDecimalOrDefault(req.getParameter("fraisLivraisonHt"), BigDecimal.ZERO);
                int idTvaLiv = SecurityUtil.parseIntOrDefault(req.getParameter("idTauxTvaLivraison"), 0);

                String[] prodIds = req.getParameterValues("idProduit");
                String[] qtes = req.getParameterValues("quantite");
                List<int[]> lignes = new ArrayList<>();
                if (prodIds != null && qtes != null) {
                    for (int i = 0; i < Math.min(prodIds.length, qtes.length); i++) {
                        int p = SecurityUtil.parseIntOrDefault(prodIds[i], 0);
                        int q = SecurityUtil.parseIntOrDefault(qtes[i], 0);
                        if (p > 0 && q > 0) {
                            lignes.add(new int[]{p, q});
                        }
                    }
                }
                String[] couponIds = req.getParameterValues("idCoupon");
                List<Integer> idCoupons = new ArrayList<>();
                if (couponIds != null) {
                    for (String cid : couponIds) {
                        int idCp = SecurityUtil.parseIntOrDefault(cid, 0);
                        if (idCp > 0) {
                            idCoupons.add(idCp);
                        }
                    }
                }

                if ("creer".equals(action)) {
                    idCommande = Commande.creer(idClient, dateCmd, frais, idTvaLiv > 0 ? idTvaLiv : null, lignes, idCoupons, u, ip);
                    req.getSession().setAttribute("flashSucces", "Commande créée au statut EN_ATTENTE. Vous pouvez maintenant la valider.");
                } else {
                    Commande.modifierEnAttente(idCommande, idClient, dateCmd, frais, idTvaLiv > 0 ? idTvaLiv : null, lignes, idCoupons, u, ip);
                    req.getSession().setAttribute("flashSucces", "Commande en attente mise à jour.");
                }
                resp.sendRedirect(req.getContextPath() + "/commandes?id=" + idCommande);
                return;
            } else if ("valider".equals(action)) {
                if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_COMMERCIAL)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                boolean validee = Commande.valider(idCommande, u, ip);
                if (validee) {
                    req.getSession().setAttribute("flashSucces", "Commande validée avec réservation du stock disponible (expiration 7 jours).");
                } else {
                    req.getSession().setAttribute("flashErreur", "Validation bloquée : plafond de crédit dépassé. Une demande d'exception de crédit a été enregistrée pour décision de l'Administrateur.");
                }
            } else if ("recommander-credit".equals(action)) {
                if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_COMPTABLE)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                Commande.recommanderExceptionCredit(idCommande, req.getParameter("motif"), u, ip);
                req.getSession().setAttribute("flashSucces", "Recommandation d'exception de crédit transmise à l'Administrateur.");
            } else if ("decider-credit".equals(action)) {
                if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_ADMINISTRATEUR)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                boolean approuver = "approuver".equals(req.getParameter("decision"));
                Commande.deciderExceptionCredit(idCommande, approuver, req.getParameter("motif"), u, ip);
                req.getSession().setAttribute("flashSucces", approuver
                        ? "Exception de crédit approuvée ; le Commercial peut valider la commande."
                        : "Exception de crédit refusée.");
            } else if ("annuler-attente".equals(action)) {
                if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_COMMERCIAL)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                Commande.annulerEnAttente(idCommande, u, ip);
                req.getSession().setAttribute("flashSucces", "Commande en attente annulée.");
            } else if ("annuler-reliquat".equals(action)) {
                if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_COMMERCIAL)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                Commande.annulerQuantitesNonLivrees(idCommande, u, ip);
                req.getSession().setAttribute("flashSucces", "Quantités non livrées annulées et réservations libérées.");
            }
        } catch (SecurityException e) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, e.getMessage());
            return;
        } catch (IllegalArgumentException | IllegalStateException e) {
            req.getSession().setAttribute("flashErreur", e.getMessage());
        } catch (SQLException e) {
            req.getSession().setAttribute("flashErreur", "Erreur SQL : " + e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + (idCommande > 0 ? "/commandes?id=" + idCommande : "/commandes"));
    }
}

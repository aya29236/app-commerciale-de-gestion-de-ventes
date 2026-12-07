package com.isgt.app.commerciale.servlets;

import com.isgt.app.commerciale.beans.BonReception;
import com.isgt.app.commerciale.beans.CommandeAchat;
import com.isgt.app.commerciale.beans.Fournisseur;
import com.isgt.app.commerciale.beans.Produit;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/achats")
public class CommandeAchatServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            String idParam = req.getParameter("id");
            if (idParam != null) {
                int id = SecurityUtil.parseIntOrDefault(idParam, 0);
                CommandeAchat ca = CommandeAchat.trouverAvecDetails(id);
                if (ca == null) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                req.setAttribute("ca", ca);
                req.setAttribute("receptionsCa", BonReception.listerParCommandeAchat(id));
                req.getRequestDispatcher("/WEB-INF/views/achats/achat-detail.jsp").forward(req, resp);
                return;
            }
            req.setAttribute("commandesAchat", CommandeAchat.lister(SecurityUtil.trimOrNull(req.getParameter("statut"))));
            req.setAttribute("fournisseurs", Fournisseur.listerActifs());
            req.setAttribute("produits", Produit.listerActifs());
            req.getRequestDispatcher("/WEB-INF/views/achats/achats.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Utilisateur u = SecurityUtil.getUtilisateurConnecte(req);
        String action = req.getParameter("action");
        String ip = SecurityUtil.getClientIp(req);
        int idCa = SecurityUtil.parseIntOrDefault(req.getParameter("idCommandeAchat"), 0);

        try {
            if ("creer".equals(action)) {
                if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_COMMERCIAL)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                int idFourn = SecurityUtil.parseIntOrDefault(req.getParameter("idFournisseur"), 0);
                String dStr = SecurityUtil.trimOrNull(req.getParameter("dateCommande"));
                Date dCmd = dStr != null ? Date.valueOf(dStr) : Date.valueOf(LocalDate.now());
                boolean soumettre = "true".equals(req.getParameter("soumettre"));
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
                idCa = CommandeAchat.creer(idFourn, dCmd, lignes, soumettre, u, ip);
                req.getSession().setAttribute("flashSucces", "Commande d'achat créée.");
                resp.sendRedirect(req.getContextPath() + "/achats?id=" + idCa);
                return;
            } else if ("soumettre".equals(action)) {
                if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_COMMERCIAL)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                CommandeAchat.soumettre(idCa, u, ip);
                req.getSession().setAttribute("flashSucces", "Commande d'achat soumise à l'Administrateur.");
            } else if ("approuver".equals(action)) {
                if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_ADMINISTRATEUR)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                CommandeAchat.approuver(idCa, u, ip);
                req.getSession().setAttribute("flashSucces", "Commande d'achat approuvée.");
            } else if ("demander-annulation".equals(action)) {
                if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_COMMERCIAL)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                CommandeAchat.demanderAnnulation(idCa, req.getParameter("motifAnnulation"), u, ip);
                req.getSession().setAttribute("flashSucces", "Demande d'annulation envoyée à l'Administrateur (W05).");
            } else if ("decider-annulation".equals(action)) {
                if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_ADMINISTRATEUR)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                boolean app = "approuver".equals(req.getParameter("decision"));
                CommandeAchat.deciderAnnulation(idCa, app, u, ip);
                req.getSession().setAttribute("flashSucces", app ? "Annulation approuvée." : "Demande d'annulation refusée.");
            } else if ("ajuster-sous-livraison".equals(action)) {
                if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_COMMERCIAL)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                String[] lIds = req.getParameterValues("idLigneCa");
                String[] qtes = req.getParameterValues("nouvelleQuantite");
                Map<Integer, Integer> map = new LinkedHashMap<>();
                if (lIds != null && qtes != null) {
                    for (int i = 0; i < Math.min(lIds.length, qtes.length); i++) {
                        map.put(SecurityUtil.parseIntOrDefault(lIds[i], 0), SecurityUtil.parseIntOrDefault(qtes[i], 0));
                    }
                }
                CommandeAchat.ajusterSousLivraison(idCa, map, u, ip);
                req.getSession().setAttribute("flashSucces", "Ajustement pour sous-livraison enregistré (en attente d'approbation Admin D065).");
            } else if ("approuver-sous-livraison".equals(action)) {
                if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_ADMINISTRATEUR)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                CommandeAchat.approuverSousLivraison(idCa, u, ip);
                req.getSession().setAttribute("flashSucces", "Ajustement sous-livraison approuvé ; le Magasinier peut valider la réception.");
            }
        } catch (SecurityException e) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, e.getMessage());
            return;
        } catch (IllegalArgumentException | IllegalStateException e) {
            req.getSession().setAttribute("flashErreur", e.getMessage());
        } catch (SQLException e) {
            req.getSession().setAttribute("flashErreur", "Erreur SQL : " + e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + (idCa > 0 ? "/achats?id=" + idCa : "/achats"));
    }
}

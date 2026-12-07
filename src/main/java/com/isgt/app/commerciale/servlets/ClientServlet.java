package com.isgt.app.commerciale.servlets;

import com.isgt.app.commerciale.beans.AvoirClient;
import com.isgt.app.commerciale.beans.Client;
import com.isgt.app.commerciale.beans.Commande;
import com.isgt.app.commerciale.beans.FactureClient;
import com.isgt.app.commerciale.beans.PaiementClient;
import com.isgt.app.commerciale.beans.Remboursement;
import com.isgt.app.commerciale.beans.Utilisateur;
import com.isgt.app.commerciale.utils.SecurityUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;

@WebServlet("/clients")
public class ClientServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Utilisateur u = SecurityUtil.getUtilisateurConnecte(req);
        if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_COMMERCIAL, Utilisateur.ROLE_COMPTABLE, Utilisateur.ROLE_ADMINISTRATEUR)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        String idParam = req.getParameter("id");
        try {
            if (idParam != null) {
                int id = SecurityUtil.parseIntOrDefault(idParam, 0);
                Client c = Client.trouverParId(id);
                if (c == null) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                req.setAttribute("client", c);
                req.setAttribute("exposition", Client.calculerExposition(id));
                req.setAttribute("commandesClient", Commande.rechercher(null, id, null, null, null, 1, 50));
                boolean accesFinancier = SecurityUtil.hasRole(u, Utilisateur.ROLE_ADMINISTRATEUR, Utilisateur.ROLE_COMPTABLE);
                req.setAttribute("accesFinancier", accesFinancier);
                if (accesFinancier) {
                    req.setAttribute("facturesClient", FactureClient.rechercher(null, id, null, null, 1, 50));
                    req.setAttribute("paiementsClient", PaiementClient.rechercher(id, null, 1, 50));
                    req.setAttribute("avoirsClient", AvoirClient.lister(id, null));
                    req.setAttribute("remboursementsClient", Remboursement.listerParClient(id));
                }
                req.getRequestDispatcher("/WEB-INF/views/clients/detail.jsp").forward(req, resp);
                return;
            }

            String motCle = SecurityUtil.trimOrNull(req.getParameter("q"));
            String typeClient = SecurityUtil.trimOrNull(req.getParameter("typeClient"));
            String actifStr = SecurityUtil.trimOrNull(req.getParameter("actif"));
            Boolean actif = actifStr == null ? null : Boolean.valueOf(actifStr);
            int page = SecurityUtil.parseIntOrDefault(req.getParameter("page"), 1);
            int taille = 15;
            int total = Client.compter(motCle, typeClient, actif);

            req.setAttribute("clients", Client.rechercher(motCle, typeClient, actif, page, taille));
            req.setAttribute("total", total);
            req.setAttribute("page", page);
            req.setAttribute("totalPages", Math.max(1, (int) Math.ceil(total / (double) taille)));

            String editId = req.getParameter("edit");
            if (editId != null) {
                req.setAttribute("edition", Client.trouverParId(SecurityUtil.parseIntOrDefault(editId, 0)));
            }
            req.getRequestDispatcher("/WEB-INF/views/clients/liste.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Utilisateur u = SecurityUtil.getUtilisateurConnecte(req);
        if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_COMMERCIAL)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        String action = req.getParameter("action");
        String ip = SecurityUtil.getClientIp(req);
        try {
            if ("creer".equals(action)) {
                Client c = lireClient(req);
                int id = Client.creer(c, u, ip);
                req.getSession().setAttribute("flashSucces", "Client créé avec succès.");
                resp.sendRedirect(req.getContextPath() + "/clients?id=" + id);
                return;
            } else if ("modifier".equals(action)) {
                Client c = lireClient(req);
                c.setIdClient(SecurityUtil.parseIntOrDefault(req.getParameter("idClient"), 0));
                Client.modifier(c, u, ip);
                req.getSession().setAttribute("flashSucces", "Fiche client mise à jour.");
            } else if ("toggle".equals(action)) {
                Client.toggleActif(SecurityUtil.parseIntOrDefault(req.getParameter("idClient"), 0), u, ip);
                req.getSession().setAttribute("flashSucces", "Statut du client mis à jour (historique préservé).");
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            req.getSession().setAttribute("flashErreur", e.getMessage());
        } catch (SQLException e) {
            req.getSession().setAttribute("flashErreur", "Erreur SQL : " + e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/clients");
    }

    private Client lireClient(HttpServletRequest req) {
        Client c = new Client();
        c.setTypeClient(req.getParameter("typeClient"));
        c.setRaisonSociale(req.getParameter("raisonSociale"));
        c.setAdresse(req.getParameter("adresse"));
        c.setTelephone(req.getParameter("telephone"));
        c.setEmail(req.getParameter("email"));
        c.setIdentifiantFiscal(req.getParameter("identifiantFiscal"));
        c.setPlafondCredit(SecurityUtil.parseBigDecimalOrDefault(req.getParameter("plafondCredit"), BigDecimal.ZERO));
        c.setActif("true".equals(req.getParameter("actif")) || "on".equals(req.getParameter("actif")));
        return c;
    }
}

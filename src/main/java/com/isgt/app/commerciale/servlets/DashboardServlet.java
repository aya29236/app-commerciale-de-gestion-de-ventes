package com.isgt.app.commerciale.servlets;

import com.isgt.app.commerciale.beans.BonLivraison;
import com.isgt.app.commerciale.beans.Commande;
import com.isgt.app.commerciale.beans.CommandeAchat;
import com.isgt.app.commerciale.beans.FactureClient;
import com.isgt.app.commerciale.beans.Produit;
import com.isgt.app.commerciale.beans.ReservationStock;
import com.isgt.app.commerciale.beans.TableauBordBean;
import com.isgt.app.commerciale.beans.Utilisateur;
import com.isgt.app.commerciale.utils.SecurityUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;

/**
 * Tableau de bord spécifique à chaque rôle (D025, D039, D061, Section 10.1).
 */
@WebServlet("/tableau-de-bord")
public class DashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Utilisateur u = SecurityUtil.getUtilisateurConnecte(req);
        try {
            TableauBordBean kpis = TableauBordBean.charger(u.getRole());
            req.setAttribute("kpis", kpis);
            req.setAttribute("alertesStock", Produit.listerAlertesStockFaible());

            String vue;
            switch (u.getRole()) {
                case Utilisateur.ROLE_ADMINISTRATEUR:
                    req.setAttribute("commandesRecentes", Commande.rechercher(null, null, null, null, null, 1, 6));
                    req.setAttribute("achatsEnAttente", CommandeAchat.lister(CommandeAchat.STATUT_EN_ATTENTE_APPROBATION));
                    vue = "/WEB-INF/views/dashboard/admin.jsp";
                    break;
                case Utilisateur.ROLE_COMMERCIAL:
                    req.setAttribute("commandesRecentes", Commande.rechercher(null, null, null, null, null, 1, 8));
                    vue = "/WEB-INF/views/dashboard/commercial.jsp";
                    break;
                case Utilisateur.ROLE_MAGASINIER:
                    req.setAttribute("commandesAPreparer", Commande.rechercher(null, null, Commande.STATUT_VALIDEE, null, null, 1, 8));
                    req.setAttribute("blBrouillons", BonLivraison.rechercher(null, BonLivraison.STATUT_BROUILLON, false, null, 1, 8));
                    req.setAttribute("reservationsActives", ReservationStock.lister("ACTIVE", 1, 8));
                    vue = "/WEB-INF/views/dashboard/magasinier.jsp";
                    break;
                case Utilisateur.ROLE_COMPTABLE:
                    req.setAttribute("blAFacturer", BonLivraison.rechercher(null, null, true, null, 1, 8));
                    req.setAttribute("facturesImpayees", FactureClient.rechercher(null, null, null, FactureClient.STATUT_DOC_EMISE, 1, 8));
                    vue = "/WEB-INF/views/dashboard/comptable.jsp";
                    break;
                default:
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
            }
            req.getRequestDispatcher(vue).forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Erreur lors du chargement du tableau de bord", e);
        }
    }
}

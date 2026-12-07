package com.isgt.app.commerciale.servlets;

import com.isgt.app.commerciale.beans.Categorie;
import com.isgt.app.commerciale.beans.MouvementStock;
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
import java.sql.SQLException;

@WebServlet("/produits")
public class ProduitServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            String idParam = req.getParameter("id");
            if (idParam != null) {
                int id = SecurityUtil.parseIntOrDefault(idParam, 0);
                Produit p = Produit.trouverParId(id);
                if (p == null) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                req.setAttribute("produit", p);
                req.setAttribute("historiquePrix", Produit.listerHistoriquePrix(id));
                req.setAttribute("mouvements", MouvementStock.rechercher(id, null, null, null, 1, 30));
                req.getRequestDispatcher("/WEB-INF/views/catalogue/produit-detail.jsp").forward(req, resp);
                return;
            }

            String motCle = SecurityUtil.trimOrNull(req.getParameter("q"));
            int catId = SecurityUtil.parseIntOrDefault(req.getParameter("idCategorie"), 0);
            String actifStr = SecurityUtil.trimOrNull(req.getParameter("actif"));
            Boolean actif = actifStr == null ? null : Boolean.valueOf(actifStr);
            boolean alerte = "1".equals(req.getParameter("alerte"));
            int page = SecurityUtil.parseIntOrDefault(req.getParameter("page"), 1);
            int taille = 15;
            int total = Produit.compter(motCle, catId > 0 ? catId : null, actif, alerte);

            req.setAttribute("produits", Produit.rechercher(motCle, catId > 0 ? catId : null, actif, alerte, page, taille));
            req.setAttribute("categories", Categorie.lister(false));
            req.setAttribute("tauxTvaListe", TauxTva.lister(true));
            req.setAttribute("total", total);
            req.setAttribute("page", page);
            req.setAttribute("totalPages", Math.max(1, (int) Math.ceil(total / (double) taille)));

            String editId = req.getParameter("edit");
            if (editId != null) {
                req.setAttribute("edition", Produit.trouverParId(SecurityUtil.parseIntOrDefault(editId, 0)));
            }
            req.getRequestDispatcher("/WEB-INF/views/catalogue/produits.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Utilisateur admin = SecurityUtil.getUtilisateurConnecte(req);
        if (!SecurityUtil.hasRole(admin, Utilisateur.ROLE_ADMINISTRATEUR)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        String action = req.getParameter("action");
        String ip = SecurityUtil.getClientIp(req);
        try {
            Produit p = new Produit();
            p.setReference(req.getParameter("reference"));
            p.setDesignation(req.getParameter("designation"));
            p.setIdCategorie(SecurityUtil.parseIntOrDefault(req.getParameter("idCategorie"), 0));
            p.setDescription(req.getParameter("description"));
            p.setPrixAchat(SecurityUtil.parseBigDecimalOrDefault(req.getParameter("prixAchat"), BigDecimal.ZERO));
            p.setPrixVente(SecurityUtil.parseBigDecimalOrDefault(req.getParameter("prixVente"), BigDecimal.ZERO));
            p.setUniteMesure(req.getParameter("uniteMesure"));
            p.setStockPhysique(SecurityUtil.parseIntOrDefault(req.getParameter("stockInitial"), 0));
            p.setStockMinimum(SecurityUtil.parseIntOrDefault(req.getParameter("stockMinimum"), 0));
            p.setIdTauxTva(SecurityUtil.parseIntOrDefault(req.getParameter("idTauxTva"), 0));
            p.setActif("true".equals(req.getParameter("actif")) || "on".equals(req.getParameter("actif")));

            if ("creer".equals(action)) {
                int id = Produit.creer(p, admin, ip);
                req.getSession().setAttribute("flashSucces", "Produit créé avec succès.");
                resp.sendRedirect(req.getContextPath() + "/produits?id=" + id);
                return;
            } else if ("modifier".equals(action)) {
                p.setIdProduit(SecurityUtil.parseIntOrDefault(req.getParameter("idProduit"), 0));
                Produit.modifier(p, admin, ip);
                req.getSession().setAttribute("flashSucces", "Produit et historique des prix mis à jour.");
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            req.getSession().setAttribute("flashErreur", e.getMessage());
        } catch (SQLException e) {
            req.getSession().setAttribute("flashErreur", "Erreur SQL : " + e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/produits");
    }
}

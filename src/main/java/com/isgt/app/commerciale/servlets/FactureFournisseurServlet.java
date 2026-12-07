package com.isgt.app.commerciale.servlets;

import com.isgt.app.commerciale.beans.BonReception;
import com.isgt.app.commerciale.beans.FactureFournisseur;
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

@WebServlet("/factures-fournisseurs")
public class FactureFournisseurServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("facturesFournisseurs", FactureFournisseur.lister());
            req.setAttribute("receptionsValides", BonReception.lister("VALIDE"));
            req.getRequestDispatcher("/WEB-INF/views/achats/factures-fournisseurs.jsp").forward(req, resp);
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
            if ("enregistrer".equals(action)) {
                if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_COMPTABLE)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                int idRec = SecurityUtil.parseIntOrDefault(req.getParameter("idReception"), 0);
                String numFourn = req.getParameter("numeroFournisseur");
                String dStr = SecurityUtil.trimOrNull(req.getParameter("dateFacture"));
                Date dFac = dStr != null ? Date.valueOf(dStr) : Date.valueOf(LocalDate.now());
                BigDecimal mHt = SecurityUtil.parseBigDecimalOrDefault(req.getParameter("montantHt"), BigDecimal.ZERO);
                BigDecimal mTva = SecurityUtil.parseBigDecimalOrDefault(req.getParameter("montantTva"), BigDecimal.ZERO);
                BigDecimal mTtc = SecurityUtil.parseBigDecimalOrDefault(req.getParameter("montantTtc"), BigDecimal.ZERO);

                FactureFournisseur.enregistrerEtVerifier(idRec, numFourn, dFac, mHt, mTva, mTtc, u, ip);
                req.getSession().setAttribute("flashSucces", "Facture fournisseur enregistrée et rapprochée (PO + réception).");
            } else if ("approuver-ecart".equals(action)) {
                if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_ADMINISTRATEUR)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                int idFf = SecurityUtil.parseIntOrDefault(req.getParameter("idFactureFournisseur"), 0);
                FactureFournisseur.approuverEcart(idFf, req.getParameter("justification"), u, ip);
                req.getSession().setAttribute("flashSucces", "Écart approuvé par l'Administrateur et facture fournisseur validée.");
            }
        } catch (SecurityException e) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, e.getMessage());
            return;
        } catch (IllegalArgumentException | IllegalStateException e) {
            req.getSession().setAttribute("flashErreur", e.getMessage());
        } catch (SQLException e) {
            req.getSession().setAttribute("flashErreur", "Erreur SQL : " + e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/factures-fournisseurs");
    }
}

package com.isgt.app.commerciale.servlets;

import com.isgt.app.commerciale.beans.Coupon;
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

@WebServlet("/coupons")
public class CouponServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("coupons", Coupon.lister(SecurityUtil.trimOrNull(req.getParameter("statut"))));
            req.getRequestDispatcher("/WEB-INF/views/ventes/coupons.jsp").forward(req, resp);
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
            if ("proposer".equals(action)) {
                if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_COMMERCIAL)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                Coupon c = new Coupon();
                c.setCode(req.getParameter("code"));
                c.setLibelle(req.getParameter("libelle"));
                c.setTypeCoupon(req.getParameter("typeCoupon"));
                c.setTypeRemise(req.getParameter("typeRemise"));
                c.setValeur(SecurityUtil.parseBigDecimalOrDefault(req.getParameter("valeur"), BigDecimal.ZERO));
                int lim = SecurityUtil.parseIntOrDefault(req.getParameter("limiteGlobale"), 0);
                c.setLimiteGlobale(lim > 0 ? lim : null);
                String exp = SecurityUtil.trimOrNull(req.getParameter("dateExpiration"));
                c.setDateExpiration(exp != null ? Date.valueOf(exp) : null);
                c.setMotif(req.getParameter("motif"));
                Coupon.proposer(c, u, ip);
                req.getSession().setAttribute("flashSucces", "Coupon proposé et soumis à l'approbation du Comptable.");
            } else if ("statut".equals(action)) {
                if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_COMPTABLE, Utilisateur.ROLE_ADMINISTRATEUR)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                int idCoupon = SecurityUtil.parseIntOrDefault(req.getParameter("idCoupon"), 0);
                String nouveauStatut = req.getParameter("nouveauStatut");
                String motif = req.getParameter("motif");
                Coupon.changerStatut(idCoupon, nouveauStatut, motif, u, ip);
                req.getSession().setAttribute("flashSucces", "Statut du coupon mis à jour (" + nouveauStatut + ").");
            }
        } catch (SecurityException e) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, e.getMessage());
            return;
        } catch (IllegalArgumentException | IllegalStateException e) {
            req.getSession().setAttribute("flashErreur", e.getMessage());
        } catch (SQLException e) {
            req.getSession().setAttribute("flashErreur", "Erreur SQL : " + e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/coupons");
    }
}

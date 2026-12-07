package com.isgt.app.commerciale.servlets;

import com.isgt.app.commerciale.beans.BonReception;
import com.isgt.app.commerciale.beans.CommandeAchat;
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

@WebServlet("/receptions")
public class ReceptionServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            String idParam = req.getParameter("id");
            if (idParam != null) {
                int id = SecurityUtil.parseIntOrDefault(idParam, 0);
                BonReception br = BonReception.trouverAvecDetails(id);
                if (br == null) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                req.setAttribute("reception", br);
                req.getRequestDispatcher("/WEB-INF/views/achats/reception-detail.jsp").forward(req, resp);
                return;
            }
            String idCaParam = req.getParameter("nouveauPourCa");
            if (idCaParam != null) {
                Utilisateur u = SecurityUtil.getUtilisateurConnecte(req);
                if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_MAGASINIER)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                req.setAttribute("ca", CommandeAchat.trouverAvecDetails(SecurityUtil.parseIntOrDefault(idCaParam, 0)));
                req.getRequestDispatcher("/WEB-INF/views/achats/reception-nouvelle.jsp").forward(req, resp);
                return;
            }
            req.setAttribute("receptions", BonReception.lister(SecurityUtil.trimOrNull(req.getParameter("statut"))));
            req.setAttribute("achatsApprouves", CommandeAchat.lister(CommandeAchat.STATUT_APPROUVE));
            req.getRequestDispatcher("/WEB-INF/views/achats/receptions.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Utilisateur u = SecurityUtil.getUtilisateurConnecte(req);
        String action = req.getParameter("action");
        String ip = SecurityUtil.getClientIp(req);
        int idRec = SecurityUtil.parseIntOrDefault(req.getParameter("idReception"), 0);

        try {
            if ("creer".equals(action)) {
                if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_MAGASINIER)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                int idCa = SecurityUtil.parseIntOrDefault(req.getParameter("idCommandeAchat"), 0);
                String dStr = SecurityUtil.trimOrNull(req.getParameter("dateReception"));
                Date dRec = dStr != null ? Date.valueOf(dStr) : Date.valueOf(LocalDate.now());
                String justifSur = req.getParameter("justificationSurlivraison");

                String[] lIds = req.getParameterValues("idLigneCa");
                String[] qAcc = req.getParameterValues("quantiteAcceptee");
                String[] qRej = req.getParameterValues("quantiteRejetee");
                String[] motifs = req.getParameterValues("motifRejet");

                List<BonReception.LigneReception> lignes = new ArrayList<>();
                if (lIds != null && qAcc != null) {
                    for (int i = 0; i < lIds.length; i++) {
                        BonReception.LigneReception lr = new BonReception.LigneReception();
                        lr.setIdLigneCa(SecurityUtil.parseIntOrDefault(lIds[i], 0));
                        lr.setQuantiteRecueAcceptee(SecurityUtil.parseIntOrDefault(qAcc[i], 0));
                        lr.setQuantiteEndommageeRejetee(qRej != null && i < qRej.length
                                ? SecurityUtil.parseIntOrDefault(qRej[i], 0) : 0);
                        lr.setMotifRejet(motifs != null && i < motifs.length ? motifs[i] : null);
                        lignes.add(lr);
                    }
                }
                idRec = BonReception.creer(idCa, dRec, lignes, justifSur, u, ip);
                req.getSession().setAttribute("flashSucces", "Bon de réception enregistré (brouillon prêt pour validation/contrôle d'écart).");
                resp.sendRedirect(req.getContextPath() + "/receptions?id=" + idRec);
                return;
            } else if ("approuver-surlivraison".equals(action)) {
                if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_ADMINISTRATEUR)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                BonReception.approuverSurlivraison(idRec, req.getParameter("justification"), u, ip);
                req.getSession().setAttribute("flashSucces", "Surlivraison approuvée par l'Administrateur (W11).");
            } else if ("valider".equals(action)) {
                if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_MAGASINIER)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN);
                    return;
                }
                BonReception.valider(idRec, u, ip);
                req.getSession().setAttribute("flashSucces", "Réception validée : stock mis à jour et commandes en attente réallouées (FIFO D071).");
            }
        } catch (SecurityException e) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, e.getMessage());
            return;
        } catch (IllegalArgumentException | IllegalStateException e) {
            req.getSession().setAttribute("flashErreur", e.getMessage());
        } catch (SQLException e) {
            req.getSession().setAttribute("flashErreur", "Erreur SQL : " + e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + (idRec > 0 ? "/receptions?id=" + idRec : "/receptions"));
    }
}

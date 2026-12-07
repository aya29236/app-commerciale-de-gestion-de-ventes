package com.isgt.app.commerciale.servlets;

import com.isgt.app.commerciale.beans.JournalAudit;
import com.isgt.app.commerciale.beans.Utilisateur;
import com.isgt.app.commerciale.utils.SecurityUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;

@WebServlet("/audit")
public class AuditServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Utilisateur u = SecurityUtil.getUtilisateurConnecte(req);
        if (!SecurityUtil.hasRole(u, Utilisateur.ROLE_ADMINISTRATEUR, Utilisateur.ROLE_COMPTABLE)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        boolean financierSeulement = Utilisateur.ROLE_COMPTABLE.equals(u.getRole());
        String motCle = SecurityUtil.trimOrNull(req.getParameter("q"));
        String typeObjet = SecurityUtil.trimOrNull(req.getParameter("typeObjet"));
        String d1 = SecurityUtil.trimOrNull(req.getParameter("dateDebut"));
        String d2 = SecurityUtil.trimOrNull(req.getParameter("dateFin"));
        LocalDate dateDebut = d1 != null ? LocalDate.parse(d1) : null;
        LocalDate dateFin = d2 != null ? LocalDate.parse(d2) : null;
        int page = SecurityUtil.parseIntOrDefault(req.getParameter("page"), 1);
        int taille = 20;

        try {
            int total = JournalAudit.compter(financierSeulement, motCle, typeObjet, dateDebut, dateFin);
            req.setAttribute("evenements", JournalAudit.rechercher(financierSeulement, motCle, typeObjet, dateDebut, dateFin, page, taille));
            req.setAttribute("total", total);
            req.setAttribute("page", page);
            req.setAttribute("totalPages", Math.max(1, (int) Math.ceil(total / (double) taille)));
            req.setAttribute("financierSeulement", financierSeulement);
            req.getRequestDispatcher("/WEB-INF/views/admin/audit.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}

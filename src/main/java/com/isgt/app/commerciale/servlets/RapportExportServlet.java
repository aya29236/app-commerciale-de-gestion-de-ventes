package com.isgt.app.commerciale.servlets;

import com.isgt.app.commerciale.beans.BonLivraison;
import com.isgt.app.commerciale.beans.Commande;
import com.isgt.app.commerciale.beans.FactureClient;
import com.isgt.app.commerciale.beans.JournalAudit;
import com.isgt.app.commerciale.beans.PaiementClient;
import com.isgt.app.commerciale.beans.Produit;
import com.isgt.app.commerciale.beans.TableauBordBean;
import com.isgt.app.commerciale.beans.Utilisateur;
import com.isgt.app.commerciale.utils.ExportUtil;
import com.isgt.app.commerciale.utils.SecurityUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Rapports et exports PDF / Excel avec contrôle d'accès financier vs opérationnel (D026, D080).
 */
@WebServlet("/rapports")
public class RapportExportServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Utilisateur u = SecurityUtil.getUtilisateurConnecte(req);
        boolean accesFinancier = SecurityUtil.hasRole(u, Utilisateur.ROLE_ADMINISTRATEUR, Utilisateur.ROLE_COMPTABLE);
        String exportType = SecurityUtil.trimOrNull(req.getParameter("export"));
        String format = SecurityUtil.trimOrNull(req.getParameter("format"));
        String ip = SecurityUtil.getClientIp(req);

        try {
            if (exportType != null && format != null) {
                boolean estRapportFinancier = "factures".equals(exportType) || "paiements".equals(exportType);
                if (estRapportFinancier && !accesFinancier) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Exports financiers réservés à Administrateur et Comptable (D080).");
                    return;
                }

                String titre;
                List<String> entetes;
                List<List<String>> lignes = new ArrayList<>();

                switch (exportType) {
                    case "factures":
                        titre = "Rapport financier — Factures clients";
                        entetes = Arrays.asList("Numéro", "Date", "Client", "BL", "HT", "TVA", "TTC", "Payé", "Solde dû", "Statut doc", "Statut paiement");
                        for (FactureClient f : FactureClient.rechercher(null, null, null, null, 1, 500)) {
                            lignes.add(Arrays.asList(f.getNumero(), String.valueOf(f.getDateFacture()), f.getClientNom(),
                                    f.getBlNumero(), f.getMontantHt().toPlainString(), f.getMontantTva().toPlainString(),
                                    f.getMontantTtc().toPlainString(), f.getMontantPaye().toPlainString(),
                                    f.getSoldeRestant().toPlainString(), f.getStatutDocument(), f.getStatutPaiement()));
                        }
                        JournalAudit.enregistrer(u, "EXPORT_" + format.toUpperCase(), "EXPORT_FINANCIER", null, "FACTURES", titre, ip);
                        break;
                    case "paiements":
                        titre = "Rapport financier — Règlements clients";
                        entetes = Arrays.asList("Numéro", "Date", "Client", "Moyen", "Total", "Affecté", "Non affecté", "Statut");
                        for (PaiementClient p : PaiementClient.rechercher(null, null, 1, 500)) {
                            lignes.add(Arrays.asList(p.getNumero(), String.valueOf(p.getDatePaiement()), p.getClientNom(),
                                    p.getMoyenLibelle(), p.getMontantTotal().toPlainString(),
                                    p.getMontantAffecte().toPlainString(), p.getMontantNonAffecte().toPlainString(), p.getStatut()));
                        }
                        JournalAudit.enregistrer(u, "EXPORT_" + format.toUpperCase(), "EXPORT_FINANCIER", null, "PAIEMENTS", titre, ip);
                        break;
                    case "commandes":
                        titre = "Rapport opérationnel — Commandes clients";
                        entetes = Arrays.asList("Numéro", "Date", "Client", "Statut", "HT", "TVA", "TTC");
                        for (Commande c : Commande.rechercher(null, null, null, null, null, 1, 500)) {
                            lignes.add(Arrays.asList(c.getNumero(), String.valueOf(c.getDateCommande()), c.getClientNom(),
                                    c.getStatut(), c.getMontantHt().toPlainString(), c.getMontantTva().toPlainString(),
                                    c.getMontantTtc().toPlainString()));
                        }
                        JournalAudit.enregistrer(u, "EXPORT_" + format.toUpperCase(), "EXPORT_OPERATIONNEL", null, "COMMANDES", titre, ip);
                        break;
                    case "livraisons":
                        titre = "Rapport opérationnel — Bons de livraison";
                        entetes = Arrays.asList("Numéro BL", "Date", "Commande", "Client", "Statut");
                        for (BonLivraison bl : BonLivraison.rechercher(null, null, false, null, 1, 500)) {
                            lignes.add(Arrays.asList(bl.getNumero(), String.valueOf(bl.getDateBl()),
                                    bl.getCommandeNumero(), bl.getClientNom(), bl.getStatut()));
                        }
                        JournalAudit.enregistrer(u, "EXPORT_" + format.toUpperCase(), "EXPORT_OPERATIONNEL", null, "LIVRAISONS", titre, ip);
                        break;
                    default:
                        titre = "Rapport opérationnel — État des stocks";
                        entetes = Arrays.asList("Référence", "Désignation", "Catégorie", "Physique", "Réservé", "Disponible", "Quarantaine", "Seuil min");
                        for (Produit p : Produit.rechercher(null, null, Boolean.TRUE, false, 1, 500)) {
                            lignes.add(Arrays.asList(p.getReference(), p.getDesignation(), p.getCategorieNom(),
                                    String.valueOf(p.getStockPhysique()), String.valueOf(p.getStockReserve()),
                                    String.valueOf(p.getStockDisponible()), String.valueOf(p.getStockQuarantaine()),
                                    String.valueOf(p.getStockMinimum())));
                        }
                        JournalAudit.enregistrer(u, "EXPORT_" + format.toUpperCase(), "EXPORT_OPERATIONNEL", null, "STOCK", titre, ip);
                        break;
                }

                if ("pdf".equalsIgnoreCase(format)) {
                    resp.setContentType("application/pdf");
                    resp.setHeader("Content-Disposition", "attachment; filename=rapport-" + exportType + ".pdf");
                    ExportUtil.exporterPdf(resp.getOutputStream(), titre, "Exporté par " + u.getEmail() + " (" + u.getRole() + ")", entetes, lignes);
                } else {
                    resp.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
                    resp.setHeader("Content-Disposition", "attachment; filename=rapport-" + exportType + ".xlsx");
                    ExportUtil.exporterExcel(resp.getOutputStream(), exportType, titre, entetes, lignes);
                }
                return;
            }

            req.setAttribute("accesFinancier", accesFinancier);
            req.setAttribute("kpis", TableauBordBean.charger(u.getRole()));
            req.getRequestDispatcher("/WEB-INF/views/rapports/index.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}

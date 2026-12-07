package com.isgt.app.commerciale.beans;

import com.isgt.app.commerciale.utils.Connexion;
import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * JavaBean TableauBordBean : KPIs par rôle (D025, D061), alertes, tendances mensuelles et classements.
 */
public class TableauBordBean implements Serializable {

    private int nbCommandesTotal;
    private int nbCommandesEnAttente;
    private int nbCommandesALivrer;
    private int nbBlBrouillons;
    private int nbBlAFacturer;
    private int nbFacturesImpayees;
    private int nbAlertesStock;
    private int nbReservationsExpirantes;
    private int nbExceptionsCredit;
    private int nbCorrectionsEnAttente;
    private int nbRemboursementsEnAttente;
    private int nbAchatsEnAttente;

    private BigDecimal caFactureTtc = BigDecimal.ZERO;
    private BigDecimal montantImpayes = BigDecimal.ZERO;
    private BigDecimal totalReglements = BigDecimal.ZERO;
    private BigDecimal paiementsNonAffectes = BigDecimal.ZERO;

    private List<String[]> meilleursProduits = new ArrayList<>();
    private List<String[]> meilleursClients = new ArrayList<>();
    private List<String[]> tendancesMensuelles = new ArrayList<>();

    public TableauBordBean() {
    }

    public int getNbCommandesTotal() { return nbCommandesTotal; }
    public int getNbCommandesEnAttente() { return nbCommandesEnAttente; }
    public int getNbCommandesALivrer() { return nbCommandesALivrer; }
    public int getNbBlBrouillons() { return nbBlBrouillons; }
    public int getNbBlAFacturer() { return nbBlAFacturer; }
    public int getNbFacturesImpayees() { return nbFacturesImpayees; }
    public int getNbAlertesStock() { return nbAlertesStock; }
    public int getNbReservationsExpirantes() { return nbReservationsExpirantes; }
    public int getNbExceptionsCredit() { return nbExceptionsCredit; }
    public int getNbCorrectionsEnAttente() { return nbCorrectionsEnAttente; }
    public int getNbRemboursementsEnAttente() { return nbRemboursementsEnAttente; }
    public int getNbAchatsEnAttente() { return nbAchatsEnAttente; }

    public BigDecimal getCaFactureTtc() { return caFactureTtc; }
    public BigDecimal getMontantImpayes() { return montantImpayes; }
    public BigDecimal getTotalReglements() { return totalReglements; }
    public BigDecimal getPaiementsNonAffectes() { return paiementsNonAffectes; }

    public List<String[]> getMeilleursProduits() { return meilleursProduits; }
    public List<String[]> getMeilleursClients() { return meilleursClients; }
    public List<String[]> getTendancesMensuelles() { return tendancesMensuelles; }

    public static TableauBordBean charger(String role) throws SQLException {
        TableauBordBean tb = new TableauBordBean();
        boolean isFinancier = Utilisateur.ROLE_ADMINISTRATEUR.equals(role) || Utilisateur.ROLE_COMPTABLE.equals(role);

        try (Connection conn = Connexion.getConnection()) {
            tb.nbCommandesTotal = queryInt(conn, "SELECT COUNT(*) FROM commande WHERE statut <> 'ANNULEE'");
            tb.nbCommandesEnAttente = queryInt(conn, "SELECT COUNT(*) FROM commande WHERE statut = 'EN_ATTENTE'");
            tb.nbCommandesALivrer = queryInt(conn, "SELECT COUNT(*) FROM commande WHERE statut IN ('VALIDEE', 'EN_COURS_LIVRAISON')");
            tb.nbBlBrouillons = queryInt(conn, "SELECT COUNT(*) FROM bon_livraison WHERE statut = 'BROUILLON'");
            tb.nbBlAFacturer = queryInt(conn, "SELECT COUNT(*) FROM bon_livraison bl WHERE bl.statut = 'CONFIRME' "
                    + "AND NOT EXISTS (SELECT 1 FROM facture_client f WHERE f.id_bl = bl.id_bl AND f.statut_document = 'EMISE')");
            tb.nbFacturesImpayees = queryInt(conn, "SELECT COUNT(*) FROM facture_client WHERE statut_document = 'EMISE' AND solde_restant > 0");
            tb.nbAlertesStock = queryInt(conn, "SELECT COUNT(*) FROM produit WHERE actif = TRUE AND (stock_physique - stock_reserve) <= stock_minimum");
            tb.nbReservationsExpirantes = queryInt(conn, "SELECT COUNT(*) FROM reservation_stock WHERE statut = 'ACTIVE' AND date_expiration <= CURRENT_TIMESTAMP + INTERVAL '48 hours'");
            tb.nbExceptionsCredit = queryInt(conn, "SELECT COUNT(*) FROM commande WHERE statut = 'EN_ATTENTE' AND exception_credit_statut IN ('EN_ATTENTE', 'RECOMMANDEE')");
            tb.nbCorrectionsEnAttente = queryInt(conn, "SELECT COUNT(*) FROM demande_correction_stock WHERE statut = 'EN_ATTENTE_APPROBATION'");
            tb.nbRemboursementsEnAttente = queryInt(conn, "SELECT COUNT(*) FROM remboursement WHERE statut = 'EN_ATTENTE_APPROBATION'");
            tb.nbAchatsEnAttente = queryInt(conn, "SELECT COUNT(*) FROM commande_achat WHERE statut = 'EN_ATTENTE_APPROBATION' OR demande_annulation = TRUE");

            if (isFinancier) {
                tb.caFactureTtc = queryBigDecimal(conn, "SELECT COALESCE(SUM(montant_ttc), 0) FROM facture_client WHERE statut_document = 'EMISE'");
                tb.montantImpayes = queryBigDecimal(conn, "SELECT COALESCE(SUM(solde_restant), 0) FROM facture_client WHERE statut_document = 'EMISE'");
                tb.totalReglements = queryBigDecimal(conn, "SELECT COALESCE(SUM(montant_total), 0) FROM paiement_client WHERE statut = 'ENREGISTRE'");
                tb.paiementsNonAffectes = queryBigDecimal(conn, "SELECT COALESCE(SUM(montant_non_affecte), 0) FROM paiement_client WHERE statut = 'ENREGISTRE'");

                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT cl.raison_sociale, COUNT(f.id_facture) AS nb, COALESCE(SUM(f.montant_ttc), 0) AS total "
                        + "FROM facture_client f JOIN client cl ON cl.id_client = f.id_client "
                        + "WHERE f.statut_document = 'EMISE' GROUP BY cl.id_client, cl.raison_sociale "
                        + "ORDER BY total DESC LIMIT 5");
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        tb.meilleursClients.add(new String[]{
                            rs.getString(1), String.valueOf(rs.getInt(2)), rs.getBigDecimal(3).toPlainString()
                        });
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT TO_CHAR(date_facture, 'YYYY-MM') AS mois, COUNT(*) AS nb, COALESCE(SUM(montant_ttc), 0) AS total "
                        + "FROM facture_client WHERE statut_document = 'EMISE' "
                        + "GROUP BY TO_CHAR(date_facture, 'YYYY-MM') ORDER BY mois DESC LIMIT 6");
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        tb.tendancesMensuelles.add(new String[]{
                            rs.getString(1), String.valueOf(rs.getInt(2)), rs.getBigDecimal(3).toPlainString()
                        });
                    }
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT p.reference, p.designation, COALESCE(SUM(lc.quantite_commandee - lc.quantite_annulee), 0) AS qte "
                    + "FROM ligne_commande lc JOIN commande c ON c.id_commande = lc.id_commande "
                    + "JOIN produit p ON p.id_produit = lc.id_produit "
                    + "WHERE c.statut <> 'ANNULEE' GROUP BY p.id_produit, p.reference, p.designation "
                    + "ORDER BY qte DESC LIMIT 5");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    tb.meilleursProduits.add(new String[]{
                        rs.getString(1), rs.getString(2), String.valueOf(rs.getInt(3))
                    });
                }
            }
        }
        return tb;
    }

    private static int queryInt(Connection conn, String sql) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private static BigDecimal queryBigDecimal(Connection conn, String sql) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() && rs.getBigDecimal(1) != null ? rs.getBigDecimal(1) : BigDecimal.ZERO;
        }
    }
}

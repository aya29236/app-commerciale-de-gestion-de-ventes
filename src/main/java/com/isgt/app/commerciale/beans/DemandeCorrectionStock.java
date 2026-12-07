package com.isgt.app.commerciale.beans;

import com.isgt.app.commerciale.utils.Connexion;
import com.isgt.app.commerciale.utils.NumeroUtil;
import java.io.Serializable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * JavaBean DemandeCorrectionStock : corrections de stock (D066, D089) et libération/rebut de quarantaine (O03).
 */
public class DemandeCorrectionStock implements Serializable {

    public static final String TYPE_CORRECTION = "CORRECTION_STOCK";
    public static final String TYPE_LIBERATION_QUARANTAINE = "LIBERATION_QUARANTAINE";
    public static final String TYPE_REBUT_QUARANTAINE = "MISE_AU_REBUT_QUARANTAINE";

    public static final String STATUT_EN_ATTENTE = "EN_ATTENTE_APPROBATION";
    public static final String STATUT_VALIDEE = "VALIDEE";
    public static final String STATUT_REJETEE = "REJETEE";

    private int idCorrection;
    private String numero;
    private String typeDemande = TYPE_CORRECTION;
    private int idProduit;
    private String produitReference;
    private String produitDesignation;
    private int quantiteTheorique;
    private int quantiteObservee;
    private int difference;
    private String justification;
    private String statut = STATUT_EN_ATTENTE;
    private String motifDecision;
    private int idDemandeur;
    private String demandeurEmail;
    private Integer idApprobateur;
    private String approbateurEmail;
    private Timestamp dateDemande;
    private Timestamp dateDecision;

    public DemandeCorrectionStock() {
    }

    public int getIdCorrection() { return idCorrection; }
    public void setIdCorrection(int idCorrection) { this.idCorrection = idCorrection; }

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public String getTypeDemande() { return typeDemande; }
    public void setTypeDemande(String typeDemande) { this.typeDemande = typeDemande; }

    public int getIdProduit() { return idProduit; }
    public void setIdProduit(int idProduit) { this.idProduit = idProduit; }

    public String getProduitReference() { return produitReference; }
    public void setProduitReference(String produitReference) { this.produitReference = produitReference; }

    public String getProduitDesignation() { return produitDesignation; }
    public void setProduitDesignation(String produitDesignation) { this.produitDesignation = produitDesignation; }

    public int getQuantiteTheorique() { return quantiteTheorique; }
    public void setQuantiteTheorique(int quantiteTheorique) { this.quantiteTheorique = quantiteTheorique; }

    public int getQuantiteObservee() { return quantiteObservee; }
    public void setQuantiteObservee(int quantiteObservee) { this.quantiteObservee = quantiteObservee; }

    public int getDifference() { return difference; }
    public void setDifference(int difference) { this.difference = difference; }

    public String getJustification() { return justification; }
    public void setJustification(String justification) { this.justification = justification; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public String getMotifDecision() { return motifDecision; }
    public void setMotifDecision(String motifDecision) { this.motifDecision = motifDecision; }

    public int getIdDemandeur() { return idDemandeur; }
    public void setIdDemandeur(int idDemandeur) { this.idDemandeur = idDemandeur; }

    public String getDemandeurEmail() { return demandeurEmail; }
    public void setDemandeurEmail(String demandeurEmail) { this.demandeurEmail = demandeurEmail; }

    public Integer getIdApprobateur() { return idApprobateur; }
    public void setIdApprobateur(Integer idApprobateur) { this.idApprobateur = idApprobateur; }

    public String getApprobateurEmail() { return approbateurEmail; }
    public void setApprobateurEmail(String approbateurEmail) { this.approbateurEmail = approbateurEmail; }

    public Timestamp getDateDemande() { return dateDemande; }
    public void setDateDemande(Timestamp dateDemande) { this.dateDemande = dateDemande; }

    public Timestamp getDateDecision() { return dateDecision; }
    public void setDateDecision(Timestamp dateDecision) { this.dateDecision = dateDecision; }

    public static List<DemandeCorrectionStock> lister(String statut, int page, int taille) throws SQLException {
        List<DemandeCorrectionStock> liste = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT d.*, p.reference AS prod_ref, p.designation AS prod_des, "
                + "u1.email AS dem_email, u2.email AS app_email "
                + "FROM demande_correction_stock d "
                + "JOIN produit p ON p.id_produit = d.id_produit "
                + "JOIN utilisateur u1 ON u1.id_utilisateur = d.id_demandeur "
                + "LEFT JOIN utilisateur u2 ON u2.id_utilisateur = d.id_approbateur WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (statut != null && !statut.isBlank()) {
            sql.append(" AND d.statut = ? ");
            params.add(statut.trim());
        }
        sql.append(" ORDER BY d.date_demande DESC, d.id_correction DESC LIMIT ? OFFSET ?");
        params.add(taille);
        params.add((Math.max(1, page) - 1) * taille);

        try (Connection conn = Connexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DemandeCorrectionStock d = new DemandeCorrectionStock();
                    d.setIdCorrection(rs.getInt("id_correction"));
                    d.setNumero(rs.getString("numero"));
                    d.setTypeDemande(rs.getString("type_demande"));
                    d.setIdProduit(rs.getInt("id_produit"));
                    d.setProduitReference(rs.getString("prod_ref"));
                    d.setProduitDesignation(rs.getString("prod_des"));
                    d.setQuantiteTheorique(rs.getInt("quantite_theorique"));
                    d.setQuantiteObservee(rs.getInt("quantite_observee"));
                    d.setDifference(rs.getInt("difference"));
                    d.setJustification(rs.getString("justification"));
                    d.setStatut(rs.getString("statut"));
                    d.setMotifDecision(rs.getString("motif_decision"));
                    d.setIdDemandeur(rs.getInt("id_demandeur"));
                    d.setDemandeurEmail(rs.getString("dem_email"));
                    int idApp = rs.getInt("id_approbateur");
                    d.setIdApprobateur(rs.wasNull() ? null : idApp);
                    d.setApprobateurEmail(rs.getString("app_email"));
                    d.setDateDemande(rs.getTimestamp("date_demande"));
                    d.setDateDecision(rs.getTimestamp("date_decision"));
                    liste.add(d);
                }
            }
        }
        return liste;
    }

    /**
     * Crée une demande (Magasinier -> EN_ATTENTE_APPROBATION ; Administrateur -> validation directe possible D066).
     */
    public static int creerDemande(int idProduit, String typeDemande, int quantiteCibleOuTraitee,
                                   String justification, boolean validerDirectement,
                                   Utilisateur acteur, String ip) throws SQLException {
        if (justification == null || justification.isBlank()) {
            throw new IllegalArgumentException("La justification est obligatoire pour toute correction ou action de quarantaine.");
        }
        if (!TYPE_CORRECTION.equals(typeDemande)
                && !TYPE_LIBERATION_QUARANTAINE.equals(typeDemande)
                && !TYPE_REBUT_QUARANTAINE.equals(typeDemande)) {
            throw new IllegalArgumentException("Type de demande invalide.");
        }
        if (validerDirectement && !Utilisateur.ROLE_ADMINISTRATEUR.equals(acteur.getRole())) {
            throw new SecurityException("Seul l'Administrateur peut créer et valider directement une correction.");
        }

        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);

            int stockPhysique;
            int stockReserve;
            int stockQuarantaine;
            try (PreparedStatement psP = conn.prepareStatement(
                    "SELECT stock_physique, stock_reserve, stock_quarantaine FROM produit WHERE id_produit = ? FOR UPDATE")) {
                psP.setInt(1, idProduit);
                try (ResultSet rs = psP.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Produit introuvable.");
                    }
                    stockPhysique = rs.getInt("stock_physique");
                    stockReserve = rs.getInt("stock_reserve");
                    stockQuarantaine = rs.getInt("stock_quarantaine");
                }
            }

            int qTheorique;
            int qObservee;
            int diff;
            if (TYPE_CORRECTION.equals(typeDemande)) {
                if (quantiteCibleOuTraitee < stockReserve) {
                    throw new IllegalArgumentException("Le stock observé (" + quantiteCibleOuTraitee
                            + ") ne peut pas être inférieur au stock déjà réservé (" + stockReserve + ").");
                }
                qTheorique = stockPhysique;
                qObservee = quantiteCibleOuTraitee;
                diff = qObservee - qTheorique;
                if (diff == 0) {
                    throw new IllegalArgumentException("Aucune différence constatée par rapport au stock théorique.");
                }
            } else {
                if (quantiteCibleOuTraitee <= 0 || quantiteCibleOuTraitee > stockQuarantaine) {
                    throw new IllegalArgumentException("Quantité invalide par rapport au stock en quarantaine (" + stockQuarantaine + ").");
                }
                qTheorique = stockQuarantaine;
                qObservee = stockQuarantaine - quantiteCibleOuTraitee;
                diff = quantiteCibleOuTraitee;
            }

            String numero = NumeroUtil.genererNumero(conn, "CORRECTION", "COR");
            int idCorrection;
            try (PreparedStatement psIns = conn.prepareStatement(
                    "INSERT INTO demande_correction_stock (numero, type_demande, id_produit, quantite_theorique, "
                    + "quantite_observee, difference, justification, statut, id_demandeur) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, 'EN_ATTENTE_APPROBATION', ?) RETURNING id_correction")) {
                psIns.setString(1, numero);
                psIns.setString(2, typeDemande);
                psIns.setInt(3, idProduit);
                psIns.setInt(4, qTheorique);
                psIns.setInt(5, qObservee);
                psIns.setInt(6, diff);
                psIns.setString(7, justification.trim());
                psIns.setInt(8, acteur.getIdUtilisateur());
                try (ResultSet rs = psIns.executeQuery()) {
                    rs.next();
                    idCorrection = rs.getInt(1);
                }
            }

            JournalAudit.enregistrer(conn, acteur, "DEMANDE_CORRECTION_STOCK", "CORRECTION_STOCK", idCorrection,
                    numero, typeDemande + " diff=" + diff + " : " + justification.trim(), ip);

            if (validerDirectement) {
                appliquerValidationInterne(conn, idCorrection, "Validation directe Administrateur", acteur, ip);
            }

            conn.commit();
            return idCorrection;
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    public static void decider(int idCorrection, boolean approuver, String motifDecision,
                               Utilisateur admin, String ip) throws SQLException {
        if (!Utilisateur.ROLE_ADMINISTRATEUR.equals(admin.getRole())) {
            throw new SecurityException("Seul l'Administrateur peut approuver ou rejeter une demande de correction.");
        }
        if (!approuver && (motifDecision == null || motifDecision.isBlank())) {
            throw new IllegalArgumentException("Un motif est obligatoire en cas de rejet.");
        }
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);

            if (approuver) {
                appliquerValidationInterne(conn, idCorrection, motifDecision, admin, ip);
            } else {
                String numero;
                try (PreparedStatement psUp = conn.prepareStatement(
                        "UPDATE demande_correction_stock SET statut = 'REJETEE', motif_decision = ?, "
                        + "id_approbateur = ?, date_decision = CURRENT_TIMESTAMP "
                        + "WHERE id_correction = ? AND statut = 'EN_ATTENTE_APPROBATION' RETURNING numero")) {
                    psUp.setString(1, motifDecision.trim());
                    psUp.setInt(2, admin.getIdUtilisateur());
                    psUp.setInt(3, idCorrection);
                    try (ResultSet rs = psUp.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalStateException("Demande introuvable ou déjà traitée.");
                        }
                        numero = rs.getString("numero");
                    }
                }
                JournalAudit.enregistrer(conn, admin, "REJET_CORRECTION_STOCK", "CORRECTION_STOCK",
                        idCorrection, numero, motifDecision.trim(), ip);
            }
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    private static void appliquerValidationInterne(Connection conn, int idCorrection, String motifDecision,
                                                   Utilisateur admin, String ip) throws SQLException {
        String numero;
        String typeDemande;
        int idProduit;
        int qObservee;
        int diff;
        String justification;

        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM demande_correction_stock WHERE id_correction = ? FOR UPDATE")) {
            ps.setInt(1, idCorrection);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("Demande de correction introuvable.");
                }
                if (!STATUT_EN_ATTENTE.equals(rs.getString("statut"))) {
                    throw new IllegalStateException("Cette demande a déjà été traitée.");
                }
                numero = rs.getString("numero");
                typeDemande = rs.getString("type_demande");
                idProduit = rs.getInt("id_produit");
                qObservee = rs.getInt("quantite_observee");
                diff = rs.getInt("difference");
                justification = rs.getString("justification");
            }
        }

        int stockAvant;
        int stockReserve;
        int quarantaineAvant;
        try (PreparedStatement psP = conn.prepareStatement(
                "SELECT stock_physique, stock_reserve, stock_quarantaine FROM produit WHERE id_produit = ? FOR UPDATE")) {
            psP.setInt(1, idProduit);
            try (ResultSet rs = psP.executeQuery()) {
                rs.next();
                stockAvant = rs.getInt("stock_physique");
                stockReserve = rs.getInt("stock_reserve");
                quarantaineAvant = rs.getInt("stock_quarantaine");
            }
        }

        int stockApres = stockAvant;
        if (TYPE_CORRECTION.equals(typeDemande)) {
            if (qObservee < stockReserve) {
                throw new IllegalStateException("Impossible : le stock observé (" + qObservee
                        + ") est inférieur au stock réservé actuel (" + stockReserve + ").");
            }
            int ecartReel = qObservee - stockAvant;
            stockApres = qObservee;
            try (PreparedStatement psUpP = conn.prepareStatement(
                    "UPDATE produit SET stock_physique = ? WHERE id_produit = ?")) {
                psUpP.setInt(1, stockApres);
                psUpP.setInt(2, idProduit);
                psUpP.executeUpdate();
            }
            if (ecartReel != 0) {
                MouvementStock.enregistrer(conn, idProduit,
                        ecartReel > 0 ? "CORRECTION_POSITIVE" : "CORRECTION_NEGATIVE",
                        Math.abs(ecartReel), stockAvant, stockApres,
                        "CORRECTION_STOCK", idCorrection, numero, justification, admin);
            }
        } else if (TYPE_LIBERATION_QUARANTAINE.equals(typeDemande)) {
            if (diff > quarantaineAvant) {
                throw new IllegalStateException("Stock en quarantaine insuffisant.");
            }
            stockApres = stockAvant + diff;
            try (PreparedStatement psUpP = conn.prepareStatement(
                    "UPDATE produit SET stock_quarantaine = stock_quarantaine - ?, stock_physique = stock_physique + ? WHERE id_produit = ?")) {
                psUpP.setInt(1, diff);
                psUpP.setInt(2, diff);
                psUpP.setInt(3, idProduit);
                psUpP.executeUpdate();
            }
            MouvementStock.enregistrer(conn, idProduit, "LIBERATION_QUARANTAINE", diff,
                    stockAvant, stockApres, "CORRECTION_STOCK", idCorrection, numero, justification, admin);
        } else if (TYPE_REBUT_QUARANTAINE.equals(typeDemande)) {
            if (diff > quarantaineAvant) {
                throw new IllegalStateException("Stock en quarantaine insuffisant.");
            }
            try (PreparedStatement psUpP = conn.prepareStatement(
                    "UPDATE produit SET stock_quarantaine = stock_quarantaine - ? WHERE id_produit = ?")) {
                psUpP.setInt(1, diff);
                psUpP.setInt(2, idProduit);
                psUpP.executeUpdate();
            }
            MouvementStock.enregistrer(conn, idProduit, "REBUT_QUARANTAINE", diff,
                    stockAvant, stockAvant, "CORRECTION_STOCK", idCorrection, numero, justification, admin);
        }

        try (PreparedStatement psUpD = conn.prepareStatement(
                "UPDATE demande_correction_stock SET statut = 'VALIDEE', motif_decision = ?, "
                + "id_approbateur = ?, date_decision = CURRENT_TIMESTAMP WHERE id_correction = ?")) {
            psUpD.setString(1, motifDecision != null ? motifDecision.trim() : "Approuvé");
            psUpD.setInt(2, admin.getIdUtilisateur());
            psUpD.setInt(3, idCorrection);
            psUpD.executeUpdate();
        }

        JournalAudit.enregistrer(conn, admin, "VALIDATION_CORRECTION_STOCK", "CORRECTION_STOCK",
                idCorrection, numero, typeDemande + " appliquée (" + stockAvant + " -> " + stockApres + ")", ip);

        if (stockApres > stockAvant) {
            ReservationStock.reallouerPourProduit(conn, idProduit, admin, ip);
        }
    }
}

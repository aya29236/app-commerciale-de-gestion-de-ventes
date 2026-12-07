package com.isgt.app.commerciale.beans;

import com.isgt.app.commerciale.utils.Connexion;
import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * JavaBean Produit : catalogue (D056), historique des prix (D079), stock disponible et alertes (D055).
 */
public class Produit implements Serializable {

    private int idProduit;
    private String reference;
    private String designation;
    private int idCategorie;
    private String categorieNom;
    private String description;
    private BigDecimal prixAchat = BigDecimal.ZERO;
    private BigDecimal prixVente = BigDecimal.ZERO;
    private String uniteMesure = "Unité";
    private int stockPhysique;
    private int stockReserve;
    private int stockQuarantaine;
    private int stockMinimum;
    private int idTauxTva;
    private BigDecimal tauxTva = BigDecimal.ZERO;
    private String codeTva;
    private boolean actif = true;
    private Timestamp dateCreation;
    private int reliquatEnAttente;

    public Produit() {
    }

    public int getIdProduit() { return idProduit; }
    public void setIdProduit(int idProduit) { this.idProduit = idProduit; }

    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }

    public int getIdCategorie() { return idCategorie; }
    public void setIdCategorie(int idCategorie) { this.idCategorie = idCategorie; }

    public String getCategorieNom() { return categorieNom; }
    public void setCategorieNom(String categorieNom) { this.categorieNom = categorieNom; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getPrixAchat() { return prixAchat; }
    public void setPrixAchat(BigDecimal prixAchat) { this.prixAchat = prixAchat; }

    public BigDecimal getPrixVente() { return prixVente; }
    public void setPrixVente(BigDecimal prixVente) { this.prixVente = prixVente; }

    public String getUniteMesure() { return uniteMesure; }
    public void setUniteMesure(String uniteMesure) { this.uniteMesure = uniteMesure; }

    public int getStockPhysique() { return stockPhysique; }
    public void setStockPhysique(int stockPhysique) { this.stockPhysique = stockPhysique; }

    public int getStockReserve() { return stockReserve; }
    public void setStockReserve(int stockReserve) { this.stockReserve = stockReserve; }

    public int getStockQuarantaine() { return stockQuarantaine; }
    public void setStockQuarantaine(int stockQuarantaine) { this.stockQuarantaine = stockQuarantaine; }

    public int getStockDisponible() {
        return Math.max(0, stockPhysique - stockReserve);
    }

    public int getStockMinimum() { return stockMinimum; }
    public void setStockMinimum(int stockMinimum) { this.stockMinimum = stockMinimum; }

    public int getIdTauxTva() { return idTauxTva; }
    public void setIdTauxTva(int idTauxTva) { this.idTauxTva = idTauxTva; }

    public BigDecimal getTauxTva() { return tauxTva; }
    public void setTauxTva(BigDecimal tauxTva) { this.tauxTva = tauxTva; }

    public String getCodeTva() { return codeTva; }
    public void setCodeTva(String codeTva) { this.codeTva = codeTva; }

    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    public Timestamp getDateCreation() { return dateCreation; }
    public void setDateCreation(Timestamp dateCreation) { this.dateCreation = dateCreation; }

    public int getReliquatEnAttente() { return reliquatEnAttente; }
    public void setReliquatEnAttente(int reliquatEnAttente) { this.reliquatEnAttente = reliquatEnAttente; }

    public boolean isAlerteStockFaible() {
        return actif && getStockDisponible() <= stockMinimum;
    }

    /**
     * Quantité d'achat suggérée (D055) : couvre le reliquat en attente + 2x le seuil minimum - stock disponible.
     */
    public int getQuantiteAchatSuggeree() {
        int cible = Math.max(stockMinimum * 2, stockMinimum + 5) + reliquatEnAttente;
        return Math.max(0, cible - getStockDisponible());
    }

    public static class HistoriquePrix implements Serializable {
        private int idHistoriquePrix;
        private BigDecimal prixAchat;
        private BigDecimal prixVente;
        private Timestamp dateEffet;
        private String acteurEmail;

        public int getIdHistoriquePrix() { return idHistoriquePrix; }
        public BigDecimal getPrixAchat() { return prixAchat; }
        public BigDecimal getPrixVente() { return prixVente; }
        public Timestamp getDateEffet() { return dateEffet; }
        public String getActeurEmail() { return acteurEmail; }
    }

    private static final String BASE_SELECT =
            "SELECT p.*, c.nom AS cat_nom, t.taux AS tva_taux, t.code AS tva_code, "
            + "COALESCE((SELECT SUM(lc.quantite_en_attente) FROM ligne_commande lc "
            + "  JOIN commande cmd ON cmd.id_commande = lc.id_commande "
            + "  WHERE lc.id_produit = p.id_produit AND cmd.statut IN ('VALIDEE', 'EN_COURS_LIVRAISON')), 0) AS reliquat_attente "
            + "FROM produit p "
            + "JOIN categorie c ON c.id_categorie = p.id_categorie "
            + "JOIN taux_tva t ON t.id_tva = p.id_taux_tva ";

    private static Produit map(ResultSet rs) throws SQLException {
        Produit p = new Produit();
        p.setIdProduit(rs.getInt("id_produit"));
        p.setReference(rs.getString("reference"));
        p.setDesignation(rs.getString("designation"));
        p.setIdCategorie(rs.getInt("id_categorie"));
        p.setCategorieNom(rs.getString("cat_nom"));
        p.setDescription(rs.getString("description"));
        p.setPrixAchat(rs.getBigDecimal("prix_achat"));
        p.setPrixVente(rs.getBigDecimal("prix_vente"));
        p.setUniteMesure(rs.getString("unite_mesure"));
        p.setStockPhysique(rs.getInt("stock_physique"));
        p.setStockReserve(rs.getInt("stock_reserve"));
        p.setStockQuarantaine(rs.getInt("stock_quarantaine"));
        p.setStockMinimum(rs.getInt("stock_minimum"));
        p.setIdTauxTva(rs.getInt("id_taux_tva"));
        p.setTauxTva(rs.getBigDecimal("tva_taux"));
        p.setCodeTva(rs.getString("tva_code"));
        p.setActif(rs.getBoolean("actif"));
        p.setDateCreation(rs.getTimestamp("date_creation"));
        p.setReliquatEnAttente(rs.getInt("reliquat_attente"));
        return p;
    }

    public static List<Produit> rechercher(String motCle, Integer idCategorie, Boolean actif,
                                           boolean alerteSeulement, int page, int taille) throws SQLException {
        List<Produit> liste = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT + " WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        appliquerFiltres(sql, params, motCle, idCategorie, actif, alerteSeulement);
        sql.append(" ORDER BY p.designation ASC, p.id_produit ASC LIMIT ? OFFSET ?");
        params.add(taille);
        params.add((Math.max(1, page) - 1) * taille);

        try (Connection conn = Connexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(map(rs));
                }
            }
        }
        return liste;
    }

    public static int compter(String motCle, Integer idCategorie, Boolean actif, boolean alerteSeulement) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM produit p WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        appliquerFiltres(sql, params, motCle, idCategorie, actif, alerteSeulement);
        try (Connection conn = Connexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public static List<Produit> listerActifs() throws SQLException {
        return rechercher(null, null, Boolean.TRUE, false, 1, 500);
    }

    public static List<Produit> listerAlertesStockFaible() throws SQLException {
        return rechercher(null, null, Boolean.TRUE, true, 1, 100);
    }

    private static void appliquerFiltres(StringBuilder sql, List<Object> params, String motCle,
                                         Integer idCategorie, Boolean actif, boolean alerteSeulement) {
        if (motCle != null && !motCle.isBlank()) {
            String like = "%" + motCle.trim().toLowerCase() + "%";
            sql.append(" AND (LOWER(p.reference) LIKE ? OR LOWER(p.designation) LIKE ?) ");
            params.add(like);
            params.add(like);
        }
        if (idCategorie != null && idCategorie > 0) {
            sql.append(" AND p.id_categorie = ? ");
            params.add(idCategorie);
        }
        if (actif != null) {
            sql.append(" AND p.actif = ? ");
            params.add(actif);
        }
        if (alerteSeulement) {
            sql.append(" AND (p.stock_physique - p.stock_reserve) <= p.stock_minimum ");
        }
    }

    public static Produit trouverParId(int id) throws SQLException {
        try (Connection conn = Connexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(BASE_SELECT + " WHERE p.id_produit = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public static int creer(Produit p, Utilisateur admin, String ip) throws SQLException {
        valider(p);
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);
            String sql = "INSERT INTO produit (reference, designation, id_categorie, description, prix_achat, prix_vente, "
                    + "unite_mesure, stock_physique, stock_reserve, stock_quarantaine, stock_minimum, id_taux_tva, actif) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 0, 0, ?, ?, ?) RETURNING id_produit";
            int id;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, p.getReference().trim().toUpperCase());
                ps.setString(2, p.getDesignation().trim());
                ps.setInt(3, p.getIdCategorie());
                ps.setString(4, p.getDescription() != null ? p.getDescription().trim() : null);
                ps.setBigDecimal(5, p.getPrixAchat());
                ps.setBigDecimal(6, p.getPrixVente());
                ps.setString(7, p.getUniteMesure() != null && !p.getUniteMesure().isBlank() ? p.getUniteMesure().trim() : "Unité");
                ps.setInt(8, Math.max(0, p.getStockPhysique()));
                ps.setInt(9, Math.max(0, p.getStockMinimum()));
                ps.setInt(10, p.getIdTauxTva());
                ps.setBoolean(11, p.isActif());
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    id = rs.getInt(1);
                }
            }

            try (PreparedStatement psH = conn.prepareStatement(
                    "INSERT INTO historique_prix_produit (id_produit, prix_achat, prix_vente, id_utilisateur) VALUES (?, ?, ?, ?)")) {
                psH.setInt(1, id);
                psH.setBigDecimal(2, p.getPrixAchat());
                psH.setBigDecimal(3, p.getPrixVente());
                psH.setInt(4, admin.getIdUtilisateur());
                psH.executeUpdate();
            }

            if (p.getStockPhysique() > 0) {
                MouvementStock.enregistrer(conn, id, "IMPORT_INITIAL", p.getStockPhysique(), 0, p.getStockPhysique(),
                        "PRODUIT", id, p.getReference().trim().toUpperCase(), "Stock initial à la création", admin);
            }

            JournalAudit.enregistrer(conn, admin, "CREATION_PRODUIT", "PRODUIT", id,
                    p.getReference().trim().toUpperCase(), p.getDesignation().trim() + ", PV=" + p.getPrixVente(), ip);
            conn.commit();
            return id;
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    public static void modifier(Produit p, Utilisateur admin, String ip) throws SQLException {
        valider(p);
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);
            BigDecimal oldPa;
            BigDecimal oldPv;
            try (PreparedStatement psOld = conn.prepareStatement(
                    "SELECT prix_achat, prix_vente FROM produit WHERE id_produit = ? FOR UPDATE")) {
                psOld.setInt(1, p.getIdProduit());
                try (ResultSet rs = psOld.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Produit introuvable.");
                    }
                    oldPa = rs.getBigDecimal("prix_achat");
                    oldPv = rs.getBigDecimal("prix_vente");
                }
            }

            String sql = "UPDATE produit SET reference = ?, designation = ?, id_categorie = ?, description = ?, "
                    + "prix_achat = ?, prix_vente = ?, unite_mesure = ?, stock_minimum = ?, id_taux_tva = ?, actif = ? "
                    + "WHERE id_produit = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, p.getReference().trim().toUpperCase());
                ps.setString(2, p.getDesignation().trim());
                ps.setInt(3, p.getIdCategorie());
                ps.setString(4, p.getDescription() != null ? p.getDescription().trim() : null);
                ps.setBigDecimal(5, p.getPrixAchat());
                ps.setBigDecimal(6, p.getPrixVente());
                ps.setString(7, p.getUniteMesure() != null && !p.getUniteMesure().isBlank() ? p.getUniteMesure().trim() : "Unité");
                ps.setInt(8, Math.max(0, p.getStockMinimum()));
                ps.setInt(9, p.getIdTauxTva());
                ps.setBoolean(10, p.isActif());
                ps.setInt(11, p.getIdProduit());
                ps.executeUpdate();
            }

            if (oldPa.compareTo(p.getPrixAchat()) != 0 || oldPv.compareTo(p.getPrixVente()) != 0) {
                try (PreparedStatement psH = conn.prepareStatement(
                        "INSERT INTO historique_prix_produit (id_produit, prix_achat, prix_vente, id_utilisateur) VALUES (?, ?, ?, ?)")) {
                    psH.setInt(1, p.getIdProduit());
                    psH.setBigDecimal(2, p.getPrixAchat());
                    psH.setBigDecimal(3, p.getPrixVente());
                    psH.setInt(4, admin.getIdUtilisateur());
                    psH.executeUpdate();
                }
            }

            JournalAudit.enregistrer(conn, admin, "MODIFICATION_PRODUIT", "PRODUIT", p.getIdProduit(),
                    p.getReference().trim().toUpperCase(), "PV=" + p.getPrixVente() + ", Actif=" + p.isActif(), ip);
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    public static List<HistoriquePrix> listerHistoriquePrix(int idProduit) throws SQLException {
        List<HistoriquePrix> liste = new ArrayList<>();
        String sql = "SELECT h.*, u.email FROM historique_prix_produit h "
                + "LEFT JOIN utilisateur u ON u.id_utilisateur = h.id_utilisateur "
                + "WHERE h.id_produit = ? ORDER BY h.date_effet DESC, h.id_historique_prix DESC";
        try (Connection conn = Connexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idProduit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    HistoriquePrix hp = new HistoriquePrix();
                    hp.idHistoriquePrix = rs.getInt("id_historique_prix");
                    hp.prixAchat = rs.getBigDecimal("prix_achat");
                    hp.prixVente = rs.getBigDecimal("prix_vente");
                    hp.dateEffet = rs.getTimestamp("date_effet");
                    hp.acteurEmail = rs.getString("email");
                    liste.add(hp);
                }
            }
        }
        return liste;
    }

    private static void valider(Produit p) {
        if (p == null || p.getReference() == null || p.getReference().isBlank()
                || p.getDesignation() == null || p.getDesignation().isBlank()) {
            throw new IllegalArgumentException("Référence et désignation du produit sont obligatoires.");
        }
        if (p.getIdCategorie() <= 0 || p.getIdTauxTva() <= 0) {
            throw new IllegalArgumentException("Catégorie et taux de TVA sont obligatoires.");
        }
        if (p.getPrixAchat() == null || p.getPrixAchat().compareTo(BigDecimal.ZERO) < 0
                || p.getPrixVente() == null || p.getPrixVente().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Les prix d'achat et de vente doivent être positifs ou nuls.");
        }
    }
}

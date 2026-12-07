package com.isgt.app.commerciale.beans;

import com.isgt.app.commerciale.utils.Connexion;
import java.io.Serializable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * JavaBean MouvementStock : traçabilité complète des mouvements de stock (Section 4.5, 9.1).
 */
public class MouvementStock implements Serializable {

    private int idMouvement;
    private int idProduit;
    private String produitReference;
    private String produitDesignation;
    private String typeMouvement;
    private int quantite;
    private int stockPhysiqueAvant;
    private int stockPhysiqueApres;
    private String typeDocument;
    private Integer idDocument;
    private String referenceDocument;
    private String motif;
    private Integer idUtilisateur;
    private String acteurEmail;
    private Timestamp dateMouvement;

    public MouvementStock() {
    }

    public int getIdMouvement() { return idMouvement; }
    public void setIdMouvement(int idMouvement) { this.idMouvement = idMouvement; }

    public int getIdProduit() { return idProduit; }
    public void setIdProduit(int idProduit) { this.idProduit = idProduit; }

    public String getProduitReference() { return produitReference; }
    public void setProduitReference(String produitReference) { this.produitReference = produitReference; }

    public String getProduitDesignation() { return produitDesignation; }
    public void setProduitDesignation(String produitDesignation) { this.produitDesignation = produitDesignation; }

    public String getTypeMouvement() { return typeMouvement; }
    public void setTypeMouvement(String typeMouvement) { this.typeMouvement = typeMouvement; }

    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }

    public int getStockPhysiqueAvant() { return stockPhysiqueAvant; }
    public void setStockPhysiqueAvant(int stockPhysiqueAvant) { this.stockPhysiqueAvant = stockPhysiqueAvant; }

    public int getStockPhysiqueApres() { return stockPhysiqueApres; }
    public void setStockPhysiqueApres(int stockPhysiqueApres) { this.stockPhysiqueApres = stockPhysiqueApres; }

    public String getTypeDocument() { return typeDocument; }
    public void setTypeDocument(String typeDocument) { this.typeDocument = typeDocument; }

    public Integer getIdDocument() { return idDocument; }
    public void setIdDocument(Integer idDocument) { this.idDocument = idDocument; }

    public String getReferenceDocument() { return referenceDocument; }
    public void setReferenceDocument(String referenceDocument) { this.referenceDocument = referenceDocument; }

    public String getMotif() { return motif; }
    public void setMotif(String motif) { this.motif = motif; }

    public Integer getIdUtilisateur() { return idUtilisateur; }
    public void setIdUtilisateur(Integer idUtilisateur) { this.idUtilisateur = idUtilisateur; }

    public String getActeurEmail() { return acteurEmail; }
    public void setActeurEmail(String acteurEmail) { this.acteurEmail = acteurEmail; }

    public Timestamp getDateMouvement() { return dateMouvement; }
    public void setDateMouvement(Timestamp dateMouvement) { this.dateMouvement = dateMouvement; }

    public static void enregistrer(Connection conn, int idProduit, String typeMouvement, int quantite,
                                   int stockAvant, int stockApres, String typeDocument, Integer idDocument,
                                   String referenceDocument, String motif, Utilisateur acteur) throws SQLException {
        String sql = "INSERT INTO mouvement_stock (id_produit, type_mouvement, quantite, stock_physique_avant, "
                + "stock_physique_apres, type_document, id_document, reference_document, motif, id_utilisateur) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idProduit);
            ps.setString(2, typeMouvement);
            ps.setInt(3, quantite);
            ps.setInt(4, stockAvant);
            ps.setInt(5, stockApres);
            ps.setString(6, typeDocument);
            if (idDocument != null) {
                ps.setInt(7, idDocument);
            } else {
                ps.setNull(7, Types.INTEGER);
            }
            ps.setString(8, referenceDocument);
            ps.setString(9, motif);
            if (acteur != null && acteur.getIdUtilisateur() > 0) {
                ps.setInt(10, acteur.getIdUtilisateur());
            } else {
                ps.setNull(10, Types.INTEGER);
            }
            ps.executeUpdate();
        }
    }

    public static List<MouvementStock> rechercher(Integer idProduit, String typeMouvement,
                                                  LocalDate dateDebut, LocalDate dateFin,
                                                  int page, int taille) throws SQLException {
        List<MouvementStock> liste = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT m.*, p.reference AS prod_ref, p.designation AS prod_des, u.email AS acteur_email "
                + "FROM mouvement_stock m "
                + "JOIN produit p ON p.id_produit = m.id_produit "
                + "LEFT JOIN utilisateur u ON u.id_utilisateur = m.id_utilisateur WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        appliquerFiltres(sql, params, idProduit, typeMouvement, dateDebut, dateFin);
        sql.append(" ORDER BY m.date_mouvement DESC, m.id_mouvement DESC LIMIT ? OFFSET ?");
        params.add(taille);
        params.add((Math.max(1, page) - 1) * taille);

        try (Connection conn = Connexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    MouvementStock m = new MouvementStock();
                    m.setIdMouvement(rs.getInt("id_mouvement"));
                    m.setIdProduit(rs.getInt("id_produit"));
                    m.setProduitReference(rs.getString("prod_ref"));
                    m.setProduitDesignation(rs.getString("prod_des"));
                    m.setTypeMouvement(rs.getString("type_mouvement"));
                    m.setQuantite(rs.getInt("quantite"));
                    m.setStockPhysiqueAvant(rs.getInt("stock_physique_avant"));
                    m.setStockPhysiqueApres(rs.getInt("stock_physique_apres"));
                    m.setTypeDocument(rs.getString("type_document"));
                    int idDoc = rs.getInt("id_document");
                    m.setIdDocument(rs.wasNull() ? null : idDoc);
                    m.setReferenceDocument(rs.getString("reference_document"));
                    m.setMotif(rs.getString("motif"));
                    m.setActeurEmail(rs.getString("acteur_email"));
                    m.setDateMouvement(rs.getTimestamp("date_mouvement"));
                    liste.add(m);
                }
            }
        }
        return liste;
    }

    public static int compter(Integer idProduit, String typeMouvement, LocalDate dateDebut, LocalDate dateFin) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM mouvement_stock m WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        appliquerFiltres(sql, params, idProduit, typeMouvement, dateDebut, dateFin);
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

    private static void appliquerFiltres(StringBuilder sql, List<Object> params, Integer idProduit,
                                         String typeMouvement, LocalDate dateDebut, LocalDate dateFin) {
        if (idProduit != null && idProduit > 0) {
            sql.append(" AND m.id_produit = ? ");
            params.add(idProduit);
        }
        if (typeMouvement != null && !typeMouvement.isBlank()) {
            sql.append(" AND m.type_mouvement = ? ");
            params.add(typeMouvement.trim());
        }
        if (dateDebut != null) {
            sql.append(" AND m.date_mouvement >= ? ");
            params.add(Timestamp.valueOf(dateDebut.atStartOfDay()));
        }
        if (dateFin != null) {
            sql.append(" AND m.date_mouvement < ? ");
            params.add(Timestamp.valueOf(dateFin.plusDays(1).atStartOfDay()));
        }
    }
}

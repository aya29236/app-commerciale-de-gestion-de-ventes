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
 * JavaBean TauxTva : gestion des taux de TVA par l'Administrateur et historique (D013, W09).
 */
public class TauxTva implements Serializable {

    private int idTva;
    private String code;
    private String libelle;
    private BigDecimal taux;
    private boolean actif = true;
    private Timestamp dateCreation;

    public TauxTva() {
    }

    public int getIdTva() { return idTva; }
    public void setIdTva(int idTva) { this.idTva = idTva; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }

    public BigDecimal getTaux() { return taux; }
    public void setTaux(BigDecimal taux) { this.taux = taux; }

    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    public Timestamp getDateCreation() { return dateCreation; }
    public void setDateCreation(Timestamp dateCreation) { this.dateCreation = dateCreation; }

    public static class HistoriqueTva implements Serializable {
        private int idHistorique;
        private String codeTva;
        private BigDecimal ancienTaux;
        private BigDecimal nouveauTaux;
        private Timestamp dateEffet;
        private String acteurEmail;

        public int getIdHistorique() { return idHistorique; }
        public String getCodeTva() { return codeTva; }
        public BigDecimal getAncienTaux() { return ancienTaux; }
        public BigDecimal getNouveauTaux() { return nouveauTaux; }
        public Timestamp getDateEffet() { return dateEffet; }
        public String getActeurEmail() { return acteurEmail; }
    }

    public static List<TauxTva> lister(boolean actifsSeulement) throws SQLException {
        List<TauxTva> liste = new ArrayList<>();
        String sql = "SELECT * FROM taux_tva " + (actifsSeulement ? "WHERE actif = TRUE " : "") + "ORDER BY taux DESC, code ASC";
        try (Connection conn = Connexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                TauxTva t = new TauxTva();
                t.setIdTva(rs.getInt("id_tva"));
                t.setCode(rs.getString("code"));
                t.setLibelle(rs.getString("libelle"));
                t.setTaux(rs.getBigDecimal("taux"));
                t.setActif(rs.getBoolean("actif"));
                t.setDateCreation(rs.getTimestamp("date_creation"));
                liste.add(t);
            }
        }
        return liste;
    }

    public static TauxTva trouverParId(int id) throws SQLException {
        try (Connection conn = Connexion.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM taux_tva WHERE id_tva = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    TauxTva t = new TauxTva();
                    t.setIdTva(rs.getInt("id_tva"));
                    t.setCode(rs.getString("code"));
                    t.setLibelle(rs.getString("libelle"));
                    t.setTaux(rs.getBigDecimal("taux"));
                    t.setActif(rs.getBoolean("actif"));
                    t.setDateCreation(rs.getTimestamp("date_creation"));
                    return t;
                }
            }
        }
        return null;
    }

    public static void creer(TauxTva t, Utilisateur admin, String ip) throws SQLException {
        if (t.getCode() == null || t.getCode().isBlank() || t.getLibelle() == null || t.getLibelle().isBlank()
                || t.getTaux() == null || t.getTaux().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Code, libellé et taux positif/nul sont obligatoires.");
        }
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);
            int id;
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO taux_tva (code, libelle, taux, actif) VALUES (?, ?, ?, ?) RETURNING id_tva")) {
                ps.setString(1, t.getCode().trim().toUpperCase());
                ps.setString(2, t.getLibelle().trim());
                ps.setBigDecimal(3, t.getTaux());
                ps.setBoolean(4, t.isActif());
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    id = rs.getInt(1);
                }
            }
            try (PreparedStatement psH = conn.prepareStatement(
                    "INSERT INTO historique_taux_tva (id_tva, ancien_taux, nouveau_taux, id_utilisateur) VALUES (?, NULL, ?, ?)")) {
                psH.setInt(1, id);
                psH.setBigDecimal(2, t.getTaux());
                psH.setInt(3, admin.getIdUtilisateur());
                psH.executeUpdate();
            }
            JournalAudit.enregistrer(conn, admin, "CREATION_TVA", "PARAMETRE_TVA", id,
                    t.getCode().trim().toUpperCase(), "Taux=" + t.getTaux() + "%", ip);
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    public static void modifier(TauxTva t, Utilisateur admin, String ip) throws SQLException {
        if (t.getLibelle() == null || t.getLibelle().isBlank()
                || t.getTaux() == null || t.getTaux().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Libellé et taux valide sont obligatoires.");
        }
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);
            BigDecimal ancien;
            String code;
            try (PreparedStatement psSel = conn.prepareStatement("SELECT code, taux FROM taux_tva WHERE id_tva = ? FOR UPDATE")) {
                psSel.setInt(1, t.getIdTva());
                try (ResultSet rs = psSel.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Taux TVA introuvable.");
                    }
                    code = rs.getString("code");
                    ancien = rs.getBigDecimal("taux");
                }
            }
            try (PreparedStatement psUp = conn.prepareStatement(
                    "UPDATE taux_tva SET libelle = ?, taux = ?, actif = ? WHERE id_tva = ?")) {
                psUp.setString(1, t.getLibelle().trim());
                psUp.setBigDecimal(2, t.getTaux());
                psUp.setBoolean(3, t.isActif());
                psUp.setInt(4, t.getIdTva());
                psUp.executeUpdate();
            }
            if (ancien.compareTo(t.getTaux()) != 0) {
                try (PreparedStatement psH = conn.prepareStatement(
                        "INSERT INTO historique_taux_tva (id_tva, ancien_taux, nouveau_taux, id_utilisateur) VALUES (?, ?, ?, ?)")) {
                    psH.setInt(1, t.getIdTva());
                    psH.setBigDecimal(2, ancien);
                    psH.setBigDecimal(3, t.getTaux());
                    psH.setInt(4, admin.getIdUtilisateur());
                    psH.executeUpdate();
                }
            }
            JournalAudit.enregistrer(conn, admin, "MODIFICATION_TVA", "PARAMETRE_TVA", t.getIdTva(), code,
                    "Ancien=" + ancien + "%, Nouveau=" + t.getTaux() + "%, Actif=" + t.isActif(), ip);
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    public static List<HistoriqueTva> listerHistorique() throws SQLException {
        List<HistoriqueTva> liste = new ArrayList<>();
        String sql = "SELECT h.id_historique, t.code, h.ancien_taux, h.nouveau_taux, h.date_effet, u.email "
                + "FROM historique_taux_tva h "
                + "JOIN taux_tva t ON t.id_tva = h.id_tva "
                + "LEFT JOIN utilisateur u ON u.id_utilisateur = h.id_utilisateur "
                + "ORDER BY h.date_effet DESC, h.id_historique DESC";
        try (Connection conn = Connexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                HistoriqueTva h = new HistoriqueTva();
                h.idHistorique = rs.getInt("id_historique");
                h.codeTva = rs.getString("code");
                h.ancienTaux = rs.getBigDecimal("ancien_taux");
                h.nouveauTaux = rs.getBigDecimal("nouveau_taux");
                h.dateEffet = rs.getTimestamp("date_effet");
                h.acteurEmail = rs.getString("email");
                liste.add(h);
            }
        }
        return liste;
    }
}

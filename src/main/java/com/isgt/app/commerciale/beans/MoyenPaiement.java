package com.isgt.app.commerciale.beans;

import com.isgt.app.commerciale.utils.Connexion;
import java.io.Serializable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * JavaBean MoyenPaiement : modes de règlement configurables par l'Administrateur (D048).
 */
public class MoyenPaiement implements Serializable {

    private int idMoyen;
    private String code;
    private String libelle;
    private boolean actif = true;

    public MoyenPaiement() {
    }

    public int getIdMoyen() { return idMoyen; }
    public void setIdMoyen(int idMoyen) { this.idMoyen = idMoyen; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }

    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    public static List<MoyenPaiement> lister(boolean actifsSeulement) throws SQLException {
        List<MoyenPaiement> liste = new ArrayList<>();
        String sql = "SELECT * FROM moyen_paiement " + (actifsSeulement ? "WHERE actif = TRUE " : "") + "ORDER BY libelle ASC";
        try (Connection conn = Connexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                MoyenPaiement m = new MoyenPaiement();
                m.setIdMoyen(rs.getInt("id_moyen"));
                m.setCode(rs.getString("code"));
                m.setLibelle(rs.getString("libelle"));
                m.setActif(rs.getBoolean("actif"));
                liste.add(m);
            }
        }
        return liste;
    }

    public static void creer(MoyenPaiement m, Utilisateur admin, String ip) throws SQLException {
        if (m.getCode() == null || m.getCode().isBlank() || m.getLibelle() == null || m.getLibelle().isBlank()) {
            throw new IllegalArgumentException("Code et libellé du moyen de paiement obligatoires.");
        }
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);
            int id;
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO moyen_paiement (code, libelle, actif) VALUES (?, ?, ?) RETURNING id_moyen")) {
                ps.setString(1, m.getCode().trim().toUpperCase());
                ps.setString(2, m.getLibelle().trim());
                ps.setBoolean(3, m.isActif());
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    id = rs.getInt(1);
                }
            }
            JournalAudit.enregistrer(conn, admin, "CREATION_MOYEN_PAIEMENT", "PARAMETRE_PAIEMENT", id,
                    m.getCode().trim().toUpperCase(), m.getLibelle().trim(), ip);
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    public static void toggleActif(int idMoyen, Utilisateur admin, String ip) throws SQLException {
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);
            String code;
            boolean nouveau;
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE moyen_paiement SET actif = NOT actif WHERE id_moyen = ? RETURNING code, actif")) {
                ps.setInt(1, idMoyen);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Moyen de paiement introuvable.");
                    }
                    code = rs.getString("code");
                    nouveau = rs.getBoolean("actif");
                }
            }
            JournalAudit.enregistrer(conn, admin, "STATUT_MOYEN_PAIEMENT", "PARAMETRE_PAIEMENT",
                    idMoyen, code, "actif=" + nouveau, ip);
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }
}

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
 * JavaBean Categorie : gestion des catégories de produits (O01 : Administrateur).
 */
public class Categorie implements Serializable {

    private int idCategorie;
    private String nom;
    private String description;
    private boolean actif = true;

    public Categorie() {
    }

    public int getIdCategorie() { return idCategorie; }
    public void setIdCategorie(int idCategorie) { this.idCategorie = idCategorie; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    public static List<Categorie> lister(boolean actifsSeulement) throws SQLException {
        List<Categorie> liste = new ArrayList<>();
        String sql = "SELECT * FROM categorie " + (actifsSeulement ? "WHERE actif = TRUE " : "") + "ORDER BY nom ASC";
        try (Connection conn = Connexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Categorie c = new Categorie();
                c.setIdCategorie(rs.getInt("id_categorie"));
                c.setNom(rs.getString("nom"));
                c.setDescription(rs.getString("description"));
                c.setActif(rs.getBoolean("actif"));
                liste.add(c);
            }
        }
        return liste;
    }

    public static Categorie trouverParId(int id) throws SQLException {
        try (Connection conn = Connexion.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM categorie WHERE id_categorie = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Categorie c = new Categorie();
                    c.setIdCategorie(rs.getInt("id_categorie"));
                    c.setNom(rs.getString("nom"));
                    c.setDescription(rs.getString("description"));
                    c.setActif(rs.getBoolean("actif"));
                    return c;
                }
            }
        }
        return null;
    }

    public static void creer(Categorie c, Utilisateur admin, String ip) throws SQLException {
        if (c.getNom() == null || c.getNom().isBlank()) {
            throw new IllegalArgumentException("Le nom de la catégorie est obligatoire.");
        }
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);
            int id;
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO categorie (nom, description, actif) VALUES (?, ?, ?) RETURNING id_categorie")) {
                ps.setString(1, c.getNom().trim());
                ps.setString(2, c.getDescription() != null ? c.getDescription().trim() : null);
                ps.setBoolean(3, c.isActif());
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    id = rs.getInt(1);
                }
            }
            JournalAudit.enregistrer(conn, admin, "CREATION_CATEGORIE", "CATEGORIE", id, c.getNom().trim(), null, ip);
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    public static void modifier(Categorie c, Utilisateur admin, String ip) throws SQLException {
        if (c.getNom() == null || c.getNom().isBlank()) {
            throw new IllegalArgumentException("Le nom de la catégorie est obligatoire.");
        }
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE categorie SET nom = ?, description = ?, actif = ? WHERE id_categorie = ?")) {
                ps.setString(1, c.getNom().trim());
                ps.setString(2, c.getDescription() != null ? c.getDescription().trim() : null);
                ps.setBoolean(3, c.isActif());
                ps.setInt(4, c.getIdCategorie());
                ps.executeUpdate();
            }
            JournalAudit.enregistrer(conn, admin, "MODIFICATION_CATEGORIE", "CATEGORIE",
                    c.getIdCategorie(), c.getNom().trim(), "actif=" + c.isActif(), ip);
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }
}

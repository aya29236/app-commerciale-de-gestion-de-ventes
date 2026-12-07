package com.isgt.app.commerciale.beans;

import com.isgt.app.commerciale.utils.Connexion;
import java.io.Serializable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * JavaBean Fournisseur : référentiel fournisseurs (O10, D049).
 */
public class Fournisseur implements Serializable {

    private int idFournisseur;
    private String raisonSociale;
    private String personneContact;
    private String telephone;
    private String email;
    private String adresse;
    private String identifiantFiscal;
    private boolean actif = true;
    private Timestamp dateCreation;

    public Fournisseur() {
    }

    public int getIdFournisseur() { return idFournisseur; }
    public void setIdFournisseur(int idFournisseur) { this.idFournisseur = idFournisseur; }

    public String getRaisonSociale() { return raisonSociale; }
    public void setRaisonSociale(String raisonSociale) { this.raisonSociale = raisonSociale; }

    public String getPersonneContact() { return personneContact; }
    public void setPersonneContact(String personneContact) { this.personneContact = personneContact; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }

    public String getIdentifiantFiscal() { return identifiantFiscal; }
    public void setIdentifiantFiscal(String identifiantFiscal) { this.identifiantFiscal = identifiantFiscal; }

    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    public Timestamp getDateCreation() { return dateCreation; }
    public void setDateCreation(Timestamp dateCreation) { this.dateCreation = dateCreation; }

    private static Fournisseur map(ResultSet rs) throws SQLException {
        Fournisseur f = new Fournisseur();
        f.setIdFournisseur(rs.getInt("id_fournisseur"));
        f.setRaisonSociale(rs.getString("raison_sociale"));
        f.setPersonneContact(rs.getString("personne_contact"));
        f.setTelephone(rs.getString("telephone"));
        f.setEmail(rs.getString("email"));
        f.setAdresse(rs.getString("adresse"));
        f.setIdentifiantFiscal(rs.getString("identifiant_fiscal"));
        f.setActif(rs.getBoolean("actif"));
        f.setDateCreation(rs.getTimestamp("date_creation"));
        return f;
    }

    public static List<Fournisseur> rechercher(String motCle, Boolean actif, int page, int taille) throws SQLException {
        List<Fournisseur> liste = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM fournisseur WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (motCle != null && !motCle.isBlank()) {
            String like = "%" + motCle.trim().toLowerCase() + "%";
            sql.append(" AND (LOWER(raison_sociale) LIKE ? OR LOWER(personne_contact) LIKE ? OR LOWER(identifiant_fiscal) LIKE ?) ");
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (actif != null) {
            sql.append(" AND actif = ? ");
            params.add(actif);
        }
        sql.append(" ORDER BY raison_sociale ASC LIMIT ? OFFSET ?");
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

    public static List<Fournisseur> listerActifs() throws SQLException {
        return rechercher(null, Boolean.TRUE, 1, 500);
    }

    public static int compter(String motCle, Boolean actif) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM fournisseur WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (motCle != null && !motCle.isBlank()) {
            String like = "%" + motCle.trim().toLowerCase() + "%";
            sql.append(" AND (LOWER(raison_sociale) LIKE ? OR LOWER(personne_contact) LIKE ? OR LOWER(identifiant_fiscal) LIKE ?) ");
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (actif != null) {
            sql.append(" AND actif = ? ");
            params.add(actif);
        }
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

    public static Fournisseur trouverParId(int id) throws SQLException {
        try (Connection conn = Connexion.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM fournisseur WHERE id_fournisseur = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public static int creer(Fournisseur f, Utilisateur acteur, String ip) throws SQLException {
        valider(f);
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);
            String sql = "INSERT INTO fournisseur (raison_sociale, personne_contact, telephone, email, adresse, identifiant_fiscal, actif) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING id_fournisseur";
            int id;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, f.getRaisonSociale().trim());
                ps.setString(2, f.getPersonneContact().trim());
                ps.setString(3, f.getTelephone().trim());
                ps.setString(4, f.getEmail().trim().toLowerCase());
                ps.setString(5, f.getAdresse().trim());
                ps.setString(6, f.getIdentifiantFiscal().trim());
                ps.setBoolean(7, f.isActif());
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    id = rs.getInt(1);
                }
            }
            JournalAudit.enregistrer(conn, acteur, "CREATION_FOURNISSEUR", "FOURNISSEUR",
                    id, f.getRaisonSociale().trim(), "IF=" + f.getIdentifiantFiscal().trim(), ip);
            conn.commit();
            return id;
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    public static void modifier(Fournisseur f, Utilisateur acteur, String ip) throws SQLException {
        valider(f);
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);
            String sql = "UPDATE fournisseur SET raison_sociale = ?, personne_contact = ?, telephone = ?, "
                    + "email = ?, adresse = ?, identifiant_fiscal = ?, actif = ? WHERE id_fournisseur = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, f.getRaisonSociale().trim());
                ps.setString(2, f.getPersonneContact().trim());
                ps.setString(3, f.getTelephone().trim());
                ps.setString(4, f.getEmail().trim().toLowerCase());
                ps.setString(5, f.getAdresse().trim());
                ps.setString(6, f.getIdentifiantFiscal().trim());
                ps.setBoolean(7, f.isActif());
                ps.setInt(8, f.getIdFournisseur());
                ps.executeUpdate();
            }
            JournalAudit.enregistrer(conn, acteur, "MODIFICATION_FOURNISSEUR", "FOURNISSEUR",
                    f.getIdFournisseur(), f.getRaisonSociale().trim(), "actif=" + f.isActif(), ip);
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    private static void valider(Fournisseur f) {
        if (f == null || f.getRaisonSociale() == null || f.getRaisonSociale().isBlank()
                || f.getPersonneContact() == null || f.getPersonneContact().isBlank()
                || f.getTelephone() == null || f.getTelephone().isBlank()
                || f.getEmail() == null || f.getEmail().isBlank()
                || f.getAdresse() == null || f.getAdresse().isBlank()
                || f.getIdentifiantFiscal() == null || f.getIdentifiantFiscal().isBlank()) {
            throw new IllegalArgumentException("Tous les champs fournisseur, y compris l'identifiant fiscal (O10), sont obligatoires.");
        }
    }
}

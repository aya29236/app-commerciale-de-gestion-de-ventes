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
 * JavaBean du journal d'audit centralisé (D029, D081, Section 10.3).
 */
public class JournalAudit implements Serializable {

    private int idAudit;
    private Integer idUtilisateur;
    private String acteurEmail;
    private String acteurRole;
    private String action;
    private String typeObjet;
    private Integer idObjet;
    private String referenceObjet;
    private String details;
    private String adresseIp;
    private Timestamp dateEvenement;

    public JournalAudit() {
    }

    public int getIdAudit() { return idAudit; }
    public void setIdAudit(int idAudit) { this.idAudit = idAudit; }

    public Integer getIdUtilisateur() { return idUtilisateur; }
    public void setIdUtilisateur(Integer idUtilisateur) { this.idUtilisateur = idUtilisateur; }

    public String getActeurEmail() { return acteurEmail; }
    public void setActeurEmail(String acteurEmail) { this.acteurEmail = acteurEmail; }

    public String getActeurRole() { return acteurRole; }
    public void setActeurRole(String acteurRole) { this.acteurRole = acteurRole; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getTypeObjet() { return typeObjet; }
    public void setTypeObjet(String typeObjet) { this.typeObjet = typeObjet; }

    public Integer getIdObjet() { return idObjet; }
    public void setIdObjet(Integer idObjet) { this.idObjet = idObjet; }

    public String getReferenceObjet() { return referenceObjet; }
    public void setReferenceObjet(String referenceObjet) { this.referenceObjet = referenceObjet; }

    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }

    public String getAdresseIp() { return adresseIp; }
    public void setAdresseIp(String adresseIp) { this.adresseIp = adresseIp; }

    public Timestamp getDateEvenement() { return dateEvenement; }
    public void setDateEvenement(Timestamp dateEvenement) { this.dateEvenement = dateEvenement; }

    public static void enregistrer(Connection conn, Utilisateur acteur, String action, String typeObjet,
                                   Integer idObjet, String referenceObjet, String details, String ip) throws SQLException {
        String sql = "INSERT INTO journal_audit (id_utilisateur, acteur_email, acteur_role, action, type_objet, "
                + "id_objet, reference_objet, details, adresse_ip) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (acteur != null && acteur.getIdUtilisateur() > 0) {
                ps.setInt(1, acteur.getIdUtilisateur());
                ps.setString(2, acteur.getEmail());
                ps.setString(3, acteur.getRole());
            } else {
                ps.setNull(1, Types.INTEGER);
                ps.setString(2, "SYSTEME");
                ps.setString(3, "SYSTEME");
            }
            ps.setString(4, action);
            ps.setString(5, typeObjet);
            if (idObjet != null) {
                ps.setInt(6, idObjet);
            } else {
                ps.setNull(6, Types.INTEGER);
            }
            ps.setString(7, referenceObjet);
            ps.setString(8, details);
            ps.setString(9, ip);
            ps.executeUpdate();
        }
    }

    public static void enregistrer(Utilisateur acteur, String action, String typeObjet,
                                   Integer idObjet, String referenceObjet, String details, String ip) {
        try (Connection conn = Connexion.getConnection()) {
            enregistrer(conn, acteur, action, typeObjet, idObjet, referenceObjet, details, ip);
        } catch (SQLException ignored) {
            // Ne jamais bloquer une déconnexion ou tentative échouée si l'audit secondaire échoue
        }
    }

    public static List<JournalAudit> rechercher(boolean financierSeulement, String motCle, String typeObjet,
                                                LocalDate dateDebut, LocalDate dateFin, int page, int taillePage) throws SQLException {
        List<JournalAudit> liste = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT id_audit, id_utilisateur, acteur_email, acteur_role, action, type_objet, "
                + "id_objet, reference_objet, details, adresse_ip, date_evenement FROM journal_audit WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        appliquerFiltres(sql, params, financierSeulement, motCle, typeObjet, dateDebut, dateFin);
        sql.append(" ORDER BY date_evenement DESC, id_audit DESC LIMIT ? OFFSET ?");
        params.add(taillePage);
        params.add((Math.max(1, page) - 1) * taillePage);

        try (Connection conn = Connexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    JournalAudit j = new JournalAudit();
                    j.setIdAudit(rs.getInt("id_audit"));
                    int idU = rs.getInt("id_utilisateur");
                    j.setIdUtilisateur(rs.wasNull() ? null : idU);
                    j.setActeurEmail(rs.getString("acteur_email"));
                    j.setActeurRole(rs.getString("acteur_role"));
                    j.setAction(rs.getString("action"));
                    j.setTypeObjet(rs.getString("type_objet"));
                    int idO = rs.getInt("id_objet");
                    j.setIdObjet(rs.wasNull() ? null : idO);
                    j.setReferenceObjet(rs.getString("reference_objet"));
                    j.setDetails(rs.getString("details"));
                    j.setAdresseIp(rs.getString("adresse_ip"));
                    j.setDateEvenement(rs.getTimestamp("date_evenement"));
                    liste.add(j);
                }
            }
        }
        return liste;
    }

    public static int compter(boolean financierSeulement, String motCle, String typeObjet,
                              LocalDate dateDebut, LocalDate dateFin) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM journal_audit WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        appliquerFiltres(sql, params, financierSeulement, motCle, typeObjet, dateDebut, dateFin);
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

    private static void appliquerFiltres(StringBuilder sql, List<Object> params, boolean financierSeulement,
                                         String motCle, String typeObjet, LocalDate dateDebut, LocalDate dateFin) {
        if (financierSeulement) {
            sql.append(" AND type_objet IN ('FACTURE_CLIENT', 'PAIEMENT_CLIENT', 'AFFECTATION_PAIEMENT', "
                    + "'AVOIR_CLIENT', 'REMBOURSEMENT', 'COUPON', 'FACTURE_FOURNISSEUR', 'EXPORT_FINANCIER', 'EXCEPTION_CREDIT') ");
        }
        if (typeObjet != null && !typeObjet.isBlank()) {
            sql.append(" AND type_objet = ? ");
            params.add(typeObjet.trim());
        }
        if (motCle != null && !motCle.isBlank()) {
            String like = "%" + motCle.trim().toLowerCase() + "%";
            sql.append(" AND (LOWER(COALESCE(acteur_email,'')) LIKE ? OR LOWER(action) LIKE ? "
                    + "OR LOWER(COALESCE(reference_objet,'')) LIKE ? OR LOWER(COALESCE(details,'')) LIKE ?) ");
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (dateDebut != null) {
            sql.append(" AND date_evenement >= ? ");
            params.add(Timestamp.valueOf(dateDebut.atStartOfDay()));
        }
        if (dateFin != null) {
            sql.append(" AND date_evenement < ? ");
            params.add(Timestamp.valueOf(dateFin.plusDays(1).atStartOfDay()));
        }
    }
}

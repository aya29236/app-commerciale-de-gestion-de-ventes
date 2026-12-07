package com.isgt.app.commerciale.beans;

import com.isgt.app.commerciale.utils.Connexion;
import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * JavaBean Coupon : gestion des coupons ordinaires et spéciaux (D010, D011, D012, D064, W08).
 * Commercial propose/gère ; Comptable approuve, active ou désactive.
 */
public class Coupon implements Serializable {

    private int idCoupon;
    private String code;
    private String libelle;
    private String typeCoupon = "ORDINAIRE"; // ORDINAIRE, SPECIAL
    private String typeRemise = "POURCENTAGE"; // POURCENTAGE, MONTANT_FIXE
    private BigDecimal valeur = BigDecimal.ZERO;
    private Integer limiteGlobale;
    private int utilisationsActuelles;
    private Date dateExpiration;
    private String statut = "EN_ATTENTE_APPROBATION";
    private int idCreateur;
    private String createurEmail;
    private Integer idApprobateur;
    private String approbateurEmail;
    private String motif;
    private Timestamp dateCreation;

    public Coupon() {
    }

    public int getIdCoupon() { return idCoupon; }
    public void setIdCoupon(int idCoupon) { this.idCoupon = idCoupon; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getLibelle() { return libelle; }
    public void setLibelle(String libelle) { this.libelle = libelle; }

    public String getTypeCoupon() { return typeCoupon; }
    public void setTypeCoupon(String typeCoupon) { this.typeCoupon = typeCoupon; }

    public String getTypeRemise() { return typeRemise; }
    public void setTypeRemise(String typeRemise) { this.typeRemise = typeRemise; }

    public BigDecimal getValeur() { return valeur; }
    public void setValeur(BigDecimal valeur) { this.valeur = valeur; }

    public Integer getLimiteGlobale() { return limiteGlobale; }
    public void setLimiteGlobale(Integer limiteGlobale) { this.limiteGlobale = limiteGlobale; }

    public int getUtilisationsActuelles() { return utilisationsActuelles; }
    public void setUtilisationsActuelles(int utilisationsActuelles) { this.utilisationsActuelles = utilisationsActuelles; }

    public Date getDateExpiration() { return dateExpiration; }
    public void setDateExpiration(Date dateExpiration) { this.dateExpiration = dateExpiration; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public int getIdCreateur() { return idCreateur; }
    public void setIdCreateur(int idCreateur) { this.idCreateur = idCreateur; }

    public String getCreateurEmail() { return createurEmail; }
    public void setCreateurEmail(String createurEmail) { this.createurEmail = createurEmail; }

    public Integer getIdApprobateur() { return idApprobateur; }
    public void setIdApprobateur(Integer idApprobateur) { this.idApprobateur = idApprobateur; }

    public String getApprobateurEmail() { return approbateurEmail; }
    public void setApprobateurEmail(String approbateurEmail) { this.approbateurEmail = approbateurEmail; }

    public String getMotif() { return motif; }
    public void setMotif(String motif) { this.motif = motif; }

    public Timestamp getDateCreation() { return dateCreation; }
    public void setDateCreation(Timestamp dateCreation) { this.dateCreation = dateCreation; }

    private static Coupon map(ResultSet rs) throws SQLException {
        Coupon c = new Coupon();
        c.setIdCoupon(rs.getInt("id_coupon"));
        c.setCode(rs.getString("code"));
        c.setLibelle(rs.getString("libelle"));
        c.setTypeCoupon(rs.getString("type_coupon"));
        c.setTypeRemise(rs.getString("type_remise"));
        c.setValeur(rs.getBigDecimal("valeur"));
        int lim = rs.getInt("limite_globale");
        c.setLimiteGlobale(rs.wasNull() ? null : lim);
        c.setUtilisationsActuelles(rs.getInt("utilisations_actuelles"));
        c.setDateExpiration(rs.getDate("date_expiration"));
        c.setStatut(rs.getString("statut"));
        c.setIdCreateur(rs.getInt("id_createur"));
        c.setCreateurEmail(rs.getString("createur_email"));
        int app = rs.getInt("id_approbateur");
        c.setIdApprobateur(rs.wasNull() ? null : app);
        c.setApprobateurEmail(rs.getString("approbateur_email"));
        c.setMotif(rs.getString("motif"));
        c.setDateCreation(rs.getTimestamp("date_creation"));
        return c;
    }

    public static List<Coupon> lister(String statut) throws SQLException {
        List<Coupon> liste = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT c.*, u1.email AS createur_email, u2.email AS approbateur_email "
                + "FROM coupon c "
                + "JOIN utilisateur u1 ON u1.id_utilisateur = c.id_createur "
                + "LEFT JOIN utilisateur u2 ON u2.id_utilisateur = c.id_approbateur WHERE 1=1 ");
        if (statut != null && !statut.isBlank()) {
            sql.append(" AND c.statut = ? ");
        }
        sql.append(" ORDER BY c.date_creation DESC, c.id_coupon DESC");
        try (Connection conn = Connexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (statut != null && !statut.isBlank()) {
                ps.setString(1, statut.trim());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(map(rs));
                }
            }
        }
        return liste;
    }

    public static List<Coupon> listerActifsEligibles() throws SQLException {
        List<Coupon> liste = new ArrayList<>();
        String sql = "SELECT c.*, u1.email AS createur_email, u2.email AS approbateur_email "
                + "FROM coupon c "
                + "JOIN utilisateur u1 ON u1.id_utilisateur = c.id_createur "
                + "LEFT JOIN utilisateur u2 ON u2.id_utilisateur = c.id_approbateur "
                + "WHERE c.statut = 'ACTIF' AND (c.date_expiration IS NULL OR c.date_expiration >= CURRENT_DATE) "
                + "AND (c.limite_globale IS NULL OR c.utilisations_actuelles < c.limite_globale) "
                + "ORDER BY c.code ASC";
        try (Connection conn = Connexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(map(rs));
            }
        }
        return liste;
    }

    public static Coupon trouverParId(int id) throws SQLException {
        try (Connection conn = Connexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT c.*, u1.email AS createur_email, u2.email AS approbateur_email FROM coupon c "
                     + "JOIN utilisateur u1 ON u1.id_utilisateur = c.id_createur "
                     + "LEFT JOIN utilisateur u2 ON u2.id_utilisateur = c.id_approbateur WHERE c.id_coupon = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public static int proposer(Coupon c, Utilisateur commercial, String ip) throws SQLException {
        if (c.getCode() == null || c.getCode().isBlank() || c.getLibelle() == null || c.getLibelle().isBlank()) {
            throw new IllegalArgumentException("Code et libellé du coupon obligatoires.");
        }
        if (c.getValeur() == null || c.getValeur().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("La valeur du coupon doit être strictement positive.");
        }
        if ("POURCENTAGE".equals(c.getTypeRemise()) && c.getValeur().compareTo(new BigDecimal("100")) > 0) {
            throw new IllegalArgumentException("Un coupon en pourcentage ne peut pas dépasser 100%.");
        }
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);
            String sql = "INSERT INTO coupon (code, libelle, type_coupon, type_remise, valeur, limite_globale, "
                    + "date_expiration, statut, id_createur, motif) VALUES (?, ?, ?, ?, ?, ?, ?, 'EN_ATTENTE_APPROBATION', ?, ?) "
                    + "RETURNING id_coupon";
            int id;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, c.getCode().trim().toUpperCase());
                ps.setString(2, c.getLibelle().trim());
                ps.setString(3, c.getTypeCoupon());
                ps.setString(4, c.getTypeRemise());
                ps.setBigDecimal(5, c.getValeur());
                if (c.getLimiteGlobale() != null && c.getLimiteGlobale() > 0) {
                    ps.setInt(6, c.getLimiteGlobale());
                } else {
                    ps.setNull(6, java.sql.Types.INTEGER);
                }
                if (c.getDateExpiration() != null) {
                    ps.setDate(7, c.getDateExpiration());
                } else {
                    ps.setNull(7, java.sql.Types.DATE);
                }
                ps.setInt(8, commercial.getIdUtilisateur());
                ps.setString(9, c.getMotif());
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    id = rs.getInt(1);
                }
            }
            JournalAudit.enregistrer(conn, commercial, "PROPOSITION_COUPON", "COUPON", id,
                    c.getCode().trim().toUpperCase(), c.getTypeCoupon() + " " + c.getTypeRemise() + "=" + c.getValeur(), ip);
            conn.commit();
            return id;
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    public static void changerStatut(int idCoupon, String nouveauStatut, String motif,
                                     Utilisateur comptable, String ip) throws SQLException {
        if (!Utilisateur.ROLE_COMPTABLE.equals(comptable.getRole())
                && !Utilisateur.ROLE_ADMINISTRATEUR.equals(comptable.getRole())) {
            throw new SecurityException("Seul le Comptable (ou Administrateur) peut approuver/activer/désactiver un coupon.");
        }
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);
            String code;
            String ancienStatut;
            try (PreparedStatement psSel = conn.prepareStatement(
                    "SELECT code, statut FROM coupon WHERE id_coupon = ? FOR UPDATE")) {
                psSel.setInt(1, idCoupon);
                try (ResultSet rs = psSel.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Coupon introuvable.");
                    }
                    code = rs.getString("code");
                    ancienStatut = rs.getString("statut");
                }
            }

            if ("ACTIF".equals(nouveauStatut) && !("APPROUVE".equals(ancienStatut) || "INACTIF".equals(ancienStatut) || "EN_ATTENTE_APPROBATION".equals(ancienStatut))) {
                throw new IllegalStateException("Ce coupon ne peut pas être activé depuis l'état " + ancienStatut + ".");
            }

            try (PreparedStatement psUp = conn.prepareStatement(
                    "UPDATE coupon SET statut = ?, id_approbateur = ?, motif = COALESCE(?, motif) WHERE id_coupon = ?")) {
                psUp.setString(1, nouveauStatut);
                psUp.setInt(2, comptable.getIdUtilisateur());
                psUp.setString(3, motif != null && !motif.isBlank() ? motif.trim() : null);
                psUp.setInt(4, idCoupon);
                psUp.executeUpdate();
            }

            JournalAudit.enregistrer(conn, comptable, "STATUT_COUPON_" + nouveauStatut, "COUPON", idCoupon,
                    code, ancienStatut + " -> " + nouveauStatut + (motif != null ? " : " + motif : ""), ip);
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    public static void verifierEligibilite(Connection conn, Coupon c, int idClient) throws SQLException {
        if (!"ACTIF".equals(c.getStatut())) {
            throw new IllegalStateException("Le coupon " + c.getCode() + " n'est pas actif (statut : " + c.getStatut() + ").");
        }
        if (c.getDateExpiration() != null && c.getDateExpiration().toLocalDate().isBefore(LocalDate.now())) {
            throw new IllegalStateException("Le coupon " + c.getCode() + " est expiré.");
        }
        if (c.getLimiteGlobale() != null && c.getUtilisationsActuelles() >= c.getLimiteGlobale()) {
            throw new IllegalStateException("Le coupon " + c.getCode() + " a atteint sa limite globale d'utilisation.");
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT 1 FROM utilisation_coupon WHERE id_coupon = ? AND id_client = ?")) {
            ps.setInt(1, c.getIdCoupon());
            ps.setInt(2, idClient);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    throw new IllegalStateException("Le coupon " + c.getCode() + " a déjà été utilisé par ce client (D011).");
                }
            }
        }
    }
}

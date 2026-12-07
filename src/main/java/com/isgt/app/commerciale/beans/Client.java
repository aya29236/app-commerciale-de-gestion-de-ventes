package com.isgt.app.commerciale.beans;

import com.isgt.app.commerciale.utils.Connexion;
import com.isgt.app.commerciale.utils.TvaCalculUtil;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * JavaBean Client : gestion des fiches clients (O10) et calcul détaillé de l'exposition de crédit (O08, Section 9.3).
 */
public class Client implements Serializable {

    public static final String TYPE_PARTICULIER = "PARTICULIER";
    public static final String TYPE_PROFESSIONNEL = "PROFESSIONNEL";

    private int idClient;
    private String typeClient = TYPE_PROFESSIONNEL;
    private String raisonSociale;
    private String adresse;
    private String telephone;
    private String email;
    private String identifiantFiscal;
    private BigDecimal plafondCredit = BigDecimal.ZERO;
    private boolean actif = true;
    private Timestamp dateCreation;

    public Client() {
    }

    public int getIdClient() { return idClient; }
    public void setIdClient(int idClient) { this.idClient = idClient; }

    public String getTypeClient() { return typeClient; }
    public void setTypeClient(String typeClient) { this.typeClient = typeClient; }

    public String getRaisonSociale() { return raisonSociale; }
    public void setRaisonSociale(String raisonSociale) { this.raisonSociale = raisonSociale; }

    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getIdentifiantFiscal() { return identifiantFiscal; }
    public void setIdentifiantFiscal(String identifiantFiscal) { this.identifiantFiscal = identifiantFiscal; }

    public BigDecimal getPlafondCredit() { return plafondCredit; }
    public void setPlafondCredit(BigDecimal plafondCredit) { this.plafondCredit = plafondCredit; }

    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    public Timestamp getDateCreation() { return dateCreation; }
    public void setDateCreation(Timestamp dateCreation) { this.dateCreation = dateCreation; }

    public static class ExpositionCredit implements Serializable {
        private BigDecimal valeurLivreeNonFacturee = BigDecimal.ZERO.setScale(3, RoundingMode.HALF_UP);
        private BigDecimal valeurResteALivrer = BigDecimal.ZERO.setScale(3, RoundingMode.HALF_UP);
        private BigDecimal soldesFacturesImpayees = BigDecimal.ZERO.setScale(3, RoundingMode.HALF_UP);
        private BigDecimal avoirsExcedents = BigDecimal.ZERO.setScale(3, RoundingMode.HALF_UP);
        private BigDecimal paiementsNonAffectes = BigDecimal.ZERO.setScale(3, RoundingMode.HALF_UP);
        private BigDecimal expositionNette = BigDecimal.ZERO.setScale(3, RoundingMode.HALF_UP);
        private BigDecimal plafondCredit = BigDecimal.ZERO.setScale(3, RoundingMode.HALF_UP);

        public BigDecimal getValeurLivreeNonFacturee() { return valeurLivreeNonFacturee; }
        public BigDecimal getValeurResteALivrer() { return valeurResteALivrer; }
        public BigDecimal getSoldesFacturesImpayees() { return soldesFacturesImpayees; }
        public BigDecimal getAvoirsExcedents() { return avoirsExcedents; }
        public BigDecimal getPaiementsNonAffectes() { return paiementsNonAffectes; }
        public BigDecimal getExpositionNette() { return expositionNette; }
        public BigDecimal getPlafondCredit() { return plafondCredit; }

        public boolean isDepassement(BigDecimal montantSupplementaire) {
            BigDecimal totalProjete = expositionNette.add(TvaCalculUtil.safe(montantSupplementaire));
            return totalProjete.compareTo(plafondCredit) > 0;
        }
    }

    private static Client map(ResultSet rs) throws SQLException {
        Client c = new Client();
        c.setIdClient(rs.getInt("id_client"));
        c.setTypeClient(rs.getString("type_client"));
        c.setRaisonSociale(rs.getString("raison_sociale"));
        c.setAdresse(rs.getString("adresse"));
        c.setTelephone(rs.getString("telephone"));
        c.setEmail(rs.getString("email"));
        c.setIdentifiantFiscal(rs.getString("identifiant_fiscal"));
        c.setPlafondCredit(rs.getBigDecimal("plafond_credit"));
        c.setActif(rs.getBoolean("actif"));
        c.setDateCreation(rs.getTimestamp("date_creation"));
        return c;
    }

    public static List<Client> rechercher(String motCle, String typeClient, Boolean actif, int page, int taille) throws SQLException {
        List<Client> liste = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM client WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        appliquerFiltres(sql, params, motCle, typeClient, actif);
        sql.append(" ORDER BY raison_sociale ASC, id_client ASC LIMIT ? OFFSET ?");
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

    public static int compter(String motCle, String typeClient, Boolean actif) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM client WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        appliquerFiltres(sql, params, motCle, typeClient, actif);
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

    public static List<Client> listerActifs() throws SQLException {
        return rechercher(null, null, Boolean.TRUE, 1, 500);
    }

    private static void appliquerFiltres(StringBuilder sql, List<Object> params, String motCle, String typeClient, Boolean actif) {
        if (motCle != null && !motCle.isBlank()) {
            String like = "%" + motCle.trim().toLowerCase() + "%";
            sql.append(" AND (LOWER(raison_sociale) LIKE ? OR LOWER(email) LIKE ? OR LOWER(telephone) LIKE ? "
                    + "OR LOWER(COALESCE(identifiant_fiscal,'')) LIKE ?) ");
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (typeClient != null && !typeClient.isBlank()) {
            sql.append(" AND type_client = ? ");
            params.add(typeClient.trim());
        }
        if (actif != null) {
            sql.append(" AND actif = ? ");
            params.add(actif);
        }
    }

    public static Client trouverParId(int id) throws SQLException {
        try (Connection conn = Connexion.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM client WHERE id_client = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public static int creer(Client c, Utilisateur acteur, String ip) throws SQLException {
        valider(c);
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);
            String sql = "INSERT INTO client (type_client, raison_sociale, adresse, telephone, email, identifiant_fiscal, plafond_credit, actif) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?) RETURNING id_client";
            int id;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, c.getTypeClient());
                ps.setString(2, c.getRaisonSociale().trim());
                ps.setString(3, c.getAdresse().trim());
                ps.setString(4, c.getTelephone().trim());
                ps.setString(5, c.getEmail().trim().toLowerCase());
                ps.setString(6, c.getIdentifiantFiscal() != null ? c.getIdentifiantFiscal().trim() : null);
                ps.setBigDecimal(7, TvaCalculUtil.safe(c.getPlafondCredit()).setScale(3, RoundingMode.HALF_UP));
                ps.setBoolean(8, c.isActif());
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    id = rs.getInt(1);
                }
            }
            JournalAudit.enregistrer(conn, acteur, "CREATION_CLIENT", "CLIENT", id,
                    c.getRaisonSociale().trim(), "Type=" + c.getTypeClient() + ", Plafond=" + c.getPlafondCredit(), ip);
            conn.commit();
            return id;
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    public static void modifier(Client c, Utilisateur acteur, String ip) throws SQLException {
        valider(c);
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);
            String sql = "UPDATE client SET type_client = ?, raison_sociale = ?, adresse = ?, telephone = ?, "
                    + "email = ?, identifiant_fiscal = ?, plafond_credit = ?, actif = ? WHERE id_client = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, c.getTypeClient());
                ps.setString(2, c.getRaisonSociale().trim());
                ps.setString(3, c.getAdresse().trim());
                ps.setString(4, c.getTelephone().trim());
                ps.setString(5, c.getEmail().trim().toLowerCase());
                ps.setString(6, c.getIdentifiantFiscal() != null ? c.getIdentifiantFiscal().trim() : null);
                ps.setBigDecimal(7, TvaCalculUtil.safe(c.getPlafondCredit()).setScale(3, RoundingMode.HALF_UP));
                ps.setBoolean(8, c.isActif());
                ps.setInt(9, c.getIdClient());
                if (ps.executeUpdate() == 0) {
                    throw new IllegalArgumentException("Client introuvable.");
                }
            }
            JournalAudit.enregistrer(conn, acteur, "MODIFICATION_CLIENT", "CLIENT", c.getIdClient(),
                    c.getRaisonSociale().trim(), "Plafond=" + c.getPlafondCredit() + ", Actif=" + c.isActif(), ip);
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    public static void toggleActif(int idClient, Utilisateur acteur, String ip) throws SQLException {
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);
            String nom;
            boolean actif;
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE client SET actif = NOT actif WHERE id_client = ? RETURNING raison_sociale, actif")) {
                ps.setInt(1, idClient);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Client introuvable.");
                    }
                    nom = rs.getString("raison_sociale");
                    actif = rs.getBoolean("actif");
                }
            }
            JournalAudit.enregistrer(conn, acteur, actif ? "REACTIVATION_CLIENT" : "DESACTIVATION_CLIENT",
                    "CLIENT", idClient, nom, "actif=" + actif, ip);
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    /**
     * Calcul exact de l'exposition de crédit client selon O08 et Section 9.3, sans double comptage.
     */
    public static ExpositionCredit calculerExposition(Connection conn, int idClient) throws SQLException {
        ExpositionCredit exp = new ExpositionCredit();

        try (PreparedStatement psPlaf = conn.prepareStatement("SELECT plafond_credit FROM client WHERE id_client = ?")) {
            psPlaf.setInt(1, idClient);
            try (ResultSet rs = psPlaf.executeQuery()) {
                if (rs.next()) {
                    exp.plafondCredit = TvaCalculUtil.safe(rs.getBigDecimal(1)).setScale(3, RoundingMode.HALF_UP);
                }
            }
        }

        // 1) Valeur livrée non encore facturée (BL CONFIRME sans facture EMISE)
        String sqlLivNonFact = "SELECT COALESCE(SUM( "
                + "  ROUND(((lbl.quantite_livree * lbl.prix_unitaire_ht) "
                + "    - (lc.remise_allouee_ht * lbl.quantite_livree / NULLIF(lc.quantite_commandee, 0))) "
                + "    * (1 + lbl.taux_tva / 100.0), 3) "
                + "), 0) + COALESCE((SELECT SUM(ROUND(bl2.frais_livraison_ht * (1 + bl2.taux_tva_livraison / 100.0), 3)) "
                + "  FROM bon_livraison bl2 WHERE bl2.id_client = ? AND bl2.statut = 'CONFIRME' "
                + "  AND NOT EXISTS (SELECT 1 FROM facture_client f2 WHERE f2.id_bl = bl2.id_bl AND f2.statut_document = 'EMISE')), 0) "
                + "FROM ligne_bon_livraison lbl "
                + "JOIN bon_livraison bl ON bl.id_bl = lbl.id_bl "
                + "JOIN ligne_commande lc ON lc.id_ligne_commande = lbl.id_ligne_commande "
                + "WHERE bl.id_client = ? AND bl.statut = 'CONFIRME' "
                + "AND NOT EXISTS (SELECT 1 FROM facture_client f WHERE f.id_bl = bl.id_bl AND f.statut_document = 'EMISE')";
        try (PreparedStatement ps = conn.prepareStatement(sqlLivNonFact)) {
            ps.setInt(1, idClient);
            ps.setInt(2, idClient);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    exp.valeurLivreeNonFacturee = TvaCalculUtil.safe(rs.getBigDecimal(1)).setScale(3, RoundingMode.HALF_UP);
                }
            }
        }

        // 2) Valeur restant à livrer sur commandes validées / en cours de livraison (hors quantités en BL brouillon/confirmé)
        String sqlResteLiv = "SELECT COALESCE(SUM( "
                + "  ROUND((((lc.quantite_commandee - lc.quantite_livree - lc.quantite_annulee) * lc.prix_unitaire_ht) "
                + "    - (lc.remise_allouee_ht * (lc.quantite_commandee - lc.quantite_livree - lc.quantite_annulee) / NULLIF(lc.quantite_commandee, 0))) "
                + "    * (1 + lc.taux_tva / 100.0), 3) "
                + "), 0) "
                + "FROM ligne_commande lc "
                + "JOIN commande c ON c.id_commande = lc.id_commande "
                + "WHERE c.id_client = ? AND c.statut IN ('VALIDEE', 'EN_COURS_LIVRAISON') "
                + "AND (lc.quantite_commandee - lc.quantite_livree - lc.quantite_annulee) > 0";
        try (PreparedStatement ps = conn.prepareStatement(sqlResteLiv)) {
            ps.setInt(1, idClient);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    exp.valeurResteALivrer = TvaCalculUtil.safe(rs.getBigDecimal(1)).setScale(3, RoundingMode.HALF_UP);
                }
            }
        }

        // 3) Soldes impayés des factures émises
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT COALESCE(SUM(solde_restant), 0) FROM facture_client WHERE id_client = ? AND statut_document = 'EMISE'")) {
            ps.setInt(1, idClient);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    exp.soldesFacturesImpayees = TvaCalculUtil.safe(rs.getBigDecimal(1)).setScale(3, RoundingMode.HALF_UP);
                }
            }
        }

        // 4) Excédents d'avoirs émis non encore remboursés (les avoirs déjà appliqués réduisent déjà solde_restant)
        String sqlAvoirsExc = "SELECT COALESCE(SUM(a.montant_excedent_remboursable), 0) "
                + "- COALESCE((SELECT SUM(r.montant) FROM remboursement r WHERE r.id_client = ? AND r.statut = 'EXECUTE'), 0) "
                + "FROM avoir_client a WHERE a.id_client = ? AND a.statut = 'EMIS'";
        try (PreparedStatement ps = conn.prepareStatement(sqlAvoirsExc)) {
            ps.setInt(1, idClient);
            ps.setInt(2, idClient);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    exp.avoirsExcedents = TvaCalculUtil.safe(rs.getBigDecimal(1)).max(BigDecimal.ZERO).setScale(3, RoundingMode.HALF_UP);
                }
            }
        }

        // 5) Paiements clients non affectés (D082)
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT COALESCE(SUM(montant_non_affecte), 0) FROM paiement_client WHERE id_client = ? AND statut = 'ENREGISTRE'")) {
            ps.setInt(1, idClient);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    exp.paiementsNonAffectes = TvaCalculUtil.safe(rs.getBigDecimal(1)).setScale(3, RoundingMode.HALF_UP);
                }
            }
        }

        exp.expositionNette = exp.valeurLivreeNonFacturee
                .add(exp.valeurResteALivrer)
                .add(exp.soldesFacturesImpayees)
                .subtract(exp.avoirsExcedents)
                .subtract(exp.paiementsNonAffectes)
                .setScale(3, RoundingMode.HALF_UP);
        return exp;
    }

    public static ExpositionCredit calculerExposition(int idClient) throws SQLException {
        try (Connection conn = Connexion.getConnection()) {
            return calculerExposition(conn, idClient);
        }
    }

    private static void valider(Client c) {
        if (c == null || c.getRaisonSociale() == null || c.getRaisonSociale().isBlank()
                || c.getAdresse() == null || c.getAdresse().isBlank()
                || c.getTelephone() == null || c.getTelephone().isBlank()
                || c.getEmail() == null || c.getEmail().isBlank()) {
            throw new IllegalArgumentException("Raison sociale/nom, adresse, téléphone et email sont obligatoires.");
        }
        if (!TYPE_PARTICULIER.equals(c.getTypeClient()) && !TYPE_PROFESSIONNEL.equals(c.getTypeClient())) {
            throw new IllegalArgumentException("Type client invalide.");
        }
        if (TYPE_PROFESSIONNEL.equals(c.getTypeClient())
                && (c.getIdentifiantFiscal() == null || c.getIdentifiantFiscal().isBlank())) {
            throw new IllegalArgumentException("L'identifiant fiscal est obligatoire pour un client professionnel (O10).");
        }
        if (c.getPlafondCredit() != null && c.getPlafondCredit().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Le plafond de crédit ne peut pas être négatif.");
        }
    }
}

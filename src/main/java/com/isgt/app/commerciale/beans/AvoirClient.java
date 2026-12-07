package com.isgt.app.commerciale.beans;

import com.isgt.app.commerciale.utils.Connexion;
import com.isgt.app.commerciale.utils.NumeroUtil;
import com.isgt.app.commerciale.utils.TvaCalculUtil;
import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * JavaBean AvoirClient : avoirs liés à une facture d'origine (D046, D069, O02).
 * Comptable crée et émet ; Administrateur seul annule un avoir émis (O02).
 */
public class AvoirClient implements Serializable {

    public static final String STATUT_BROUILLON = "BROUILLON";
    public static final String STATUT_EMIS = "EMIS";
    public static final String STATUT_ANNULE = "ANNULE";

    private int idAvoir;
    private String numero;
    private Date dateAvoir;
    private int idFacture;
    private String factureNumero;
    private Integer idRetour;
    private String retourNumero;
    private int idClient;
    private String clientNom;
    private BigDecimal montantHt = BigDecimal.ZERO;
    private BigDecimal montantTva = BigDecimal.ZERO;
    private BigDecimal montantTtc = BigDecimal.ZERO;
    private BigDecimal montantAppliqueFacture = BigDecimal.ZERO;
    private BigDecimal montantExcedentRemboursable = BigDecimal.ZERO;
    private String statut = STATUT_BROUILLON;
    private String motif;
    private String motifAnnulation;
    private int idComptable;
    private String comptableEmail;
    private Timestamp dateEmission;
    private Timestamp dateAnnulation;

    public AvoirClient() {
    }

    public int getIdAvoir() { return idAvoir; }
    public void setIdAvoir(int idAvoir) { this.idAvoir = idAvoir; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public Date getDateAvoir() { return dateAvoir; }
    public void setDateAvoir(Date dateAvoir) { this.dateAvoir = dateAvoir; }
    public int getIdFacture() { return idFacture; }
    public void setIdFacture(int idFacture) { this.idFacture = idFacture; }
    public String getFactureNumero() { return factureNumero; }
    public void setFactureNumero(String factureNumero) { this.factureNumero = factureNumero; }
    public Integer getIdRetour() { return idRetour; }
    public void setIdRetour(Integer idRetour) { this.idRetour = idRetour; }
    public String getRetourNumero() { return retourNumero; }
    public void setRetourNumero(String retourNumero) { this.retourNumero = retourNumero; }
    public int getIdClient() { return idClient; }
    public void setIdClient(int idClient) { this.idClient = idClient; }
    public String getClientNom() { return clientNom; }
    public void setClientNom(String clientNom) { this.clientNom = clientNom; }
    public BigDecimal getMontantHt() { return montantHt; }
    public void setMontantHt(BigDecimal montantHt) { this.montantHt = montantHt; }
    public BigDecimal getMontantTva() { return montantTva; }
    public void setMontantTva(BigDecimal montantTva) { this.montantTva = montantTva; }
    public BigDecimal getMontantTtc() { return montantTtc; }
    public void setMontantTtc(BigDecimal montantTtc) { this.montantTtc = montantTtc; }
    public BigDecimal getMontantAppliqueFacture() { return montantAppliqueFacture; }
    public void setMontantAppliqueFacture(BigDecimal montantAppliqueFacture) { this.montantAppliqueFacture = montantAppliqueFacture; }
    public BigDecimal getMontantExcedentRemboursable() { return montantExcedentRemboursable; }
    public void setMontantExcedentRemboursable(BigDecimal montantExcedentRemboursable) { this.montantExcedentRemboursable = montantExcedentRemboursable; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public String getMotif() { return motif; }
    public void setMotif(String motif) { this.motif = motif; }
    public String getMotifAnnulation() { return motifAnnulation; }
    public void setMotifAnnulation(String motifAnnulation) { this.motifAnnulation = motifAnnulation; }
    public int getIdComptable() { return idComptable; }
    public void setIdComptable(int idComptable) { this.idComptable = idComptable; }
    public String getComptableEmail() { return comptableEmail; }
    public void setComptableEmail(String comptableEmail) { this.comptableEmail = comptableEmail; }
    public Timestamp getDateEmission() { return dateEmission; }
    public void setDateEmission(Timestamp dateEmission) { this.dateEmission = dateEmission; }
    public Timestamp getDateAnnulation() { return dateAnnulation; }
    public void setDateAnnulation(Timestamp dateAnnulation) { this.dateAnnulation = dateAnnulation; }

    private static AvoirClient map(ResultSet rs) throws SQLException {
        AvoirClient a = new AvoirClient();
        a.setIdAvoir(rs.getInt("id_avoir"));
        a.setNumero(rs.getString("numero"));
        a.setDateAvoir(rs.getDate("date_avoir"));
        a.setIdFacture(rs.getInt("id_facture"));
        a.setFactureNumero(rs.getString("fac_num"));
        int idRet = rs.getInt("id_retour");
        a.setIdRetour(rs.wasNull() ? null : idRet);
        a.setRetourNumero(rs.getString("ret_num"));
        a.setIdClient(rs.getInt("id_client"));
        a.setClientNom(rs.getString("cl_nom"));
        a.setMontantHt(rs.getBigDecimal("montant_ht"));
        a.setMontantTva(rs.getBigDecimal("montant_tva"));
        a.setMontantTtc(rs.getBigDecimal("montant_ttc"));
        a.setMontantAppliqueFacture(rs.getBigDecimal("montant_applique_facture"));
        a.setMontantExcedentRemboursable(rs.getBigDecimal("excedent_restant"));
        a.setStatut(rs.getString("statut"));
        a.setMotif(rs.getString("motif"));
        a.setMotifAnnulation(rs.getString("motif_annulation"));
        a.setIdComptable(rs.getInt("id_comptable"));
        a.setComptableEmail(rs.getString("comp_email"));
        a.setDateEmission(rs.getTimestamp("date_emission"));
        a.setDateAnnulation(rs.getTimestamp("date_annulation"));
        return a;
    }

    private static final String BASE_SELECT =
            "SELECT a.*, f.numero AS fac_num, br.numero AS ret_num, cl.raison_sociale AS cl_nom, u.email AS comp_email, "
            + "GREATEST(a.montant_excedent_remboursable - COALESCE(("
            + "SELECT SUM(r.montant) FROM remboursement r WHERE r.id_avoir = a.id_avoir "
            + "AND r.statut IN ('EN_ATTENTE_APPROBATION', 'APPROUVE', 'EXECUTE')), 0), 0) AS excedent_restant "
            + "FROM avoir_client a "
            + "JOIN facture_client f ON f.id_facture = a.id_facture "
            + "LEFT JOIN bon_retour br ON br.id_retour = a.id_retour "
            + "JOIN client cl ON cl.id_client = a.id_client "
            + "JOIN utilisateur u ON u.id_utilisateur = a.id_comptable ";

    public static List<AvoirClient> lister(Integer idClient, String statut) throws SQLException {
        List<AvoirClient> liste = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT + " WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (idClient != null && idClient > 0) {
            sql.append(" AND a.id_client = ? ");
            params.add(idClient);
        }
        if (statut != null && !statut.isBlank()) {
            sql.append(" AND a.statut = ? ");
            params.add(statut.trim());
        }
        sql.append(" ORDER BY a.date_avoir DESC, a.id_avoir DESC");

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

    public static List<AvoirClient> listerParFacture(int idFacture) throws SQLException {
        List<AvoirClient> liste = new ArrayList<>();
        String sql = BASE_SELECT + " WHERE a.id_facture = ? ORDER BY a.date_avoir DESC, a.id_avoir DESC";
        try (Connection conn = Connexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idFacture);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(map(rs));
                }
            }
        }
        return liste;
    }

    /**
     * Crée (et émet optionnellement) un avoir client lié à la facture d'origine, avec contrôle anti-double crédit (D046, D069).
     * lignesInput: [id_ligne_facture, quantite_creditee, id_ligne_retour (0 si aucun)]
     */
    public static int creer(int idFacture, Integer idRetour, Date dateAvoir, String motif,
                            List<int[]> lignesInput, boolean emettreDirectement,
                            Utilisateur comptable, String ip) throws SQLException {
        if (!Utilisateur.ROLE_COMPTABLE.equals(comptable.getRole())) {
            throw new SecurityException("Seul le Comptable peut créer et émettre un avoir client (O02).");
        }
        if (motif == null || motif.isBlank()) {
            throw new IllegalArgumentException("Le motif de l'avoir est obligatoire.");
        }
        if (lignesInput == null || lignesInput.isEmpty()) {
            throw new IllegalArgumentException("Au moins une ligne à créditer est requise.");
        }

        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);

            int idClient;
            String facStatut;
            try (PreparedStatement psF = conn.prepareStatement(
                    "SELECT id_client, statut_document FROM facture_client WHERE id_facture = ? FOR UPDATE")) {
                psF.setInt(1, idFacture);
                try (ResultSet rs = psF.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Facture introuvable.");
                    }
                    idClient = rs.getInt("id_client");
                    facStatut = rs.getString("statut_document");
                }
            }
            if (!FactureClient.STATUT_DOC_EMISE.equals(facStatut)) {
                throw new IllegalStateException("Impossible d'émettre un avoir sur une facture annulée.");
            }

            if (idRetour != null && idRetour > 0) {
                try (PreparedStatement psR = conn.prepareStatement(
                        "SELECT statut FROM bon_retour WHERE id_retour = ?")) {
                    psR.setInt(1, idRetour);
                    try (ResultSet rs = psR.executeQuery()) {
                        if (!rs.next() || !BonRetour.STATUT_VALIDE.equals(rs.getString("statut"))) {
                            throw new IllegalStateException("Le bon de retour associé doit être validé.");
                        }
                    }
                }
            }

            Map<BigDecimal, BigDecimal> basesParTaux = new LinkedHashMap<>();
            BigDecimal totalHt = BigDecimal.ZERO;
            List<Object[]> lignesPrets = new ArrayList<>();

            for (int[] li : lignesInput) {
                int idLf = li[0];
                int qte = li[1];
                int idLr = li.length > 2 ? li[2] : 0;
                if (qte <= 0) {
                    continue;
                }

                int idProduit;
                int qFacturee;
                BigDecimal prixNetUnit;
                BigDecimal tauxTva;
                int dejaCreditee;
                try (PreparedStatement psLf = conn.prepareStatement(
                        "SELECT lf.id_produit, lf.quantite_facturee, lf.montant_ht, lf.taux_tva, "
                        + "COALESCE((SELECT SUM(la.quantite_creditee) FROM ligne_avoir la "
                        + "  JOIN avoir_client ac ON ac.id_avoir = la.id_avoir "
                        + "  WHERE la.id_ligne_facture = lf.id_ligne_facture AND ac.statut IN ('BROUILLON', 'EMIS')), 0) AS deja "
                        + "FROM ligne_facture lf WHERE lf.id_ligne_facture = ? AND lf.id_facture = ?")) {
                    psLf.setInt(1, idLf);
                    psLf.setInt(2, idFacture);
                    try (ResultSet rs = psLf.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException("Ligne de facture introuvable.");
                        }
                        idProduit = rs.getInt("id_produit");
                        qFacturee = rs.getInt("quantite_facturee");
                        prixNetUnit = rs.getBigDecimal("montant_ht")
                                .divide(BigDecimal.valueOf(qFacturee), 6, RoundingMode.HALF_UP);
                        tauxTva = rs.getBigDecimal("taux_tva");
                        dejaCreditee = rs.getInt("deja");
                    }
                }

                int maxAdmissible = qFacturee - dejaCreditee;
                if (qte > maxAdmissible) {
                    throw new IllegalArgumentException("Crédit refusé (anti-double crédit D046) : quantité demandée (" + qte
                            + ") > admissible restante (" + maxAdmissible + ").");
                }

                if (idLr > 0) {
                    try (PreparedStatement psLr = conn.prepareStatement(
                            "SELECT quantite_retournee, quantite_creditee FROM ligne_retour WHERE id_ligne_retour = ? FOR UPDATE")) {
                        psLr.setInt(1, idLr);
                        try (ResultSet rs = psLr.executeQuery()) {
                            if (!rs.next()) {
                                throw new IllegalArgumentException("Ligne de retour introuvable.");
                            }
                            int dispoRet = rs.getInt("quantite_retournee") - rs.getInt("quantite_creditee");
                            if (qte > dispoRet) {
                                throw new IllegalArgumentException("Quantité demandée (" + qte + ") > quantité retournée non créditée (" + dispoRet + ").");
                            }
                        }
                    }
                }

                BigDecimal lHt = prixNetUnit.multiply(BigDecimal.valueOf(qte)).setScale(3, RoundingMode.HALF_UP);
                BigDecimal lTva = lHt.multiply(tauxTva).divide(new BigDecimal("100"), 3, RoundingMode.HALF_UP);
                BigDecimal lTtc = lHt.add(lTva).setScale(3, RoundingMode.HALF_UP);
                totalHt = totalHt.add(lHt);
                basesParTaux.merge(tauxTva.setScale(3, RoundingMode.HALF_UP), lHt, BigDecimal::add);
                lignesPrets.add(new Object[]{idLf, idLr > 0 ? idLr : null, idProduit, qte,
                    prixNetUnit.setScale(3, RoundingMode.HALF_UP), tauxTva, lHt, lTva, lTtc});
            }

            if (lignesPrets.isEmpty()) {
                throw new IllegalArgumentException("Aucune quantité positive à créditer.");
            }

            BigDecimal totalTva = BigDecimal.ZERO;
            for (Map.Entry<BigDecimal, BigDecimal> e : basesParTaux.entrySet()) {
                totalTva = totalTva.add(e.getValue().multiply(e.getKey())
                        .divide(new BigDecimal("100"), 3, RoundingMode.HALF_UP));
            }
            totalHt = totalHt.setScale(3, RoundingMode.HALF_UP);
            totalTva = totalTva.setScale(3, RoundingMode.HALF_UP);
            BigDecimal totalTtc = totalHt.add(totalTva).setScale(3, RoundingMode.HALF_UP);

            String numero = NumeroUtil.genererNumero(conn, "AVOIR_CLIENT", "AV");
            int idAvoir;
            try (PreparedStatement psIns = conn.prepareStatement(
                    "INSERT INTO avoir_client (numero, date_avoir, id_facture, id_retour, id_client, "
                    + "montant_ht, montant_tva, montant_ttc, statut, motif, id_comptable) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'BROUILLON', ?, ?) RETURNING id_avoir")) {
                psIns.setString(1, numero);
                psIns.setDate(2, dateAvoir != null ? dateAvoir : Date.valueOf(LocalDate.now()));
                psIns.setInt(3, idFacture);
                if (idRetour != null && idRetour > 0) {
                    psIns.setInt(4, idRetour);
                } else {
                    psIns.setNull(4, Types.INTEGER);
                }
                psIns.setInt(5, idClient);
                psIns.setBigDecimal(6, totalHt);
                psIns.setBigDecimal(7, totalTva);
                psIns.setBigDecimal(8, totalTtc);
                psIns.setString(9, motif.trim());
                psIns.setInt(10, comptable.getIdUtilisateur());
                try (ResultSet rs = psIns.executeQuery()) {
                    rs.next();
                    idAvoir = rs.getInt(1);
                }
            }

            for (Object[] lp : lignesPrets) {
                try (PreparedStatement psLa = conn.prepareStatement(
                        "INSERT INTO ligne_avoir (id_avoir, id_ligne_facture, id_ligne_retour, id_produit, "
                        + "quantite_creditee, prix_unitaire_ht, taux_tva, montant_ht, montant_tva, montant_ttc) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
                    psLa.setInt(1, idAvoir);
                    psLa.setInt(2, (Integer) lp[0]);
                    if (lp[1] != null) {
                        psLa.setInt(3, (Integer) lp[1]);
                    } else {
                        psLa.setNull(3, Types.INTEGER);
                    }
                    psLa.setInt(4, (Integer) lp[2]);
                    psLa.setInt(5, (Integer) lp[3]);
                    psLa.setBigDecimal(6, (BigDecimal) lp[4]);
                    psLa.setBigDecimal(7, (BigDecimal) lp[5]);
                    psLa.setBigDecimal(8, (BigDecimal) lp[6]);
                    psLa.setBigDecimal(9, (BigDecimal) lp[7]);
                    psLa.setBigDecimal(10, (BigDecimal) lp[8]);
                    psLa.executeUpdate();
                }
                if (lp[1] != null) {
                    try (PreparedStatement psUpLr = conn.prepareStatement(
                            "UPDATE ligne_retour SET quantite_creditee = quantite_creditee + ? WHERE id_ligne_retour = ?")) {
                        psUpLr.setInt(1, (Integer) lp[3]);
                        psUpLr.setInt(2, (Integer) lp[1]);
                        psUpLr.executeUpdate();
                    }
                }
            }

            JournalAudit.enregistrer(conn, comptable, "CREATION_AVOIR", "AVOIR_CLIENT",
                    idAvoir, numero, "Facture #" + idFacture + ", TTC=" + totalTtc, ip);

            if (emettreDirectement) {
                emettreInterne(conn, idAvoir, comptable, ip);
            }

            conn.commit();
            return idAvoir;
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    public static void emettre(int idAvoir, Utilisateur comptable, String ip) throws SQLException {
        if (!Utilisateur.ROLE_COMPTABLE.equals(comptable.getRole())) {
            throw new SecurityException("Seul le Comptable peut émettre un avoir client (O02).");
        }
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);
            emettreInterne(conn, idAvoir, comptable, ip);
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    private static void emettreInterne(Connection conn, int idAvoir, Utilisateur comptable, String ip) throws SQLException {
        String numero;
        int idFacture;
        BigDecimal totalTtc;
        String statut;
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT numero, id_facture, montant_ttc, statut FROM avoir_client WHERE id_avoir = ? FOR UPDATE")) {
            ps.setInt(1, idAvoir);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("Avoir introuvable.");
                }
                numero = rs.getString("numero");
                idFacture = rs.getInt("id_facture");
                totalTtc = rs.getBigDecimal("montant_ttc");
                statut = rs.getString("statut");
            }
        }
        if (!STATUT_BROUILLON.equals(statut)) {
            throw new IllegalStateException("Seul un avoir brouillon peut être émis.");
        }

        BigDecimal soldeFacture;
        try (PreparedStatement psF = conn.prepareStatement(
                "SELECT solde_restant, statut_document FROM facture_client WHERE id_facture = ? FOR UPDATE")) {
            psF.setInt(1, idFacture);
            try (ResultSet rs = psF.executeQuery()) {
                rs.next();
                if (!FactureClient.STATUT_DOC_EMISE.equals(rs.getString("statut_document"))) {
                    throw new IllegalStateException("La facture d'origine est annulée.");
                }
                soldeFacture = rs.getBigDecimal("solde_restant");
            }
        }

        // D069 : L'avoir réduit le solde dû ; l'excédent nécessite une opération de remboursement distincte
        BigDecimal applique = totalTtc.min(soldeFacture).setScale(3, RoundingMode.HALF_UP);
        BigDecimal excedent = totalTtc.subtract(applique).max(BigDecimal.ZERO).setScale(3, RoundingMode.HALF_UP);

        try (PreparedStatement psUp = conn.prepareStatement(
                "UPDATE avoir_client SET statut = 'EMIS', montant_applique_facture = ?, "
                + "montant_excedent_remboursable = ?, date_emission = CURRENT_TIMESTAMP WHERE id_avoir = ?")) {
            psUp.setBigDecimal(1, applique);
            psUp.setBigDecimal(2, excedent);
            psUp.setInt(3, idAvoir);
            psUp.executeUpdate();
        }

        FactureClient.recalculerSoldes(conn, idFacture);
        JournalAudit.enregistrer(conn, comptable, "EMISSION_AVOIR", "AVOIR_CLIENT", idAvoir, numero,
                "Appliqué facture=" + applique + ", Excédent remboursable=" + excedent, ip);
    }

    /**
     * Seul l'Administrateur peut annuler un avoir émis (O02).
     */
    public static void annuler(int idAvoir, String motif, Utilisateur admin, String ip) throws SQLException {
        if (!Utilisateur.ROLE_ADMINISTRATEUR.equals(admin.getRole())) {
            throw new SecurityException("Seul l'Administrateur peut annuler un avoir client (O02).");
        }
        if (motif == null || motif.isBlank()) {
            throw new IllegalArgumentException("Un motif d'annulation est obligatoire.");
        }
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);

            String numero;
            int idFacture;
            String statut;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT numero, id_facture, statut FROM avoir_client WHERE id_avoir = ? FOR UPDATE")) {
                ps.setInt(1, idAvoir);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Avoir introuvable.");
                    }
                    numero = rs.getString("numero");
                    idFacture = rs.getInt("id_facture");
                    statut = rs.getString("statut");
                }
            }
            if (STATUT_ANNULE.equals(statut)) {
                throw new IllegalStateException("Cet avoir est déjà annulé.");
            }

            try (PreparedStatement psR = conn.prepareStatement(
                    "SELECT COUNT(*) FROM remboursement WHERE id_avoir = ? AND statut IN ('APPROUVE', 'EXECUTE')")) {
                psR.setInt(1, idAvoir);
                try (ResultSet rs = psR.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new IllegalStateException("Impossible d'annuler cet avoir : un remboursement approuvé ou exécuté y est rattaché.");
                    }
                }
            }

            try (PreparedStatement psLa = conn.prepareStatement(
                    "SELECT id_ligne_retour, quantite_creditee FROM ligne_avoir WHERE id_avoir = ? AND id_ligne_retour IS NOT NULL")) {
                psLa.setInt(1, idAvoir);
                try (ResultSet rs = psLa.executeQuery()) {
                    while (rs.next()) {
                        try (PreparedStatement psUpLr = conn.prepareStatement(
                                "UPDATE ligne_retour SET quantite_creditee = GREATEST(0, quantite_creditee - ?) WHERE id_ligne_retour = ?")) {
                            psUpLr.setInt(1, rs.getInt("quantite_creditee"));
                            psUpLr.setInt(2, rs.getInt("id_ligne_retour"));
                            psUpLr.executeUpdate();
                        }
                    }
                }
            }

            try (PreparedStatement psUp = conn.prepareStatement(
                    "UPDATE avoir_client SET statut = 'ANNULE', montant_applique_facture = 0, "
                    + "montant_excedent_remboursable = 0, motif_annulation = ?, id_annulateur = ?, date_annulation = CURRENT_TIMESTAMP "
                    + "WHERE id_avoir = ?")) {
                psUp.setString(1, motif.trim());
                psUp.setInt(2, admin.getIdUtilisateur());
                psUp.setInt(3, idAvoir);
                psUp.executeUpdate();
            }

            FactureClient.recalculerSoldes(conn, idFacture);
            JournalAudit.enregistrer(conn, admin, "ANNULATION_AVOIR", "AVOIR_CLIENT",
                    idAvoir, numero, motif.trim(), ip);
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }
}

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
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * JavaBean FactureFournisseur : rapprochement commande d'achat + réception par Comptable (D053, O04, O11).
 */
public class FactureFournisseur implements Serializable {

    private int idFactureFournisseur;
    private String numero;
    private String numeroFournisseur;
    private Date dateFacture;
    private int idCommandeAchat;
    private String commandeAchatNumero;
    private int idReception;
    private String receptionNumero;
    private int idFournisseur;
    private String fournisseurNom;
    private BigDecimal montantHt = BigDecimal.ZERO;
    private BigDecimal montantTva = BigDecimal.ZERO;
    private BigDecimal montantTtc = BigDecimal.ZERO;
    private boolean ecartDetecte;
    private String ecartDetails;
    private String statut = "EN_VERIFICATION";
    private int idComptable;
    private String comptableEmail;
    private Integer idApprobateurEcart;
    private String justificationEcart;
    private Timestamp dateValidation;

    public FactureFournisseur() {
    }

    public int getIdFactureFournisseur() { return idFactureFournisseur; }
    public void setIdFactureFournisseur(int idFactureFournisseur) { this.idFactureFournisseur = idFactureFournisseur; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public String getNumeroFournisseur() { return numeroFournisseur; }
    public void setNumeroFournisseur(String numeroFournisseur) { this.numeroFournisseur = numeroFournisseur; }
    public Date getDateFacture() { return dateFacture; }
    public void setDateFacture(Date dateFacture) { this.dateFacture = dateFacture; }
    public int getIdCommandeAchat() { return idCommandeAchat; }
    public void setIdCommandeAchat(int idCommandeAchat) { this.idCommandeAchat = idCommandeAchat; }
    public String getCommandeAchatNumero() { return commandeAchatNumero; }
    public void setCommandeAchatNumero(String commandeAchatNumero) { this.commandeAchatNumero = commandeAchatNumero; }
    public int getIdReception() { return idReception; }
    public void setIdReception(int idReception) { this.idReception = idReception; }
    public String getReceptionNumero() { return receptionNumero; }
    public void setReceptionNumero(String receptionNumero) { this.receptionNumero = receptionNumero; }
    public int getIdFournisseur() { return idFournisseur; }
    public void setIdFournisseur(int idFournisseur) { this.idFournisseur = idFournisseur; }
    public String getFournisseurNom() { return fournisseurNom; }
    public void setFournisseurNom(String fournisseurNom) { this.fournisseurNom = fournisseurNom; }
    public BigDecimal getMontantHt() { return montantHt; }
    public void setMontantHt(BigDecimal montantHt) { this.montantHt = montantHt; }
    public BigDecimal getMontantTva() { return montantTva; }
    public void setMontantTva(BigDecimal montantTva) { this.montantTva = montantTva; }
    public BigDecimal getMontantTtc() { return montantTtc; }
    public void setMontantTtc(BigDecimal montantTtc) { this.montantTtc = montantTtc; }
    public boolean isEcartDetecte() { return ecartDetecte; }
    public void setEcartDetecte(boolean ecartDetecte) { this.ecartDetecte = ecartDetecte; }
    public String getEcartDetails() { return ecartDetails; }
    public void setEcartDetails(String ecartDetails) { this.ecartDetails = ecartDetails; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public int getIdComptable() { return idComptable; }
    public void setIdComptable(int idComptable) { this.idComptable = idComptable; }
    public String getComptableEmail() { return comptableEmail; }
    public void setComptableEmail(String comptableEmail) { this.comptableEmail = comptableEmail; }
    public Integer getIdApprobateurEcart() { return idApprobateurEcart; }
    public void setIdApprobateurEcart(Integer idApprobateurEcart) { this.idApprobateurEcart = idApprobateurEcart; }
    public String getJustificationEcart() { return justificationEcart; }
    public void setJustificationEcart(String justificationEcart) { this.justificationEcart = justificationEcart; }
    public Timestamp getDateValidation() { return dateValidation; }
    public void setDateValidation(Timestamp dateValidation) { this.dateValidation = dateValidation; }

    public static List<FactureFournisseur> lister() throws SQLException {
        List<FactureFournisseur> liste = new ArrayList<>();
        String sql = "SELECT ff.*, ca.numero AS ca_num, br.numero AS rec_num, f.raison_sociale AS f_nom, u.email AS comp_email "
                + "FROM facture_fournisseur ff "
                + "JOIN commande_achat ca ON ca.id_commande_achat = ff.id_commande_achat "
                + "JOIN bon_reception br ON br.id_reception = ff.id_reception "
                + "JOIN fournisseur f ON f.id_fournisseur = ff.id_fournisseur "
                + "JOIN utilisateur u ON u.id_utilisateur = ff.id_comptable "
                + "ORDER BY ff.date_facture DESC, ff.id_facture_fournisseur DESC";
        try (Connection conn = Connexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                FactureFournisseur ff = new FactureFournisseur();
                ff.setIdFactureFournisseur(rs.getInt("id_facture_fournisseur"));
                ff.setNumero(rs.getString("numero"));
                ff.setNumeroFournisseur(rs.getString("numero_fournisseur"));
                ff.setDateFacture(rs.getDate("date_facture"));
                ff.setIdCommandeAchat(rs.getInt("id_commande_achat"));
                ff.setCommandeAchatNumero(rs.getString("ca_num"));
                ff.setIdReception(rs.getInt("id_reception"));
                ff.setReceptionNumero(rs.getString("rec_num"));
                ff.setIdFournisseur(rs.getInt("id_fournisseur"));
                ff.setFournisseurNom(rs.getString("f_nom"));
                ff.setMontantHt(rs.getBigDecimal("montant_ht"));
                ff.setMontantTva(rs.getBigDecimal("montant_tva"));
                ff.setMontantTtc(rs.getBigDecimal("montant_ttc"));
                ff.setEcartDetecte(rs.getBoolean("ecart_detecte"));
                ff.setEcartDetails(rs.getString("ecart_details"));
                ff.setStatut(rs.getString("statut"));
                ff.setIdComptable(rs.getInt("id_comptable"));
                ff.setComptableEmail(rs.getString("comp_email"));
                int app = rs.getInt("id_approbateur_ecart");
                ff.setIdApprobateurEcart(rs.wasNull() ? null : app);
                ff.setJustificationEcart(rs.getString("justification_ecart"));
                ff.setDateValidation(rs.getTimestamp("date_validation"));
                liste.add(ff);
            }
        }
        return liste;
    }

    /**
     * Enregistre et rapproche la facture fournisseur par rapport au bon de réception et au PO (D053, O04, O11).
     */
    public static int enregistrerEtVerifier(int idReception, String numeroFournisseur, Date dateFacture,
                                            BigDecimal montantHtSaisi, BigDecimal montantTvaSaisi, BigDecimal montantTtcSaisi,
                                            Utilisateur comptable, String ip) throws SQLException {
        if (!Utilisateur.ROLE_COMPTABLE.equals(comptable.getRole())) {
            throw new SecurityException("Seul le Comptable enregistre et vérifie les factures fournisseurs (O04).");
        }
        if (numeroFournisseur == null || numeroFournisseur.isBlank()) {
            throw new IllegalArgumentException("Le numéro de facture fournisseur est obligatoire.");
        }
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);

            int idCa;
            int idFournisseur;
            String recStatut;
            try (PreparedStatement psR = conn.prepareStatement(
                    "SELECT id_commande_achat, id_fournisseur, statut FROM bon_reception WHERE id_reception = ? FOR UPDATE")) {
                psR.setInt(1, idReception);
                try (ResultSet rs = psR.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Bon de réception introuvable.");
                    }
                    idCa = rs.getInt("id_commande_achat");
                    idFournisseur = rs.getInt("id_fournisseur");
                    recStatut = rs.getString("statut");
                }
            }
            if (!"VALIDE".equals(recStatut)) {
                throw new IllegalStateException("La réception doit être validée avant facturation fournisseur.");
            }

            List<TvaCalculUtil.LigneInput> calcLignes = new ArrayList<>();
            try (PreparedStatement psL = conn.prepareStatement(
                    "SELECT lr.quantite_recue_acceptee, lca.prix_unitaire_ht, lca.taux_tva "
                    + "FROM ligne_reception lr JOIN ligne_commande_achat lca ON lca.id_ligne_ca = lr.id_ligne_ca "
                    + "WHERE lr.id_reception = ? AND lr.quantite_recue_acceptee > 0")) {
                psL.setInt(1, idReception);
                try (ResultSet rs = psL.executeQuery()) {
                    while (rs.next()) {
                        calcLignes.add(new TvaCalculUtil.LigneInput(
                                rs.getBigDecimal("prix_unitaire_ht"),
                                rs.getInt("quantite_recue_acceptee"),
                                rs.getBigDecimal("taux_tva")));
                    }
                }
            }

            TvaCalculUtil.ResultatCalcul attendu = TvaCalculUtil.calculer(calcLignes, null, BigDecimal.ZERO, BigDecimal.ZERO);
            BigDecimal mHt = TvaCalculUtil.safe(montantHtSaisi).setScale(3, RoundingMode.HALF_UP);
            BigDecimal mTva = TvaCalculUtil.safe(montantTvaSaisi).setScale(3, RoundingMode.HALF_UP);
            BigDecimal mTtc = TvaCalculUtil.safe(montantTtcSaisi).setScale(3, RoundingMode.HALF_UP);

            boolean ecart = mHt.subtract(attendu.montantHt).abs().compareTo(new BigDecimal("0.010")) > 0
                    || mTva.subtract(attendu.montantTva).abs().compareTo(new BigDecimal("0.010")) > 0
                    || mTtc.subtract(attendu.montantTtc).abs().compareTo(new BigDecimal("0.010")) > 0;

            String ecartDetails = ecart
                    ? "Écart détecté : Attendu HT=" + attendu.montantHt + " / TVA=" + attendu.montantTva + " / TTC=" + attendu.montantTtc
                    + " | Saisi HT=" + mHt + " / TVA=" + mTva + " / TTC=" + mTtc
                    : "Conforme à la commande d'achat et au bon de réception";
            String statut = ecart ? "REJETEE" : "VALIDEE";

            String numero = NumeroUtil.genererNumero(conn, "FACTURE_FOURNISSEUR", "FF");
            int idFf;
            try (PreparedStatement psIns = conn.prepareStatement(
                    "INSERT INTO facture_fournisseur (numero, numero_fournisseur, date_facture, id_commande_achat, "
                    + "id_reception, id_fournisseur, montant_ht, montant_tva, montant_ttc, ecart_detecte, "
                    + "ecart_details, statut, id_comptable, date_validation) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, CASE WHEN ? = 'VALIDEE' THEN CURRENT_TIMESTAMP ELSE NULL END) "
                    + "RETURNING id_facture_fournisseur")) {
                psIns.setString(1, numero);
                psIns.setString(2, numeroFournisseur.trim());
                psIns.setDate(3, dateFacture != null ? dateFacture : Date.valueOf(LocalDate.now()));
                psIns.setInt(4, idCa);
                psIns.setInt(5, idReception);
                psIns.setInt(6, idFournisseur);
                psIns.setBigDecimal(7, mHt);
                psIns.setBigDecimal(8, mTva);
                psIns.setBigDecimal(9, mTtc);
                psIns.setBoolean(10, ecart);
                psIns.setString(11, ecartDetails);
                psIns.setString(12, statut);
                psIns.setInt(13, comptable.getIdUtilisateur());
                psIns.setString(14, statut);
                try (ResultSet rs = psIns.executeQuery()) {
                    rs.next();
                    idFf = rs.getInt(1);
                }
            }

            JournalAudit.enregistrer(conn, comptable,
                    ecart ? "FACTURE_FOURNISSEUR_ECART_REJETEE" : "VALIDATION_FACTURE_FOURNISSEUR",
                    "FACTURE_FOURNISSEUR", idFf, numero, ecartDetails, ip);
            conn.commit();
            return idFf;
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    /**
     * L'Administrateur peut approuver un écart sur facture fournisseur avec justification (O04, O11).
     */
    public static void approuverEcart(int idFactureFournisseur, String justification, Utilisateur admin, String ip) throws SQLException {
        if (!Utilisateur.ROLE_ADMINISTRATEUR.equals(admin.getRole())) {
            throw new SecurityException("Seul l'Administrateur peut approuver un écart sur facture fournisseur (O04, O11).");
        }
        if (justification == null || justification.isBlank()) {
            throw new IllegalArgumentException("Une justification est obligatoire pour valider un écart.");
        }
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);
            String numero;
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE facture_fournisseur SET statut = 'VALIDEE', id_approbateur_ecart = ?, "
                    + "justification_ecart = ?, date_validation = CURRENT_TIMESTAMP "
                    + "WHERE id_facture_fournisseur = ? AND statut IN ('REJETEE', 'EN_VERIFICATION') RETURNING numero")) {
                ps.setInt(1, admin.getIdUtilisateur());
                ps.setString(2, justification.trim());
                ps.setInt(3, idFactureFournisseur);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalStateException("Facture fournisseur introuvable ou déjà validée.");
                    }
                    numero = rs.getString("numero");
                }
            }
            JournalAudit.enregistrer(conn, admin, "APPROBATION_ECART_FACTURE_FOURNISSEUR", "FACTURE_FOURNISSEUR",
                    idFactureFournisseur, numero, justification.trim(), ip);
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }
}

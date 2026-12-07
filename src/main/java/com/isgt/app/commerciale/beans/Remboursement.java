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
import java.util.List;

/**
 * JavaBean Remboursement : demande par Comptable, approbation par Administrateur (D077),
 * exécution matérielle enregistrée séparément par Comptable (O05, O12).
 */
public class Remboursement implements Serializable {

    public static final String STATUT_EN_ATTENTE = "EN_ATTENTE_APPROBATION";
    public static final String STATUT_APPROUVE = "APPROUVE";
    public static final String STATUT_REFUSE = "REFUSE";
    public static final String STATUT_EXECUTE = "EXECUTE";
    public static final String STATUT_ANNULE = "ANNULE";

    private int idRemboursement;
    private String numero;
    private Date dateDemande;
    private int idClient;
    private String clientNom;
    private Integer idFacture;
    private String factureNumero;
    private Integer idAvoir;
    private String avoirNumero;
    private BigDecimal montant = BigDecimal.ZERO;
    private String statut = STATUT_EN_ATTENTE;
    private String motif;
    private String motifDecision;
    private int idDemandeur;
    private String demandeurEmail;
    private Integer idApprobateur;
    private String approbateurEmail;
    private Timestamp dateApprobation;
    private Integer idExecuteur;
    private String executeurEmail;
    private Integer idMoyenPaiement;
    private String moyenLibelle;
    private String referenceExecution;
    private String preuveNote;
    private Timestamp dateExecution;

    public Remboursement() {
    }

    public int getIdRemboursement() { return idRemboursement; }
    public void setIdRemboursement(int idRemboursement) { this.idRemboursement = idRemboursement; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public Date getDateDemande() { return dateDemande; }
    public void setDateDemande(Date dateDemande) { this.dateDemande = dateDemande; }
    public int getIdClient() { return idClient; }
    public void setIdClient(int idClient) { this.idClient = idClient; }
    public String getClientNom() { return clientNom; }
    public void setClientNom(String clientNom) { this.clientNom = clientNom; }
    public Integer getIdFacture() { return idFacture; }
    public void setIdFacture(Integer idFacture) { this.idFacture = idFacture; }
    public String getFactureNumero() { return factureNumero; }
    public void setFactureNumero(String factureNumero) { this.factureNumero = factureNumero; }
    public Integer getIdAvoir() { return idAvoir; }
    public void setIdAvoir(Integer idAvoir) { this.idAvoir = idAvoir; }
    public String getAvoirNumero() { return avoirNumero; }
    public void setAvoirNumero(String avoirNumero) { this.avoirNumero = avoirNumero; }
    public BigDecimal getMontant() { return montant; }
    public void setMontant(BigDecimal montant) { this.montant = montant; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public String getMotif() { return motif; }
    public void setMotif(String motif) { this.motif = motif; }
    public String getMotifDecision() { return motifDecision; }
    public void setMotifDecision(String motifDecision) { this.motifDecision = motifDecision; }
    public int getIdDemandeur() { return idDemandeur; }
    public void setIdDemandeur(int idDemandeur) { this.idDemandeur = idDemandeur; }
    public String getDemandeurEmail() { return demandeurEmail; }
    public void setDemandeurEmail(String demandeurEmail) { this.demandeurEmail = demandeurEmail; }
    public Integer getIdApprobateur() { return idApprobateur; }
    public void setIdApprobateur(Integer idApprobateur) { this.idApprobateur = idApprobateur; }
    public String getApprobateurEmail() { return approbateurEmail; }
    public void setApprobateurEmail(String approbateurEmail) { this.approbateurEmail = approbateurEmail; }
    public Timestamp getDateApprobation() { return dateApprobation; }
    public void setDateApprobation(Timestamp dateApprobation) { this.dateApprobation = dateApprobation; }
    public Integer getIdExecuteur() { return idExecuteur; }
    public void setIdExecuteur(Integer idExecuteur) { this.idExecuteur = idExecuteur; }
    public String getExecuteurEmail() { return executeurEmail; }
    public void setExecuteurEmail(String executeurEmail) { this.executeurEmail = executeurEmail; }
    public Integer getIdMoyenPaiement() { return idMoyenPaiement; }
    public void setIdMoyenPaiement(Integer idMoyenPaiement) { this.idMoyenPaiement = idMoyenPaiement; }
    public String getMoyenLibelle() { return moyenLibelle; }
    public void setMoyenLibelle(String moyenLibelle) { this.moyenLibelle = moyenLibelle; }
    public String getReferenceExecution() { return referenceExecution; }
    public void setReferenceExecution(String referenceExecution) { this.referenceExecution = referenceExecution; }
    public String getPreuveNote() { return preuveNote; }
    public void setPreuveNote(String preuveNote) { this.preuveNote = preuveNote; }
    public Timestamp getDateExecution() { return dateExecution; }
    public void setDateExecution(Timestamp dateExecution) { this.dateExecution = dateExecution; }

    public static List<Remboursement> lister(String statut) throws SQLException {
        return listerFiltre(statut, null);
    }

    public static List<Remboursement> listerParClient(int idClient) throws SQLException {
        return listerFiltre(null, idClient);
    }

    private static List<Remboursement> listerFiltre(String statut, Integer idClient) throws SQLException {
        List<Remboursement> liste = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT r.*, cl.raison_sociale AS cl_nom, f.numero AS fac_num, a.numero AS av_num, "
                + "u1.email AS dem_email, u2.email AS app_email, u3.email AS exe_email, m.libelle AS moy_lib "
                + "FROM remboursement r "
                + "JOIN client cl ON cl.id_client = r.id_client "
                + "LEFT JOIN facture_client f ON f.id_facture = r.id_facture "
                + "LEFT JOIN avoir_client a ON a.id_avoir = r.id_avoir "
                + "JOIN utilisateur u1 ON u1.id_utilisateur = r.id_demandeur "
                + "LEFT JOIN utilisateur u2 ON u2.id_utilisateur = r.id_approbateur "
                + "LEFT JOIN utilisateur u3 ON u3.id_utilisateur = r.id_executeur "
                + "LEFT JOIN moyen_paiement m ON m.id_moyen = r.id_moyen_paiement WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (statut != null && !statut.isBlank()) {
            sql.append(" AND r.statut = ? ");
            params.add(statut.trim());
        }
        if (idClient != null && idClient > 0) {
            sql.append(" AND r.id_client = ? ");
            params.add(idClient);
        }
        sql.append(" ORDER BY r.date_demande DESC, r.id_remboursement DESC");
        try (Connection conn = Connexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Remboursement r = new Remboursement();
                    r.setIdRemboursement(rs.getInt("id_remboursement"));
                    r.setNumero(rs.getString("numero"));
                    r.setDateDemande(rs.getDate("date_demande"));
                    r.setIdClient(rs.getInt("id_client"));
                    r.setClientNom(rs.getString("cl_nom"));
                    int idF = rs.getInt("id_facture");
                    r.setIdFacture(rs.wasNull() ? null : idF);
                    r.setFactureNumero(rs.getString("fac_num"));
                    int idA = rs.getInt("id_avoir");
                    r.setIdAvoir(rs.wasNull() ? null : idA);
                    r.setAvoirNumero(rs.getString("av_num"));
                    r.setMontant(rs.getBigDecimal("montant"));
                    r.setStatut(rs.getString("statut"));
                    r.setMotif(rs.getString("motif"));
                    r.setMotifDecision(rs.getString("motif_decision"));
                    r.setIdDemandeur(rs.getInt("id_demandeur"));
                    r.setDemandeurEmail(rs.getString("dem_email"));
                    int idApp = rs.getInt("id_approbateur");
                    r.setIdApprobateur(rs.wasNull() ? null : idApp);
                    r.setApprobateurEmail(rs.getString("app_email"));
                    r.setDateApprobation(rs.getTimestamp("date_approbation"));
                    int idEx = rs.getInt("id_executeur");
                    r.setIdExecuteur(rs.wasNull() ? null : idEx);
                    r.setExecuteurEmail(rs.getString("exe_email"));
                    int idM = rs.getInt("id_moyen_paiement");
                    r.setIdMoyenPaiement(rs.wasNull() ? null : idM);
                    r.setMoyenLibelle(rs.getString("moy_lib"));
                    r.setReferenceExecution(rs.getString("reference_execution"));
                    r.setPreuveNote(rs.getString("preuve_note"));
                    r.setDateExecution(rs.getTimestamp("date_execution"));
                    liste.add(r);
                }
            }
        }
        return liste;
    }

    public static int creerDemande(int idClient, Integer idFacture, Integer idAvoir, BigDecimal montant,
                                   String motif, Utilisateur comptable, String ip) throws SQLException {
        if (!Utilisateur.ROLE_COMPTABLE.equals(comptable.getRole())) {
            throw new SecurityException("Seul le Comptable peut créer une demande de remboursement (D077).");
        }
        if (montant == null || montant.compareTo(BigDecimal.ZERO) <= 0 || motif == null || motif.isBlank()) {
            throw new IllegalArgumentException("Montant positif et motif obligatoires.");
        }
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);

            BigDecimal mnt = montant.setScale(3, RoundingMode.HALF_UP);
            if (idAvoir != null && idAvoir > 0) {
                try (PreparedStatement psA = conn.prepareStatement(
                        "SELECT id_client, id_facture, montant_excedent_remboursable, statut FROM avoir_client WHERE id_avoir = ?")) {
                    psA.setInt(1, idAvoir);
                    try (ResultSet rs = psA.executeQuery()) {
                        if (!rs.next() || !"EMIS".equals(rs.getString("statut"))) {
                            throw new IllegalStateException("L'avoir sélectionné n'est pas émis.");
                        }
                        if (rs.getInt("id_client") != idClient) {
                            throw new IllegalArgumentException("L'avoir ne correspond pas à ce client.");
                        }
                        if (idFacture == null) {
                            idFacture = rs.getInt("id_facture");
                        }
                        BigDecimal exc = rs.getBigDecimal("montant_excedent_remboursable");
                        BigDecimal dejaEngage = BigDecimal.ZERO;
                        try (PreparedStatement psR = conn.prepareStatement(
                                "SELECT COALESCE(SUM(montant), 0) FROM remboursement "
                                + "WHERE id_avoir = ? AND statut IN ('EN_ATTENTE_APPROBATION', 'APPROUVE', 'EXECUTE')")) {
                            psR.setInt(1, idAvoir);
                            try (ResultSet rsR = psR.executeQuery()) {
                                if (rsR.next()) {
                                    dejaEngage = rsR.getBigDecimal(1);
                                }
                            }
                        }
                        BigDecimal disponible = TvaCalculUtil.safe(exc).subtract(TvaCalculUtil.safe(dejaEngage))
                                .max(BigDecimal.ZERO).setScale(3, RoundingMode.HALF_UP);
                        if (mnt.compareTo(disponible) > 0) {
                            throw new IllegalArgumentException("Le remboursement demandé (" + mnt
                                    + ") dépasse l'excédent encore remboursable de l'avoir (" + disponible + ").");
                        }
                    }
                }
            }

            String numero = NumeroUtil.genererNumero(conn, "REMBOURSEMENT", "RMB");
            int idRmb;
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO remboursement (numero, date_demande, id_client, id_facture, id_avoir, montant, statut, motif, id_demandeur) "
                    + "VALUES (?, ?, ?, ?, ?, ?, 'EN_ATTENTE_APPROBATION', ?, ?) RETURNING id_remboursement")) {
                ps.setString(1, numero);
                ps.setDate(2, Date.valueOf(LocalDate.now()));
                ps.setInt(3, idClient);
                if (idFacture != null && idFacture > 0) {
                    ps.setInt(4, idFacture);
                } else {
                    ps.setNull(4, Types.INTEGER);
                }
                if (idAvoir != null && idAvoir > 0) {
                    ps.setInt(5, idAvoir);
                } else {
                    ps.setNull(5, Types.INTEGER);
                }
                ps.setBigDecimal(6, mnt);
                ps.setString(7, motif.trim());
                ps.setInt(8, comptable.getIdUtilisateur());
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    idRmb = rs.getInt(1);
                }
            }

            JournalAudit.enregistrer(conn, comptable, "DEMANDE_REMBOURSEMENT", "REMBOURSEMENT",
                    idRmb, numero, "Montant=" + mnt + " : " + motif.trim(), ip);
            conn.commit();
            return idRmb;
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    public static void decider(int idRemboursement, boolean approuver, String motifDecision,
                               Utilisateur admin, String ip) throws SQLException {
        if (!Utilisateur.ROLE_ADMINISTRATEUR.equals(admin.getRole())) {
            throw new SecurityException("Seul l'Administrateur peut approuver ou refuser un remboursement (D077).");
        }
        if (!approuver && (motifDecision == null || motifDecision.isBlank())) {
            throw new IllegalArgumentException("Un motif est obligatoire en cas de refus.");
        }
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);
            String nouveau = approuver ? STATUT_APPROUVE : STATUT_REFUSE;
            String numero;
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE remboursement SET statut = ?, motif_decision = ?, id_approbateur = ?, date_approbation = CURRENT_TIMESTAMP "
                    + "WHERE id_remboursement = ? AND statut = 'EN_ATTENTE_APPROBATION' RETURNING numero")) {
                ps.setString(1, nouveau);
                ps.setString(2, motifDecision != null ? motifDecision.trim() : null);
                ps.setInt(3, admin.getIdUtilisateur());
                ps.setInt(4, idRemboursement);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalStateException("Demande introuvable ou déjà traitée.");
                    }
                    numero = rs.getString("numero");
                }
            }
            JournalAudit.enregistrer(conn, admin, approuver ? "APPROBATION_REMBOURSEMENT" : "REFUS_REMBOURSEMENT",
                    "REMBOURSEMENT", idRemboursement, numero, motifDecision, ip);
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    /**
     * Exécution matérielle d'un remboursement approuvé par le Comptable (O05).
     */
    public static void executer(int idRemboursement, int idMoyenPaiement, String referenceExecution,
                                String preuveNote, Utilisateur comptable, String ip) throws SQLException {
        if (!Utilisateur.ROLE_COMPTABLE.equals(comptable.getRole())) {
            throw new SecurityException("Seul le Comptable enregistre l'exécution d'un remboursement approuvé (O05).");
        }
        if (referenceExecution == null || referenceExecution.isBlank()) {
            throw new IllegalArgumentException("La référence de paiement/virement d'exécution est obligatoire.");
        }
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);
            String numero;
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE remboursement SET statut = 'EXECUTE', id_executeur = ?, id_moyen_paiement = ?, "
                    + "reference_execution = ?, preuve_note = ?, date_execution = CURRENT_TIMESTAMP "
                    + "WHERE id_remboursement = ? AND statut = 'APPROUVE' RETURNING numero")) {
                ps.setInt(1, comptable.getIdUtilisateur());
                ps.setInt(2, idMoyenPaiement);
                ps.setString(3, referenceExecution.trim());
                ps.setString(4, preuveNote != null ? preuveNote.trim() : null);
                ps.setInt(5, idRemboursement);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalStateException("Seul un remboursement APPROUVE peut être exécuté.");
                    }
                    numero = rs.getString("numero");
                }
            }
            JournalAudit.enregistrer(conn, comptable, "EXECUTION_REMBOURSEMENT", "REMBOURSEMENT",
                    idRemboursement, numero, "Réf=" + referenceExecution.trim(), ip);
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }
}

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
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * JavaBean PaiementClient : règlements clients, affectations manuelles et FIFO (D083),
 * soldes non affectés (D076) et annulation réservée Administrateur (D059).
 */
public class PaiementClient implements Serializable {

    public static class Affectation implements Serializable {
        private int idAffectation;
        private int idPaiement;
        private int idFacture;
        private String factureNumero;
        private BigDecimal montantAffecte = BigDecimal.ZERO;
        private String modeAffectation;
        private String statut;
        private Timestamp dateAffectation;

        public int getIdAffectation() { return idAffectation; }
        public void setIdAffectation(int idAffectation) { this.idAffectation = idAffectation; }
        public int getIdPaiement() { return idPaiement; }
        public void setIdPaiement(int idPaiement) { this.idPaiement = idPaiement; }
        public int getIdFacture() { return idFacture; }
        public void setIdFacture(int idFacture) { this.idFacture = idFacture; }
        public String getFactureNumero() { return factureNumero; }
        public void setFactureNumero(String factureNumero) { this.factureNumero = factureNumero; }
        public BigDecimal getMontantAffecte() { return montantAffecte; }
        public void setMontantAffecte(BigDecimal montantAffecte) { this.montantAffecte = montantAffecte; }
        public String getModeAffectation() { return modeAffectation; }
        public void setModeAffectation(String modeAffectation) { this.modeAffectation = modeAffectation; }
        public String getStatut() { return statut; }
        public void setStatut(String statut) { this.statut = statut; }
        public Timestamp getDateAffectation() { return dateAffectation; }
        public void setDateAffectation(Timestamp dateAffectation) { this.dateAffectation = dateAffectation; }
    }

    private int idPaiement;
    private String numero;
    private Date datePaiement;
    private int idClient;
    private String clientNom;
    private int idMoyenPaiement;
    private String moyenLibelle;
    private String referenceExterne;
    private BigDecimal montantTotal = BigDecimal.ZERO;
    private BigDecimal montantAffecte = BigDecimal.ZERO;
    private BigDecimal montantNonAffecte = BigDecimal.ZERO;
    private String statut = "ENREGISTRE";
    private String statutAffectation = "NON_AFFECTE";
    private String motifAnnulation;
    private int idComptable;
    private String comptableEmail;
    private Timestamp dateCreation;
    private List<Affectation> affectations = new ArrayList<>();

    public PaiementClient() {
    }

    public int getIdPaiement() { return idPaiement; }
    public void setIdPaiement(int idPaiement) { this.idPaiement = idPaiement; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public Date getDatePaiement() { return datePaiement; }
    public void setDatePaiement(Date datePaiement) { this.datePaiement = datePaiement; }
    public int getIdClient() { return idClient; }
    public void setIdClient(int idClient) { this.idClient = idClient; }
    public String getClientNom() { return clientNom; }
    public void setClientNom(String clientNom) { this.clientNom = clientNom; }
    public int getIdMoyenPaiement() { return idMoyenPaiement; }
    public void setIdMoyenPaiement(int idMoyenPaiement) { this.idMoyenPaiement = idMoyenPaiement; }
    public String getMoyenLibelle() { return moyenLibelle; }
    public void setMoyenLibelle(String moyenLibelle) { this.moyenLibelle = moyenLibelle; }
    public String getReferenceExterne() { return referenceExterne; }
    public void setReferenceExterne(String referenceExterne) { this.referenceExterne = referenceExterne; }
    public BigDecimal getMontantTotal() { return montantTotal; }
    public void setMontantTotal(BigDecimal montantTotal) { this.montantTotal = montantTotal; }
    public BigDecimal getMontantAffecte() { return montantAffecte; }
    public void setMontantAffecte(BigDecimal montantAffecte) { this.montantAffecte = montantAffecte; }
    public BigDecimal getMontantNonAffecte() { return montantNonAffecte; }
    public void setMontantNonAffecte(BigDecimal montantNonAffecte) { this.montantNonAffecte = montantNonAffecte; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public String getStatutAffectation() { return statutAffectation; }
    public void setStatutAffectation(String statutAffectation) { this.statutAffectation = statutAffectation; }
    public String getMotifAnnulation() { return motifAnnulation; }
    public void setMotifAnnulation(String motifAnnulation) { this.motifAnnulation = motifAnnulation; }
    public int getIdComptable() { return idComptable; }
    public void setIdComptable(int idComptable) { this.idComptable = idComptable; }
    public String getComptableEmail() { return comptableEmail; }
    public void setComptableEmail(String comptableEmail) { this.comptableEmail = comptableEmail; }
    public Timestamp getDateCreation() { return dateCreation; }
    public void setDateCreation(Timestamp dateCreation) { this.dateCreation = dateCreation; }
    public List<Affectation> getAffectations() { return affectations; }
    public void setAffectations(List<Affectation> affectations) { this.affectations = affectations; }

    private static PaiementClient map(ResultSet rs) throws SQLException {
        PaiementClient p = new PaiementClient();
        p.setIdPaiement(rs.getInt("id_paiement"));
        p.setNumero(rs.getString("numero"));
        p.setDatePaiement(rs.getDate("date_paiement"));
        p.setIdClient(rs.getInt("id_client"));
        p.setClientNom(rs.getString("cl_nom"));
        p.setIdMoyenPaiement(rs.getInt("id_moyen_paiement"));
        p.setMoyenLibelle(rs.getString("moyen_lib"));
        p.setReferenceExterne(rs.getString("reference_externe"));
        p.setMontantTotal(rs.getBigDecimal("montant_total"));
        p.setMontantAffecte(rs.getBigDecimal("montant_affecte"));
        p.setMontantNonAffecte(rs.getBigDecimal("montant_non_affecte"));
        p.setStatut(rs.getString("statut"));
        p.setStatutAffectation(rs.getString("statut_affectation"));
        p.setMotifAnnulation(rs.getString("motif_annulation"));
        p.setIdComptable(rs.getInt("id_comptable"));
        p.setComptableEmail(rs.getString("comp_email"));
        p.setDateCreation(rs.getTimestamp("date_creation"));
        return p;
    }

    private static final String BASE_SELECT =
            "SELECT p.*, cl.raison_sociale AS cl_nom, m.libelle AS moyen_lib, u.email AS comp_email "
            + "FROM paiement_client p "
            + "JOIN client cl ON cl.id_client = p.id_client "
            + "JOIN moyen_paiement m ON m.id_moyen = p.id_moyen_paiement "
            + "JOIN utilisateur u ON u.id_utilisateur = p.id_comptable ";

    public static List<PaiementClient> rechercher(Integer idClient, String statutAffectation, int page, int taille) throws SQLException {
        List<PaiementClient> liste = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT + " WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (idClient != null && idClient > 0) {
            sql.append(" AND p.id_client = ? ");
            params.add(idClient);
        }
        if (statutAffectation != null && !statutAffectation.isBlank()) {
            sql.append(" AND p.statut_affectation = ? ");
            params.add(statutAffectation.trim());
        }
        sql.append(" ORDER BY p.date_paiement DESC, p.id_paiement DESC LIMIT ? OFFSET ?");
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

    public static List<PaiementClient> listerParFacture(int idFacture) throws SQLException {
        List<PaiementClient> liste = new ArrayList<>();
        String sql = "SELECT p.*, cl.raison_sociale AS cl_nom, m.libelle AS moyen_lib, u.email AS comp_email "
                + "FROM paiement_client p "
                + "JOIN affectation_paiement a ON a.id_paiement = p.id_paiement AND a.statut = 'ACTIVE' "
                + "JOIN client cl ON cl.id_client = p.id_client "
                + "JOIN moyen_paiement m ON m.id_moyen = p.id_moyen_paiement "
                + "JOIN utilisateur u ON u.id_utilisateur = p.id_comptable "
                + "WHERE a.id_facture = ? ORDER BY p.date_paiement DESC, p.id_paiement DESC";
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

    public static PaiementClient trouverAvecDetails(int idPaiement) throws SQLException {
        try (Connection conn = Connexion.getConnection()) {
            PaiementClient p = null;
            try (PreparedStatement ps = conn.prepareStatement(BASE_SELECT + " WHERE p.id_paiement = ?")) {
                ps.setInt(1, idPaiement);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        p = map(rs);
                    }
                }
            }
            if (p == null) {
                return null;
            }
            try (PreparedStatement psA = conn.prepareStatement(
                    "SELECT a.*, f.numero AS fac_num FROM affectation_paiement a "
                    + "JOIN facture_client f ON f.id_facture = a.id_facture "
                    + "WHERE a.id_paiement = ? ORDER BY a.date_affectation ASC")) {
                psA.setInt(1, idPaiement);
                try (ResultSet rs = psA.executeQuery()) {
                    while (rs.next()) {
                        Affectation a = new Affectation();
                        a.setIdAffectation(rs.getInt("id_affectation"));
                        a.setIdPaiement(rs.getInt("id_paiement"));
                        a.setIdFacture(rs.getInt("id_facture"));
                        a.setFactureNumero(rs.getString("fac_num"));
                        a.setMontantAffecte(rs.getBigDecimal("montant_affecte"));
                        a.setModeAffectation(rs.getString("mode_affectation"));
                        a.setStatut(rs.getString("statut"));
                        a.setDateAffectation(rs.getTimestamp("date_affectation"));
                        p.getAffectations().add(a);
                    }
                }
            }
            return p;
        }
    }

    /**
     * Enregistre un paiement client et applique l'affectation demandée :
     * mode = "FIFO" (D083), "MANUEL" (D058), ou "AUCUNE" (solde non affecté D076).
     */
    public static int enregistrer(int idClient, Date datePaiement, int idMoyenPaiement, String referenceExterne,
                                  BigDecimal montantTotal, String modeAffectation,
                                  Map<Integer, BigDecimal> affectationsManuelles,
                                  Utilisateur comptable, String ip) throws SQLException {
        if (montantTotal == null || montantTotal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Le montant du règlement doit être strictement positif.");
        }
        BigDecimal montant = montantTotal.setScale(3, RoundingMode.HALF_UP);

        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);

            String numero = NumeroUtil.genererNumero(conn, "PAIEMENT_CLIENT", "PAY");
            int idPaiement;
            String sqlIns = "INSERT INTO paiement_client (numero, date_paiement, id_client, id_moyen_paiement, "
                    + "reference_externe, montant_total, montant_affecte, montant_non_affecte, statut, statut_affectation, id_comptable) "
                    + "VALUES (?, ?, ?, ?, ?, ?, 0, ?, 'ENREGISTRE', 'NON_AFFECTE', ?) RETURNING id_paiement";
            try (PreparedStatement ps = conn.prepareStatement(sqlIns)) {
                ps.setString(1, numero);
                ps.setDate(2, datePaiement != null ? datePaiement : Date.valueOf(LocalDate.now()));
                ps.setInt(3, idClient);
                ps.setInt(4, idMoyenPaiement);
                ps.setString(5, referenceExterne != null && !referenceExterne.isBlank() ? referenceExterne.trim() : null);
                ps.setBigDecimal(6, montant);
                ps.setBigDecimal(7, montant);
                ps.setInt(8, comptable.getIdUtilisateur());
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    idPaiement = rs.getInt(1);
                }
            }

            JournalAudit.enregistrer(conn, comptable, "ENREGISTREMENT_PAIEMENT", "PAIEMENT_CLIENT",
                    idPaiement, numero, "Montant=" + montant + ", Mode=" + modeAffectation, ip);

            if ("FIFO".equalsIgnoreCase(modeAffectation)) {
                appliquerFifoInterne(conn, idPaiement, comptable, ip);
            } else if ("MANUEL".equalsIgnoreCase(modeAffectation) && affectationsManuelles != null && !affectationsManuelles.isEmpty()) {
                appliquerManuelInterne(conn, idPaiement, affectationsManuelles, comptable, ip);
            }

            conn.commit();
            return idPaiement;
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    public static void affecterExistant(int idPaiement, String mode, Map<Integer, BigDecimal> affectationsManuelles,
                                        Utilisateur comptable, String ip) throws SQLException {
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);
            if ("FIFO".equalsIgnoreCase(mode)) {
                appliquerFifoInterne(conn, idPaiement, comptable, ip);
            } else {
                appliquerManuelInterne(conn, idPaiement, affectationsManuelles, comptable, ip);
            }
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    private static void appliquerFifoInterne(Connection conn, int idPaiement, Utilisateur comptable, String ip) throws SQLException {
        int idClient;
        String numPay;
        BigDecimal disponible;
        String statutPay;
        try (PreparedStatement psP = conn.prepareStatement(
                "SELECT id_client, numero, montant_non_affecte, statut FROM paiement_client WHERE id_paiement = ? FOR UPDATE")) {
            psP.setInt(1, idPaiement);
            try (ResultSet rs = psP.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("Paiement introuvable.");
                }
                idClient = rs.getInt("id_client");
                numPay = rs.getString("numero");
                disponible = rs.getBigDecimal("montant_non_affecte");
                statutPay = rs.getString("statut");
            }
        }
        if (!"ENREGISTRE".equals(statutPay) || disponible.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        // D083 : FIFO par date d'émission de facture la plus ancienne en premier
        String sqlFac = "SELECT id_facture, numero, solde_restant FROM facture_client "
                + "WHERE id_client = ? AND statut_document = 'EMISE' AND solde_restant > 0 "
                + "ORDER BY date_facture ASC, id_facture ASC FOR UPDATE";
        try (PreparedStatement psF = conn.prepareStatement(sqlFac)) {
            psF.setInt(1, idClient);
            try (ResultSet rs = psF.executeQuery()) {
                while (rs.next() && disponible.compareTo(BigDecimal.ZERO) > 0) {
                    int idFac = rs.getInt("id_facture");
                    String facNum = rs.getString("numero");
                    BigDecimal solde = rs.getBigDecimal("solde_restant");
                    BigDecimal aAffecter = disponible.min(solde).setScale(3, RoundingMode.HALF_UP);
                    if (aAffecter.compareTo(BigDecimal.ZERO) <= 0) {
                        continue;
                    }
                    insererAffectationEtMaj(conn, idPaiement, idFac, aAffecter, "AUTOMATIQUE_FIFO", comptable);
                    JournalAudit.enregistrer(conn, comptable, "AFFECTATION_PAIEMENT_FIFO", "AFFECTATION_PAIEMENT",
                            idFac, facNum, "Paiement " + numPay + " : " + aAffecter, ip);
                    disponible = disponible.subtract(aAffecter);
                }
            }
        }
        recalculerStatutPaiement(conn, idPaiement);
    }

    private static void appliquerManuelInterne(Connection conn, int idPaiement, Map<Integer, BigDecimal> lignes,
                                               Utilisateur comptable, String ip) throws SQLException {
        if (lignes == null || lignes.isEmpty()) {
            throw new IllegalArgumentException("Veuillez indiquer au moins une facture et un montant à affecter.");
        }
        int idClient;
        String numPay;
        BigDecimal disponible;
        String statutPay;
        try (PreparedStatement psP = conn.prepareStatement(
                "SELECT id_client, numero, montant_non_affecte, statut FROM paiement_client WHERE id_paiement = ? FOR UPDATE")) {
            psP.setInt(1, idPaiement);
            try (ResultSet rs = psP.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("Paiement introuvable.");
                }
                idClient = rs.getInt("id_client");
                numPay = rs.getString("numero");
                disponible = rs.getBigDecimal("montant_non_affecte");
                statutPay = rs.getString("statut");
            }
        }
        if (!"ENREGISTRE".equals(statutPay)) {
            throw new IllegalStateException("Un paiement annulé ne peut pas être affecté.");
        }

        for (Map.Entry<Integer, BigDecimal> entry : lignes.entrySet()) {
            int idFac = entry.getKey();
            BigDecimal mnt = TvaCalculUtil.safe(entry.getValue()).setScale(3, RoundingMode.HALF_UP);
            if (mnt.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            if (mnt.compareTo(disponible) > 0) {
                throw new IllegalArgumentException("Le total affecté dépasse le solde disponible du paiement (" + disponible + ").");
            }

            String facNum;
            int facClient;
            String facDocStatut;
            BigDecimal facSolde;
            try (PreparedStatement psF = conn.prepareStatement(
                    "SELECT numero, id_client, statut_document, solde_restant FROM facture_client WHERE id_facture = ? FOR UPDATE")) {
                psF.setInt(1, idFac);
                try (ResultSet rs = psF.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Facture #" + idFac + " introuvable.");
                    }
                    facNum = rs.getString("numero");
                    facClient = rs.getInt("id_client");
                    facDocStatut = rs.getString("statut_document");
                    facSolde = rs.getBigDecimal("solde_restant");
                }
            }
            if (facClient != idClient || !"EMISE".equals(facDocStatut)) {
                throw new IllegalArgumentException("La facture " + facNum + " n'est pas éligible pour ce client.");
            }
            if (mnt.compareTo(facSolde) > 0) {
                throw new IllegalArgumentException("Le montant (" + mnt + ") dépasse le reste à payer de la facture "
                        + facNum + " (" + facSolde + ").");
            }

            insererAffectationEtMaj(conn, idPaiement, idFac, mnt, "MANUEL", comptable);
            JournalAudit.enregistrer(conn, comptable, "AFFECTATION_PAIEMENT_MANUELLE", "AFFECTATION_PAIEMENT",
                    idFac, facNum, "Paiement " + numPay + " : " + mnt, ip);
            disponible = disponible.subtract(mnt);
        }
        recalculerStatutPaiement(conn, idPaiement);
    }

    private static void insererAffectationEtMaj(Connection conn, int idPaiement, int idFacture,
                                                BigDecimal montant, String mode, Utilisateur comptable) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO affectation_paiement (id_paiement, id_facture, montant_affecte, mode_affectation, statut, id_utilisateur) "
                + "VALUES (?, ?, ?, ?, 'ACTIVE', ?)")) {
            ps.setInt(1, idPaiement);
            ps.setInt(2, idFacture);
            ps.setBigDecimal(3, montant);
            ps.setString(4, mode);
            ps.setInt(5, comptable.getIdUtilisateur());
            ps.executeUpdate();
        }
        FactureClient.recalculerSoldes(conn, idFacture);
    }

    private static void recalculerStatutPaiement(Connection conn, int idPaiement) throws SQLException {
        BigDecimal total;
        BigDecimal affecte = BigDecimal.ZERO;
        try (PreparedStatement psP = conn.prepareStatement(
                "SELECT montant_total FROM paiement_client WHERE id_paiement = ? FOR UPDATE")) {
            psP.setInt(1, idPaiement);
            try (ResultSet rs = psP.executeQuery()) {
                rs.next();
                total = rs.getBigDecimal("montant_total");
            }
        }
        try (PreparedStatement psA = conn.prepareStatement(
                "SELECT COALESCE(SUM(montant_affecte), 0) FROM affectation_paiement WHERE id_paiement = ? AND statut = 'ACTIVE'")) {
            psA.setInt(1, idPaiement);
            try (ResultSet rs = psA.executeQuery()) {
                if (rs.next()) {
                    affecte = TvaCalculUtil.safe(rs.getBigDecimal(1)).setScale(3, RoundingMode.HALF_UP);
                }
            }
        }
        BigDecimal nonAffecte = total.subtract(affecte).max(BigDecimal.ZERO).setScale(3, RoundingMode.HALF_UP);
        String stAff;
        if (affecte.compareTo(BigDecimal.ZERO) == 0) {
            stAff = "NON_AFFECTE";
        } else if (nonAffecte.compareTo(BigDecimal.ZERO) == 0) {
            stAff = "TOTALEMENT_AFFECTE";
        } else {
            stAff = "PARTIELLEMENT_AFFECTE";
        }
        try (PreparedStatement psUp = conn.prepareStatement(
                "UPDATE paiement_client SET montant_affecte = ?, montant_non_affecte = ?, statut_affectation = ? WHERE id_paiement = ?")) {
            psUp.setBigDecimal(1, affecte);
            psUp.setBigDecimal(2, nonAffecte);
            psUp.setString(3, stAff);
            psUp.setInt(4, idPaiement);
            psUp.executeUpdate();
        }
    }

    /**
     * Seul l'Administrateur peut annuler un paiement client, avec motif obligatoire (D006, D059).
     */
    public static void annuler(int idPaiement, String motif, Utilisateur admin, String ip) throws SQLException {
        if (!Utilisateur.ROLE_ADMINISTRATEUR.equals(admin.getRole())) {
            throw new SecurityException("Seul l'Administrateur peut annuler un paiement client (D059).");
        }
        if (motif == null || motif.isBlank()) {
            throw new IllegalArgumentException("Un motif obligatoire est requis pour annuler un paiement.");
        }
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);

            String numero;
            String statut;
            try (PreparedStatement psP = conn.prepareStatement(
                    "SELECT numero, statut FROM paiement_client WHERE id_paiement = ? FOR UPDATE")) {
                psP.setInt(1, idPaiement);
                try (ResultSet rs = psP.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Paiement introuvable.");
                    }
                    numero = rs.getString("numero");
                    statut = rs.getString("statut");
                }
            }
            if ("ANNULE".equals(statut)) {
                throw new IllegalStateException("Ce paiement est déjà annulé.");
            }

            Set<Integer> facturesImpactees = new LinkedHashSet<>();
            try (PreparedStatement psA = conn.prepareStatement(
                    "UPDATE affectation_paiement SET statut = 'ANNULEE' WHERE id_paiement = ? AND statut = 'ACTIVE' RETURNING id_facture")) {
                psA.setInt(1, idPaiement);
                try (ResultSet rs = psA.executeQuery()) {
                    while (rs.next()) {
                        facturesImpactees.add(rs.getInt("id_facture"));
                    }
                }
            }

            try (PreparedStatement psUp = conn.prepareStatement(
                    "UPDATE paiement_client SET statut = 'ANNULE', montant_affecte = 0, montant_non_affecte = 0, "
                    + "statut_affectation = 'NON_AFFECTE', motif_annulation = ?, id_annulateur = ?, date_annulation = CURRENT_TIMESTAMP "
                    + "WHERE id_paiement = ?")) {
                psUp.setString(1, motif.trim());
                psUp.setInt(2, admin.getIdUtilisateur());
                psUp.setInt(3, idPaiement);
                psUp.executeUpdate();
            }

            for (Integer idFac : facturesImpactees) {
                FactureClient.recalculerSoldes(conn, idFac);
            }

            JournalAudit.enregistrer(conn, admin, "ANNULATION_PAIEMENT", "PAIEMENT_CLIENT",
                    idPaiement, numero, motif.trim(), ip);
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }
}

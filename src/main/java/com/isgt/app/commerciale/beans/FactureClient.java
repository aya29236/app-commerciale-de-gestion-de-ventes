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
 * JavaBean FactureClient : génération manuelle depuis un BL confirmé (D001, D004),
 * TVA par catégorie (W09, W10) et annulation contrôlée (W07, O06).
 */
public class FactureClient implements Serializable {

    public static final String STATUT_DOC_EMISE = "EMISE";
    public static final String STATUT_DOC_ANNULEE = "ANNULEE";

    public static final String STATUT_PAIEMENT_NON_PAYEE = "NON_PAYEE";
    public static final String STATUT_PAIEMENT_PARTIELLE = "PARTIELLEMENT_PAYEE";
    public static final String STATUT_PAIEMENT_PAYEE = "PAYEE";

    public static class LigneFacture implements Serializable {
        private int idLigneFacture;
        private int idFacture;
        private int idLigneBl;
        private int idProduit;
        private String produitReference;
        private String produitDesignation;
        private int quantiteFacturee;
        private BigDecimal prixUnitaireHt = BigDecimal.ZERO;
        private BigDecimal remiseHt = BigDecimal.ZERO;
        private BigDecimal tauxTva = BigDecimal.ZERO;
        private BigDecimal montantHt = BigDecimal.ZERO;
        private BigDecimal montantTva = BigDecimal.ZERO;
        private BigDecimal montantTtc = BigDecimal.ZERO;

        public int getIdLigneFacture() { return idLigneFacture; }
        public void setIdLigneFacture(int idLigneFacture) { this.idLigneFacture = idLigneFacture; }
        public int getIdFacture() { return idFacture; }
        public void setIdFacture(int idFacture) { this.idFacture = idFacture; }
        public int getIdLigneBl() { return idLigneBl; }
        public void setIdLigneBl(int idLigneBl) { this.idLigneBl = idLigneBl; }
        public int getIdProduit() { return idProduit; }
        public void setIdProduit(int idProduit) { this.idProduit = idProduit; }
        public String getProduitReference() { return produitReference; }
        public void setProduitReference(String produitReference) { this.produitReference = produitReference; }
        public String getProduitDesignation() { return produitDesignation; }
        public void setProduitDesignation(String produitDesignation) { this.produitDesignation = produitDesignation; }
        public int getQuantiteFacturee() { return quantiteFacturee; }
        public void setQuantiteFacturee(int quantiteFacturee) { this.quantiteFacturee = quantiteFacturee; }
        public BigDecimal getPrixUnitaireHt() { return prixUnitaireHt; }
        public void setPrixUnitaireHt(BigDecimal prixUnitaireHt) { this.prixUnitaireHt = prixUnitaireHt; }
        public BigDecimal getRemiseHt() { return remiseHt; }
        public void setRemiseHt(BigDecimal remiseHt) { this.remiseHt = remiseHt; }
        public BigDecimal getTauxTva() { return tauxTva; }
        public void setTauxTva(BigDecimal tauxTva) { this.tauxTva = tauxTva; }
        public BigDecimal getMontantHt() { return montantHt; }
        public void setMontantHt(BigDecimal montantHt) { this.montantHt = montantHt; }
        public BigDecimal getMontantTva() { return montantTva; }
        public void setMontantTva(BigDecimal montantTva) { this.montantTva = montantTva; }
        public BigDecimal getMontantTtc() { return montantTtc; }
        public void setMontantTtc(BigDecimal montantTtc) { this.montantTtc = montantTtc; }
    }

    private int idFacture;
    private String numero;
    private Date dateFacture;
    private int idBl;
    private String blNumero;
    private int idCommande;
    private String commandeNumero;
    private int idClient;
    private String clientNom;
    private BigDecimal sousTotalHt = BigDecimal.ZERO;
    private BigDecimal remiseHt = BigDecimal.ZERO;
    private BigDecimal fraisLivraisonHt = BigDecimal.ZERO;
    private BigDecimal tauxTvaLivraison = BigDecimal.ZERO;
    private BigDecimal montantHt = BigDecimal.ZERO;
    private BigDecimal montantTva = BigDecimal.ZERO;
    private BigDecimal montantTtc = BigDecimal.ZERO;
    private BigDecimal montantPaye = BigDecimal.ZERO;
    private BigDecimal montantAvoirs = BigDecimal.ZERO;
    private BigDecimal soldeRestant = BigDecimal.ZERO;
    private String statutDocument = STATUT_DOC_EMISE;
    private String statutPaiement = STATUT_PAIEMENT_NON_PAYEE;
    private String motifAnnulation;
    private int idComptable;
    private String comptableEmail;
    private Timestamp dateAnnulation;
    private Timestamp dateCreation;
    private List<LigneFacture> lignes = new ArrayList<>();

    public FactureClient() {
    }

    public int getIdFacture() { return idFacture; }
    public void setIdFacture(int idFacture) { this.idFacture = idFacture; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public Date getDateFacture() { return dateFacture; }
    public void setDateFacture(Date dateFacture) { this.dateFacture = dateFacture; }
    public int getIdBl() { return idBl; }
    public void setIdBl(int idBl) { this.idBl = idBl; }
    public String getBlNumero() { return blNumero; }
    public void setBlNumero(String blNumero) { this.blNumero = blNumero; }
    public int getIdCommande() { return idCommande; }
    public void setIdCommande(int idCommande) { this.idCommande = idCommande; }
    public String getCommandeNumero() { return commandeNumero; }
    public void setCommandeNumero(String commandeNumero) { this.commandeNumero = commandeNumero; }
    public int getIdClient() { return idClient; }
    public void setIdClient(int idClient) { this.idClient = idClient; }
    public String getClientNom() { return clientNom; }
    public void setClientNom(String clientNom) { this.clientNom = clientNom; }
    public BigDecimal getSousTotalHt() { return sousTotalHt; }
    public void setSousTotalHt(BigDecimal sousTotalHt) { this.sousTotalHt = sousTotalHt; }
    public BigDecimal getRemiseHt() { return remiseHt; }
    public void setRemiseHt(BigDecimal remiseHt) { this.remiseHt = remiseHt; }
    public BigDecimal getFraisLivraisonHt() { return fraisLivraisonHt; }
    public void setFraisLivraisonHt(BigDecimal fraisLivraisonHt) { this.fraisLivraisonHt = fraisLivraisonHt; }
    public BigDecimal getTauxTvaLivraison() { return tauxTvaLivraison; }
    public void setTauxTvaLivraison(BigDecimal tauxTvaLivraison) { this.tauxTvaLivraison = tauxTvaLivraison; }
    public BigDecimal getMontantHt() { return montantHt; }
    public void setMontantHt(BigDecimal montantHt) { this.montantHt = montantHt; }
    public BigDecimal getMontantTva() { return montantTva; }
    public void setMontantTva(BigDecimal montantTva) { this.montantTva = montantTva; }
    public BigDecimal getMontantTtc() { return montantTtc; }
    public void setMontantTtc(BigDecimal montantTtc) { this.montantTtc = montantTtc; }
    public BigDecimal getMontantPaye() { return montantPaye; }
    public void setMontantPaye(BigDecimal montantPaye) { this.montantPaye = montantPaye; }
    public BigDecimal getMontantAvoirs() { return montantAvoirs; }
    public void setMontantAvoirs(BigDecimal montantAvoirs) { this.montantAvoirs = montantAvoirs; }
    public BigDecimal getSoldeRestant() { return soldeRestant; }
    public void setSoldeRestant(BigDecimal soldeRestant) { this.soldeRestant = soldeRestant; }
    public String getStatutDocument() { return statutDocument; }
    public void setStatutDocument(String statutDocument) { this.statutDocument = statutDocument; }
    public String getStatutPaiement() { return statutPaiement; }
    public void setStatutPaiement(String statutPaiement) { this.statutPaiement = statutPaiement; }
    public String getMotifAnnulation() { return motifAnnulation; }
    public void setMotifAnnulation(String motifAnnulation) { this.motifAnnulation = motifAnnulation; }
    public int getIdComptable() { return idComptable; }
    public void setIdComptable(int idComptable) { this.idComptable = idComptable; }
    public String getComptableEmail() { return comptableEmail; }
    public void setComptableEmail(String comptableEmail) { this.comptableEmail = comptableEmail; }
    public Timestamp getDateAnnulation() { return dateAnnulation; }
    public void setDateAnnulation(Timestamp dateAnnulation) { this.dateAnnulation = dateAnnulation; }
    public Timestamp getDateCreation() { return dateCreation; }
    public void setDateCreation(Timestamp dateCreation) { this.dateCreation = dateCreation; }
    public List<LigneFacture> getLignes() { return lignes; }
    public void setLignes(List<LigneFacture> lignes) { this.lignes = lignes; }

    private static FactureClient map(ResultSet rs) throws SQLException {
        FactureClient f = new FactureClient();
        f.setIdFacture(rs.getInt("id_facture"));
        f.setNumero(rs.getString("numero"));
        f.setDateFacture(rs.getDate("date_facture"));
        f.setIdBl(rs.getInt("id_bl"));
        f.setBlNumero(rs.getString("bl_num"));
        f.setIdCommande(rs.getInt("id_commande"));
        f.setCommandeNumero(rs.getString("cmd_num"));
        f.setIdClient(rs.getInt("id_client"));
        f.setClientNom(rs.getString("cl_nom"));
        f.setSousTotalHt(rs.getBigDecimal("sous_total_ht"));
        f.setRemiseHt(rs.getBigDecimal("remise_ht"));
        f.setFraisLivraisonHt(rs.getBigDecimal("frais_livraison_ht"));
        f.setTauxTvaLivraison(rs.getBigDecimal("taux_tva_livraison"));
        f.setMontantHt(rs.getBigDecimal("montant_ht"));
        f.setMontantTva(rs.getBigDecimal("montant_tva"));
        f.setMontantTtc(rs.getBigDecimal("montant_ttc"));
        f.setMontantPaye(rs.getBigDecimal("montant_paye"));
        f.setMontantAvoirs(rs.getBigDecimal("montant_avoirs"));
        f.setSoldeRestant(rs.getBigDecimal("solde_restant"));
        f.setStatutDocument(rs.getString("statut_document"));
        f.setStatutPaiement(rs.getString("statut_paiement"));
        f.setMotifAnnulation(rs.getString("motif_annulation"));
        f.setIdComptable(rs.getInt("id_comptable"));
        f.setComptableEmail(rs.getString("comp_email"));
        f.setDateAnnulation(rs.getTimestamp("date_annulation"));
        f.setDateCreation(rs.getTimestamp("date_creation"));
        return f;
    }

    private static final String BASE_SELECT =
            "SELECT f.*, bl.numero AS bl_num, cmd.numero AS cmd_num, cl.raison_sociale AS cl_nom, u.email AS comp_email "
            + "FROM facture_client f "
            + "JOIN bon_livraison bl ON bl.id_bl = f.id_bl "
            + "JOIN commande cmd ON cmd.id_commande = f.id_commande "
            + "JOIN client cl ON cl.id_client = f.id_client "
            + "JOIN utilisateur u ON u.id_utilisateur = f.id_comptable ";

    public static List<FactureClient> rechercher(String motCle, Integer idClient, String statutPaiement,
                                                 String statutDocument, int page, int taille) throws SQLException {
        List<FactureClient> liste = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT + " WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        appliquerFiltres(sql, params, motCle, idClient, statutPaiement, statutDocument);
        sql.append(" ORDER BY f.date_facture DESC, f.id_facture DESC LIMIT ? OFFSET ?");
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

    public static int compter(String motCle, Integer idClient, String statutPaiement, String statutDocument) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) FROM facture_client f JOIN client cl ON cl.id_client = f.id_client WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        appliquerFiltres(sql, params, motCle, idClient, statutPaiement, statutDocument);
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

    private static void appliquerFiltres(StringBuilder sql, List<Object> params, String motCle,
                                         Integer idClient, String statutPaiement, String statutDocument) {
        if (motCle != null && !motCle.isBlank()) {
            String like = "%" + motCle.trim().toLowerCase() + "%";
            sql.append(" AND (LOWER(f.numero) LIKE ? OR LOWER(cl.raison_sociale) LIKE ?) ");
            params.add(like);
            params.add(like);
        }
        if (idClient != null && idClient > 0) {
            sql.append(" AND f.id_client = ? ");
            params.add(idClient);
        }
        if (statutPaiement != null && !statutPaiement.isBlank()) {
            sql.append(" AND f.statut_paiement = ? ");
            params.add(statutPaiement.trim());
        }
        if (statutDocument != null && !statutDocument.isBlank()) {
            sql.append(" AND f.statut_document = ? ");
            params.add(statutDocument.trim());
        }
    }

    public static FactureClient trouverAvecDetails(int idFacture) throws SQLException {
        try (Connection conn = Connexion.getConnection()) {
            FactureClient f = null;
            try (PreparedStatement ps = conn.prepareStatement(BASE_SELECT + " WHERE f.id_facture = ?")) {
                ps.setInt(1, idFacture);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        f = map(rs);
                    }
                }
            }
            if (f == null) {
                return null;
            }
            try (PreparedStatement psL = conn.prepareStatement(
                    "SELECT lf.*, p.reference AS prod_ref, p.designation AS prod_des "
                    + "FROM ligne_facture lf JOIN produit p ON p.id_produit = lf.id_produit "
                    + "WHERE lf.id_facture = ? ORDER BY lf.id_ligne_facture ASC")) {
                psL.setInt(1, idFacture);
                try (ResultSet rs = psL.executeQuery()) {
                    while (rs.next()) {
                        LigneFacture lf = new LigneFacture();
                        lf.setIdLigneFacture(rs.getInt("id_ligne_facture"));
                        lf.setIdFacture(rs.getInt("id_facture"));
                        lf.setIdLigneBl(rs.getInt("id_ligne_bl"));
                        lf.setIdProduit(rs.getInt("id_produit"));
                        lf.setProduitReference(rs.getString("prod_ref"));
                        lf.setProduitDesignation(rs.getString("prod_des"));
                        lf.setQuantiteFacturee(rs.getInt("quantite_facturee"));
                        lf.setPrixUnitaireHt(rs.getBigDecimal("prix_unitaire_ht"));
                        lf.setRemiseHt(rs.getBigDecimal("remise_ht"));
                        lf.setTauxTva(rs.getBigDecimal("taux_tva"));
                        lf.setMontantHt(rs.getBigDecimal("montant_ht"));
                        lf.setMontantTva(rs.getBigDecimal("montant_tva"));
                        lf.setMontantTtc(rs.getBigDecimal("montant_ttc"));
                        f.getLignes().add(lf);
                    }
                }
            }
            return f;
        }
    }

    /**
     * Génère manuellement une facture depuis un BL confirmé et éligible (D001, D004, W09, W10).
     */
    public static int genererDepuisBl(int idBl, Date dateFacture, Utilisateur comptable, String ip) throws SQLException {
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);

            int idCommande;
            int idClient;
            String blStatut;
            BigDecimal fraisLiv;
            BigDecimal tauxLiv;
            try (PreparedStatement psBl = conn.prepareStatement(
                    "SELECT id_commande, id_client, statut, frais_livraison_ht, taux_tva_livraison "
                    + "FROM bon_livraison WHERE id_bl = ? FOR UPDATE")) {
                psBl.setInt(1, idBl);
                try (ResultSet rs = psBl.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Bon de livraison introuvable.");
                    }
                    idCommande = rs.getInt("id_commande");
                    idClient = rs.getInt("id_client");
                    blStatut = rs.getString("statut");
                    fraisLiv = rs.getBigDecimal("frais_livraison_ht");
                    tauxLiv = rs.getBigDecimal("taux_tva_livraison");
                }
            }

            if (!BonLivraison.STATUT_CONFIRME.equals(blStatut)) {
                throw new IllegalStateException("Seul un bon de livraison confirmé peut être facturé.");
            }

            try (PreparedStatement psCheck = conn.prepareStatement(
                    "SELECT 1 FROM facture_client WHERE id_bl = ? AND statut_document = 'EMISE'")) {
                psCheck.setInt(1, idBl);
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (rs.next()) {
                        throw new IllegalStateException("Ce bon de livraison a déjà été facturé (D001).");
                    }
                }
            }

            List<TvaCalculUtil.LigneInput> calcLignes = new ArrayList<>();
            List<BigDecimal> remisesLignes = new ArrayList<>();
            List<int[]> idsLignes = new ArrayList<>(); // [id_ligne_bl, id_produit]

            String sqlL = "SELECT lbl.id_ligne_bl, lbl.id_produit, lbl.quantite_livree, lbl.prix_unitaire_ht, lbl.taux_tva, "
                    + "lc.quantite_commandee, lc.remise_allouee_ht "
                    + "FROM ligne_bon_livraison lbl "
                    + "JOIN ligne_commande lc ON lc.id_ligne_commande = lbl.id_ligne_commande "
                    + "WHERE lbl.id_bl = ? ORDER BY lbl.id_ligne_bl ASC";
            try (PreparedStatement psL = conn.prepareStatement(sqlL)) {
                psL.setInt(1, idBl);
                try (ResultSet rs = psL.executeQuery()) {
                    while (rs.next()) {
                        int qLiv = rs.getInt("quantite_livree");
                        int qCmd = rs.getInt("quantite_commandee");
                        BigDecimal remiseCmd = TvaCalculUtil.safe(rs.getBigDecimal("remise_allouee_ht"));
                        BigDecimal remiseProp = qCmd > 0
                                ? remiseCmd.multiply(BigDecimal.valueOf(qLiv)).divide(BigDecimal.valueOf(qCmd), 3, RoundingMode.HALF_UP)
                                : BigDecimal.ZERO.setScale(3, RoundingMode.HALF_UP);

                        calcLignes.add(new TvaCalculUtil.LigneInput(
                                rs.getBigDecimal("prix_unitaire_ht"), qLiv, rs.getBigDecimal("taux_tva")));
                        remisesLignes.add(remiseProp);
                        idsLignes.add(new int[]{rs.getInt("id_ligne_bl"), rs.getInt("id_produit")});
                    }
                }
            }
            if (calcLignes.isEmpty()) {
                throw new IllegalStateException("Le BL ne contient aucune ligne à facturer.");
            }

            TvaCalculUtil.ResultatCalcul res = TvaCalculUtil.calculerAvecRemisesLignes(
                    calcLignes, remisesLignes, fraisLiv, tauxLiv);

            String numero = NumeroUtil.genererNumero(conn, "FACTURE_CLIENT", "FAC");
            int idFacture;
            String sqlIns = "INSERT INTO facture_client (numero, date_facture, id_bl, id_commande, id_client, "
                    + "sous_total_ht, remise_ht, frais_livraison_ht, taux_tva_livraison, montant_ht, "
                    + "montant_tva, montant_ttc, montant_paye, montant_avoirs, solde_restant, "
                    + "statut_document, statut_paiement, id_comptable) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, 0, ?, 'EMISE', 'NON_PAYEE', ?) RETURNING id_facture";
            try (PreparedStatement psF = conn.prepareStatement(sqlIns)) {
                psF.setString(1, numero);
                psF.setDate(2, dateFacture != null ? dateFacture : Date.valueOf(LocalDate.now()));
                psF.setInt(3, idBl);
                psF.setInt(4, idCommande);
                psF.setInt(5, idClient);
                psF.setBigDecimal(6, res.sousTotalHt);
                psF.setBigDecimal(7, res.remiseTotaleHt);
                psF.setBigDecimal(8, res.fraisLivraisonHt);
                psF.setBigDecimal(9, TvaCalculUtil.safe(tauxLiv));
                psF.setBigDecimal(10, res.montantHt);
                psF.setBigDecimal(11, res.montantTva);
                psF.setBigDecimal(12, res.montantTtc);
                psF.setBigDecimal(13, res.montantTtc);
                psF.setInt(14, comptable.getIdUtilisateur());
                try (ResultSet rs = psF.executeQuery()) {
                    rs.next();
                    idFacture = rs.getInt(1);
                }
            }

            String sqlLf = "INSERT INTO ligne_facture (id_facture, id_ligne_bl, id_produit, quantite_facturee, "
                    + "prix_unitaire_ht, remise_ht, taux_tva, montant_ht, montant_tva, montant_ttc) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement psLf = conn.prepareStatement(sqlLf)) {
                for (int i = 0; i < calcLignes.size(); i++) {
                    TvaCalculUtil.LigneInput li = calcLignes.get(i);
                    BigDecimal rem = res.remisesParLigne.get(i);
                    BigDecimal ht = li.getSousTotalHt().subtract(rem).setScale(3, RoundingMode.HALF_UP);
                    BigDecimal tva = ht.multiply(li.tauxTva).divide(new BigDecimal("100"), 3, RoundingMode.HALF_UP);
                    BigDecimal ttc = ht.add(tva).setScale(3, RoundingMode.HALF_UP);

                    psLf.setInt(1, idFacture);
                    psLf.setInt(2, idsLignes.get(i)[0]);
                    psLf.setInt(3, idsLignes.get(i)[1]);
                    psLf.setInt(4, li.quantite);
                    psLf.setBigDecimal(5, li.prixUnitaireHt);
                    psLf.setBigDecimal(6, rem);
                    psLf.setBigDecimal(7, li.tauxTva);
                    psLf.setBigDecimal(8, ht);
                    psLf.setBigDecimal(9, tva);
                    psLf.setBigDecimal(10, ttc);
                    psLf.addBatch();
                }
                psLf.executeBatch();
            }

            JournalAudit.enregistrer(conn, comptable, "EMISSION_FACTURE", "FACTURE_CLIENT",
                    idFacture, numero, "BL #" + idBl + ", TTC=" + res.montantTtc, ip);
            conn.commit();
            return idFacture;
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    /**
     * Annulation contrôlée d'une facture par le Comptable (W07, O06).
     * Bloquée tant que des paiements affectés actifs, avoirs non annulés ou remboursements actifs existent.
     */
    public static void annuler(int idFacture, String motif, Utilisateur comptable, String ip) throws SQLException {
        if (motif == null || motif.isBlank()) {
            throw new IllegalArgumentException("Un motif obligatoire est requis pour annuler une facture (W07).");
        }
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);

            String numero;
            String statutDoc;
            try (PreparedStatement psF = conn.prepareStatement(
                    "SELECT numero, statut_document FROM facture_client WHERE id_facture = ? FOR UPDATE")) {
                psF.setInt(1, idFacture);
                try (ResultSet rs = psF.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Facture introuvable.");
                    }
                    numero = rs.getString("numero");
                    statutDoc = rs.getString("statut_document");
                }
            }
            if (!STATUT_DOC_EMISE.equals(statutDoc)) {
                throw new IllegalStateException("Cette facture est déjà annulée.");
            }

            // O06 : vérifier absence de paiements affectés actifs, avoirs actifs ou remboursements actifs
            try (PreparedStatement psP = conn.prepareStatement(
                    "SELECT COUNT(*) FROM affectation_paiement WHERE id_facture = ? AND statut = 'ACTIVE'")) {
                psP.setInt(1, idFacture);
                try (ResultSet rs = psP.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new IllegalStateException("Annulation bloquée (O06) : des paiements affectés actifs existent. "
                                + "L'Administrateur doit d'abord annuler ces paiements.");
                    }
                }
            }
            try (PreparedStatement psA = conn.prepareStatement(
                    "SELECT COUNT(*) FROM avoir_client WHERE id_facture = ? AND statut IN ('BROUILLON', 'EMIS')")) {
                psA.setInt(1, idFacture);
                try (ResultSet rs = psA.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new IllegalStateException("Annulation bloquée (O06) : un avoir actif est lié à cette facture. "
                                + "L'Administrateur doit d'abord annuler l'avoir.");
                    }
                }
            }
            try (PreparedStatement psR = conn.prepareStatement(
                    "SELECT COUNT(*) FROM remboursement WHERE id_facture = ? AND statut IN ('BROUILLON', 'EN_ATTENTE_APPROBATION', 'APPROUVE', 'EXECUTE')")) {
                psR.setInt(1, idFacture);
                try (ResultSet rs = psR.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new IllegalStateException("Annulation bloquée (O06) : un remboursement actif est lié à cette facture.");
                    }
                }
            }

            try (PreparedStatement psUp = conn.prepareStatement(
                    "UPDATE facture_client SET statut_document = 'ANNULEE', motif_annulation = ?, "
                    + "solde_restant = 0, date_annulation = CURRENT_TIMESTAMP WHERE id_facture = ?")) {
                psUp.setString(1, motif.trim());
                psUp.setInt(2, idFacture);
                psUp.executeUpdate();
            }

            JournalAudit.enregistrer(conn, comptable, "ANNULATION_FACTURE", "FACTURE_CLIENT",
                    idFacture, numero, motif.trim(), ip);
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    /**
     * Recalcule montant_paye, montant_avoirs, solde_restant et statut_paiement d'une facture (Section 9.2).
     */
    public static void recalculerSoldes(Connection conn, int idFacture) throws SQLException {
        BigDecimal montantTtc;
        String statutDoc;
        try (PreparedStatement psF = conn.prepareStatement(
                "SELECT montant_ttc, statut_document FROM facture_client WHERE id_facture = ? FOR UPDATE")) {
            psF.setInt(1, idFacture);
            try (ResultSet rs = psF.executeQuery()) {
                if (!rs.next()) {
                    return;
                }
                montantTtc = rs.getBigDecimal("montant_ttc");
                statutDoc = rs.getString("statut_document");
            }
        }
        if (!STATUT_DOC_EMISE.equals(statutDoc)) {
            return;
        }

        BigDecimal totalPaye = BigDecimal.ZERO;
        try (PreparedStatement psP = conn.prepareStatement(
                "SELECT COALESCE(SUM(montant_affecte), 0) FROM affectation_paiement WHERE id_facture = ? AND statut = 'ACTIVE'")) {
            psP.setInt(1, idFacture);
            try (ResultSet rs = psP.executeQuery()) {
                if (rs.next()) {
                    totalPaye = TvaCalculUtil.safe(rs.getBigDecimal(1));
                }
            }
        }

        BigDecimal totalAvoirs = BigDecimal.ZERO;
        try (PreparedStatement psA = conn.prepareStatement(
                "SELECT COALESCE(SUM(montant_applique_facture), 0) FROM avoir_client WHERE id_facture = ? AND statut = 'EMIS'")) {
            psA.setInt(1, idFacture);
            try (ResultSet rs = psA.executeQuery()) {
                if (rs.next()) {
                    totalAvoirs = TvaCalculUtil.safe(rs.getBigDecimal(1));
                }
            }
        }

        BigDecimal solde = montantTtc.subtract(totalPaye).subtract(totalAvoirs).max(BigDecimal.ZERO).setScale(3, RoundingMode.HALF_UP);
        String statutPaiement;
        if (solde.compareTo(BigDecimal.ZERO) == 0) {
            statutPaiement = STATUT_PAIEMENT_PAYEE;
        } else if (totalPaye.add(totalAvoirs).compareTo(BigDecimal.ZERO) > 0) {
            statutPaiement = STATUT_PAIEMENT_PARTIELLE;
        } else {
            statutPaiement = STATUT_PAIEMENT_NON_PAYEE;
        }

        try (PreparedStatement psUp = conn.prepareStatement(
                "UPDATE facture_client SET montant_paye = ?, montant_avoirs = ?, solde_restant = ?, statut_paiement = ? WHERE id_facture = ?")) {
            psUp.setBigDecimal(1, totalPaye.setScale(3, RoundingMode.HALF_UP));
            psUp.setBigDecimal(2, totalAvoirs.setScale(3, RoundingMode.HALF_UP));
            psUp.setBigDecimal(3, solde);
            psUp.setString(4, statutPaiement);
            psUp.setInt(5, idFacture);
            psUp.executeUpdate();
        }
    }
}

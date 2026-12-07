package com.isgt.app.commerciale.beans;

import com.isgt.app.commerciale.utils.Connexion;
import com.isgt.app.commerciale.utils.NumeroUtil;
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
 * JavaBean BonLivraison : gestion des BL brouillons (D087) et confirmation atomique/idempotente (D043, D044, D073).
 */
public class BonLivraison implements Serializable {

    public static final String STATUT_BROUILLON = "BROUILLON";
    public static final String STATUT_CONFIRME = "CONFIRME";

    public static class LigneBl implements Serializable {
        private int idLigneBl;
        private int idBl;
        private int idLigneCommande;
        private int idProduit;
        private String produitReference;
        private String produitDesignation;
        private int quantiteLivree;
        private BigDecimal prixUnitaireHt = BigDecimal.ZERO;
        private BigDecimal tauxTva = BigDecimal.ZERO;

        public int getIdLigneBl() { return idLigneBl; }
        public void setIdLigneBl(int idLigneBl) { this.idLigneBl = idLigneBl; }
        public int getIdBl() { return idBl; }
        public void setIdBl(int idBl) { this.idBl = idBl; }
        public int getIdLigneCommande() { return idLigneCommande; }
        public void setIdLigneCommande(int idLigneCommande) { this.idLigneCommande = idLigneCommande; }
        public int getIdProduit() { return idProduit; }
        public void setIdProduit(int idProduit) { this.idProduit = idProduit; }
        public String getProduitReference() { return produitReference; }
        public void setProduitReference(String produitReference) { this.produitReference = produitReference; }
        public String getProduitDesignation() { return produitDesignation; }
        public void setProduitDesignation(String produitDesignation) { this.produitDesignation = produitDesignation; }
        public int getQuantiteLivree() { return quantiteLivree; }
        public void setQuantiteLivree(int quantiteLivree) { this.quantiteLivree = quantiteLivree; }
        public BigDecimal getPrixUnitaireHt() { return prixUnitaireHt; }
        public void setPrixUnitaireHt(BigDecimal prixUnitaireHt) { this.prixUnitaireHt = prixUnitaireHt; }
        public BigDecimal getTauxTva() { return tauxTva; }
        public void setTauxTva(BigDecimal tauxTva) { this.tauxTva = tauxTva; }
    }

    private int idBl;
    private String numero;
    private Date dateBl;
    private int idCommande;
    private String commandeNumero;
    private int idClient;
    private String clientNom;
    private String statut = STATUT_BROUILLON;
    private BigDecimal fraisLivraisonHt = BigDecimal.ZERO;
    private BigDecimal tauxTvaLivraison = BigDecimal.ZERO;
    private int idMagasinier;
    private String magasinierEmail;
    private Timestamp dateConfirmation;
    private Timestamp dateCreation;
    private Integer idFactureActive;
    private List<LigneBl> lignes = new ArrayList<>();

    public BonLivraison() {
    }

    public int getIdBl() { return idBl; }
    public void setIdBl(int idBl) { this.idBl = idBl; }

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public Date getDateBl() { return dateBl; }
    public void setDateBl(Date dateBl) { this.dateBl = dateBl; }

    public int getIdCommande() { return idCommande; }
    public void setIdCommande(int idCommande) { this.idCommande = idCommande; }

    public String getCommandeNumero() { return commandeNumero; }
    public void setCommandeNumero(String commandeNumero) { this.commandeNumero = commandeNumero; }

    public int getIdClient() { return idClient; }
    public void setIdClient(int idClient) { this.idClient = idClient; }

    public String getClientNom() { return clientNom; }
    public void setClientNom(String clientNom) { this.clientNom = clientNom; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public BigDecimal getFraisLivraisonHt() { return fraisLivraisonHt; }
    public void setFraisLivraisonHt(BigDecimal fraisLivraisonHt) { this.fraisLivraisonHt = fraisLivraisonHt; }

    public BigDecimal getTauxTvaLivraison() { return tauxTvaLivraison; }
    public void setTauxTvaLivraison(BigDecimal tauxTvaLivraison) { this.tauxTvaLivraison = tauxTvaLivraison; }

    public int getIdMagasinier() { return idMagasinier; }
    public void setIdMagasinier(int idMagasinier) { this.idMagasinier = idMagasinier; }

    public String getMagasinierEmail() { return magasinierEmail; }
    public void setMagasinierEmail(String magasinierEmail) { this.magasinierEmail = magasinierEmail; }

    public Timestamp getDateConfirmation() { return dateConfirmation; }
    public void setDateConfirmation(Timestamp dateConfirmation) { this.dateConfirmation = dateConfirmation; }

    public Timestamp getDateCreation() { return dateCreation; }
    public void setDateCreation(Timestamp dateCreation) { this.dateCreation = dateCreation; }

    public Integer getIdFactureActive() { return idFactureActive; }
    public void setIdFactureActive(Integer idFactureActive) { this.idFactureActive = idFactureActive; }

    public List<LigneBl> getLignes() { return lignes; }
    public void setLignes(List<LigneBl> lignes) { this.lignes = lignes; }

    private static BonLivraison map(ResultSet rs) throws SQLException {
        BonLivraison bl = new BonLivraison();
        bl.setIdBl(rs.getInt("id_bl"));
        bl.setNumero(rs.getString("numero"));
        bl.setDateBl(rs.getDate("date_bl"));
        bl.setIdCommande(rs.getInt("id_commande"));
        bl.setCommandeNumero(rs.getString("cmd_num"));
        bl.setIdClient(rs.getInt("id_client"));
        bl.setClientNom(rs.getString("cl_nom"));
        bl.setStatut(rs.getString("statut"));
        bl.setFraisLivraisonHt(rs.getBigDecimal("frais_livraison_ht"));
        bl.setTauxTvaLivraison(rs.getBigDecimal("taux_tva_livraison"));
        bl.setIdMagasinier(rs.getInt("id_magasinier"));
        bl.setMagasinierEmail(rs.getString("mag_email"));
        bl.setDateConfirmation(rs.getTimestamp("date_confirmation"));
        bl.setDateCreation(rs.getTimestamp("date_creation"));
        int idFac = rs.getInt("id_facture_active");
        bl.setIdFactureActive(rs.wasNull() ? null : idFac);
        return bl;
    }

    private static final String BASE_SELECT =
            "SELECT bl.*, cmd.numero AS cmd_num, cl.raison_sociale AS cl_nom, u.email AS mag_email, "
            + "(SELECT f.id_facture FROM facture_client f WHERE f.id_bl = bl.id_bl AND f.statut_document = 'EMISE' LIMIT 1) AS id_facture_active "
            + "FROM bon_livraison bl "
            + "JOIN commande cmd ON cmd.id_commande = bl.id_commande "
            + "JOIN client cl ON cl.id_client = bl.id_client "
            + "JOIN utilisateur u ON u.id_utilisateur = bl.id_magasinier ";

    public static List<BonLivraison> rechercher(String motCle, String statut, boolean facturablesSeulement,
                                                Integer idCommande, int page, int taille) throws SQLException {
        List<BonLivraison> liste = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT + " WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (motCle != null && !motCle.isBlank()) {
            String like = "%" + motCle.trim().toLowerCase() + "%";
            sql.append(" AND (LOWER(bl.numero) LIKE ? OR LOWER(cmd.numero) LIKE ? OR LOWER(cl.raison_sociale) LIKE ?) ");
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (statut != null && !statut.isBlank()) {
            sql.append(" AND bl.statut = ? ");
            params.add(statut.trim());
        }
        if (idCommande != null && idCommande > 0) {
            sql.append(" AND bl.id_commande = ? ");
            params.add(idCommande);
        }
        if (facturablesSeulement) {
            sql.append(" AND bl.statut = 'CONFIRME' AND NOT EXISTS (SELECT 1 FROM facture_client f WHERE f.id_bl = bl.id_bl AND f.statut_document = 'EMISE') ");
        }
        sql.append(" ORDER BY bl.date_bl DESC, bl.id_bl DESC LIMIT ? OFFSET ?");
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

    public static BonLivraison trouverAvecDetails(int idBl) throws SQLException {
        try (Connection conn = Connexion.getConnection()) {
            BonLivraison bl = null;
            try (PreparedStatement ps = conn.prepareStatement(BASE_SELECT + " WHERE bl.id_bl = ?")) {
                ps.setInt(1, idBl);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        bl = map(rs);
                    }
                }
            }
            if (bl == null) {
                return null;
            }
            try (PreparedStatement psL = conn.prepareStatement(
                    "SELECT lbl.*, p.reference AS prod_ref, p.designation AS prod_des "
                    + "FROM ligne_bon_livraison lbl JOIN produit p ON p.id_produit = lbl.id_produit "
                    + "WHERE lbl.id_bl = ? ORDER BY lbl.id_ligne_bl ASC")) {
                psL.setInt(1, idBl);
                try (ResultSet rs = psL.executeQuery()) {
                    while (rs.next()) {
                        LigneBl l = new LigneBl();
                        l.setIdLigneBl(rs.getInt("id_ligne_bl"));
                        l.setIdBl(rs.getInt("id_bl"));
                        l.setIdLigneCommande(rs.getInt("id_ligne_commande"));
                        l.setIdProduit(rs.getInt("id_produit"));
                        l.setProduitReference(rs.getString("prod_ref"));
                        l.setProduitDesignation(rs.getString("prod_des"));
                        l.setQuantiteLivree(rs.getInt("quantite_livree"));
                        l.setPrixUnitaireHt(rs.getBigDecimal("prix_unitaire_ht"));
                        l.setTauxTva(rs.getBigDecimal("taux_tva"));
                        bl.getLignes().add(l);
                    }
                }
            }
            return bl;
        }
    }

    /**
     * Crée un bon de livraison en BROUILLON (D007, D087).
     */
    public static int creerBrouillon(int idCommande, Date dateBl, BigDecimal fraisLivraisonHt,
                                     List<int[]> lignesCmdEtQte, Utilisateur magasinier, String ip) throws SQLException {
        if (lignesCmdEtQte == null || lignesCmdEtQte.isEmpty()) {
            throw new IllegalArgumentException("Un bon de livraison doit contenir au moins une ligne à livrer.");
        }
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);

            int idClient;
            String cmdStatut;
            BigDecimal cmdTauxLiv;
            try (PreparedStatement psC = conn.prepareStatement(
                    "SELECT id_client, statut, taux_tva_livraison FROM commande WHERE id_commande = ? FOR UPDATE")) {
                psC.setInt(1, idCommande);
                try (ResultSet rs = psC.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Commande introuvable.");
                    }
                    idClient = rs.getInt("id_client");
                    cmdStatut = rs.getString("statut");
                    cmdTauxLiv = rs.getBigDecimal("taux_tva_livraison");
                }
            }
            if (!Commande.STATUT_VALIDEE.equals(cmdStatut) && !Commande.STATUT_EN_COURS_LIVRAISON.equals(cmdStatut)) {
                throw new IllegalStateException("Impossible de créer un BL : la commande n'est pas validée ou est clôturée.");
            }

            String numero = NumeroUtil.genererNumero(conn, "BON_LIVRAISON", "BL");
            BigDecimal frais = fraisLivraisonHt != null && fraisLivraisonHt.compareTo(BigDecimal.ZERO) >= 0
                    ? fraisLivraisonHt : BigDecimal.ZERO;

            int idBl;
            try (PreparedStatement psBl = conn.prepareStatement(
                    "INSERT INTO bon_livraison (numero, date_bl, id_commande, id_client, statut, "
                    + "frais_livraison_ht, taux_tva_livraison, id_magasinier) "
                    + "VALUES (?, ?, ?, ?, 'BROUILLON', ?, ?, ?) RETURNING id_bl")) {
                psBl.setString(1, numero);
                psBl.setDate(2, dateBl != null ? dateBl : Date.valueOf(LocalDate.now()));
                psBl.setInt(3, idCommande);
                psBl.setInt(4, idClient);
                psBl.setBigDecimal(5, frais);
                psBl.setBigDecimal(6, cmdTauxLiv);
                psBl.setInt(7, magasinier.getIdUtilisateur());
                try (ResultSet rs = psBl.executeQuery()) {
                    rs.next();
                    idBl = rs.getInt(1);
                }
            }

            insererLignesBl(conn, idBl, idCommande, lignesCmdEtQte);

            JournalAudit.enregistrer(conn, magasinier, "CREATION_BL_BROUILLON", "BON_LIVRAISON",
                    idBl, numero, "Commande #" + idCommande, ip);
            conn.commit();
            return idBl;
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    public static void modifierBrouillon(int idBl, Date dateBl, BigDecimal fraisLivraisonHt,
                                         List<int[]> lignesCmdEtQte, Utilisateur magasinier, String ip) throws SQLException {
        if (lignesCmdEtQte == null || lignesCmdEtQte.isEmpty()) {
            throw new IllegalArgumentException("Un BL doit contenir au moins une ligne.");
        }
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);
            String numero;
            int idCommande;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT numero, id_commande, statut FROM bon_livraison WHERE id_bl = ? FOR UPDATE")) {
                ps.setInt(1, idBl);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("BL introuvable.");
                    }
                    if (!STATUT_BROUILLON.equals(rs.getString("statut"))) {
                        throw new IllegalStateException("Un BL confirmé est immuable et ne peut pas être modifié (D044, D087).");
                    }
                    numero = rs.getString("numero");
                    idCommande = rs.getInt("id_commande");
                }
            }

            try (PreparedStatement psDel = conn.prepareStatement("DELETE FROM ligne_bon_livraison WHERE id_bl = ?")) {
                psDel.setInt(1, idBl);
                psDel.executeUpdate();
            }

            try (PreparedStatement psUp = conn.prepareStatement(
                    "UPDATE bon_livraison SET date_bl = ?, frais_livraison_ht = ? WHERE id_bl = ?")) {
                psUp.setDate(1, dateBl != null ? dateBl : Date.valueOf(LocalDate.now()));
                psUp.setBigDecimal(2, fraisLivraisonHt != null && fraisLivraisonHt.compareTo(BigDecimal.ZERO) >= 0
                        ? fraisLivraisonHt : BigDecimal.ZERO);
                psUp.setInt(3, idBl);
                psUp.executeUpdate();
            }

            insererLignesBl(conn, idBl, idCommande, lignesCmdEtQte);

            JournalAudit.enregistrer(conn, magasinier, "MODIFICATION_BL_BROUILLON", "BON_LIVRAISON", idBl, numero, null, ip);
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    public static void supprimerBrouillon(int idBl, Utilisateur magasinier, String ip) throws SQLException {
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);
            String numero;
            try (PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM bon_livraison WHERE id_bl = ? AND statut = 'BROUILLON' RETURNING numero")) {
                ps.setInt(1, idBl);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalStateException("Seul un BL brouillon peut être supprimé (D044, D073, D087).");
                    }
                    numero = rs.getString("numero");
                }
            }
            JournalAudit.enregistrer(conn, magasinier, "SUPPRESSION_BL_BROUILLON", "BON_LIVRAISON", idBl, numero, null, ip);
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    private static void insererLignesBl(Connection conn, int idBl, int idCommande, List<int[]> lignesCmdEtQte) throws SQLException {
        for (int[] lq : lignesCmdEtQte) {
            int idLigneCmd = lq[0];
            int qte = lq[1];
            if (qte <= 0) {
                throw new IllegalArgumentException("La quantité livrée doit être strictement positive.");
            }
            try (PreparedStatement psLc = conn.prepareStatement(
                    "SELECT lc.id_produit, lc.quantite_commandee, lc.quantite_livree, lc.quantite_annulee, "
                    + "lc.prix_unitaire_ht, lc.taux_tva, "
                    + "COALESCE((SELECT SUM(lbl2.quantite_livree) FROM ligne_bon_livraison lbl2 "
                    + "  JOIN bon_livraison bl2 ON bl2.id_bl = lbl2.id_bl "
                    + "  WHERE lbl2.id_ligne_commande = lc.id_ligne_commande AND bl2.statut = 'BROUILLON' AND bl2.id_bl <> ?), 0) AS deja_brouillon "
                    + "FROM ligne_commande lc WHERE lc.id_ligne_commande = ? AND lc.id_commande = ?")) {
                psLc.setInt(1, idBl);
                psLc.setInt(2, idLigneCmd);
                psLc.setInt(3, idCommande);
                try (ResultSet rs = psLc.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Ligne de commande introuvable.");
                    }
                    int restant = rs.getInt("quantite_commandee") - rs.getInt("quantite_livree")
                            - rs.getInt("quantite_annulee") - rs.getInt("deja_brouillon");
                    if (qte > restant) {
                        throw new IllegalArgumentException("Quantité demandée (" + qte
                                + ") supérieure au reste à livrer (" + restant + ").");
                    }
                    try (PreparedStatement psIns = conn.prepareStatement(
                            "INSERT INTO ligne_bon_livraison (id_bl, id_ligne_commande, id_produit, quantite_livree, prix_unitaire_ht, taux_tva) "
                            + "VALUES (?, ?, ?, ?, ?, ?)")) {
                        psIns.setInt(1, idBl);
                        psIns.setInt(2, idLigneCmd);
                        psIns.setInt(3, rs.getInt("id_produit"));
                        psIns.setInt(4, qte);
                        psIns.setBigDecimal(5, rs.getBigDecimal("prix_unitaire_ht"));
                        psIns.setBigDecimal(6, rs.getBigDecimal("taux_tva"));
                        psIns.executeUpdate();
                    }
                }
            }
        }
    }

    /**
     * Confirmation atomique et idempotente d'un bon de livraison (D043, D044, UC52).
     * Retourne true si la confirmation a été effectuée, false si déjà confirmé (idempotence).
     */
    public static boolean confirmer(int idBl, Utilisateur magasinier, String ip) throws SQLException {
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);

            String numero;
            int idCommande;
            String statut;
            try (PreparedStatement psBl = conn.prepareStatement(
                    "SELECT numero, id_commande, statut FROM bon_livraison WHERE id_bl = ? FOR UPDATE")) {
                psBl.setInt(1, idBl);
                try (ResultSet rs = psBl.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Bon de livraison introuvable.");
                    }
                    numero = rs.getString("numero");
                    idCommande = rs.getInt("id_commande");
                    statut = rs.getString("statut");
                }
            }

            // Idempotence : une double soumission ne déduit jamais le stock deux fois
            if (STATUT_CONFIRME.equals(statut)) {
                conn.commit();
                return false;
            }

            String cmdStatut;
            try (PreparedStatement psCmd = conn.prepareStatement(
                    "SELECT statut FROM commande WHERE id_commande = ? FOR UPDATE")) {
                psCmd.setInt(1, idCommande);
                try (ResultSet rs = psCmd.executeQuery()) {
                    rs.next();
                    cmdStatut = rs.getString("statut");
                }
            }
            if (!Commande.STATUT_VALIDEE.equals(cmdStatut) && !Commande.STATUT_EN_COURS_LIVRAISON.equals(cmdStatut)) {
                throw new IllegalStateException("La commande n'est plus livrable (statut : " + cmdStatut + ").");
            }

            List<int[]> lignesBl = new ArrayList<>(); // [id_ligne_cmd, id_produit, qty_livree]
            try (PreparedStatement psL = conn.prepareStatement(
                    "SELECT id_ligne_commande, id_produit, quantite_livree "
                    + "FROM ligne_bon_livraison WHERE id_bl = ? ORDER BY id_produit ASC, id_ligne_bl ASC")) {
                psL.setInt(1, idBl);
                try (ResultSet rs = psL.executeQuery()) {
                    while (rs.next()) {
                        lignesBl.add(new int[]{
                            rs.getInt("id_ligne_commande"),
                            rs.getInt("id_produit"),
                            rs.getInt("quantite_livree")
                        });
                    }
                }
            }
            if (lignesBl.isEmpty()) {
                throw new IllegalStateException("Un BL vide ne peut pas être confirmé.");
            }

            for (int[] l : lignesBl) {
                int idLigneCmd = l[0];
                int idProd = l[1];
                int qLiv = l[2];

                int qCmd;
                int qDejaLiv;
                int qAnn;
                int qRes;
                try (PreparedStatement psLc = conn.prepareStatement(
                        "SELECT quantite_commandee, quantite_livree, quantite_annulee, quantite_reservee "
                        + "FROM ligne_commande WHERE id_ligne_commande = ? FOR UPDATE")) {
                    psLc.setInt(1, idLigneCmd);
                    try (ResultSet rs = psLc.executeQuery()) {
                        rs.next();
                        qCmd = rs.getInt("quantite_commandee");
                        qDejaLiv = rs.getInt("quantite_livree");
                        qAnn = rs.getInt("quantite_annulee");
                        qRes = rs.getInt("quantite_reservee");
                    }
                }
                int restantALivrer = qCmd - qDejaLiv - qAnn;
                if (qLiv > restantALivrer) {
                    throw new IllegalStateException("Quantité livrée (" + qLiv
                            + ") supérieure au restant à livrer (" + restantALivrer + ").");
                }

                int stockPhysique;
                int stockReserve;
                String prodRef;
                try (PreparedStatement psP = conn.prepareStatement(
                        "SELECT reference, stock_physique, stock_reserve FROM produit WHERE id_produit = ? FOR UPDATE")) {
                    psP.setInt(1, idProd);
                    try (ResultSet rs = psP.executeQuery()) {
                        rs.next();
                        prodRef = rs.getString("reference");
                        stockPhysique = rs.getInt("stock_physique");
                        stockReserve = rs.getInt("stock_reserve");
                    }
                }

                int resConsommee = Math.min(qLiv, qRes);
                int horsReservation = qLiv - resConsommee;
                int dispoHorsRes = Math.max(0, stockPhysique - stockReserve);
                if (qLiv > stockPhysique || horsReservation > dispoHorsRes) {
                    throw new IllegalStateException("Stock physique ou disponible insuffisant pour " + prodRef
                            + " (demandé=" + qLiv + ", réservé=" + qRes + ", disponible=" + dispoHorsRes + ").");
                }

                // Consommer les réservations actives de cette ligne FIFO
                int aConsommer = resConsommee;
                if (aConsommer > 0) {
                    try (PreparedStatement psR = conn.prepareStatement(
                            "SELECT id_reservation, quantite_restante FROM reservation_stock "
                            + "WHERE id_ligne_commande = ? AND statut = 'ACTIVE' ORDER BY date_creation ASC FOR UPDATE")) {
                        psR.setInt(1, idLigneCmd);
                        try (ResultSet rsR = psR.executeQuery()) {
                            while (rsR.next() && aConsommer > 0) {
                                int idRes = rsR.getInt("id_reservation");
                                int qR = rsR.getInt("quantite_restante");
                                int preleve = Math.min(aConsommer, qR);
                                int nouveauR = qR - preleve;
                                String stR = nouveauR == 0 ? "CONSOMMEE" : "ACTIVE";
                                try (PreparedStatement psUpR = conn.prepareStatement(
                                        "UPDATE reservation_stock SET quantite_restante = ?, statut = ?, "
                                        + "date_cloture = CASE WHEN ? = 0 THEN CURRENT_TIMESTAMP ELSE NULL END "
                                        + "WHERE id_reservation = ?")) {
                                    psUpR.setInt(1, nouveauR);
                                    psUpR.setString(2, stR);
                                    psUpR.setInt(3, nouveauR);
                                    psUpR.setInt(4, idRes);
                                    psUpR.executeUpdate();
                                }
                                aConsommer -= preleve;
                            }
                        }
                    }
                }

                int nouveauStockPhys = stockPhysique - qLiv;
                int nouveauStockRes = stockReserve - resConsommee;
                try (PreparedStatement psUpP = conn.prepareStatement(
                        "UPDATE produit SET stock_physique = ?, stock_reserve = ? WHERE id_produit = ?")) {
                    psUpP.setInt(1, nouveauStockPhys);
                    psUpP.setInt(2, nouveauStockRes);
                    psUpP.setInt(3, idProd);
                    psUpP.executeUpdate();
                }

                int nouveauLiv = qDejaLiv + qLiv;
                int nouveauRes = qRes - resConsommee;
                int nouveauAttente = Math.max(0, qCmd - nouveauLiv - qAnn - nouveauRes);
                try (PreparedStatement psUpLc = conn.prepareStatement(
                        "UPDATE ligne_commande SET quantite_livree = ?, quantite_reservee = ?, quantite_en_attente = ? "
                        + "WHERE id_ligne_commande = ?")) {
                    psUpLc.setInt(1, nouveauLiv);
                    psUpLc.setInt(2, nouveauRes);
                    psUpLc.setInt(3, nouveauAttente);
                    psUpLc.setInt(4, idLigneCmd);
                    psUpLc.executeUpdate();
                }

                MouvementStock.enregistrer(conn, idProd, "SORTIE_LIVRAISON", qLiv,
                        stockPhysique, nouveauStockPhys, "BON_LIVRAISON", idBl, numero,
                        "Confirmation bon de livraison", magasinier);
            }

            try (PreparedStatement psUpBl = conn.prepareStatement(
                    "UPDATE bon_livraison SET statut = 'CONFIRME', date_confirmation = CURRENT_TIMESTAMP WHERE id_bl = ?")) {
                psUpBl.setInt(1, idBl);
                psUpBl.executeUpdate();
            }

            // Mettre à jour le statut de la commande (LIVREE ou EN_COURS_LIVRAISON)
            boolean toutLivre = true;
            try (PreparedStatement psCheck = conn.prepareStatement(
                    "SELECT COUNT(*) FROM ligne_commande WHERE id_commande = ? AND (quantite_commandee - quantite_livree - quantite_annulee) > 0")) {
                psCheck.setInt(1, idCommande);
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        toutLivre = false;
                    }
                }
            }
            try (PreparedStatement psUpCmd = conn.prepareStatement(
                    "UPDATE commande SET statut = ? WHERE id_commande = ?")) {
                psUpCmd.setString(1, toutLivre ? Commande.STATUT_LIVREE : Commande.STATUT_EN_COURS_LIVRAISON);
                psUpCmd.setInt(2, idCommande);
                psUpCmd.executeUpdate();
            }

            JournalAudit.enregistrer(conn, magasinier, "CONFIRMATION_BL", "BON_LIVRAISON",
                    idBl, numero, "Stock physique déduit de manière atomique", ip);
            conn.commit();
            return true;
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }
}

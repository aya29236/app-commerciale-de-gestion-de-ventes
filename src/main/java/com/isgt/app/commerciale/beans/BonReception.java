package com.isgt.app.commerciale.beans;

import com.isgt.app.commerciale.utils.Connexion;
import com.isgt.app.commerciale.utils.NumeroUtil;
import java.io.Serializable;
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
 * JavaBean BonReception : réception fournisseur exacte, sous-livraison (D065, D074),
 * surlivraison approuvée (W11), rejet avariés (O11) et réallocation FIFO (D071).
 */
public class BonReception implements Serializable {

    public static class LigneReception implements Serializable {
        private int idLigneReception;
        private int idReception;
        private int idLigneCa;
        private int idProduit;
        private String produitReference;
        private String produitDesignation;
        private int quantiteCommandee;
        private int quantiteRecueAcceptee;
        private int quantiteEndommageeRejetee;
        private int excedentSurlivraison;
        private String motifRejet;

        public int getIdLigneReception() { return idLigneReception; }
        public void setIdLigneReception(int idLigneReception) { this.idLigneReception = idLigneReception; }
        public int getIdReception() { return idReception; }
        public void setIdReception(int idReception) { this.idReception = idReception; }
        public int getIdLigneCa() { return idLigneCa; }
        public void setIdLigneCa(int idLigneCa) { this.idLigneCa = idLigneCa; }
        public int getIdProduit() { return idProduit; }
        public void setIdProduit(int idProduit) { this.idProduit = idProduit; }
        public String getProduitReference() { return produitReference; }
        public void setProduitReference(String produitReference) { this.produitReference = produitReference; }
        public String getProduitDesignation() { return produitDesignation; }
        public void setProduitDesignation(String produitDesignation) { this.produitDesignation = produitDesignation; }
        public int getQuantiteCommandee() { return quantiteCommandee; }
        public void setQuantiteCommandee(int quantiteCommandee) { this.quantiteCommandee = quantiteCommandee; }
        public int getQuantiteRecueAcceptee() { return quantiteRecueAcceptee; }
        public void setQuantiteRecueAcceptee(int quantiteRecueAcceptee) { this.quantiteRecueAcceptee = quantiteRecueAcceptee; }
        public int getQuantiteEndommageeRejetee() { return quantiteEndommageeRejetee; }
        public void setQuantiteEndommageeRejetee(int quantiteEndommageeRejetee) { this.quantiteEndommageeRejetee = quantiteEndommageeRejetee; }
        public int getExcedentSurlivraison() { return excedentSurlivraison; }
        public void setExcedentSurlivraison(int excedentSurlivraison) { this.excedentSurlivraison = excedentSurlivraison; }
        public String getMotifRejet() { return motifRejet; }
        public void setMotifRejet(String motifRejet) { this.motifRejet = motifRejet; }
    }

    private int idReception;
    private String numero;
    private Date dateReception;
    private int idCommandeAchat;
    private String commandeAchatNumero;
    private int idFournisseur;
    private String fournisseurNom;
    private String statut = "BROUILLON";
    private String typeEcart = "EXACTE";
    private boolean surlivraisonApprouvee;
    private String justificationSurlivraison;
    private Integer idApprobateurSurlivraison;
    private Timestamp dateApprobationSurlivraison;
    private int idMagasinier;
    private String magasinierEmail;
    private Timestamp dateValidation;
    private List<LigneReception> lignes = new ArrayList<>();

    public BonReception() {
    }

    public int getIdReception() { return idReception; }
    public void setIdReception(int idReception) { this.idReception = idReception; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public Date getDateReception() { return dateReception; }
    public void setDateReception(Date dateReception) { this.dateReception = dateReception; }
    public int getIdCommandeAchat() { return idCommandeAchat; }
    public void setIdCommandeAchat(int idCommandeAchat) { this.idCommandeAchat = idCommandeAchat; }
    public String getCommandeAchatNumero() { return commandeAchatNumero; }
    public void setCommandeAchatNumero(String commandeAchatNumero) { this.commandeAchatNumero = commandeAchatNumero; }
    public int getIdFournisseur() { return idFournisseur; }
    public void setIdFournisseur(int idFournisseur) { this.idFournisseur = idFournisseur; }
    public String getFournisseurNom() { return fournisseurNom; }
    public void setFournisseurNom(String fournisseurNom) { this.fournisseurNom = fournisseurNom; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public String getTypeEcart() { return typeEcart; }
    public void setTypeEcart(String typeEcart) { this.typeEcart = typeEcart; }
    public boolean isSurlivraisonApprouvee() { return surlivraisonApprouvee; }
    public void setSurlivraisonApprouvee(boolean surlivraisonApprouvee) { this.surlivraisonApprouvee = surlivraisonApprouvee; }
    public String getJustificationSurlivraison() { return justificationSurlivraison; }
    public void setJustificationSurlivraison(String justificationSurlivraison) { this.justificationSurlivraison = justificationSurlivraison; }
    public Integer getIdApprobateurSurlivraison() { return idApprobateurSurlivraison; }
    public void setIdApprobateurSurlivraison(Integer idApprobateurSurlivraison) { this.idApprobateurSurlivraison = idApprobateurSurlivraison; }
    public Timestamp getDateApprobationSurlivraison() { return dateApprobationSurlivraison; }
    public void setDateApprobationSurlivraison(Timestamp dateApprobationSurlivraison) { this.dateApprobationSurlivraison = dateApprobationSurlivraison; }
    public int getIdMagasinier() { return idMagasinier; }
    public void setIdMagasinier(int idMagasinier) { this.idMagasinier = idMagasinier; }
    public String getMagasinierEmail() { return magasinierEmail; }
    public void setMagasinierEmail(String magasinierEmail) { this.magasinierEmail = magasinierEmail; }
    public Timestamp getDateValidation() { return dateValidation; }
    public void setDateValidation(Timestamp dateValidation) { this.dateValidation = dateValidation; }
    public List<LigneReception> getLignes() { return lignes; }
    public void setLignes(List<LigneReception> lignes) { this.lignes = lignes; }

    private static BonReception map(ResultSet rs) throws SQLException {
        BonReception br = new BonReception();
        br.setIdReception(rs.getInt("id_reception"));
        br.setNumero(rs.getString("numero"));
        br.setDateReception(rs.getDate("date_reception"));
        br.setIdCommandeAchat(rs.getInt("id_commande_achat"));
        br.setCommandeAchatNumero(rs.getString("ca_num"));
        br.setIdFournisseur(rs.getInt("id_fournisseur"));
        br.setFournisseurNom(rs.getString("f_nom"));
        br.setStatut(rs.getString("statut"));
        br.setTypeEcart(rs.getString("type_ecart"));
        br.setSurlivraisonApprouvee(rs.getBoolean("surlivraison_approuvee"));
        br.setJustificationSurlivraison(rs.getString("justification_surlivraison"));
        int app = rs.getInt("id_approbateur_surlivraison");
        br.setIdApprobateurSurlivraison(rs.wasNull() ? null : app);
        br.setDateApprobationSurlivraison(rs.getTimestamp("date_approbation_surlivraison"));
        br.setIdMagasinier(rs.getInt("id_magasinier"));
        br.setMagasinierEmail(rs.getString("mag_email"));
        br.setDateValidation(rs.getTimestamp("date_validation"));
        return br;
    }

    public static List<BonReception> lister(String statut) throws SQLException {
        List<BonReception> liste = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT r.*, ca.numero AS ca_num, f.raison_sociale AS f_nom, u.email AS mag_email "
                + "FROM bon_reception r "
                + "JOIN commande_achat ca ON ca.id_commande_achat = r.id_commande_achat "
                + "JOIN fournisseur f ON f.id_fournisseur = r.id_fournisseur "
                + "JOIN utilisateur u ON u.id_utilisateur = r.id_magasinier WHERE 1=1 ");
        if (statut != null && !statut.isBlank()) {
            sql.append(" AND r.statut = ? ");
        }
        sql.append(" ORDER BY r.date_reception DESC, r.id_reception DESC");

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

    public static List<BonReception> listerParCommandeAchat(int idCommandeAchat) throws SQLException {
        List<BonReception> liste = new ArrayList<>();
        String sql = "SELECT r.*, ca.numero AS ca_num, f.raison_sociale AS f_nom, u.email AS mag_email "
                + "FROM bon_reception r "
                + "JOIN commande_achat ca ON ca.id_commande_achat = r.id_commande_achat "
                + "JOIN fournisseur f ON f.id_fournisseur = r.id_fournisseur "
                + "JOIN utilisateur u ON u.id_utilisateur = r.id_magasinier "
                + "WHERE r.id_commande_achat = ? ORDER BY r.date_reception DESC, r.id_reception DESC";
        try (Connection conn = Connexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCommandeAchat);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(map(rs));
                }
            }
        }
        return liste;
    }

    public static BonReception trouverAvecDetails(int idReception) throws SQLException {
        try (Connection conn = Connexion.getConnection()) {
            BonReception br = null;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT r.*, ca.numero AS ca_num, f.raison_sociale AS f_nom, u.email AS mag_email "
                    + "FROM bon_reception r "
                    + "JOIN commande_achat ca ON ca.id_commande_achat = r.id_commande_achat "
                    + "JOIN fournisseur f ON f.id_fournisseur = r.id_fournisseur "
                    + "JOIN utilisateur u ON u.id_utilisateur = r.id_magasinier WHERE r.id_reception = ?")) {
                ps.setInt(1, idReception);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        br = map(rs);
                    }
                }
            }
            if (br == null) {
                return null;
            }
            try (PreparedStatement psL = conn.prepareStatement(
                    "SELECT l.*, p.reference AS prod_ref, p.designation AS prod_des "
                    + "FROM ligne_reception l JOIN produit p ON p.id_produit = l.id_produit "
                    + "WHERE l.id_reception = ? ORDER BY l.id_ligne_reception ASC")) {
                psL.setInt(1, idReception);
                try (ResultSet rs = psL.executeQuery()) {
                    while (rs.next()) {
                        LigneReception l = new LigneReception();
                        l.setIdLigneReception(rs.getInt("id_ligne_reception"));
                        l.setIdReception(rs.getInt("id_reception"));
                        l.setIdLigneCa(rs.getInt("id_ligne_ca"));
                        l.setIdProduit(rs.getInt("id_produit"));
                        l.setProduitReference(rs.getString("prod_ref"));
                        l.setProduitDesignation(rs.getString("prod_des"));
                        l.setQuantiteCommandee(rs.getInt("quantite_commandee"));
                        l.setQuantiteRecueAcceptee(rs.getInt("quantite_recue_acceptee"));
                        l.setQuantiteEndommageeRejetee(rs.getInt("quantite_endommagee_rejetee"));
                        l.setExcedentSurlivraison(rs.getInt("excedent_surlivraison"));
                        l.setMotifRejet(rs.getString("motif_rejet"));
                        br.getLignes().add(l);
                    }
                }
            }
            return br;
        }
    }

    /**
     * Crée un bon de réception BROUILLON depuis une commande d'achat APPROUVE.
     * Si EXACTE -> peut être validé immédiatement.
     * Si SOUS_LIVRAISON -> bloque validation tant que le Commercial n'a pas ajusté le PO et Admin approuvé (D065).
     * Si SURLIVRAISON -> bloque validation tant que l'Administrateur n'a pas approuvé l'exception (W11).
     */
    public static int creer(int idCommandeAchat, Date dateReception, List<LigneReception> lignesInput,
                            String justificationSurlivraison, Utilisateur magasinier, String ip) throws SQLException {
        if (lignesInput == null || lignesInput.isEmpty()) {
            throw new IllegalArgumentException("Au moins une ligne de réception est requise.");
        }
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);

            int idFournisseur;
            String caStatut;
            try (PreparedStatement psCa = conn.prepareStatement(
                    "SELECT id_fournisseur, statut FROM commande_achat WHERE id_commande_achat = ? FOR UPDATE")) {
                psCa.setInt(1, idCommandeAchat);
                try (ResultSet rs = psCa.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Commande d'achat introuvable.");
                    }
                    idFournisseur = rs.getInt("id_fournisseur");
                    caStatut = rs.getString("statut");
                }
            }
            if (!CommandeAchat.STATUT_APPROUVE.equals(caStatut)) {
                throw new IllegalStateException("La commande d'achat doit être APPROUVE avant réception.");
            }

            boolean hasSous = false;
            boolean hasSur = false;

            List<LigneReception> lignesPret = new ArrayList<>();
            for (LigneReception li : lignesInput) {
                if (li.getQuantiteRecueAcceptee() < 0 || li.getQuantiteEndommageeRejetee() < 0) {
                    throw new IllegalArgumentException("Les quantités reçues ou rejetées ne peuvent pas être négatives.");
                }
                if (li.getQuantiteEndommageeRejetee() > 0 && (li.getMotifRejet() == null || li.getMotifRejet().isBlank())) {
                    throw new IllegalArgumentException("Un motif est obligatoire pour les marchandises endommagées/rejetées (O11).");
                }
                try (PreparedStatement psL = conn.prepareStatement(
                        "SELECT id_produit, quantite_commandee FROM ligne_commande_achat WHERE id_ligne_ca = ? AND id_commande_achat = ?")) {
                    psL.setInt(1, li.getIdLigneCa());
                    psL.setInt(2, idCommandeAchat);
                    try (ResultSet rs = psL.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException("Ligne de commande d'achat introuvable.");
                        }
                        int qCmd = rs.getInt("quantite_commandee");
                        int qAcc = li.getQuantiteRecueAcceptee();
                        int exc = Math.max(0, qAcc - qCmd);
                        if (qAcc < qCmd) {
                            hasSous = true;
                        } else if (qAcc > qCmd) {
                            hasSur = true;
                        }
                        LigneReception copy = new LigneReception();
                        copy.setIdLigneCa(li.getIdLigneCa());
                        copy.setIdProduit(rs.getInt("id_produit"));
                        copy.setQuantiteCommandee(qCmd);
                        copy.setQuantiteRecueAcceptee(qAcc);
                        copy.setQuantiteEndommageeRejetee(li.getQuantiteEndommageeRejetee());
                        copy.setExcedentSurlivraison(exc);
                        copy.setMotifRejet(li.getMotifRejet());
                        lignesPret.add(copy);
                    }
                }
            }

            String typeEcart = hasSur ? "SURLIVRAISON" : (hasSous ? "SOUS_LIVRAISON" : "EXACTE");
            if (hasSur && (justificationSurlivraison == null || justificationSurlivraison.isBlank())) {
                throw new IllegalArgumentException("Une justification est obligatoire pour une surlivraison fournisseur (W11).");
            }

            String numero = NumeroUtil.genererNumero(conn, "BON_RECEPTION", "REC");
            int idRec;
            try (PreparedStatement psIns = conn.prepareStatement(
                    "INSERT INTO bon_reception (numero, date_reception, id_commande_achat, id_fournisseur, "
                    + "statut, type_ecart, justification_surlivraison, id_magasinier) "
                    + "VALUES (?, ?, ?, ?, 'BROUILLON', ?, ?, ?) RETURNING id_reception")) {
                psIns.setString(1, numero);
                psIns.setDate(2, dateReception != null ? dateReception : Date.valueOf(LocalDate.now()));
                psIns.setInt(3, idCommandeAchat);
                psIns.setInt(4, idFournisseur);
                psIns.setString(5, typeEcart);
                psIns.setString(6, justificationSurlivraison != null ? justificationSurlivraison.trim() : null);
                psIns.setInt(7, magasinier.getIdUtilisateur());
                try (ResultSet rs = psIns.executeQuery()) {
                    rs.next();
                    idRec = rs.getInt(1);
                }
            }

            for (LigneReception lr : lignesPret) {
                try (PreparedStatement psL = conn.prepareStatement(
                        "INSERT INTO ligne_reception (id_reception, id_ligne_ca, id_produit, quantite_commandee, "
                        + "quantite_recue_acceptee, quantite_endommagee_rejetee, excedent_surlivraison, motif_rejet) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)")) {
                    psL.setInt(1, idRec);
                    psL.setInt(2, lr.getIdLigneCa());
                    psL.setInt(3, lr.getIdProduit());
                    psL.setInt(4, lr.getQuantiteCommandee());
                    psL.setInt(5, lr.getQuantiteRecueAcceptee());
                    psL.setInt(6, lr.getQuantiteEndommageeRejetee());
                    psL.setInt(7, lr.getExcedentSurlivraison());
                    psL.setString(8, lr.getMotifRejet());
                    psL.executeUpdate();
                }
            }

            JournalAudit.enregistrer(conn, magasinier, "CREATION_RECEPTION", "BON_RECEPTION",
                    idRec, numero, "CA #" + idCommandeAchat + ", Écart=" + typeEcart, ip);
            conn.commit();
            return idRec;
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    public static void approuverSurlivraison(int idReception, String justification, Utilisateur admin, String ip) throws SQLException {
        if (!Utilisateur.ROLE_ADMINISTRATEUR.equals(admin.getRole())) {
            throw new SecurityException("Seul l'Administrateur peut approuver une surlivraison fournisseur (W11).");
        }
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);
            String numero;
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE bon_reception SET surlivraison_approuvee = TRUE, "
                    + "justification_surlivraison = COALESCE(?, justification_surlivraison), "
                    + "id_approbateur_surlivraison = ?, date_approbation_surlivraison = CURRENT_TIMESTAMP "
                    + "WHERE id_reception = ? AND statut = 'BROUILLON' AND type_ecart = 'SURLIVRAISON' RETURNING numero")) {
                ps.setString(1, justification != null && !justification.isBlank() ? justification.trim() : null);
                ps.setInt(2, admin.getIdUtilisateur());
                ps.setInt(3, idReception);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalStateException("Aucune surlivraison en attente d'approbation sur ce bon.");
                    }
                    numero = rs.getString("numero");
                }
            }
            JournalAudit.enregistrer(conn, admin, "APPROBATION_SURLIVRAISON", "BON_RECEPTION", idReception, numero, justification, ip);
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    /**
     * Valide la réception : met à jour le stock physique des quantités acceptées,
     * clôture le PO (D074 si sous-livraison ajustée), et réalloue FIFO les commandes en attente (D071).
     */
    public static void valider(int idReception, Utilisateur magasinier, String ip) throws SQLException {
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);

            String numero;
            int idCa;
            String statut;
            String typeEcart;
            boolean surApprouvee;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT numero, id_commande_achat, statut, type_ecart, surlivraison_approuvee "
                    + "FROM bon_reception WHERE id_reception = ? FOR UPDATE")) {
                ps.setInt(1, idReception);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Bon de réception introuvable.");
                    }
                    numero = rs.getString("numero");
                    idCa = rs.getInt("id_commande_achat");
                    statut = rs.getString("statut");
                    typeEcart = rs.getString("type_ecart");
                    surApprouvee = rs.getBoolean("surlivraison_approuvee");
                }
            }
            if (!"BROUILLON".equals(statut)) {
                throw new IllegalStateException("Ce bon de réception est déjà validé.");
            }

            boolean sousAjustement;
            boolean sousApprouvee;
            try (PreparedStatement psCa = conn.prepareStatement(
                    "SELECT sous_livraison_ajustement, sous_livraison_approuvee FROM commande_achat WHERE id_commande_achat = ? FOR UPDATE")) {
                psCa.setInt(1, idCa);
                try (ResultSet rs = psCa.executeQuery()) {
                    rs.next();
                    sousAjustement = rs.getBoolean("sous_livraison_ajustement");
                    sousApprouvee = rs.getBoolean("sous_livraison_approuvee");
                }
            }

            if ("SURLIVRAISON".equals(typeEcart) && !surApprouvee) {
                throw new IllegalStateException("Validation bloquée : la surlivraison doit être approuvée par l'Administrateur (W11).");
            }

            List<int[]> produitsRecus = new ArrayList<>(); // [id_ligne_ca, id_produit, q_acceptee, q_cmd_ca]
            try (PreparedStatement psL = conn.prepareStatement(
                    "SELECT lr.id_ligne_ca, lr.id_produit, lr.quantite_recue_acceptee, lca.quantite_commandee "
                    + "FROM ligne_reception lr JOIN ligne_commande_achat lca ON lca.id_ligne_ca = lr.id_ligne_ca "
                    + "WHERE lr.id_reception = ? ORDER BY lr.id_produit ASC FOR UPDATE OF lca")) {
                psL.setInt(1, idReception);
                try (ResultSet rs = psL.executeQuery()) {
                    while (rs.next()) {
                        int qAcc = rs.getInt("quantite_recue_acceptee");
                        int qCmdCa = rs.getInt("quantite_commandee");
                        if ("SOUS_LIVRAISON".equals(typeEcart) && qAcc < qCmdCa) {
                            if (!sousAjustement || !sousApprouvee) {
                                throw new IllegalStateException("Réception partielle refusée (D052/D065) : "
                                        + "le Commercial doit ajuster la commande d'achat à la quantité livrée et l'Administrateur doit approuver.");
                            }
                        }
                        produitsRecus.add(new int[]{
                            rs.getInt("id_ligne_ca"), rs.getInt("id_produit"), qAcc, qCmdCa
                        });
                    }
                }
            }

            List<Integer> produitsReallouer = new ArrayList<>();
            for (int[] pr : produitsRecus) {
                int idLigneCa = pr[0];
                int idProd = pr[1];
                int qAcc = pr[2];
                if (qAcc > 0) {
                    int stockAvant;
                    try (PreparedStatement psP = conn.prepareStatement(
                            "SELECT stock_physique FROM produit WHERE id_produit = ? FOR UPDATE")) {
                        psP.setInt(1, idProd);
                        try (ResultSet rs = psP.executeQuery()) {
                            rs.next();
                            stockAvant = rs.getInt("stock_physique");
                        }
                    }
                    int stockApres = stockAvant + qAcc;
                    try (PreparedStatement psUpP = conn.prepareStatement(
                            "UPDATE produit SET stock_physique = stock_physique + ? WHERE id_produit = ?")) {
                        psUpP.setInt(1, qAcc);
                        psUpP.setInt(2, idProd);
                        psUpP.executeUpdate();
                    }
                    try (PreparedStatement psUpL = conn.prepareStatement(
                            "UPDATE ligne_commande_achat SET quantite_recue = ? WHERE id_ligne_ca = ?")) {
                        psUpL.setInt(1, qAcc);
                        psUpL.setInt(2, idLigneCa);
                        psUpL.executeUpdate();
                    }
                    MouvementStock.enregistrer(conn, idProd, "ENTREE_ACHAT", qAcc,
                            stockAvant, stockApres, "BON_RECEPTION", idReception, numero,
                            "Réception fournisseur (" + typeEcart + ")", magasinier);
                    produitsReallouer.add(idProd);
                }
            }

            try (PreparedStatement psUpRec = conn.prepareStatement(
                    "UPDATE bon_reception SET statut = 'VALIDE', date_validation = CURRENT_TIMESTAMP WHERE id_reception = ?")) {
                psUpRec.setInt(1, idReception);
                psUpRec.executeUpdate();
            }

            String nouveauStatutCa = sousAjustement ? CommandeAchat.STATUT_CLOTURE : CommandeAchat.STATUT_RECEPTIONNE;
            try (PreparedStatement psUpCa = conn.prepareStatement(
                    "UPDATE commande_achat SET statut = ? WHERE id_commande_achat = ?")) {
                psUpCa.setString(1, nouveauStatutCa);
                psUpCa.setInt(2, idCa);
                psUpCa.executeUpdate();
            }

            // D071 : réallocation automatique FIFO aux commandes clients en attente
            for (Integer idProd : produitsReallouer) {
                ReservationStock.reallouerPourProduit(conn, idProd, magasinier, ip);
            }

            JournalAudit.enregistrer(conn, magasinier, "VALIDATION_RECEPTION", "BON_RECEPTION",
                    idReception, numero, "Stock mis à jour, CA -> " + nouveauStatutCa, ip);
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }
}

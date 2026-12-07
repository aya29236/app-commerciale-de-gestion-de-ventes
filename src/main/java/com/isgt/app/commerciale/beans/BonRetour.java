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
 * JavaBean BonRetour : retours clients liés au BL, inspection et classification (D045, W03, W04, O12).
 */
public class BonRetour implements Serializable {

    public static final String STATUT_BROUILLON = "BROUILLON";
    public static final String STATUT_VALIDE = "VALIDE";
    public static final String STATUT_REJETE = "REJETE";

    public static final String CLASS_BON_ETAT = "BON_ETAT";
    public static final String CLASS_ENDOMMAGE = "ENDOMMAGE";
    public static final String CLASS_QUARANTAINE = "QUARANTAINE";

    public static class LigneRetour implements Serializable {
        private int idLigneRetour;
        private int idRetour;
        private int idLigneBl;
        private int idProduit;
        private String produitReference;
        private String produitDesignation;
        private int quantiteRetournee;
        private String classification;
        private int quantiteCreditee;

        public int getIdLigneRetour() { return idLigneRetour; }
        public void setIdLigneRetour(int idLigneRetour) { this.idLigneRetour = idLigneRetour; }
        public int getIdRetour() { return idRetour; }
        public void setIdRetour(int idRetour) { this.idRetour = idRetour; }
        public int getIdLigneBl() { return idLigneBl; }
        public void setIdLigneBl(int idLigneBl) { this.idLigneBl = idLigneBl; }
        public int getIdProduit() { return idProduit; }
        public void setIdProduit(int idProduit) { this.idProduit = idProduit; }
        public String getProduitReference() { return produitReference; }
        public void setProduitReference(String produitReference) { this.produitReference = produitReference; }
        public String getProduitDesignation() { return produitDesignation; }
        public void setProduitDesignation(String produitDesignation) { this.produitDesignation = produitDesignation; }
        public int getQuantiteRetournee() { return quantiteRetournee; }
        public void setQuantiteRetournee(int quantiteRetournee) { this.quantiteRetournee = quantiteRetournee; }
        public String getClassification() { return classification; }
        public void setClassification(String classification) { this.classification = classification; }
        public int getQuantiteCreditee() { return quantiteCreditee; }
        public void setQuantiteCreditee(int quantiteCreditee) { this.quantiteCreditee = quantiteCreditee; }
    }

    private int idRetour;
    private String numero;
    private Date dateRetour;
    private int idBl;
    private String blNumero;
    private int idClient;
    private String clientNom;
    private String statut = STATUT_BROUILLON;
    private String motif;
    private String motifDecision;
    private int idMagasinier;
    private String magasinierEmail;
    private Timestamp dateDecision;
    private Timestamp dateCreation;
    private List<LigneRetour> lignes = new ArrayList<>();

    public BonRetour() {
    }

    public int getIdRetour() { return idRetour; }
    public void setIdRetour(int idRetour) { this.idRetour = idRetour; }

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public Date getDateRetour() { return dateRetour; }
    public void setDateRetour(Date dateRetour) { this.dateRetour = dateRetour; }

    public int getIdBl() { return idBl; }
    public void setIdBl(int idBl) { this.idBl = idBl; }

    public String getBlNumero() { return blNumero; }
    public void setBlNumero(String blNumero) { this.blNumero = blNumero; }

    public int getIdClient() { return idClient; }
    public void setIdClient(int idClient) { this.idClient = idClient; }

    public String getClientNom() { return clientNom; }
    public void setClientNom(String clientNom) { this.clientNom = clientNom; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public String getMotif() { return motif; }
    public void setMotif(String motif) { this.motif = motif; }

    public String getMotifDecision() { return motifDecision; }
    public void setMotifDecision(String motifDecision) { this.motifDecision = motifDecision; }

    public int getIdMagasinier() { return idMagasinier; }
    public void setIdMagasinier(int idMagasinier) { this.idMagasinier = idMagasinier; }

    public String getMagasinierEmail() { return magasinierEmail; }
    public void setMagasinierEmail(String magasinierEmail) { this.magasinierEmail = magasinierEmail; }

    public Timestamp getDateDecision() { return dateDecision; }
    public void setDateDecision(Timestamp dateDecision) { this.dateDecision = dateDecision; }

    public Timestamp getDateCreation() { return dateCreation; }
    public void setDateCreation(Timestamp dateCreation) { this.dateCreation = dateCreation; }

    public List<LigneRetour> getLignes() { return lignes; }
    public void setLignes(List<LigneRetour> lignes) { this.lignes = lignes; }

    public static List<BonRetour> lister(String statut, int page, int taille) throws SQLException {
        List<BonRetour> liste = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT br.*, bl.numero AS bl_num, cl.raison_sociale AS cl_nom, u.email AS mag_email "
                + "FROM bon_retour br "
                + "JOIN bon_livraison bl ON bl.id_bl = br.id_bl "
                + "JOIN client cl ON cl.id_client = br.id_client "
                + "JOIN utilisateur u ON u.id_utilisateur = br.id_magasinier WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (statut != null && !statut.isBlank()) {
            sql.append(" AND br.statut = ? ");
            params.add(statut.trim());
        }
        sql.append(" ORDER BY br.date_retour DESC, br.id_retour DESC LIMIT ? OFFSET ?");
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

    private static BonRetour map(ResultSet rs) throws SQLException {
        BonRetour br = new BonRetour();
        br.setIdRetour(rs.getInt("id_retour"));
        br.setNumero(rs.getString("numero"));
        br.setDateRetour(rs.getDate("date_retour"));
        br.setIdBl(rs.getInt("id_bl"));
        br.setBlNumero(rs.getString("bl_num"));
        br.setIdClient(rs.getInt("id_client"));
        br.setClientNom(rs.getString("cl_nom"));
        br.setStatut(rs.getString("statut"));
        br.setMotif(rs.getString("motif"));
        br.setMotifDecision(rs.getString("motif_decision"));
        br.setIdMagasinier(rs.getInt("id_magasinier"));
        br.setMagasinierEmail(rs.getString("mag_email"));
        br.setDateDecision(rs.getTimestamp("date_decision"));
        br.setDateCreation(rs.getTimestamp("date_creation"));
        return br;
    }

    public static BonRetour trouverAvecDetails(int idRetour) throws SQLException {
        try (Connection conn = Connexion.getConnection()) {
            BonRetour br = null;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT br.*, bl.numero AS bl_num, cl.raison_sociale AS cl_nom, u.email AS mag_email "
                    + "FROM bon_retour br JOIN bon_livraison bl ON bl.id_bl = br.id_bl "
                    + "JOIN client cl ON cl.id_client = br.id_client "
                    + "JOIN utilisateur u ON u.id_utilisateur = br.id_magasinier WHERE br.id_retour = ?")) {
                ps.setInt(1, idRetour);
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
                    "SELECT lr.*, p.reference AS prod_ref, p.designation AS prod_des "
                    + "FROM ligne_retour lr JOIN produit p ON p.id_produit = lr.id_produit "
                    + "WHERE lr.id_retour = ? ORDER BY lr.id_ligne_retour ASC")) {
                psL.setInt(1, idRetour);
                try (ResultSet rs = psL.executeQuery()) {
                    while (rs.next()) {
                        LigneRetour l = new LigneRetour();
                        l.setIdLigneRetour(rs.getInt("id_ligne_retour"));
                        l.setIdRetour(rs.getInt("id_retour"));
                        l.setIdLigneBl(rs.getInt("id_ligne_bl"));
                        l.setIdProduit(rs.getInt("id_produit"));
                        l.setProduitReference(rs.getString("prod_ref"));
                        l.setProduitDesignation(rs.getString("prod_des"));
                        l.setQuantiteRetournee(rs.getInt("quantite_retournee"));
                        l.setClassification(rs.getString("classification"));
                        l.setQuantiteCreditee(rs.getInt("quantite_creditee"));
                        br.getLignes().add(l);
                    }
                }
            }
            return br;
        }
    }

    /**
     * Crée un bon de retour en BROUILLON, avec contrôle anti-sur-retour sur les quantités livrées du BL.
     */
    public static int creerBrouillon(int idBl, Date dateRetour, String motif,
                                     List<LigneRetour> lignesInput, Utilisateur magasinier, String ip) throws SQLException {
        if (motif == null || motif.isBlank()) {
            throw new IllegalArgumentException("Le motif du retour est obligatoire.");
        }
        if (lignesInput == null || lignesInput.isEmpty()) {
            throw new IllegalArgumentException("Au moins une ligne retournée doit être saisie.");
        }
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);

            int idClient;
            String blStatut;
            try (PreparedStatement psBl = conn.prepareStatement(
                    "SELECT id_client, statut FROM bon_livraison WHERE id_bl = ? FOR UPDATE")) {
                psBl.setInt(1, idBl);
                try (ResultSet rs = psBl.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Bon de livraison introuvable.");
                    }
                    idClient = rs.getInt("id_client");
                    blStatut = rs.getString("statut");
                }
            }
            if (!BonLivraison.STATUT_CONFIRME.equals(blStatut)) {
                throw new IllegalStateException("Un retour ne peut porter que sur un BL confirmé.");
            }

            String numero = NumeroUtil.genererNumero(conn, "BON_RETOUR", "RET");
            int idRetour;
            try (PreparedStatement psIns = conn.prepareStatement(
                    "INSERT INTO bon_retour (numero, date_retour, id_bl, id_client, statut, motif, id_magasinier) "
                    + "VALUES (?, ?, ?, ?, 'BROUILLON', ?, ?) RETURNING id_retour")) {
                psIns.setString(1, numero);
                psIns.setDate(2, dateRetour != null ? dateRetour : Date.valueOf(LocalDate.now()));
                psIns.setInt(3, idBl);
                psIns.setInt(4, idClient);
                psIns.setString(5, motif.trim());
                psIns.setInt(6, magasinier.getIdUtilisateur());
                try (ResultSet rs = psIns.executeQuery()) {
                    rs.next();
                    idRetour = rs.getInt(1);
                }
            }

            for (LigneRetour lr : lignesInput) {
                if (lr.getQuantiteRetournee() <= 0) {
                    throw new IllegalArgumentException("La quantité retournée doit être strictement positive.");
                }
                if (!CLASS_BON_ETAT.equals(lr.getClassification())
                        && !CLASS_ENDOMMAGE.equals(lr.getClassification())
                        && !CLASS_QUARANTAINE.equals(lr.getClassification())) {
                    throw new IllegalArgumentException("Classification invalide : " + lr.getClassification());
                }

                int idProduit;
                int admissible;
                try (PreparedStatement psLbl = conn.prepareStatement(
                        "SELECT lbl.id_produit, lbl.quantite_livree "
                        + "- COALESCE((SELECT SUM(lr2.quantite_retournee) FROM ligne_retour lr2 "
                        + "  JOIN bon_retour br2 ON br2.id_retour = lr2.id_retour "
                        + "  WHERE lr2.id_ligne_bl = lbl.id_ligne_bl AND br2.statut <> 'REJETE'), 0) AS admissible "
                        + "FROM ligne_bon_livraison lbl WHERE lbl.id_ligne_bl = ? AND lbl.id_bl = ?")) {
                    psLbl.setInt(1, lr.getIdLigneBl());
                    psLbl.setInt(2, idBl);
                    try (ResultSet rs = psLbl.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException("Ligne BL introuvable.");
                        }
                        idProduit = rs.getInt("id_produit");
                        admissible = rs.getInt("admissible");
                    }
                }
                if (lr.getQuantiteRetournee() > admissible) {
                    throw new IllegalArgumentException("Quantité retournée (" + lr.getQuantiteRetournee()
                            + ") supérieure à la quantité admissible restante (" + admissible + ").");
                }

                try (PreparedStatement psInsL = conn.prepareStatement(
                        "INSERT INTO ligne_retour (id_retour, id_ligne_bl, id_produit, quantite_retournee, classification) "
                        + "VALUES (?, ?, ?, ?, ?)")) {
                    psInsL.setInt(1, idRetour);
                    psInsL.setInt(2, lr.getIdLigneBl());
                    psInsL.setInt(3, idProduit);
                    psInsL.setInt(4, lr.getQuantiteRetournee());
                    psInsL.setString(5, lr.getClassification());
                    psInsL.executeUpdate();
                }
            }

            JournalAudit.enregistrer(conn, magasinier, "CREATION_RETOUR_BROUILLON", "BON_RETOUR",
                    idRetour, numero, "BL #" + idBl, ip);
            conn.commit();
            return idRetour;
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    /**
     * Le Magasinier inspecte puis valide ou rejette directement le retour (W03, D045, W04).
     */
    public static void decider(int idRetour, boolean valider, String motifDecision,
                               Utilisateur magasinier, String ip) throws SQLException {
        if (!valider && (motifDecision == null || motifDecision.isBlank())) {
            throw new IllegalArgumentException("Un motif est obligatoire pour rejeter un retour.");
        }
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);

            String numero;
            String statut;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT numero, statut FROM bon_retour WHERE id_retour = ? FOR UPDATE")) {
                ps.setInt(1, idRetour);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Bon de retour introuvable.");
                    }
                    numero = rs.getString("numero");
                    statut = rs.getString("statut");
                }
            }
            if (!STATUT_BROUILLON.equals(statut)) {
                throw new IllegalStateException("Ce bon de retour a déjà été traité.");
            }

            if (!valider) {
                try (PreparedStatement psUp = conn.prepareStatement(
                        "UPDATE bon_retour SET statut = 'REJETE', motif_decision = ?, date_decision = CURRENT_TIMESTAMP WHERE id_retour = ?")) {
                    psUp.setString(1, motifDecision.trim());
                    psUp.setInt(2, idRetour);
                    psUp.executeUpdate();
                }
                JournalAudit.enregistrer(conn, magasinier, "REJET_RETOUR", "BON_RETOUR",
                        idRetour, numero, motifDecision.trim(), ip);
                conn.commit();
                return;
            }

            List<Integer> produitsReintegres = new ArrayList<>();
            try (PreparedStatement psL = conn.prepareStatement(
                    "SELECT id_produit, quantite_retournee, classification FROM ligne_retour "
                    + "WHERE id_retour = ? ORDER BY id_produit ASC")) {
                psL.setInt(1, idRetour);
                try (ResultSet rs = psL.executeQuery()) {
                    while (rs.next()) {
                        int idProd = rs.getInt("id_produit");
                        int qte = rs.getInt("quantite_retournee");
                        String cls = rs.getString("classification");

                        int stockAvant;
                        try (PreparedStatement psP = conn.prepareStatement(
                                "SELECT stock_physique FROM produit WHERE id_produit = ? FOR UPDATE")) {
                            psP.setInt(1, idProd);
                            try (ResultSet rsP = psP.executeQuery()) {
                                rsP.next();
                                stockAvant = rsP.getInt("stock_physique");
                            }
                        }

                        if (CLASS_BON_ETAT.equals(cls)) {
                            int stockApres = stockAvant + qte;
                            try (PreparedStatement psUpP = conn.prepareStatement(
                                    "UPDATE produit SET stock_physique = stock_physique + ? WHERE id_produit = ?")) {
                                psUpP.setInt(1, qte);
                                psUpP.setInt(2, idProd);
                                psUpP.executeUpdate();
                            }
                            MouvementStock.enregistrer(conn, idProd, "RETOUR_APTE", qte,
                                    stockAvant, stockApres, "BON_RETOUR", idRetour, numero,
                                    "Retour client apte réintégré en stock", magasinier);
                            produitsReintegres.add(idProd);
                        } else if (CLASS_ENDOMMAGE.equals(cls)) {
                            MouvementStock.enregistrer(conn, idProd, "RETOUR_ENDOMMAGE", qte,
                                    stockAvant, stockAvant, "BON_RETOUR", idRetour, numero,
                                    "Retour endommagé non réintégré au stock", magasinier);
                        } else {
                            try (PreparedStatement psUpQ = conn.prepareStatement(
                                    "UPDATE produit SET stock_quarantaine = stock_quarantaine + ? WHERE id_produit = ?")) {
                                psUpQ.setInt(1, qte);
                                psUpQ.setInt(2, idProd);
                                psUpQ.executeUpdate();
                            }
                            MouvementStock.enregistrer(conn, idProd, "MISE_EN_QUARANTAINE", qte,
                                    stockAvant, stockAvant, "BON_RETOUR", idRetour, numero,
                                    "Retour placé en quarantaine (W04)", magasinier);
                        }
                    }
                }
            }

            try (PreparedStatement psUp = conn.prepareStatement(
                    "UPDATE bon_retour SET statut = 'VALIDE', motif_decision = ?, date_decision = CURRENT_TIMESTAMP WHERE id_retour = ?")) {
                psUp.setString(1, motifDecision != null && !motifDecision.isBlank() ? motifDecision.trim() : "Validé après inspection");
                psUp.setInt(2, idRetour);
                psUp.executeUpdate();
            }

            for (Integer idProd : produitsReintegres) {
                ReservationStock.reallouerPourProduit(conn, idProd, magasinier, ip);
            }

            JournalAudit.enregistrer(conn, magasinier, "VALIDATION_RETOUR", "BON_RETOUR",
                    idRetour, numero, "Retour validé après inspection (W03)", ip);
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }
}

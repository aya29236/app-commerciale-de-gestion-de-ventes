package com.isgt.app.commerciale.beans;

import com.isgt.app.commerciale.utils.Connexion;
import com.isgt.app.commerciale.utils.NumeroUtil;
import com.isgt.app.commerciale.utils.TvaCalculUtil;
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
import java.util.Map;

/**
 * JavaBean CommandeAchat : création Commercial, approbation Administrateur,
 * annulation avant réception (W05) et ajustement sous-livraison (D065, D074).
 */
public class CommandeAchat implements Serializable {

    public static final String STATUT_BROUILLON = "BROUILLON";
    public static final String STATUT_EN_ATTENTE_APPROBATION = "EN_ATTENTE_APPROBATION";
    public static final String STATUT_APPROUVE = "APPROUVE";
    public static final String STATUT_RECEPTIONNE = "RECEPTIONNE";
    public static final String STATUT_CLOTURE = "CLOTURE";
    public static final String STATUT_ANNULE = "ANNULE";

    public static class LigneCa implements Serializable {
        private int idLigneCa;
        private int idCommandeAchat;
        private int idProduit;
        private String produitReference;
        private String produitDesignation;
        private int quantiteCommandee;
        private int quantiteInitiale;
        private int quantiteRecue;
        private BigDecimal prixUnitaireHt = BigDecimal.ZERO;
        private BigDecimal tauxTva = BigDecimal.ZERO;

        public int getIdLigneCa() { return idLigneCa; }
        public void setIdLigneCa(int idLigneCa) { this.idLigneCa = idLigneCa; }
        public int getIdCommandeAchat() { return idCommandeAchat; }
        public void setIdCommandeAchat(int idCommandeAchat) { this.idCommandeAchat = idCommandeAchat; }
        public int getIdProduit() { return idProduit; }
        public void setIdProduit(int idProduit) { this.idProduit = idProduit; }
        public String getProduitReference() { return produitReference; }
        public void setProduitReference(String produitReference) { this.produitReference = produitReference; }
        public String getProduitDesignation() { return produitDesignation; }
        public void setProduitDesignation(String produitDesignation) { this.produitDesignation = produitDesignation; }
        public int getQuantiteCommandee() { return quantiteCommandee; }
        public void setQuantiteCommandee(int quantiteCommandee) { this.quantiteCommandee = quantiteCommandee; }
        public int getQuantiteInitiale() { return quantiteInitiale; }
        public void setQuantiteInitiale(int quantiteInitiale) { this.quantiteInitiale = quantiteInitiale; }
        public int getQuantiteRecue() { return quantiteRecue; }
        public void setQuantiteRecue(int quantiteRecue) { this.quantiteRecue = quantiteRecue; }
        public BigDecimal getPrixUnitaireHt() { return prixUnitaireHt; }
        public void setPrixUnitaireHt(BigDecimal prixUnitaireHt) { this.prixUnitaireHt = prixUnitaireHt; }
        public BigDecimal getTauxTva() { return tauxTva; }
        public void setTauxTva(BigDecimal tauxTva) { this.tauxTva = tauxTva; }
    }

    private int idCommandeAchat;
    private String numero;
    private Date dateCommande;
    private int idFournisseur;
    private String fournisseurNom;
    private String statut = STATUT_BROUILLON;
    private boolean demandeAnnulation;
    private String motifAnnulation;
    private boolean sousLivraisonAjustement;
    private boolean sousLivraisonApprouvee;
    private BigDecimal montantHt = BigDecimal.ZERO;
    private BigDecimal montantTva = BigDecimal.ZERO;
    private BigDecimal montantTtc = BigDecimal.ZERO;
    private int idCreateur;
    private String createurEmail;
    private Integer idApprobateur;
    private String approbateurEmail;
    private Timestamp dateApprobation;
    private List<LigneCa> lignes = new ArrayList<>();

    public CommandeAchat() {
    }

    public int getIdCommandeAchat() { return idCommandeAchat; }
    public void setIdCommandeAchat(int idCommandeAchat) { this.idCommandeAchat = idCommandeAchat; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public Date getDateCommande() { return dateCommande; }
    public void setDateCommande(Date dateCommande) { this.dateCommande = dateCommande; }
    public int getIdFournisseur() { return idFournisseur; }
    public void setIdFournisseur(int idFournisseur) { this.idFournisseur = idFournisseur; }
    public String getFournisseurNom() { return fournisseurNom; }
    public void setFournisseurNom(String fournisseurNom) { this.fournisseurNom = fournisseurNom; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public boolean isDemandeAnnulation() { return demandeAnnulation; }
    public void setDemandeAnnulation(boolean demandeAnnulation) { this.demandeAnnulation = demandeAnnulation; }
    public String getMotifAnnulation() { return motifAnnulation; }
    public void setMotifAnnulation(String motifAnnulation) { this.motifAnnulation = motifAnnulation; }
    public boolean isSousLivraisonAjustement() { return sousLivraisonAjustement; }
    public void setSousLivraisonAjustement(boolean sousLivraisonAjustement) { this.sousLivraisonAjustement = sousLivraisonAjustement; }
    public boolean isSousLivraisonApprouvee() { return sousLivraisonApprouvee; }
    public void setSousLivraisonApprouvee(boolean sousLivraisonApprouvee) { this.sousLivraisonApprouvee = sousLivraisonApprouvee; }
    public BigDecimal getMontantHt() { return montantHt; }
    public void setMontantHt(BigDecimal montantHt) { this.montantHt = montantHt; }
    public BigDecimal getMontantTva() { return montantTva; }
    public void setMontantTva(BigDecimal montantTva) { this.montantTva = montantTva; }
    public BigDecimal getMontantTtc() { return montantTtc; }
    public void setMontantTtc(BigDecimal montantTtc) { this.montantTtc = montantTtc; }
    public int getIdCreateur() { return idCreateur; }
    public void setIdCreateur(int idCreateur) { this.idCreateur = idCreateur; }
    public String getCreateurEmail() { return createurEmail; }
    public void setCreateurEmail(String createurEmail) { this.createurEmail = createurEmail; }
    public Integer getIdApprobateur() { return idApprobateur; }
    public void setIdApprobateur(Integer idApprobateur) { this.idApprobateur = idApprobateur; }
    public String getApprobateurEmail() { return approbateurEmail; }
    public void setApprobateurEmail(String approbateurEmail) { this.approbateurEmail = approbateurEmail; }
    public Timestamp getDateApprobation() { return dateApprobation; }
    public void setDateApprobation(Timestamp dateApprobation) { this.dateApprobation = dateApprobation; }
    public List<LigneCa> getLignes() { return lignes; }
    public void setLignes(List<LigneCa> lignes) { this.lignes = lignes; }

    private static CommandeAchat map(ResultSet rs) throws SQLException {
        CommandeAchat ca = new CommandeAchat();
        ca.setIdCommandeAchat(rs.getInt("id_commande_achat"));
        ca.setNumero(rs.getString("numero"));
        ca.setDateCommande(rs.getDate("date_commande"));
        ca.setIdFournisseur(rs.getInt("id_fournisseur"));
        ca.setFournisseurNom(rs.getString("f_nom"));
        ca.setStatut(rs.getString("statut"));
        ca.setDemandeAnnulation(rs.getBoolean("demande_annulation"));
        ca.setMotifAnnulation(rs.getString("motif_annulation"));
        ca.setSousLivraisonAjustement(rs.getBoolean("sous_livraison_ajustement"));
        ca.setSousLivraisonApprouvee(rs.getBoolean("sous_livraison_approuvee"));
        ca.setMontantHt(rs.getBigDecimal("montant_ht"));
        ca.setMontantTva(rs.getBigDecimal("montant_tva"));
        ca.setMontantTtc(rs.getBigDecimal("montant_ttc"));
        ca.setIdCreateur(rs.getInt("id_createur"));
        ca.setCreateurEmail(rs.getString("cr_email"));
        int app = rs.getInt("id_approbateur");
        ca.setIdApprobateur(rs.wasNull() ? null : app);
        ca.setApprobateurEmail(rs.getString("app_email"));
        ca.setDateApprobation(rs.getTimestamp("date_approbation"));
        return ca;
    }

    public static List<CommandeAchat> lister(String statut) throws SQLException {
        List<CommandeAchat> liste = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT ca.*, f.raison_sociale AS f_nom, u1.email AS cr_email, u2.email AS app_email "
                + "FROM commande_achat ca "
                + "JOIN fournisseur f ON f.id_fournisseur = ca.id_fournisseur "
                + "JOIN utilisateur u1 ON u1.id_utilisateur = ca.id_createur "
                + "LEFT JOIN utilisateur u2 ON u2.id_utilisateur = ca.id_approbateur WHERE 1=1 ");
        if (statut != null && !statut.isBlank()) {
            sql.append(" AND ca.statut = ? ");
        }
        sql.append(" ORDER BY ca.date_commande DESC, ca.id_commande_achat DESC");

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

    public static CommandeAchat trouverAvecDetails(int idCa) throws SQLException {
        try (Connection conn = Connexion.getConnection()) {
            CommandeAchat ca = null;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT ca.*, f.raison_sociale AS f_nom, u1.email AS cr_email, u2.email AS app_email "
                    + "FROM commande_achat ca "
                    + "JOIN fournisseur f ON f.id_fournisseur = ca.id_fournisseur "
                    + "JOIN utilisateur u1 ON u1.id_utilisateur = ca.id_createur "
                    + "LEFT JOIN utilisateur u2 ON u2.id_utilisateur = ca.id_approbateur WHERE ca.id_commande_achat = ?")) {
                ps.setInt(1, idCa);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        ca = map(rs);
                    }
                }
            }
            if (ca == null) {
                return null;
            }
            try (PreparedStatement psL = conn.prepareStatement(
                    "SELECT l.*, p.reference AS prod_ref, p.designation AS prod_des "
                    + "FROM ligne_commande_achat l JOIN produit p ON p.id_produit = l.id_produit "
                    + "WHERE l.id_commande_achat = ? ORDER BY l.id_ligne_ca ASC")) {
                psL.setInt(1, idCa);
                try (ResultSet rs = psL.executeQuery()) {
                    while (rs.next()) {
                        LigneCa l = new LigneCa();
                        l.setIdLigneCa(rs.getInt("id_ligne_ca"));
                        l.setIdCommandeAchat(rs.getInt("id_commande_achat"));
                        l.setIdProduit(rs.getInt("id_produit"));
                        l.setProduitReference(rs.getString("prod_ref"));
                        l.setProduitDesignation(rs.getString("prod_des"));
                        l.setQuantiteCommandee(rs.getInt("quantite_commandee"));
                        l.setQuantiteInitiale(rs.getInt("quantite_initiale"));
                        l.setQuantiteRecue(rs.getInt("quantite_recue"));
                        l.setPrixUnitaireHt(rs.getBigDecimal("prix_unitaire_ht"));
                        l.setTauxTva(rs.getBigDecimal("taux_tva"));
                        ca.getLignes().add(l);
                    }
                }
            }
            return ca;
        }
    }

    public static int creer(int idFournisseur, Date dateCmd, List<int[]> produitsQtes,
                            boolean soumettreApprobation, Utilisateur commercial, String ip) throws SQLException {
        if (produitsQtes == null || produitsQtes.isEmpty()) {
            throw new IllegalArgumentException("La commande d'achat doit contenir au moins un produit.");
        }
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psF = conn.prepareStatement("SELECT actif FROM fournisseur WHERE id_fournisseur = ?")) {
                psF.setInt(1, idFournisseur);
                try (ResultSet rs = psF.executeQuery()) {
                    if (!rs.next() || !rs.getBoolean("actif")) {
                        throw new IllegalArgumentException("Fournisseur introuvable ou inactif.");
                    }
                }
            }

            List<TvaCalculUtil.LigneInput> calcLignes = new ArrayList<>();
            List<Integer> prodIds = new ArrayList<>();
            for (int[] pq : produitsQtes) {
                if (pq[1] <= 0) {
                    throw new IllegalArgumentException("Quantité strictement positive requise.");
                }
                try (PreparedStatement psP = conn.prepareStatement(
                        "SELECT p.prix_achat, p.actif, t.taux FROM produit p JOIN taux_tva t ON t.id_tva = p.id_taux_tva WHERE p.id_produit = ?")) {
                    psP.setInt(1, pq[0]);
                    try (ResultSet rs = psP.executeQuery()) {
                        if (!rs.next() || !rs.getBoolean("actif")) {
                            throw new IllegalArgumentException("Produit #" + pq[0] + " introuvable ou inactif.");
                        }
                        prodIds.add(pq[0]);
                        calcLignes.add(new TvaCalculUtil.LigneInput(
                                rs.getBigDecimal("prix_achat"), pq[1], rs.getBigDecimal("taux")));
                    }
                }
            }

            TvaCalculUtil.ResultatCalcul res = TvaCalculUtil.calculer(calcLignes, null, BigDecimal.ZERO, BigDecimal.ZERO);
            String numero = NumeroUtil.genererNumero(conn, "COMMANDE_ACHAT", "CA");
            String statutInitial = soumettreApprobation ? STATUT_EN_ATTENTE_APPROBATION : STATUT_BROUILLON;

            int idCa;
            try (PreparedStatement psIns = conn.prepareStatement(
                    "INSERT INTO commande_achat (numero, date_commande, id_fournisseur, statut, "
                    + "montant_ht, montant_tva, montant_ttc, id_createur) VALUES (?, ?, ?, ?, ?, ?, ?, ?) RETURNING id_commande_achat")) {
                psIns.setString(1, numero);
                psIns.setDate(2, dateCmd != null ? dateCmd : Date.valueOf(LocalDate.now()));
                psIns.setInt(3, idFournisseur);
                psIns.setString(4, statutInitial);
                psIns.setBigDecimal(5, res.montantHt);
                psIns.setBigDecimal(6, res.montantTva);
                psIns.setBigDecimal(7, res.montantTtc);
                psIns.setInt(8, commercial.getIdUtilisateur());
                try (ResultSet rs = psIns.executeQuery()) {
                    rs.next();
                    idCa = rs.getInt(1);
                }
            }

            for (int i = 0; i < prodIds.size(); i++) {
                TvaCalculUtil.LigneInput li = calcLignes.get(i);
                try (PreparedStatement psL = conn.prepareStatement(
                        "INSERT INTO ligne_commande_achat (id_commande_achat, id_produit, quantite_commandee, "
                        + "quantite_initiale, prix_unitaire_ht, taux_tva) VALUES (?, ?, ?, ?, ?, ?)")) {
                    psL.setInt(1, idCa);
                    psL.setInt(2, prodIds.get(i));
                    psL.setInt(3, li.quantite);
                    psL.setInt(4, li.quantite);
                    psL.setBigDecimal(5, li.prixUnitaireHt);
                    psL.setBigDecimal(6, li.tauxTva);
                    psL.executeUpdate();
                }
            }

            JournalAudit.enregistrer(conn, commercial, "CREATION_COMMANDE_ACHAT", "COMMANDE_ACHAT",
                    idCa, numero, "Statut=" + statutInitial + ", TTC=" + res.montantTtc, ip);
            conn.commit();
            return idCa;
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    public static void soumettre(int idCa, Utilisateur commercial, String ip) throws SQLException {
        changerStatutSimple(idCa, STATUT_BROUILLON, STATUT_EN_ATTENTE_APPROBATION, false, commercial, "SOUMISSION_COMMANDE_ACHAT", ip);
    }

    public static void approuver(int idCa, Utilisateur admin, String ip) throws SQLException {
        if (!Utilisateur.ROLE_ADMINISTRATEUR.equals(admin.getRole())) {
            throw new SecurityException("Seul l'Administrateur approuve une commande d'achat (D051).");
        }
        changerStatutSimple(idCa, STATUT_EN_ATTENTE_APPROBATION, STATUT_APPROUVE, true, admin, "APPROBATION_COMMANDE_ACHAT", ip);
    }

    private static void changerStatutSimple(int idCa, String attendu, String nouveau, boolean setApprobateur,
                                            Utilisateur acteur, String actionAudit, String ip) throws SQLException {
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);
            String sql = setApprobateur
                    ? "UPDATE commande_achat SET statut = ?, id_approbateur = ?, date_approbation = CURRENT_TIMESTAMP WHERE id_commande_achat = ? AND statut = ? RETURNING numero"
                    : "UPDATE commande_achat SET statut = ? WHERE id_commande_achat = ? AND statut = ? RETURNING numero";
            String numero;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                if (setApprobateur) {
                    ps.setString(1, nouveau);
                    ps.setInt(2, acteur.getIdUtilisateur());
                    ps.setInt(3, idCa);
                    ps.setString(4, attendu);
                } else {
                    ps.setString(1, nouveau);
                    ps.setInt(2, idCa);
                    ps.setString(3, attendu);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalStateException("Transition impossible depuis l'état actuel (attendu : " + attendu + ").");
                    }
                    numero = rs.getString("numero");
                }
            }
            JournalAudit.enregistrer(conn, acteur, actionAudit, "COMMANDE_ACHAT", idCa, numero, attendu + " -> " + nouveau, ip);
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    /**
     * W05 : le Commercial demande l'annulation avant toute réception ; l'Administrateur approuve.
     */
    public static void demanderAnnulation(int idCa, String motif, Utilisateur commercial, String ip) throws SQLException {
        if (motif == null || motif.isBlank()) {
            throw new IllegalArgumentException("Un motif est obligatoire pour demander l'annulation.");
        }
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);
            try (PreparedStatement psRec = conn.prepareStatement(
                    "SELECT COUNT(*) FROM bon_reception WHERE id_commande_achat = ?")) {
                psRec.setInt(1, idCa);
                try (ResultSet rs = psRec.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new IllegalStateException("Impossible : une réception existe déjà sur cette commande d'achat (W05).");
                    }
                }
            }
            String numero;
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE commande_achat SET demande_annulation = TRUE, motif_annulation = ? "
                    + "WHERE id_commande_achat = ? AND statut IN ('BROUILLON', 'EN_ATTENTE_APPROBATION', 'APPROUVE') RETURNING numero")) {
                ps.setString(1, motif.trim());
                ps.setInt(2, idCa);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalStateException("Commande d'achat non annulable dans cet état.");
                    }
                    numero = rs.getString("numero");
                }
            }
            JournalAudit.enregistrer(conn, commercial, "DEMANDE_ANNULATION_CA", "COMMANDE_ACHAT", idCa, numero, motif.trim(), ip);
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    public static void deciderAnnulation(int idCa, boolean approuver, Utilisateur admin, String ip) throws SQLException {
        if (!Utilisateur.ROLE_ADMINISTRATEUR.equals(admin.getRole())) {
            throw new SecurityException("Seul l'Administrateur approuve l'annulation d'une commande d'achat (W05).");
        }
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);
            if (approuver) {
                try (PreparedStatement psRec = conn.prepareStatement(
                        "SELECT COUNT(*) FROM bon_reception WHERE id_commande_achat = ? AND statut = 'VALIDE'")) {
                    psRec.setInt(1, idCa);
                    try (ResultSet rs = psRec.executeQuery()) {
                        if (rs.next() && rs.getInt(1) > 0) {
                            throw new IllegalStateException("Une réception validée existe déjà.");
                        }
                    }
                }
            }
            String numero;
            String sql = approuver
                    ? "UPDATE commande_achat SET statut = 'ANNULE', demande_annulation = FALSE WHERE id_commande_achat = ? AND demande_annulation = TRUE RETURNING numero"
                    : "UPDATE commande_achat SET demande_annulation = FALSE WHERE id_commande_achat = ? AND demande_annulation = TRUE RETURNING numero";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, idCa);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalStateException("Aucune demande d'annulation en attente.");
                    }
                    numero = rs.getString("numero");
                }
            }
            JournalAudit.enregistrer(conn, admin,
                    approuver ? "APPROBATION_ANNULATION_CA" : "REFUS_ANNULATION_CA",
                    "COMMANDE_ACHAT", idCa, numero, null, ip);
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    /**
     * D065 : en cas de sous-livraison fournisseur, le Commercial ajuste les quantités de la commande d'achat.
     */
    public static void ajusterSousLivraison(int idCa, Map<Integer, Integer> nouvellesQtesParLigne,
                                            Utilisateur commercial, String ip) throws SQLException {
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);

            String numero;
            String statut;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT numero, statut FROM commande_achat WHERE id_commande_achat = ? FOR UPDATE")) {
                ps.setInt(1, idCa);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Commande d'achat introuvable.");
                    }
                    numero = rs.getString("numero");
                    statut = rs.getString("statut");
                }
            }
            if (!STATUT_APPROUVE.equals(statut)) {
                throw new IllegalStateException("Ajustement possible uniquement sur une commande d'achat APPROUVE.");
            }

            List<TvaCalculUtil.LigneInput> calcLignes = new ArrayList<>();
            try (PreparedStatement psL = conn.prepareStatement(
                    "SELECT id_ligne_ca, quantite_commandee, prix_unitaire_ht, taux_tva FROM ligne_commande_achat WHERE id_commande_achat = ? FOR UPDATE")) {
                psL.setInt(1, idCa);
                try (ResultSet rs = psL.executeQuery()) {
                    while (rs.next()) {
                        int idL = rs.getInt("id_ligne_ca");
                        int q = nouvellesQtesParLigne.getOrDefault(idL, rs.getInt("quantite_commandee"));
                        if (q <= 0 || q > rs.getInt("quantite_commandee")) {
                            throw new IllegalArgumentException("Quantité ajustée invalide (doit être entre 1 et la quantité commandée).");
                        }
                        try (PreparedStatement psUp = conn.prepareStatement(
                                "UPDATE ligne_commande_achat SET quantite_commandee = ? WHERE id_ligne_ca = ?")) {
                            psUp.setInt(1, q);
                            psUp.setInt(2, idL);
                            psUp.executeUpdate();
                        }
                        calcLignes.add(new TvaCalculUtil.LigneInput(
                                rs.getBigDecimal("prix_unitaire_ht"), q, rs.getBigDecimal("taux_tva")));
                    }
                }
            }

            TvaCalculUtil.ResultatCalcul res = TvaCalculUtil.calculer(calcLignes, null, BigDecimal.ZERO, BigDecimal.ZERO);
            try (PreparedStatement psUpCa = conn.prepareStatement(
                    "UPDATE commande_achat SET sous_livraison_ajustement = TRUE, sous_livraison_approuvee = FALSE, "
                    + "montant_ht = ?, montant_tva = ?, montant_ttc = ? WHERE id_commande_achat = ?")) {
                psUpCa.setBigDecimal(1, res.montantHt);
                psUpCa.setBigDecimal(2, res.montantTva);
                psUpCa.setBigDecimal(3, res.montantTtc);
                psUpCa.setInt(4, idCa);
                psUpCa.executeUpdate();
            }

            JournalAudit.enregistrer(conn, commercial, "AJUSTEMENT_SOUS_LIVRAISON_CA", "COMMANDE_ACHAT",
                    idCa, numero, "En attente approbation Administrateur", ip);
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    public static void approuverSousLivraison(int idCa, Utilisateur admin, String ip) throws SQLException {
        if (!Utilisateur.ROLE_ADMINISTRATEUR.equals(admin.getRole())) {
            throw new SecurityException("Seul l'Administrateur approuve la modification de sous-livraison (D065).");
        }
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);
            String numero;
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE commande_achat SET sous_livraison_approuvee = TRUE WHERE id_commande_achat = ? AND sous_livraison_ajustement = TRUE RETURNING numero")) {
                ps.setInt(1, idCa);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalStateException("Aucun ajustement de sous-livraison en attente.");
                    }
                    numero = rs.getString("numero");
                }
            }
            JournalAudit.enregistrer(conn, admin, "APPROBATION_SOUS_LIVRAISON_CA", "COMMANDE_ACHAT", idCa, numero, null, ip);
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }
}

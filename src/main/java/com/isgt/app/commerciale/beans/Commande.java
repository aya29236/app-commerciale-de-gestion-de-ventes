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
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * JavaBean Commande : gestion complète des commandes clients, coupons, crédit et réservations FIFO.
 */
public class Commande implements Serializable {

    public static final String STATUT_EN_ATTENTE = "EN_ATTENTE";
    public static final String STATUT_VALIDEE = "VALIDEE";
    public static final String STATUT_EN_COURS_LIVRAISON = "EN_COURS_LIVRAISON";
    public static final String STATUT_LIVREE = "LIVREE";
    public static final String STATUT_ANNULEE = "ANNULEE";
    public static final String STATUT_CLOTUREE_PARTIELLEMENT = "CLOTUREE_PARTIELLEMENT";

    private int idCommande;
    private String numero;
    private Date dateCommande;
    private int idClient;
    private String clientNom;
    private int idUtilisateur;
    private String createurEmail;
    private String statut = STATUT_EN_ATTENTE;
    private BigDecimal fraisLivraisonHt = BigDecimal.ZERO;
    private Integer idTauxTvaLivraison;
    private BigDecimal tauxTvaLivraison = BigDecimal.ZERO;
    private BigDecimal sousTotalHt = BigDecimal.ZERO;
    private BigDecimal remiseTotaleHt = BigDecimal.ZERO;
    private BigDecimal montantHt = BigDecimal.ZERO;
    private BigDecimal montantTva = BigDecimal.ZERO;
    private BigDecimal montantTtc = BigDecimal.ZERO;
    private String exceptionCreditStatut = "AUCUNE";
    private String exceptionCreditMotif;
    private Integer idRecommandantCredit;
    private Integer idApprobateurCredit;
    private Timestamp dateValidation;
    private Timestamp dateCreation;
    private List<LigneCommande> lignes = new ArrayList<>();
    private List<String> codesCoupons = new ArrayList<>();
    private List<Integer> idCoupons = new ArrayList<>();

    public Commande() {
    }

    public int getIdCommande() { return idCommande; }
    public void setIdCommande(int idCommande) { this.idCommande = idCommande; }

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public Date getDateCommande() { return dateCommande; }
    public void setDateCommande(Date dateCommande) { this.dateCommande = dateCommande; }

    public int getIdClient() { return idClient; }
    public void setIdClient(int idClient) { this.idClient = idClient; }

    public String getClientNom() { return clientNom; }
    public void setClientNom(String clientNom) { this.clientNom = clientNom; }

    public int getIdUtilisateur() { return idUtilisateur; }
    public void setIdUtilisateur(int idUtilisateur) { this.idUtilisateur = idUtilisateur; }

    public String getCreateurEmail() { return createurEmail; }
    public void setCreateurEmail(String createurEmail) { this.createurEmail = createurEmail; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public BigDecimal getFraisLivraisonHt() { return fraisLivraisonHt; }
    public void setFraisLivraisonHt(BigDecimal fraisLivraisonHt) { this.fraisLivraisonHt = fraisLivraisonHt; }

    public Integer getIdTauxTvaLivraison() { return idTauxTvaLivraison; }
    public void setIdTauxTvaLivraison(Integer idTauxTvaLivraison) { this.idTauxTvaLivraison = idTauxTvaLivraison; }

    public BigDecimal getTauxTvaLivraison() { return tauxTvaLivraison; }
    public void setTauxTvaLivraison(BigDecimal tauxTvaLivraison) { this.tauxTvaLivraison = tauxTvaLivraison; }

    public BigDecimal getSousTotalHt() { return sousTotalHt; }
    public void setSousTotalHt(BigDecimal sousTotalHt) { this.sousTotalHt = sousTotalHt; }

    public BigDecimal getRemiseTotaleHt() { return remiseTotaleHt; }
    public void setRemiseTotaleHt(BigDecimal remiseTotaleHt) { this.remiseTotaleHt = remiseTotaleHt; }

    public BigDecimal getMontantHt() { return montantHt; }
    public void setMontantHt(BigDecimal montantHt) { this.montantHt = montantHt; }

    public BigDecimal getMontantTva() { return montantTva; }
    public void setMontantTva(BigDecimal montantTva) { this.montantTva = montantTva; }

    public BigDecimal getMontantTtc() { return montantTtc; }
    public void setMontantTtc(BigDecimal montantTtc) { this.montantTtc = montantTtc; }

    public String getExceptionCreditStatut() { return exceptionCreditStatut; }
    public void setExceptionCreditStatut(String exceptionCreditStatut) { this.exceptionCreditStatut = exceptionCreditStatut; }

    public String getExceptionCreditMotif() { return exceptionCreditMotif; }
    public void setExceptionCreditMotif(String exceptionCreditMotif) { this.exceptionCreditMotif = exceptionCreditMotif; }

    public Integer getIdRecommandantCredit() { return idRecommandantCredit; }
    public void setIdRecommandantCredit(Integer idRecommandantCredit) { this.idRecommandantCredit = idRecommandantCredit; }

    public Integer getIdApprobateurCredit() { return idApprobateurCredit; }
    public void setIdApprobateurCredit(Integer idApprobateurCredit) { this.idApprobateurCredit = idApprobateurCredit; }

    public Timestamp getDateValidation() { return dateValidation; }
    public void setDateValidation(Timestamp dateValidation) { this.dateValidation = dateValidation; }

    public Timestamp getDateCreation() { return dateCreation; }
    public void setDateCreation(Timestamp dateCreation) { this.dateCreation = dateCreation; }

    public List<LigneCommande> getLignes() { return lignes; }
    public void setLignes(List<LigneCommande> lignes) { this.lignes = lignes; }

    public List<String> getCodesCoupons() { return codesCoupons; }
    public void setCodesCoupons(List<String> codesCoupons) { this.codesCoupons = codesCoupons; }

    public List<Integer> getIdCoupons() { return idCoupons; }
    public void setIdCoupons(List<Integer> idCoupons) { this.idCoupons = idCoupons; }

    private static Commande map(ResultSet rs) throws SQLException {
        Commande c = new Commande();
        c.setIdCommande(rs.getInt("id_commande"));
        c.setNumero(rs.getString("numero"));
        c.setDateCommande(rs.getDate("date_commande"));
        c.setIdClient(rs.getInt("id_client"));
        c.setClientNom(rs.getString("client_nom"));
        c.setIdUtilisateur(rs.getInt("id_utilisateur"));
        c.setCreateurEmail(rs.getString("createur_email"));
        c.setStatut(rs.getString("statut"));
        c.setFraisLivraisonHt(rs.getBigDecimal("frais_livraison_ht"));
        int idTvaL = rs.getInt("id_taux_tva_livraison");
        c.setIdTauxTvaLivraison(rs.wasNull() ? null : idTvaL);
        c.setTauxTvaLivraison(rs.getBigDecimal("taux_tva_livraison"));
        c.setSousTotalHt(rs.getBigDecimal("sous_total_ht"));
        c.setRemiseTotaleHt(rs.getBigDecimal("remise_totale_ht"));
        c.setMontantHt(rs.getBigDecimal("montant_ht"));
        c.setMontantTva(rs.getBigDecimal("montant_tva"));
        c.setMontantTtc(rs.getBigDecimal("montant_ttc"));
        c.setExceptionCreditStatut(rs.getString("exception_credit_statut"));
        c.setExceptionCreditMotif(rs.getString("exception_credit_motif"));
        int rec = rs.getInt("id_recommandant_credit");
        c.setIdRecommandantCredit(rs.wasNull() ? null : rec);
        int app = rs.getInt("id_approbateur_credit");
        c.setIdApprobateurCredit(rs.wasNull() ? null : app);
        c.setDateValidation(rs.getTimestamp("date_validation"));
        c.setDateCreation(rs.getTimestamp("date_creation"));
        return c;
    }

    public static List<Commande> rechercher(String motCle, Integer idClient, String statut,
                                            LocalDate dateDebut, LocalDate dateFin,
                                            int page, int taille) throws SQLException {
        List<Commande> liste = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT c.*, cl.raison_sociale AS client_nom, u.email AS createur_email "
                + "FROM commande c "
                + "JOIN client cl ON cl.id_client = c.id_client "
                + "JOIN utilisateur u ON u.id_utilisateur = c.id_utilisateur WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        appliquerFiltres(sql, params, motCle, idClient, statut, dateDebut, dateFin);
        sql.append(" ORDER BY c.date_commande DESC, c.id_commande DESC LIMIT ? OFFSET ?");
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

    public static int compter(String motCle, Integer idClient, String statut,
                              LocalDate dateDebut, LocalDate dateFin) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) FROM commande c JOIN client cl ON cl.id_client = c.id_client WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        appliquerFiltres(sql, params, motCle, idClient, statut, dateDebut, dateFin);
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
                                         Integer idClient, String statut, LocalDate dateDebut, LocalDate dateFin) {
        if (motCle != null && !motCle.isBlank()) {
            String like = "%" + motCle.trim().toLowerCase() + "%";
            sql.append(" AND (LOWER(c.numero) LIKE ? OR LOWER(cl.raison_sociale) LIKE ?) ");
            params.add(like);
            params.add(like);
        }
        if (idClient != null && idClient > 0) {
            sql.append(" AND c.id_client = ? ");
            params.add(idClient);
        }
        if (statut != null && !statut.isBlank()) {
            sql.append(" AND c.statut = ? ");
            params.add(statut.trim());
        }
        if (dateDebut != null) {
            sql.append(" AND c.date_commande >= ? ");
            params.add(Date.valueOf(dateDebut));
        }
        if (dateFin != null) {
            sql.append(" AND c.date_commande <= ? ");
            params.add(Date.valueOf(dateFin));
        }
    }

    public static Commande trouverAvecDetails(int idCommande) throws SQLException {
        try (Connection conn = Connexion.getConnection()) {
            Commande c = null;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT c.*, cl.raison_sociale AS client_nom, u.email AS createur_email "
                    + "FROM commande c JOIN client cl ON cl.id_client = c.id_client "
                    + "JOIN utilisateur u ON u.id_utilisateur = c.id_utilisateur WHERE c.id_commande = ?")) {
                ps.setInt(1, idCommande);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        c = map(rs);
                    }
                }
            }
            if (c == null) {
                return null;
            }
            try (PreparedStatement psL = conn.prepareStatement(
                    "SELECT lc.*, p.reference AS prod_ref, p.designation AS prod_des, p.unite_mesure "
                    + "FROM ligne_commande lc JOIN produit p ON p.id_produit = lc.id_produit "
                    + "WHERE lc.id_commande = ? ORDER BY lc.id_ligne_commande ASC")) {
                psL.setInt(1, idCommande);
                try (ResultSet rs = psL.executeQuery()) {
                    while (rs.next()) {
                        LigneCommande lc = new LigneCommande();
                        lc.setIdLigneCommande(rs.getInt("id_ligne_commande"));
                        lc.setIdCommande(rs.getInt("id_commande"));
                        lc.setIdProduit(rs.getInt("id_produit"));
                        lc.setProduitReference(rs.getString("prod_ref"));
                        lc.setProduitDesignation(rs.getString("prod_des"));
                        lc.setUniteMesure(rs.getString("unite_mesure"));
                        lc.setQuantiteCommandee(rs.getInt("quantite_commandee"));
                        lc.setQuantiteReservee(rs.getInt("quantite_reservee"));
                        lc.setQuantiteEnAttente(rs.getInt("quantite_en_attente"));
                        lc.setQuantiteLivree(rs.getInt("quantite_livree"));
                        lc.setQuantiteAnnulee(rs.getInt("quantite_annulee"));
                        lc.setPrixUnitaireHt(rs.getBigDecimal("prix_unitaire_ht"));
                        lc.setTauxTva(rs.getBigDecimal("taux_tva"));
                        lc.setRemiseAlloueeHt(rs.getBigDecimal("remise_allouee_ht"));
                        c.getLignes().add(lc);
                    }
                }
            }
            try (PreparedStatement psCp = conn.prepareStatement(
                    "SELECT cp.id_coupon, cp.code FROM utilisation_coupon uc JOIN coupon cp ON cp.id_coupon = uc.id_coupon WHERE uc.id_commande = ?")) {
                psCp.setInt(1, idCommande);
                try (ResultSet rs = psCp.executeQuery()) {
                    while (rs.next()) {
                        c.getIdCoupons().add(rs.getInt("id_coupon"));
                        c.getCodesCoupons().add(rs.getString("code"));
                    }
                }
            }
            return c;
        }
    }

    public static List<Commande> listerCommandesAvecReliquatEnAttente() throws SQLException {
        return rechercher(null, null, null, null, null, 1, 200);
    }

    private static class PreparationCommande {
        BigDecimal tauxLivraison = BigDecimal.ZERO;
        List<Integer> prodIds = new ArrayList<>();
        List<TvaCalculUtil.LigneInput> calcLignes = new ArrayList<>();
        List<TvaCalculUtil.CouponInput> calcCoupons = new ArrayList<>();
        TvaCalculUtil.ResultatCalcul resultat;
    }

    private static PreparationCommande preparerCalculCommande(
            Connection conn, int idClient, BigDecimal fraisLivraisonHt, Integer idTvaLivraison,
            List<int[]> produitsQuantites, List<Integer> idCoupons) throws SQLException {
        if (produitsQuantites == null || produitsQuantites.isEmpty()) {
            throw new IllegalArgumentException("Une commande doit contenir au moins une ligne produit.");
        }
        if (fraisLivraisonHt != null && fraisLivraisonHt.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Les frais de livraison ne peuvent pas être négatifs.");
        }

        Map<Integer, Integer> mapLignes = new LinkedHashMap<>();
        for (int[] pq : produitsQuantites) {
            if (pq[1] <= 0) {
                throw new IllegalArgumentException("Chaque ligne doit avoir une quantité strictement positive.");
            }
            mapLignes.merge(pq[0], pq[1], Integer::sum);
        }

        try (PreparedStatement psCl = conn.prepareStatement("SELECT actif FROM client WHERE id_client = ?")) {
            psCl.setInt(1, idClient);
            try (ResultSet rs = psCl.executeQuery()) {
                if (!rs.next() || !rs.getBoolean("actif")) {
                    throw new IllegalArgumentException("Client introuvable ou désactivé.");
                }
            }
        }

        PreparationCommande prep = new PreparationCommande();
        if (idTvaLivraison != null && idTvaLivraison > 0) {
            try (PreparedStatement psT = conn.prepareStatement("SELECT taux FROM taux_tva WHERE id_tva = ?")) {
                psT.setInt(1, idTvaLivraison);
                try (ResultSet rs = psT.executeQuery()) {
                    if (rs.next()) {
                        prep.tauxLivraison = rs.getBigDecimal("taux");
                    }
                }
            }
        }

        for (Map.Entry<Integer, Integer> e : mapLignes.entrySet()) {
            try (PreparedStatement psP = conn.prepareStatement(
                    "SELECT p.prix_vente, p.actif, t.taux FROM produit p JOIN taux_tva t ON t.id_tva = p.id_taux_tva WHERE p.id_produit = ?")) {
                psP.setInt(1, e.getKey());
                try (ResultSet rs = psP.executeQuery()) {
                    if (!rs.next() || !rs.getBoolean("actif")) {
                        throw new IllegalArgumentException("Produit #" + e.getKey() + " introuvable ou inactif.");
                    }
                    prep.prodIds.add(e.getKey());
                    prep.calcLignes.add(new TvaCalculUtil.LigneInput(
                            rs.getBigDecimal("prix_vente"), e.getValue(), rs.getBigDecimal("taux")));
                }
            }
        }

        if (idCoupons != null) {
            for (Integer idCp : idCoupons) {
                if (idCp == null || idCp <= 0) {
                    continue;
                }
                Coupon cp = Coupon.trouverParId(idCp);
                if (cp == null) {
                    throw new IllegalArgumentException("Coupon #" + idCp + " introuvable.");
                }
                Coupon.verifierEligibilite(conn, cp, idClient);
                prep.calcCoupons.add(new TvaCalculUtil.CouponInput(cp.getIdCoupon(), cp.getTypeRemise(), cp.getValeur()));
            }
        }
        prep.calcCoupons.sort((a, b) -> Integer.compare(a.idCoupon, b.idCoupon));

        prep.resultat = TvaCalculUtil.calculer(
                prep.calcLignes, prep.calcCoupons,
                fraisLivraisonHt != null ? fraisLivraisonHt : BigDecimal.ZERO, prep.tauxLivraison);
        return prep;
    }

    private static void enregistrerLignesEtCoupons(Connection conn, int idCommande, int idClient,
                                                   PreparationCommande prep) throws SQLException {
        String sqlLigne = "INSERT INTO ligne_commande (id_commande, id_produit, quantite_commandee, "
                + "prix_unitaire_ht, taux_tva, remise_allouee_ht) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement psL = conn.prepareStatement(sqlLigne)) {
            for (int i = 0; i < prep.prodIds.size(); i++) {
                TvaCalculUtil.LigneInput li = prep.calcLignes.get(i);
                psL.setInt(1, idCommande);
                psL.setInt(2, prep.prodIds.get(i));
                psL.setInt(3, li.quantite);
                psL.setBigDecimal(4, li.prixUnitaireHt);
                psL.setBigDecimal(5, li.tauxTva);
                psL.setBigDecimal(6, prep.resultat.remisesParLigne.get(i));
                psL.addBatch();
            }
            psL.executeBatch();
        }

        for (int i = 0; i < prep.calcCoupons.size(); i++) {
            try (PreparedStatement psUc = conn.prepareStatement(
                    "INSERT INTO utilisation_coupon (id_coupon, id_commande, id_client, montant_remise_ht) VALUES (?, ?, ?, ?)")) {
                psUc.setInt(1, prep.calcCoupons.get(i).idCoupon);
                psUc.setInt(2, idCommande);
                psUc.setInt(3, idClient);
                psUc.setBigDecimal(4, prep.resultat.remisesParCoupon.get(i));
                psUc.executeUpdate();
            }
        }
    }

    /**
     * Crée une commande au statut EN_ATTENTE (D040) avec prix/TVA historiques et calcul coupons/TVA (O09, W09, W10).
     */
    public static int creer(int idClient, Date dateCommande, BigDecimal fraisLivraisonHt, Integer idTvaLivraison,
                            List<int[]> produitsQuantites, List<Integer> idCoupons,
                            Utilisateur commercial, String ip) throws SQLException {
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);

            PreparationCommande prep = preparerCalculCommande(
                    conn, idClient, fraisLivraisonHt, idTvaLivraison, produitsQuantites, idCoupons);

            String numero = NumeroUtil.genererNumero(conn, "COMMANDE", "CMD");
            int idCommande;
            String sqlCmd = "INSERT INTO commande (numero, date_commande, id_client, id_utilisateur, statut, "
                    + "frais_livraison_ht, id_taux_tva_livraison, taux_tva_livraison, sous_total_ht, "
                    + "remise_totale_ht, montant_ht, montant_tva, montant_ttc) "
                    + "VALUES (?, ?, ?, ?, 'EN_ATTENTE', ?, ?, ?, ?, ?, ?, ?, ?) RETURNING id_commande";
            try (PreparedStatement psCmd = conn.prepareStatement(sqlCmd)) {
                psCmd.setString(1, numero);
                psCmd.setDate(2, dateCommande != null ? dateCommande : Date.valueOf(LocalDate.now()));
                psCmd.setInt(3, idClient);
                psCmd.setInt(4, commercial.getIdUtilisateur());
                psCmd.setBigDecimal(5, prep.resultat.fraisLivraisonHt);
                if (idTvaLivraison != null && idTvaLivraison > 0) {
                    psCmd.setInt(6, idTvaLivraison);
                } else {
                    psCmd.setNull(6, Types.INTEGER);
                }
                psCmd.setBigDecimal(7, prep.tauxLivraison);
                psCmd.setBigDecimal(8, prep.resultat.sousTotalHt);
                psCmd.setBigDecimal(9, prep.resultat.remiseTotaleHt);
                psCmd.setBigDecimal(10, prep.resultat.montantHt);
                psCmd.setBigDecimal(11, prep.resultat.montantTva);
                psCmd.setBigDecimal(12, prep.resultat.montantTtc);
                try (ResultSet rs = psCmd.executeQuery()) {
                    rs.next();
                    idCommande = rs.getInt(1);
                }
            }

            enregistrerLignesEtCoupons(conn, idCommande, idClient, prep);

            JournalAudit.enregistrer(conn, commercial, "CREATION_COMMANDE", "COMMANDE", idCommande,
                    numero, "Statut=EN_ATTENTE, TTC=" + prep.resultat.montantTtc, ip);
            conn.commit();
            return idCommande;
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    /**
     * Modifie une commande tant qu'elle est au statut EN_ATTENTE (UC26).
     */
    public static void modifierEnAttente(int idCommande, int idClient, Date dateCommande, BigDecimal fraisLivraisonHt,
                                         Integer idTvaLivraison, List<int[]> produitsQuantites, List<Integer> idCoupons,
                                         Utilisateur commercial, String ip) throws SQLException {
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);

            String numero;
            String statut;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT numero, statut FROM commande WHERE id_commande = ? FOR UPDATE")) {
                ps.setInt(1, idCommande);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Commande introuvable.");
                    }
                    numero = rs.getString("numero");
                    statut = rs.getString("statut");
                }
            }
            if (!STATUT_EN_ATTENTE.equals(statut)) {
                throw new IllegalStateException("Seule une commande EN_ATTENTE peut être modifiée (UC26).");
            }

            try (PreparedStatement psDelCp = conn.prepareStatement("DELETE FROM utilisation_coupon WHERE id_commande = ?")) {
                psDelCp.setInt(1, idCommande);
                psDelCp.executeUpdate();
            }
            try (PreparedStatement psDelL = conn.prepareStatement("DELETE FROM ligne_commande WHERE id_commande = ?")) {
                psDelL.setInt(1, idCommande);
                psDelL.executeUpdate();
            }

            PreparationCommande prep = preparerCalculCommande(
                    conn, idClient, fraisLivraisonHt, idTvaLivraison, produitsQuantites, idCoupons);

            String sqlUp = "UPDATE commande SET date_commande = ?, id_client = ?, frais_livraison_ht = ?, "
                    + "id_taux_tva_livraison = ?, taux_tva_livraison = ?, sous_total_ht = ?, "
                    + "remise_totale_ht = ?, montant_ht = ?, montant_tva = ?, montant_ttc = ?, "
                    + "exception_credit_statut = 'AUCUNE', exception_credit_motif = NULL "
                    + "WHERE id_commande = ?";
            try (PreparedStatement psUp = conn.prepareStatement(sqlUp)) {
                psUp.setDate(1, dateCommande != null ? dateCommande : Date.valueOf(LocalDate.now()));
                psUp.setInt(2, idClient);
                psUp.setBigDecimal(3, prep.resultat.fraisLivraisonHt);
                if (idTvaLivraison != null && idTvaLivraison > 0) {
                    psUp.setInt(4, idTvaLivraison);
                } else {
                    psUp.setNull(4, Types.INTEGER);
                }
                psUp.setBigDecimal(5, prep.tauxLivraison);
                psUp.setBigDecimal(6, prep.resultat.sousTotalHt);
                psUp.setBigDecimal(7, prep.resultat.remiseTotaleHt);
                psUp.setBigDecimal(8, prep.resultat.montantHt);
                psUp.setBigDecimal(9, prep.resultat.montantTva);
                psUp.setBigDecimal(10, prep.resultat.montantTtc);
                psUp.setInt(11, idCommande);
                psUp.executeUpdate();
            }

            enregistrerLignesEtCoupons(conn, idCommande, idClient, prep);

            JournalAudit.enregistrer(conn, commercial, "MODIFICATION_COMMANDE", "COMMANDE", idCommande,
                    numero, "TTC=" + prep.resultat.montantTtc, ip);
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    /**
     * Validation explicite d'une commande (D040, D041, D016, D070, O07, O08).
     * Retourne true si validée ; false si bloquée en attente d'approbation d'exception de crédit.
     */
    public static boolean valider(int idCommande, Utilisateur commercial, String ip) throws SQLException {
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);

            String numero;
            int idClient;
            String statut;
            BigDecimal montantTtc;
            String exceptionStatut;

            try (PreparedStatement psCmd = conn.prepareStatement(
                    "SELECT numero, id_client, statut, montant_ttc, exception_credit_statut "
                    + "FROM commande WHERE id_commande = ? FOR UPDATE")) {
                psCmd.setInt(1, idCommande);
                try (ResultSet rs = psCmd.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Commande introuvable.");
                    }
                    numero = rs.getString("numero");
                    idClient = rs.getInt("id_client");
                    statut = rs.getString("statut");
                    montantTtc = rs.getBigDecimal("montant_ttc");
                    exceptionStatut = rs.getString("exception_credit_statut");
                }
            }

            if (!STATUT_EN_ATTENTE.equals(statut)) {
                throw new IllegalStateException("Seule une commande au statut EN_ATTENTE peut être validée.");
            }

            try (PreparedStatement psCl = conn.prepareStatement(
                    "SELECT actif FROM client WHERE id_client = ? FOR UPDATE")) {
                psCl.setInt(1, idClient);
                try (ResultSet rs = psCl.executeQuery()) {
                    if (!rs.next() || !rs.getBoolean("actif")) {
                        throw new IllegalStateException("Le client est désactivé.");
                    }
                }
            }

            if ("REFUSEE".equals(exceptionStatut)) {
                throw new IllegalStateException("Validation refusée : l'exception de crédit a été rejetée par l'Administrateur.");
            }

            // Contrôle plafond de crédit (D016, O08)
            Client.ExpositionCredit exp = Client.calculerExposition(conn, idClient);
            if (exp.isDepassement(montantTtc) && !"APPROUVEE".equals(exceptionStatut)) {
                if ("AUCUNE".equals(exceptionStatut)) {
                    try (PreparedStatement psExc = conn.prepareStatement(
                            "UPDATE commande SET exception_credit_statut = 'EN_ATTENTE' WHERE id_commande = ?")) {
                        psExc.setInt(1, idCommande);
                        psExc.executeUpdate();
                    }
                    JournalAudit.enregistrer(conn, commercial, "DEMANDE_EXCEPTION_CREDIT", "EXCEPTION_CREDIT",
                            idCommande, numero,
                            "Exposition=" + exp.getExpositionNette() + " + Commande=" + montantTtc
                            + " > Plafond=" + exp.getPlafondCredit(), ip);
                }
                conn.commit();
                return false;
            }

            // Vérifier et incrémenter les coupons rattachés à la commande
            try (PreparedStatement psCp = conn.prepareStatement(
                    "SELECT c.id_coupon, c.code, c.statut, c.limite_globale, c.utilisations_actuelles, c.date_expiration "
                    + "FROM utilisation_coupon uc JOIN coupon c ON c.id_coupon = uc.id_coupon "
                    + "WHERE uc.id_commande = ? FOR UPDATE OF c")) {
                psCp.setInt(1, idCommande);
                try (ResultSet rs = psCp.executeQuery()) {
                    while (rs.next()) {
                        String stCp = rs.getString("statut");
                        Date expCp = rs.getDate("date_expiration");
                        int limObj = rs.getInt("limite_globale");
                        boolean hasLim = !rs.wasNull();
                        int util = rs.getInt("utilisations_actuelles");
                        if (!"ACTIF".equals(stCp)
                                || (expCp != null && expCp.toLocalDate().isBefore(LocalDate.now()))
                                || (hasLim && util >= limObj)) {
                            throw new IllegalStateException("Le coupon " + rs.getString("code") + " n'est plus éligible.");
                        }
                        try (PreparedStatement psInc = conn.prepareStatement(
                                "UPDATE coupon SET utilisations_actuelles = utilisations_actuelles + 1 WHERE id_coupon = ?")) {
                            psInc.setInt(1, rs.getInt("id_coupon"));
                            psInc.executeUpdate();
                        }
                    }
                }
            }

            // Réservation immédiate du stock disponible + reliquat en attente (D041, D070, O07)
            Timestamp expiration = Timestamp.valueOf(LocalDateTime.now().plusDays(7));
            List<int[]> lignes = new ArrayList<>(); // [id_ligne, id_produit, qty_cmd]
            try (PreparedStatement psL = conn.prepareStatement(
                    "SELECT id_ligne_commande, id_produit, quantite_commandee "
                    + "FROM ligne_commande WHERE id_commande = ? ORDER BY id_produit ASC, id_ligne_commande ASC FOR UPDATE")) {
                psL.setInt(1, idCommande);
                try (ResultSet rs = psL.executeQuery()) {
                    while (rs.next()) {
                        lignes.add(new int[]{
                            rs.getInt("id_ligne_commande"),
                            rs.getInt("id_produit"),
                            rs.getInt("quantite_commandee")
                        });
                    }
                }
            }
            if (lignes.isEmpty()) {
                throw new IllegalStateException("Impossible de valider une commande sans lignes.");
            }

            for (int[] l : lignes) {
                int idLigne = l[0];
                int idProd = l[1];
                int qtyCmd = l[2];

                int stockPhysique;
                int stockReserve;
                try (PreparedStatement psP = conn.prepareStatement(
                        "SELECT stock_physique, stock_reserve FROM produit WHERE id_produit = ? FOR UPDATE")) {
                    psP.setInt(1, idProd);
                    try (ResultSet rs = psP.executeQuery()) {
                        rs.next();
                        stockPhysique = rs.getInt("stock_physique");
                        stockReserve = rs.getInt("stock_reserve");
                    }
                }

                int dispo = Math.max(0, stockPhysique - stockReserve);
                int aReserver = Math.min(qtyCmd, dispo);
                int enAttente = qtyCmd - aReserver;

                try (PreparedStatement psUpL = conn.prepareStatement(
                        "UPDATE ligne_commande SET quantite_reservee = ?, quantite_en_attente = ? WHERE id_ligne_commande = ?")) {
                    psUpL.setInt(1, aReserver);
                    psUpL.setInt(2, enAttente);
                    psUpL.setInt(3, idLigne);
                    psUpL.executeUpdate();
                }

                if (aReserver > 0) {
                    try (PreparedStatement psUpP = conn.prepareStatement(
                            "UPDATE produit SET stock_reserve = stock_reserve + ? WHERE id_produit = ?")) {
                        psUpP.setInt(1, aReserver);
                        psUpP.setInt(2, idProd);
                        psUpP.executeUpdate();
                    }
                    try (PreparedStatement psInsR = conn.prepareStatement(
                            "INSERT INTO reservation_stock (id_commande, id_ligne_commande, id_produit, "
                            + "quantite_initiale, quantite_restante, statut, date_expiration) "
                            + "VALUES (?, ?, ?, ?, ?, 'ACTIVE', ?)")) {
                        psInsR.setInt(1, idCommande);
                        psInsR.setInt(2, idLigne);
                        psInsR.setInt(3, idProd);
                        psInsR.setInt(4, aReserver);
                        psInsR.setInt(5, aReserver);
                        psInsR.setTimestamp(6, expiration);
                        psInsR.executeUpdate();
                    }
                    MouvementStock.enregistrer(conn, idProd, "RESERVATION", aReserver,
                            stockPhysique, stockPhysique, "COMMANDE", idCommande, numero,
                            "Réservation à validation (expiration 7 jours)", commercial);
                }
            }

            try (PreparedStatement psVal = conn.prepareStatement(
                    "UPDATE commande SET statut = 'VALIDEE', date_validation = CURRENT_TIMESTAMP WHERE id_commande = ?")) {
                psVal.setInt(1, idCommande);
                psVal.executeUpdate();
            }

            JournalAudit.enregistrer(conn, commercial, "VALIDATION_COMMANDE", "COMMANDE",
                    idCommande, numero, "Commande validée et stock réservé", ip);
            conn.commit();
            return true;
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    public static void recommanderExceptionCredit(int idCommande, String motif, Utilisateur comptable, String ip) throws SQLException {
        if (!Utilisateur.ROLE_COMPTABLE.equals(comptable.getRole())) {
            throw new SecurityException("Seul le Comptable peut recommander une exception de crédit (D086).");
        }
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);
            String numero;
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE commande SET exception_credit_statut = 'RECOMMANDEE', "
                    + "exception_credit_motif = ?, id_recommandant_credit = ? "
                    + "WHERE id_commande = ? AND statut = 'EN_ATTENTE' RETURNING numero")) {
                ps.setString(1, motif != null ? motif.trim() : "Recommandation Comptable");
                ps.setInt(2, comptable.getIdUtilisateur());
                ps.setInt(3, idCommande);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalStateException("Commande introuvable ou non éligible.");
                    }
                    numero = rs.getString("numero");
                }
            }
            JournalAudit.enregistrer(conn, comptable, "RECOMMANDATION_EXCEPTION_CREDIT", "EXCEPTION_CREDIT",
                    idCommande, numero, motif, ip);
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    public static void deciderExceptionCredit(int idCommande, boolean approuver, String motif,
                                              Utilisateur admin, String ip) throws SQLException {
        if (!Utilisateur.ROLE_ADMINISTRATEUR.equals(admin.getRole())) {
            throw new SecurityException("Seul l'Administrateur peut approuver ou refuser une exception de crédit (D086).");
        }
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);
            String nouveau = approuver ? "APPROUVEE" : "REFUSEE";
            String numero;
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE commande SET exception_credit_statut = ?, "
                    + "exception_credit_motif = COALESCE(?, exception_credit_motif), id_approbateur_credit = ? "
                    + "WHERE id_commande = ? AND statut = 'EN_ATTENTE' RETURNING numero")) {
                ps.setString(1, nouveau);
                ps.setString(2, motif != null && !motif.isBlank() ? motif.trim() : null);
                ps.setInt(3, admin.getIdUtilisateur());
                ps.setInt(4, idCommande);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalStateException("Commande introuvable ou déjà validée.");
                    }
                    numero = rs.getString("numero");
                }
            }
            JournalAudit.enregistrer(conn, admin,
                    approuver ? "APPROBATION_EXCEPTION_CREDIT" : "REFUS_EXCEPTION_CREDIT",
                    "EXCEPTION_CREDIT", idCommande, numero, motif, ip);
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    /**
     * Annule une commande encore EN_ATTENTE (UC28) et libère les réservations de coupon associées.
     */
    public static void annulerEnAttente(int idCommande, Utilisateur commercial, String ip) throws SQLException {
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);
            String numero;
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE commande SET statut = 'ANNULEE' WHERE id_commande = ? AND statut = 'EN_ATTENTE' RETURNING numero")) {
                ps.setInt(1, idCommande);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalStateException("Seule une commande EN_ATTENTE peut être annulée directement.");
                    }
                    numero = rs.getString("numero");
                }
            }
            try (PreparedStatement psDelCp = conn.prepareStatement(
                    "DELETE FROM utilisation_coupon WHERE id_commande = ?")) {
                psDelCp.setInt(1, idCommande);
                psDelCp.executeUpdate();
            }
            JournalAudit.enregistrer(conn, commercial, "ANNULATION_COMMANDE_EN_ATTENTE", "COMMANDE",
                    idCommande, numero, "Annulée avant validation", ip);
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    /**
     * Annulation partielle des quantités non livrées (W02, D018, UC29).
     */
    public static void annulerQuantitesNonLivrees(int idCommande, Utilisateur commercial, String ip) throws SQLException {
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);

            String numero;
            String statut;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT numero, statut FROM commande WHERE id_commande = ? FOR UPDATE")) {
                ps.setInt(1, idCommande);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Commande introuvable.");
                    }
                    numero = rs.getString("numero");
                    statut = rs.getString("statut");
                }
            }

            if (!STATUT_VALIDEE.equals(statut) && !STATUT_EN_COURS_LIVRAISON.equals(statut)) {
                throw new IllegalStateException("Les quantités restantes ne peuvent être annulées que sur une commande validée ou en cours.");
            }

            // Vérifier qu'aucun BL brouillon n'est en cours sur cette commande
            try (PreparedStatement psBl = conn.prepareStatement(
                    "SELECT 1 FROM bon_livraison WHERE id_commande = ? AND statut = 'BROUILLON'")) {
                psBl.setInt(1, idCommande);
                try (ResultSet rs = psBl.executeQuery()) {
                    if (rs.next()) {
                        throw new IllegalStateException("Un bon de livraison brouillon existe sur cette commande ; confirmez-le ou supprimez-le d'abord.");
                    }
                }
            }

            // Libérer toutes les réservations actives de cette commande
            try (PreparedStatement psRes = conn.prepareStatement(
                    "SELECT id_reservation, id_produit, quantite_restante FROM reservation_stock "
                    + "WHERE id_commande = ? AND statut = 'ACTIVE' ORDER BY id_produit ASC FOR UPDATE")) {
                psRes.setInt(1, idCommande);
                try (ResultSet rs = psRes.executeQuery()) {
                    while (rs.next()) {
                        int idR = rs.getInt("id_reservation");
                        int idP = rs.getInt("id_produit");
                        int q = rs.getInt("quantite_restante");
                        if (q > 0) {
                            int stockPhys = 0;
                            try (PreparedStatement psP = conn.prepareStatement(
                                    "UPDATE produit SET stock_reserve = GREATEST(0, stock_reserve - ?) WHERE id_produit = ? RETURNING stock_physique")) {
                                psP.setInt(1, q);
                                psP.setInt(2, idP);
                                try (ResultSet rsP = psP.executeQuery()) {
                                    if (rsP.next()) {
                                        stockPhys = rsP.getInt("stock_physique");
                                    }
                                }
                            }
                            MouvementStock.enregistrer(conn, idP, "LIBERATION_RESERVATION", q,
                                    stockPhys, stockPhys, "COMMANDE", idCommande, numero,
                                    "Annulation des quantités non livrées (W02)", commercial);
                        }
                        try (PreparedStatement psUpR = conn.prepareStatement(
                                "UPDATE reservation_stock SET statut = 'LIBEREE', quantite_restante = 0, date_cloture = CURRENT_TIMESTAMP WHERE id_reservation = ?")) {
                            psUpR.setInt(1, idR);
                            psUpR.executeUpdate();
                        }
                    }
                }
            }

            int totalLivree = 0;
            try (PreparedStatement psLc = conn.prepareStatement(
                    "UPDATE ligne_commande SET quantite_annulee = quantite_commandee - quantite_livree, "
                    + "quantite_reservee = 0, quantite_en_attente = 0 WHERE id_commande = ? RETURNING quantite_livree")) {
                psLc.setInt(1, idCommande);
                try (ResultSet rs = psLc.executeQuery()) {
                    while (rs.next()) {
                        totalLivree += rs.getInt("quantite_livree");
                    }
                }
            }

            String nouveauStatut = totalLivree > 0 ? STATUT_CLOTUREE_PARTIELLEMENT : STATUT_ANNULEE;
            try (PreparedStatement psUpCmd = conn.prepareStatement(
                    "UPDATE commande SET statut = ? WHERE id_commande = ?")) {
                psUpCmd.setString(1, nouveauStatut);
                psUpCmd.setInt(2, idCommande);
                psUpCmd.executeUpdate();
            }

            JournalAudit.enregistrer(conn, commercial, "ANNULATION_RELIQUAT_COMMANDE", "COMMANDE",
                    idCommande, numero, "Nouveau statut=" + nouveauStatut, ip);
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }
}

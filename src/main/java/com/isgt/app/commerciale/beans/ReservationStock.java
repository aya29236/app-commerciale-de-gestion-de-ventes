package com.isgt.app.commerciale.beans;

import com.isgt.app.commerciale.utils.Connexion;
import java.io.Serializable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * JavaBean ReservationStock : gestion des réservations, réallocation FIFO (D071, D088)
 * et expiration à 7 jours (D084, W01, W06, O07).
 */
public class ReservationStock implements Serializable {

    private int idReservation;
    private int idCommande;
    private String commandeNumero;
    private String clientNom;
    private int idLigneCommande;
    private int idProduit;
    private String produitReference;
    private String produitDesignation;
    private int quantiteInitiale;
    private int quantiteRestante;
    private String statut;
    private Timestamp dateCreation;
    private Timestamp dateExpiration;
    private Timestamp dateCloture;

    public ReservationStock() {
    }

    public int getIdReservation() { return idReservation; }
    public void setIdReservation(int idReservation) { this.idReservation = idReservation; }

    public int getIdCommande() { return idCommande; }
    public void setIdCommande(int idCommande) { this.idCommande = idCommande; }

    public String getCommandeNumero() { return commandeNumero; }
    public void setCommandeNumero(String commandeNumero) { this.commandeNumero = commandeNumero; }

    public String getClientNom() { return clientNom; }
    public void setClientNom(String clientNom) { this.clientNom = clientNom; }

    public int getIdLigneCommande() { return idLigneCommande; }
    public void setIdLigneCommande(int idLigneCommande) { this.idLigneCommande = idLigneCommande; }

    public int getIdProduit() { return idProduit; }
    public void setIdProduit(int idProduit) { this.idProduit = idProduit; }

    public String getProduitReference() { return produitReference; }
    public void setProduitReference(String produitReference) { this.produitReference = produitReference; }

    public String getProduitDesignation() { return produitDesignation; }
    public void setProduitDesignation(String produitDesignation) { this.produitDesignation = produitDesignation; }

    public int getQuantiteInitiale() { return quantiteInitiale; }
    public void setQuantiteInitiale(int quantiteInitiale) { this.quantiteInitiale = quantiteInitiale; }

    public int getQuantiteRestante() { return quantiteRestante; }
    public void setQuantiteRestante(int quantiteRestante) { this.quantiteRestante = quantiteRestante; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public Timestamp getDateCreation() { return dateCreation; }
    public void setDateCreation(Timestamp dateCreation) { this.dateCreation = dateCreation; }

    public Timestamp getDateExpiration() { return dateExpiration; }
    public void setDateExpiration(Timestamp dateExpiration) { this.dateExpiration = dateExpiration; }

    public Timestamp getDateCloture() { return dateCloture; }
    public void setDateCloture(Timestamp dateCloture) { this.dateCloture = dateCloture; }

    public boolean isExpireeMaintenant() {
        return "ACTIVE".equals(statut) && dateExpiration != null && dateExpiration.before(new Timestamp(System.currentTimeMillis()));
    }

    public static List<ReservationStock> lister(String statut, int page, int taille) throws SQLException {
        List<ReservationStock> liste = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT r.*, cmd.numero AS cmd_num, cl.raison_sociale AS cl_nom, "
                + "p.reference AS prod_ref, p.designation AS prod_des "
                + "FROM reservation_stock r "
                + "JOIN commande cmd ON cmd.id_commande = r.id_commande "
                + "JOIN client cl ON cl.id_client = cmd.id_client "
                + "JOIN produit p ON p.id_produit = r.id_produit WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (statut != null && !statut.isBlank()) {
            sql.append(" AND r.statut = ? ");
            params.add(statut.trim());
        }
        sql.append(" ORDER BY r.date_expiration ASC, r.id_reservation DESC LIMIT ? OFFSET ?");
        params.add(taille);
        params.add((Math.max(1, page) - 1) * taille);

        try (Connection conn = Connexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ReservationStock r = new ReservationStock();
                    r.setIdReservation(rs.getInt("id_reservation"));
                    r.setIdCommande(rs.getInt("id_commande"));
                    r.setCommandeNumero(rs.getString("cmd_num"));
                    r.setClientNom(rs.getString("cl_nom"));
                    r.setIdLigneCommande(rs.getInt("id_ligne_commande"));
                    r.setIdProduit(rs.getInt("id_produit"));
                    r.setProduitReference(rs.getString("prod_ref"));
                    r.setProduitDesignation(rs.getString("prod_des"));
                    r.setQuantiteInitiale(rs.getInt("quantite_initiale"));
                    r.setQuantiteRestante(rs.getInt("quantite_restante"));
                    r.setStatut(rs.getString("statut"));
                    r.setDateCreation(rs.getTimestamp("date_creation"));
                    r.setDateExpiration(rs.getTimestamp("date_expiration"));
                    r.setDateCloture(rs.getTimestamp("date_cloture"));
                    liste.add(r);
                }
            }
        }
        return liste;
    }

    /**
     * Réalloue automatiquement le stock disponible d'un produit aux commandes en attente
     * triées par ancienneté (date_validation ASC) puis numéro de commande croissant (D071, D088).
     * Chaque nouvelle réservation démarre son propre délai de 7 jours (O07).
     */
    public static int reallouerPourProduit(Connection conn, int idProduit, Utilisateur acteur, String ip) throws SQLException {
        int stockPhysique;
        int stockReserve;
        String refProduit;
        try (PreparedStatement psP = conn.prepareStatement(
                "SELECT reference, stock_physique, stock_reserve FROM produit WHERE id_produit = ? FOR UPDATE")) {
            psP.setInt(1, idProduit);
            try (ResultSet rs = psP.executeQuery()) {
                if (!rs.next()) {
                    return 0;
                }
                refProduit = rs.getString("reference");
                stockPhysique = rs.getInt("stock_physique");
                stockReserve = rs.getInt("stock_reserve");
            }
        }
        int disponible = stockPhysique - stockReserve;
        if (disponible <= 0) {
            return 0;
        }

        String sqlLignes = "SELECT lc.id_ligne_commande, lc.id_commande, lc.quantite_en_attente, c.numero "
                + "FROM ligne_commande lc "
                + "JOIN commande c ON c.id_commande = lc.id_commande "
                + "WHERE lc.id_produit = ? AND lc.quantite_en_attente > 0 "
                + "AND c.statut IN ('VALIDEE', 'EN_COURS_LIVRAISON') "
                + "ORDER BY COALESCE(c.date_validation, c.date_creation) ASC, c.numero ASC, lc.id_ligne_commande ASC "
                + "FOR UPDATE OF lc";

        int totalAlloue = 0;
        Timestamp expiration = Timestamp.valueOf(LocalDateTime.now().plusDays(7));

        try (PreparedStatement psL = conn.prepareStatement(sqlLignes)) {
            psL.setInt(1, idProduit);
            try (ResultSet rs = psL.executeQuery()) {
                while (rs.next() && disponible > 0) {
                    int idLigne = rs.getInt("id_ligne_commande");
                    int idCmd = rs.getInt("id_commande");
                    int enAttente = rs.getInt("quantite_en_attente");
                    String cmdNum = rs.getString("numero");

                    int aAllouer = Math.min(disponible, enAttente);
                    if (aAllouer <= 0) {
                        continue;
                    }

                    try (PreparedStatement psUpL = conn.prepareStatement(
                            "UPDATE ligne_commande SET quantite_reservee = quantite_reservee + ?, "
                            + "quantite_en_attente = quantite_en_attente - ? WHERE id_ligne_commande = ?")) {
                        psUpL.setInt(1, aAllouer);
                        psUpL.setInt(2, aAllouer);
                        psUpL.setInt(3, idLigne);
                        psUpL.executeUpdate();
                    }

                    try (PreparedStatement psInsR = conn.prepareStatement(
                            "INSERT INTO reservation_stock (id_commande, id_ligne_commande, id_produit, quantite_initiale, quantite_restante, statut, date_expiration) "
                            + "VALUES (?, ?, ?, ?, ?, 'ACTIVE', ?)")) {
                        psInsR.setInt(1, idCmd);
                        psInsR.setInt(2, idLigne);
                        psInsR.setInt(3, idProduit);
                        psInsR.setInt(4, aAllouer);
                        psInsR.setInt(5, aAllouer);
                        psInsR.setTimestamp(6, expiration);
                        psInsR.executeUpdate();
                    }

                    MouvementStock.enregistrer(conn, idProduit, "RESERVATION", aAllouer,
                            stockPhysique, stockPhysique, "COMMANDE", idCmd, cmdNum,
                            "Réallocation automatique FIFO (O07 : +7 jours)", acteur);
                    JournalAudit.enregistrer(conn, acteur, "REALLOCATION_RESERVATION", "COMMANDE", idCmd, cmdNum,
                            "Produit " + refProduit + " : +" + aAllouer + " réservé(s)", ip);

                    disponible -= aAllouer;
                    totalAlloue += aAllouer;
                }
            }
        }

        if (totalAlloue > 0) {
            try (PreparedStatement psUpP = conn.prepareStatement(
                    "UPDATE produit SET stock_reserve = stock_reserve + ? WHERE id_produit = ?")) {
                psUpP.setInt(1, totalAlloue);
                psUpP.setInt(2, idProduit);
                psUpP.executeUpdate();
            }
        }
        return totalAlloue;
    }

    /**
     * Traitement des expirations à 7 jours (D084, W01, W06, O07).
     * - Si aucune quantité n'a été livrée sur la commande -> annulation totale de la commande et libération (W01).
     * - Si déjà partiellement livrée -> libération des réservations expirées et retour en attente de réallocation (W06).
     */
    public static int traiterExpirations(Utilisateur acteur, String ip) throws SQLException {
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);

            List<int[]> expirations = new ArrayList<>(); // [id_res, id_cmd, id_ligne, id_prod, qty_restante]
            Set<Integer> commandesImpactees = new LinkedHashSet<>();

            String sqlExp = "SELECT r.id_reservation, r.id_commande, r.id_ligne_commande, r.id_produit, r.quantite_restante "
                    + "FROM reservation_stock r "
                    + "WHERE r.statut = 'ACTIVE' AND r.date_expiration <= CURRENT_TIMESTAMP "
                    + "ORDER BY r.id_produit ASC, r.id_reservation ASC FOR UPDATE";
            try (PreparedStatement ps = conn.prepareStatement(sqlExp);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int[] row = new int[]{
                        rs.getInt("id_reservation"),
                        rs.getInt("id_commande"),
                        rs.getInt("id_ligne_commande"),
                        rs.getInt("id_produit"),
                        rs.getInt("quantite_restante")
                    };
                    expirations.add(row);
                    commandesImpactees.add(row[1]);
                }
            }

            if (expirations.isEmpty()) {
                conn.commit();
                return 0;
            }

            for (int[] exp : expirations) {
                int idRes = exp[0];
                int idCmd = exp[1];
                int idLigne = exp[2];
                int idProd = exp[3];
                int qty = exp[4];

                int stockPhysique = 0;
                try (PreparedStatement psP = conn.prepareStatement(
                        "SELECT stock_physique FROM produit WHERE id_produit = ? FOR UPDATE")) {
                    psP.setInt(1, idProd);
                    try (ResultSet rs = psP.executeQuery()) {
                        if (rs.next()) {
                            stockPhysique = rs.getInt(1);
                        }
                    }
                }

                try (PreparedStatement psUpR = conn.prepareStatement(
                        "UPDATE reservation_stock SET statut = 'EXPIREE', quantite_restante = 0, date_cloture = CURRENT_TIMESTAMP WHERE id_reservation = ?")) {
                    psUpR.setInt(1, idRes);
                    psUpR.executeUpdate();
                }

                if (qty > 0) {
                    try (PreparedStatement psUpP = conn.prepareStatement(
                            "UPDATE produit SET stock_reserve = GREATEST(0, stock_reserve - ?) WHERE id_produit = ?")) {
                        psUpP.setInt(1, qty);
                        psUpP.setInt(2, idProd);
                        psUpP.executeUpdate();
                    }
                    try (PreparedStatement psUpL = conn.prepareStatement(
                            "UPDATE ligne_commande SET quantite_reservee = GREATEST(0, quantite_reservee - ?), "
                            + "quantite_en_attente = quantite_en_attente + ? WHERE id_ligne_commande = ?")) {
                        psUpL.setInt(1, qty);
                        psUpL.setInt(2, qty);
                        psUpL.setInt(3, idLigne);
                        psUpL.executeUpdate();
                    }
                    MouvementStock.enregistrer(conn, idProd, "LIBERATION_RESERVATION", qty,
                            stockPhysique, stockPhysique, "COMMANDE", idCmd, null,
                            "Expiration réservation 7 jours (D084)", acteur);
                }
            }

            for (Integer idCmd : commandesImpactees) {
                String cmdNum;
                int totalLivree = 0;
                try (PreparedStatement psCmd = conn.prepareStatement(
                        "SELECT c.numero, COALESCE(SUM(lc.quantite_livree), 0) AS liv "
                        + "FROM commande c JOIN ligne_commande lc ON lc.id_commande = c.id_commande "
                        + "WHERE c.id_commande = ? GROUP BY c.numero")) {
                    psCmd.setInt(1, idCmd);
                    try (ResultSet rs = psCmd.executeQuery()) {
                        if (!rs.next()) {
                            continue;
                        }
                        cmdNum = rs.getString("numero");
                        totalLivree = rs.getInt("liv");
                    }
                }

                if (totalLivree == 0) {
                    // W01 : aucune quantité livrée -> libérer toutes les réservations restantes et annuler la commande
                    try (PreparedStatement psRest = conn.prepareStatement(
                            "SELECT id_reservation, id_produit, quantite_restante FROM reservation_stock "
                            + "WHERE id_commande = ? AND statut = 'ACTIVE' FOR UPDATE")) {
                        psRest.setInt(1, idCmd);
                        try (ResultSet rs = psRest.executeQuery()) {
                            while (rs.next()) {
                                int idR = rs.getInt("id_reservation");
                                int idP = rs.getInt("id_produit");
                                int q = rs.getInt("quantite_restante");
                                if (q > 0) {
                                    try (PreparedStatement psP = conn.prepareStatement(
                                            "UPDATE produit SET stock_reserve = GREATEST(0, stock_reserve - ?) WHERE id_produit = ?")) {
                                        psP.setInt(1, q);
                                        psP.setInt(2, idP);
                                        psP.executeUpdate();
                                    }
                                }
                                try (PreparedStatement psUp = conn.prepareStatement(
                                        "UPDATE reservation_stock SET statut = 'LIBEREE', quantite_restante = 0, date_cloture = CURRENT_TIMESTAMP WHERE id_reservation = ?")) {
                                    psUp.setInt(1, idR);
                                    psUp.executeUpdate();
                                }
                            }
                        }
                    }

                    try (PreparedStatement psUpLc = conn.prepareStatement(
                            "UPDATE ligne_commande SET quantite_reservee = 0, quantite_en_attente = 0, "
                            + "quantite_annulee = quantite_commandee WHERE id_commande = ?")) {
                        psUpLc.setInt(1, idCmd);
                        psUpLc.executeUpdate();
                    }
                    try (PreparedStatement psUpCmd = conn.prepareStatement(
                            "UPDATE commande SET statut = 'ANNULEE' WHERE id_commande = ?")) {
                        psUpCmd.setInt(1, idCmd);
                        psUpCmd.executeUpdate();
                    }
                    JournalAudit.enregistrer(conn, acteur, "EXPIRATION_COMMANDE_ANNULEE", "COMMANDE", idCmd, cmdNum,
                            "Aucune livraison effectuée après 7 jours : commande annulée (W01)", ip);
                } else {
                    // W06 : partiellement livrée -> commande reste en cours, reliquat reste éligible à réallocation
                    JournalAudit.enregistrer(conn, acteur, "EXPIRATION_RESERVATION_PARTIELLE", "COMMANDE", idCmd, cmdNum,
                            "Réservations expirées libérées ; commande déjà partiellement livrée maintenue (W06)", ip);
                }
            }

            conn.commit();
            return expirations.size();
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }
}

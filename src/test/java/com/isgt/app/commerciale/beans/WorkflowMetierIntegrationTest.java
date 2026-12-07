package com.isgt.app.commerciale.beans;

import com.isgt.app.commerciale.utils.Connexion;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests d'intégration bout en bout sur PostgreSQL couvrant les 8 scénarios obligatoires (Section 9)
 * et les règles critiques D001-D089 / W01-W11 / O01-O12.
 */
class WorkflowMetierIntegrationTest {

    private static boolean dbDisponible = false;
    private static Utilisateur admin;
    private static Utilisateur commercial;
    private static Utilisateur magasinier;
    private static Utilisateur comptable;
    private static int idCat;
    private static int idTva19;
    private static int idTva7;
    private static int idMoyen;

    private static int idFournisseur;
    private static final List<Integer> clientsCrees = new ArrayList<>();
    private static final List<Integer> produitsCrees = new ArrayList<>();
    private static final List<Integer> commandesCrees = new ArrayList<>();
    private static final List<Integer> blsCrees = new ArrayList<>();
    private static final List<Integer> retoursCrees = new ArrayList<>();
    private static final List<Integer> facturesCrees = new ArrayList<>();
    private static final List<Integer> paiementsCrees = new ArrayList<>();
    private static final List<Integer> avoirsCrees = new ArrayList<>();
    private static final List<Integer> remboursementsCrees = new ArrayList<>();
    private static final List<Integer> correctionsCrees = new ArrayList<>();
    private static final List<Integer> achatsCrees = new ArrayList<>();
    private static final List<Integer> receptionsCrees = new ArrayList<>();
    private static final List<Integer> facturesFournCrees = new ArrayList<>();

    @BeforeAll
    static void initContexte() {
        try (Connection conn = Connexion.getConnection()) {
            dbDisponible = true;
            admin = trouverUserParRole(conn, Utilisateur.ROLE_ADMINISTRATEUR);
            commercial = trouverUserParRole(conn, Utilisateur.ROLE_COMMERCIAL);
            magasinier = trouverUserParRole(conn, Utilisateur.ROLE_MAGASINIER);
            comptable = trouverUserParRole(conn, Utilisateur.ROLE_COMPTABLE);
            idCat = Categorie.lister(true).get(0).getIdCategorie();
            for (TauxTva t : TauxTva.lister(true)) {
                if (t.getTaux().compareTo(new BigDecimal("19.000")) == 0) {
                    idTva19 = t.getIdTva();
                } else if (t.getTaux().compareTo(new BigDecimal("7.000")) == 0) {
                    idTva7 = t.getIdTva();
                }
            }
            idMoyen = MoyenPaiement.lister(true).get(0).getIdMoyen();
            idFournisseur = Fournisseur.listerActifs().get(0).getIdFournisseur();
        } catch (SQLException e) {
            dbDisponible = false;
        }
    }

    private static Utilisateur trouverUserParRole(Connection conn, String role) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT id_utilisateur FROM utilisateur WHERE role = ? AND actif = TRUE LIMIT 1")) {
            ps.setString(1, role);
            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next(), "Utilisateur seed manquant pour rôle " + role);
                return Utilisateur.trouverParId(rs.getInt(1));
            }
        }
    }

    @AfterAll
    static void nettoyerDonneesTest() {
        if (!dbDisponible) {
            return;
        }
        try (Connection conn = Connexion.getConnection()) {
            conn.setAutoCommit(false);
            for (Integer idFf : facturesFournCrees) {
                execUpdate(conn, "DELETE FROM facture_fournisseur WHERE id_facture_fournisseur = ?", idFf);
            }
            for (Integer idRec : receptionsCrees) {
                execUpdate(conn, "DELETE FROM bon_reception WHERE id_reception = ?", idRec);
            }
            for (Integer idCa : achatsCrees) {
                execUpdate(conn, "DELETE FROM commande_achat WHERE id_commande_achat = ?", idCa);
            }
            for (Integer idRmb : remboursementsCrees) {
                execUpdate(conn, "DELETE FROM remboursement WHERE id_remboursement = ?", idRmb);
            }
            for (Integer idAv : avoirsCrees) {
                execUpdate(conn, "DELETE FROM avoir_client WHERE id_avoir = ?", idAv);
            }
            for (Integer idRet : retoursCrees) {
                execUpdate(conn, "DELETE FROM bon_retour WHERE id_retour = ?", idRet);
            }
            for (Integer idP : paiementsCrees) {
                execUpdate(conn, "DELETE FROM affectation_paiement WHERE id_paiement = ?", idP);
                execUpdate(conn, "DELETE FROM paiement_client WHERE id_paiement = ?", idP);
            }
            for (Integer idF : facturesCrees) {
                execUpdate(conn, "DELETE FROM facture_client WHERE id_facture = ?", idF);
            }
            for (Integer idB : blsCrees) {
                execUpdate(conn, "DELETE FROM bon_livraison WHERE id_bl = ?", idB);
            }
            for (Integer idC : commandesCrees) {
                execUpdate(conn, "DELETE FROM reservation_stock WHERE id_commande = ?", idC);
                execUpdate(conn, "DELETE FROM commande WHERE id_commande = ?", idC);
            }
            for (Integer idCorr : correctionsCrees) {
                execUpdate(conn, "DELETE FROM demande_correction_stock WHERE id_correction = ?", idCorr);
            }
            for (Integer idProd : produitsCrees) {
                execUpdate(conn, "DELETE FROM mouvement_stock WHERE id_produit = ?", idProd);
                execUpdate(conn, "DELETE FROM historique_prix_produit WHERE id_produit = ?", idProd);
                execUpdate(conn, "DELETE FROM produit WHERE id_produit = ?", idProd);
            }
            for (Integer idCl : clientsCrees) {
                execUpdate(conn, "DELETE FROM client WHERE id_client = ?", idCl);
            }
            execUpdate(conn, "DELETE FROM journal_audit WHERE adresse_ip = '127.0.0.1-IT'");
            conn.commit();
        } catch (SQLException ignored) {
        }
    }

    private static void execUpdate(Connection conn, String sql, int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private static void execUpdate(Connection conn, String sql) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.executeUpdate();
        }
    }

    @Test
    void scenariosObligatoiresCompletsDeBoutEnBout() throws Exception {
        Assumptions.assumeTrue(dbDisponible && admin != null && commercial != null && magasinier != null && comptable != null,
                "Base PostgreSQL ou utilisateurs seed indisponibles");

        String tag = String.valueOf(System.currentTimeMillis());
        String ip = "127.0.0.1-IT";

        // 1. Créer un client et deux produits, vérifier leur présence dans les listes
        Client cl = new Client();
        cl.setTypeClient(Client.TYPE_PROFESSIONNEL);
        cl.setRaisonSociale("IT Client " + tag);
        cl.setAdresse("10 Avenue Tests");
        cl.setTelephone("71000000");
        cl.setEmail("it-" + tag + "@client.tn");
        cl.setIdentifiantFiscal("MF-IT-" + tag);
        cl.setPlafondCredit(new BigDecimal("50000.000"));
        int idClient = Client.creer(cl, commercial, ip);
        clientsCrees.add(idClient);
        assertFalse(Client.rechercher("IT Client " + tag, null, true, 1, 10).isEmpty());

        Produit p1 = new Produit();
        p1.setReference("IT-P1-" + tag);
        p1.setDesignation("Produit IT 1");
        p1.setIdCategorie(idCat);
        p1.setPrixAchat(new BigDecimal("50.000"));
        p1.setPrixVente(new BigDecimal("100.000"));
        p1.setStockPhysique(10);
        p1.setStockMinimum(2);
        p1.setIdTauxTva(idTva19);
        int idP1 = Produit.creer(p1, admin, ip);
        produitsCrees.add(idP1);

        Produit p2 = new Produit();
        p2.setReference("IT-P2-" + tag);
        p2.setDesignation("Produit IT 2");
        p2.setIdCategorie(idCat);
        p2.setPrixAchat(new BigDecimal("40.000"));
        p2.setPrixVente(new BigDecimal("100.000"));
        p2.setStockPhysique(10);
        p2.setStockMinimum(2);
        p2.setIdTauxTva(idTva7);
        int idP2 = Produit.creer(p2, admin, ip);
        produitsCrees.add(idP2);
        assertFalse(Produit.rechercher("IT-P1-" + tag, null, true, false, 1, 10).isEmpty());

        // 2. Créer une commande à deux lignes et tester la modification en attente (UC26) puis HT, TVA, TTC
        List<int[]> lignesCmdInit = List.of(new int[]{idP1, 1}, new int[]{idP2, 1});
        int idCmd = Commande.creer(idClient, Date.valueOf(LocalDate.now()), BigDecimal.ZERO, null, lignesCmdInit, List.of(), commercial, ip);
        commandesCrees.add(idCmd);

        List<int[]> lignesCmd = List.of(new int[]{idP1, 2}, new int[]{idP2, 3});
        Commande.modifierEnAttente(idCmd, idClient, Date.valueOf(LocalDate.now()), BigDecimal.ZERO, null, lignesCmd, List.of(), commercial, ip);

        // 2 * 100 (19%) + 3 * 100 (7%) => HT = 500.000, TVA = 38.000 + 21.000 = 59.000, TTC = 559.000
        Commande cmd = Commande.trouverAvecDetails(idCmd);
        assertNotNull(cmd);
        assertEquals(Commande.STATUT_EN_ATTENTE, cmd.getStatut());
        assertEquals(new BigDecimal("500.000"), cmd.getMontantHt());
        assertEquals(new BigDecimal("59.000"), cmd.getMontantTva());
        assertEquals(new BigDecimal("559.000"), cmd.getMontantTtc());

        // 3. Valider la commande puis créer et confirmer un 1er BL partiel (1 x P1, 1 x P2)
        assertTrue(Commande.valider(idCmd, commercial, ip));
        cmd = Commande.trouverAvecDetails(idCmd);
        assertEquals(Commande.STATUT_VALIDEE, cmd.getStatut());
        assertEquals(8, Produit.trouverParId(idP1).getStockDisponible()); // 10 - 2 réservé

        int idLc1 = cmd.getLignes().stream().filter(l -> l.getIdProduit() == idP1).findFirst().get().getIdLigneCommande();
        int idLc2 = cmd.getLignes().stream().filter(l -> l.getIdProduit() == idP2).findFirst().get().getIdLigneCommande();

        int idBl1 = BonLivraison.creerBrouillon(idCmd, Date.valueOf(LocalDate.now()), BigDecimal.ZERO,
                List.of(new int[]{idLc1, 1}, new int[]{idLc2, 1}), magasinier, ip);
        blsCrees.add(idBl1);
        assertTrue(BonLivraison.confirmer(idBl1, magasinier, ip));
        assertFalse(BonLivraison.confirmer(idBl1, magasinier, ip)); // Idempotence : pas de double déduction

        assertEquals(9, Produit.trouverParId(idP1).getStockPhysique());
        assertEquals(1, Produit.trouverParId(idP1).getStockReserve());
        assertEquals(Commande.STATUT_EN_COURS_LIVRAISON, Commande.trouverAvecDetails(idCmd).getStatut());

        // 4. Refuser livraison excessive (> restant), puis livrer le solde avec un 2e BL
        assertThrows(IllegalArgumentException.class, () ->
                BonLivraison.creerBrouillon(idCmd, Date.valueOf(LocalDate.now()), BigDecimal.ZERO,
                        List.of(new int[]{idLc1, 5}), magasinier, ip));

        int idBl2 = BonLivraison.creerBrouillon(idCmd, Date.valueOf(LocalDate.now()), BigDecimal.ZERO,
                List.of(new int[]{idLc1, 1}, new int[]{idLc2, 2}), magasinier, ip);
        blsCrees.add(idBl2);
        assertTrue(BonLivraison.confirmer(idBl2, magasinier, ip));
        assertEquals(Commande.STATUT_LIVREE, Commande.trouverAvecDetails(idCmd).getStatut());

        // 5. Facturer le 1er BL (1*100*1.19 + 1*100*1.07 = 226.000) et refuser la double facturation
        int idFac1 = FactureClient.genererDepuisBl(idBl1, Date.valueOf(LocalDate.now()), comptable, ip);
        facturesCrees.add(idFac1);
        FactureClient fac1 = FactureClient.trouverAvecDetails(idFac1);
        assertEquals(new BigDecimal("226.000"), fac1.getMontantTtc());
        assertEquals(FactureClient.STATUT_PAIEMENT_NON_PAYEE, fac1.getStatutPaiement());

        assertThrows(IllegalStateException.class, () ->
                FactureClient.genererDepuisBl(idBl1, Date.valueOf(LocalDate.now()), comptable, ip));

        // 6. Enregistrer un 1er règlement partiel (100.000) -> solde = 126.000, PARTIELLEMENT_PAYEE
        Map<Integer, BigDecimal> aff1 = new LinkedHashMap<>();
        aff1.put(idFac1, new BigDecimal("100.000"));
        int idPay1 = PaiementClient.enregistrer(idClient, Date.valueOf(LocalDate.now()), idMoyen, "REF-IT-1",
                new BigDecimal("100.000"), "MANUEL", aff1, comptable, ip);
        paiementsCrees.add(idPay1);

        fac1 = FactureClient.trouverAvecDetails(idFac1);
        assertEquals(new BigDecimal("126.000"), fac1.getSoldeRestant());
        assertEquals(FactureClient.STATUT_PAIEMENT_PARTIELLE, fac1.getStatutPaiement());

        // 7. Régler le solde (126.000) -> solde = 0.000, PAYEE
        Map<Integer, BigDecimal> aff2 = new LinkedHashMap<>();
        aff2.put(idFac1, new BigDecimal("126.000"));
        int idPay2 = PaiementClient.enregistrer(idClient, Date.valueOf(LocalDate.now()), idMoyen, "REF-IT-2",
                new BigDecimal("126.000"), "MANUEL", aff2, comptable, ip);
        paiementsCrees.add(idPay2);

        fac1 = FactureClient.trouverAvecDetails(idFac1);
        assertEquals(new BigDecimal("0.000"), fac1.getSoldeRestant());
        assertEquals(FactureClient.STATUT_PAIEMENT_PAYEE, fac1.getStatutPaiement());

        // 8. Opérations interdites refusées proprement
        // 8a. Quantité négative en commande
        assertThrows(IllegalArgumentException.class, () ->
                Commande.creer(idClient, Date.valueOf(LocalDate.now()), BigDecimal.ZERO, null,
                        List.of(new int[]{idP1, -2}), List.of(), commercial, ip));
        // 8b. Règlement supérieur au solde sur une facture non soldée (fac2 sur BL2)
        int idFac2 = FactureClient.genererDepuisBl(idBl2, Date.valueOf(LocalDate.now()), comptable, ip);
        facturesCrees.add(idFac2);
        Map<Integer, BigDecimal> surAff = new LinkedHashMap<>();
        surAff.put(idFac2, new BigDecimal("9999.000"));
        assertThrows(IllegalArgumentException.class, () ->
                PaiementClient.enregistrer(idClient, Date.valueOf(LocalDate.now()), idMoyen, "REF-BAD",
                        new BigDecimal("9999.000"), "MANUEL", surAff, comptable, ip));
        // 8c. Annulation de paiement par non-Administrateur (D059)
        assertThrows(SecurityException.class, () ->
                PaiementClient.annuler(idPay1, "Test refus rôle", comptable, ip));
        // 8d. Annulation de facture avec paiement actif (O06)
        assertThrows(IllegalStateException.class, () ->
                FactureClient.annuler(idFac1, "Test blocage O06", comptable, ip));
    }

    @Test
    void workflowReapprovisionnementReallocationFifoEtAchats() throws Exception {
        Assumptions.assumeTrue(dbDisponible && admin != null && commercial != null && magasinier != null && comptable != null);
        String tag = "FIFO-" + System.currentTimeMillis();
        String ip = "127.0.0.1-IT";

        Client cl = new Client();
        cl.setTypeClient(Client.TYPE_PARTICULIER);
        cl.setRaisonSociale("Client " + tag);
        cl.setAdresse("1 Rue FIFO");
        cl.setTelephone("71111111");
        cl.setEmail(tag.toLowerCase() + "@mail.tn");
        cl.setPlafondCredit(new BigDecimal("20000.000"));
        int idClient = Client.creer(cl, commercial, ip);
        clientsCrees.add(idClient);

        Produit p = new Produit();
        p.setReference("REF-" + tag);
        p.setDesignation("Produit FIFO");
        p.setIdCategorie(idCat);
        p.setPrixAchat(new BigDecimal("20.000"));
        p.setPrixVente(new BigDecimal("40.000"));
        p.setStockPhysique(3);
        p.setStockMinimum(1);
        p.setIdTauxTva(idTva19);
        int idProd = Produit.creer(p, admin, ip);
        produitsCrees.add(idProd);

        // Commande 1 (5 unités) : 3 réservées, 2 en attente
        int idCmd1 = Commande.creer(idClient, Date.valueOf(LocalDate.now()), BigDecimal.ZERO, null,
                List.of(new int[]{idProd, 5}), List.of(), commercial, ip);
        commandesCrees.add(idCmd1);
        assertTrue(Commande.valider(idCmd1, commercial, ip));
        LigneCommande lc1 = Commande.trouverAvecDetails(idCmd1).getLignes().get(0);
        assertEquals(3, lc1.getQuantiteReservee());
        assertEquals(2, lc1.getQuantiteEnAttente());

        // Commande 2 (4 unités) : 0 réservée, 4 en attente
        int idCmd2 = Commande.creer(idClient, Date.valueOf(LocalDate.now()), BigDecimal.ZERO, null,
                List.of(new int[]{idProd, 4}), List.of(), commercial, ip);
        commandesCrees.add(idCmd2);
        assertTrue(Commande.valider(idCmd2, commercial, ip));
        LigneCommande lc2 = Commande.trouverAvecDetails(idCmd2).getLignes().get(0);
        assertEquals(0, lc2.getQuantiteReservee());
        assertEquals(4, lc2.getQuantiteEnAttente());

        // Commande d'achat (10 unités) -> approbation Admin -> réception EXACTE -> réallocation FIFO (2 + 4 = 6)
        int idCa = CommandeAchat.creer(idFournisseur, Date.valueOf(LocalDate.now()),
                List.of(new int[]{idProd, 10}), true, commercial, ip);
        achatsCrees.add(idCa);
        CommandeAchat.approuver(idCa, admin, ip);
        CommandeAchat ca = CommandeAchat.trouverAvecDetails(idCa);
        assertEquals(CommandeAchat.STATUT_APPROUVE, ca.getStatut());

        BonReception.LigneReception lr = new BonReception.LigneReception();
        lr.setIdLigneCa(ca.getLignes().get(0).getIdLigneCa());
        lr.setQuantiteRecueAcceptee(10);
        lr.setQuantiteEndommageeRejetee(0);
        int idRec = BonReception.creer(idCa, Date.valueOf(LocalDate.now()), List.of(lr), null, magasinier, ip);
        receptionsCrees.add(idRec);
        BonReception.valider(idRec, magasinier, ip);

        assertEquals(13, Produit.trouverParId(idProd).getStockPhysique());
        assertEquals(9, Produit.trouverParId(idProd).getStockReserve());
        assertEquals(4, Produit.trouverParId(idProd).getStockDisponible());
        assertEquals(5, Commande.trouverAvecDetails(idCmd1).getLignes().get(0).getQuantiteReservee());
        assertEquals(4, Commande.trouverAvecDetails(idCmd2).getLignes().get(0).getQuantiteReservee());

        // Facture fournisseur avec écart -> REJETEE puis approuvée par Admin (O04, O11)
        // Attendu pour 10 * 20 HT @ 19% = HT 200.000, TVA 38.000, TTC 238.000
        int idFf = FactureFournisseur.enregistrerEtVerifier(idRec, "FF-IT-" + tag, Date.valueOf(LocalDate.now()),
                new BigDecimal("210.000"), new BigDecimal("39.900"), new BigDecimal("249.900"), comptable, ip);
        facturesFournCrees.add(idFf);
        FactureFournisseur ff = FactureFournisseur.lister().stream()
                .filter(f -> f.getIdFactureFournisseur() == idFf).findFirst().get();
        assertTrue(ff.isEcartDetecte());
        assertEquals("REJETEE", ff.getStatut());

        FactureFournisseur.approuverEcart(idFf, "Frais de transport fournisseur validés", admin, ip);
        ff = FactureFournisseur.lister().stream()
                .filter(f -> f.getIdFactureFournisseur() == idFf).findFirst().get();
        assertEquals("VALIDEE", ff.getStatut());
    }

    @Test
    void workflowCreditRetoursQuarantaineAvoirRemboursementEtExpiration() throws Exception {
        Assumptions.assumeTrue(dbDisponible && admin != null && commercial != null && magasinier != null && comptable != null);
        String tag = "RET-" + System.currentTimeMillis();
        String ip = "127.0.0.1-IT";

        Client cl = new Client();
        cl.setTypeClient(Client.TYPE_PARTICULIER);
        cl.setRaisonSociale("Client " + tag);
        cl.setAdresse("2 Rue Retour");
        cl.setTelephone("71222222");
        cl.setEmail(tag.toLowerCase() + "@mail.tn");
        cl.setPlafondCredit(new BigDecimal("50.000")); // volontairement inférieur à la commande
        int idClient = Client.creer(cl, commercial, ip);
        clientsCrees.add(idClient);

        Produit p = new Produit();
        p.setReference("REF-" + tag);
        p.setDesignation("Produit Retour");
        p.setIdCategorie(idCat);
        p.setPrixAchat(new BigDecimal("50.000"));
        p.setPrixVente(new BigDecimal("100.000"));
        p.setStockPhysique(10);
        p.setStockMinimum(1);
        p.setIdTauxTva(idTva19);
        int idProd = Produit.creer(p, admin, ip);
        produitsCrees.add(idProd);

        // Plafond dépassé -> validation bloquée -> recommandation Comptable -> approbation Admin -> validation OK (D086)
        int idCmd = Commande.creer(idClient, Date.valueOf(LocalDate.now()), BigDecimal.ZERO, null,
                List.of(new int[]{idProd, 3}), List.of(), commercial, ip);
        commandesCrees.add(idCmd);
        assertFalse(Commande.valider(idCmd, commercial, ip));
        assertEquals("EN_ATTENTE", Commande.trouverAvecDetails(idCmd).getExceptionCreditStatut());
        Commande.recommanderExceptionCredit(idCmd, "Client fidèle", comptable, ip);
        Commande.deciderExceptionCredit(idCmd, true, "Accord exceptionnel", admin, ip);
        assertTrue(Commande.valider(idCmd, commercial, ip));

        // Livraison complète (3) -> facturation -> paiement intégral (357.000)
        int idLc = Commande.trouverAvecDetails(idCmd).getLignes().get(0).getIdLigneCommande();
        int idBl = BonLivraison.creerBrouillon(idCmd, Date.valueOf(LocalDate.now()), BigDecimal.ZERO,
                List.of(new int[]{idLc, 3}), magasinier, ip);
        blsCrees.add(idBl);
        BonLivraison.confirmer(idBl, magasinier, ip);

        int idFac = FactureClient.genererDepuisBl(idBl, Date.valueOf(LocalDate.now()), comptable, ip);
        facturesCrees.add(idFac);
        int idPay = PaiementClient.enregistrer(idClient, Date.valueOf(LocalDate.now()), idMoyen, "PAY-" + tag,
                new BigDecimal("357.000"), "FIFO", null, comptable, ip);
        paiementsCrees.add(idPay);
        assertEquals(FactureClient.STATUT_PAIEMENT_PAYEE, FactureClient.trouverAvecDetails(idFac).getStatutPaiement());

        // Retour client : 1 BON_ETAT (réintégré) + 1 QUARANTAINE (exclu du stock disponible W04)
        int idLbl = BonLivraison.trouverAvecDetails(idBl).getLignes().get(0).getIdLigneBl();
        BonRetour.LigneRetour lr1 = new BonRetour.LigneRetour();
        lr1.setIdLigneBl(idLbl);
        lr1.setQuantiteRetournee(1);
        lr1.setClassification(BonRetour.CLASS_BON_ETAT);
        BonRetour.LigneRetour lr2 = new BonRetour.LigneRetour();
        lr2.setIdLigneBl(idLbl);
        lr2.setQuantiteRetournee(1);
        lr2.setClassification(BonRetour.CLASS_QUARANTAINE);

        int idRet = BonRetour.creerBrouillon(idBl, Date.valueOf(LocalDate.now()), "Défaut partiel",
                List.of(lr1, lr2), magasinier, ip);
        retoursCrees.add(idRet);
        BonRetour.decider(idRet, true, "Inspection OK", magasinier, ip);

        Produit pApresRet = Produit.trouverParId(idProd);
        assertEquals(8, pApresRet.getStockPhysique()); // 10 - 3 + 1 BON_ETAT = 8
        assertEquals(1, pApresRet.getStockQuarantaine());

        // Libération de quarantaine par Magasinier + Approbation Admin (O03)
        int idCorr = DemandeCorrectionStock.creerDemande(idProd, DemandeCorrectionStock.TYPE_LIBERATION_QUARANTAINE,
                1, "Remis en conformité", false, magasinier, ip);
        correctionsCrees.add(idCorr);
        DemandeCorrectionStock.decider(idCorr, true, "Libération approuvée", admin, ip);
        pApresRet = Produit.trouverParId(idProd);
        assertEquals(9, pApresRet.getStockPhysique());
        assertEquals(0, pApresRet.getStockQuarantaine());

        // Avoir sur facture déjà soldée -> excédent remboursable (D069) -> Remboursement (Comptable -> Admin -> Comptable O05)
        int idLf = FactureClient.trouverAvecDetails(idFac).getLignes().get(0).getIdLigneFacture();
        int idAvoir = AvoirClient.creer(idFac, idRet, Date.valueOf(LocalDate.now()), "Retour 1 unité",
                List.of(new int[]{idLf, 1, 0}), true, comptable, ip);
        avoirsCrees.add(idAvoir);
        AvoirClient av = AvoirClient.listerParFacture(idFac).get(0);
        assertEquals(new BigDecimal("119.000"), av.getMontantExcedentRemboursable());

        int idRmb = Remboursement.creerDemande(idClient, idFac, idAvoir, new BigDecimal("119.000"),
                "Remboursement excédent avoir", comptable, ip);
        remboursementsCrees.add(idRmb);
        Remboursement.decider(idRmb, true, "Approuvé", admin, ip);
        Remboursement.executer(idRmb, idMoyen, "VIR-" + tag, "Virement effectué", comptable, ip);
        Remboursement rmb = Remboursement.listerParClient(idClient).get(0);
        assertEquals(Remboursement.STATUT_EXECUTE, rmb.getStatut());

        // Expiration à 7 jours sans livraison (W01) : forcer date_expiration passée sur une nouvelle commande validée
        int idCmdExp = Commande.creer(idClient, Date.valueOf(LocalDate.now()), BigDecimal.ZERO, null,
                List.of(new int[]{idProd, 2}), List.of(), commercial, ip);
        commandesCrees.add(idCmdExp);
        // Augmenter plafond pour validation directe
        cl.setIdClient(idClient);
        cl.setPlafondCredit(new BigDecimal("10000.000"));
        Client.modifier(cl, commercial, ip);
        assertTrue(Commande.valider(idCmdExp, commercial, ip));

        try (Connection conn = Connexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE reservation_stock SET date_expiration = CURRENT_TIMESTAMP - INTERVAL '1 hour' WHERE id_commande = ?")) {
            ps.setInt(1, idCmdExp);
            ps.executeUpdate();
        }
        int nbExp = ReservationStock.traiterExpirations(magasinier, ip);
        assertTrue(nbExp >= 1);
        assertEquals(Commande.STATUT_ANNULEE, Commande.trouverAvecDetails(idCmdExp).getStatut());
    }
}

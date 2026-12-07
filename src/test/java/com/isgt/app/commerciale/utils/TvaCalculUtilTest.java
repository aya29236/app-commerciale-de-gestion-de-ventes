package com.isgt.app.commerciale.utils;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests des règles de calcul O09 / W08 / W09 / W10.
 */
class TvaCalculUtilTest {

    private static BigDecimal d(String v) {
        return new BigDecimal(v);
    }

    private static TvaCalculUtil.LigneInput ligne(String prix, int qte, String taux) {
        return new TvaCalculUtil.LigneInput(d(prix), qte, d(taux));
    }

    private static TvaCalculUtil.CouponInput coupon(int id, String type, String valeur) {
        return new TvaCalculUtil.CouponInput(id, type, d(valeur));
    }

    @Test
    void tvaSimpleSurUneLigne() {
        List<TvaCalculUtil.LigneInput> lignes = List.of(ligne("100.000", 1, "19.000"));
        TvaCalculUtil.ResultatCalcul r = TvaCalculUtil.calculer(lignes, List.of(), BigDecimal.ZERO, d("19.000"));

        assertEquals(d("100.000"), r.sousTotalHt);
        assertEquals(d("0.000"), r.remiseTotaleHt);
        assertEquals(d("19.000"), r.montantTva);
        assertEquals(d("119.000"), r.montantTtc);
    }

    @Test
    void tvaCalculeeParTauxPuisSommée() {
        List<TvaCalculUtil.LigneInput> lignes = List.of(
                ligne("100.000", 1, "19.000"),
                ligne("100.000", 1, "7.000"));
        TvaCalculUtil.ResultatCalcul r = TvaCalculUtil.calculer(lignes, List.of(), BigDecimal.ZERO, d("19.000"));

        assertEquals(d("26.000"), r.montantTva);
        assertEquals(d("226.000"), r.montantTtc);
        assertEquals(d("19.000"), r.tvaParTaux.get(d("19.000")));
        assertEquals(d("7.000"), r.tvaParTaux.get(d("7.000")));
    }

    @Test
    void couponsCumulesAppliquesSurLeMontantRestant() {
        List<TvaCalculUtil.LigneInput> lignes = List.of(ligne("200.000", 1, "19.000"));
        List<TvaCalculUtil.CouponInput> coupons = new ArrayList<>(List.of(
                coupon(2, "POURCENTAGE", "10.000"),
                coupon(1, "POURCENTAGE", "10.000")));

        TvaCalculUtil.ResultatCalcul r = TvaCalculUtil.calculer(lignes, coupons, BigDecimal.ZERO, d("19.000"));

        // 10 % de 200 = 20, puis 10 % de 180 = 18 : total 38 (et non 40).
        assertEquals(d("38.000"), r.remiseTotaleHt);
        assertEquals(d("162.000"), r.montantHt);
        assertEquals(d("30.780"), r.montantTva);
        assertEquals(d("192.780"), r.montantTtc);
        // L'ordre des remises renvoyées suit l'identifiant croissant.
        assertEquals(d("20.000"), r.remisesParCoupon.get(0));
        assertEquals(d("18.000"), r.remisesParCoupon.get(1));
    }

    @Test
    void remisePlafonneeAuSousTotalHt() {
        List<TvaCalculUtil.LigneInput> lignes = List.of(ligne("200.000", 1, "19.000"));
        List<TvaCalculUtil.CouponInput> coupons = List.of(coupon(1, "MONTANT_FIXE", "500.000"));

        TvaCalculUtil.ResultatCalcul r = TvaCalculUtil.calculer(lignes, coupons, BigDecimal.ZERO, d("19.000"));

        assertEquals(d("200.000"), r.remiseTotaleHt);
        assertEquals(d("0.000"), r.montantHt);
        assertEquals(d("0.000"), r.montantTva);
        assertEquals(d("0.000"), r.montantTtc);
    }

    @Test
    void fraisDeLivraisonTaxesAuTauxDeLaCommande() {
        List<TvaCalculUtil.LigneInput> lignes = List.of(ligne("100.000", 1, "0.000"));
        TvaCalculUtil.ResultatCalcul r = TvaCalculUtil.calculer(
                lignes, List.of(), d("10.000"), d("19.000"));

        assertEquals(d("110.000"), r.montantHt);
        assertEquals(d("1.900"), r.montantTva);
        assertEquals(d("111.900"), r.montantTtc);
    }

    @Test
    void ventilationProportionnelleConserveLeTotalDeLaRemise() {
        List<TvaCalculUtil.LigneInput> lignes = List.of(
                ligne("33.333", 1, "19.000"),
                ligne("33.333", 1, "19.000"));
        List<TvaCalculUtil.CouponInput> coupons = List.of(coupon(1, "POURCENTAGE", "10.000"));

        TvaCalculUtil.ResultatCalcul r = TvaCalculUtil.calculer(lignes, coupons, BigDecimal.ZERO, d("19.000"));

        BigDecimal sommeLignes = r.remisesParLigne.get(0).add(r.remisesParLigne.get(1));
        assertEquals(r.remiseTotaleHt, sommeLignes);
        assertEquals(d("6.667"), r.remiseTotaleHt);
        assertTrue(r.remisesParLigne.get(0).compareTo(BigDecimal.ZERO) > 0);
        assertTrue(r.remisesParLigne.get(1).compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    void calculAvecRemisesDejaVentilees() {
        List<TvaCalculUtil.LigneInput> lignes = List.of(
                ligne("100.000", 1, "19.000"),
                ligne("100.000", 1, "7.000"));
        TvaCalculUtil.ResultatCalcul r = TvaCalculUtil.calculerAvecRemisesLignes(
                lignes, List.of(d("10.000"), d("20.000")), BigDecimal.ZERO, d("19.000"));

        assertEquals(d("170.000"), r.montantHt);
        assertEquals(d("22.700"), r.montantTva);
        assertEquals(d("192.700"), r.montantTtc);
    }

    @Test
    void arrondiTvaParTauxArrondiATroisDecimales() {
        // 10,005 * 19 % = 1,90095 -> 1,901 (HALF_UP)
        List<TvaCalculUtil.LigneInput> lignes = List.of(ligne("10.005", 1, "19.000"));
        TvaCalculUtil.ResultatCalcul r = TvaCalculUtil.calculer(lignes, List.of(), BigDecimal.ZERO, d("19.000"));

        assertEquals(d("1.901"), r.montantTva);
        assertEquals(d("11.906"), r.montantTtc);
    }
}

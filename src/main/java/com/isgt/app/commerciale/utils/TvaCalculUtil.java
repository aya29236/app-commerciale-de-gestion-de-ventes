package com.isgt.app.commerciale.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Calculs financiers normalisés (W08, W09, W10, O09) :
 * - Coupons cumulables appliqués séquentiellement par identifiant sur le sous-total HT restant (plafonnés au sous-total).
 * - Répartition proportionnelle de la remise sur les lignes avant calcul TVA.
 * - TVA calculée séparément par catégorie/taux, arrondie à 3 décimales (HALF_UP) puis sommée.
 * - Frais de livraison taxés au taux de TVA configuré sur la commande.
 */
public final class TvaCalculUtil {

    public static final int SCALE = 3;
    public static final RoundingMode ROUNDING = RoundingMode.HALF_UP;
    private static final BigDecimal CENT = new BigDecimal("100");

    private TvaCalculUtil() {
    }

    public static class LigneInput {
        public BigDecimal prixUnitaireHt;
        public int quantite;
        public BigDecimal tauxTva;

        public LigneInput(BigDecimal prixUnitaireHt, int quantite, BigDecimal tauxTva) {
            this.prixUnitaireHt = safe(prixUnitaireHt);
            this.quantite = quantite;
            this.tauxTva = safe(tauxTva);
        }

        public BigDecimal getSousTotalHt() {
            return prixUnitaireHt.multiply(BigDecimal.valueOf(quantite)).setScale(SCALE, ROUNDING);
        }
    }

    public static class CouponInput {
        public int idCoupon;
        public String typeRemise; // POURCENTAGE ou MONTANT_FIXE
        public BigDecimal valeur;

        public CouponInput(int idCoupon, String typeRemise, BigDecimal valeur) {
            this.idCoupon = idCoupon;
            this.typeRemise = typeRemise;
            this.valeur = safe(valeur);
        }
    }

    public static class ResultatCalcul {
        public BigDecimal sousTotalHt = BigDecimal.ZERO.setScale(SCALE, ROUNDING);
        public BigDecimal remiseTotaleHt = BigDecimal.ZERO.setScale(SCALE, ROUNDING);
        public BigDecimal fraisLivraisonHt = BigDecimal.ZERO.setScale(SCALE, ROUNDING);
        public BigDecimal montantHt = BigDecimal.ZERO.setScale(SCALE, ROUNDING);
        public BigDecimal montantTva = BigDecimal.ZERO.setScale(SCALE, ROUNDING);
        public BigDecimal montantTtc = BigDecimal.ZERO.setScale(SCALE, ROUNDING);
        public List<BigDecimal> remisesParLigne = new ArrayList<>();
        public List<BigDecimal> remisesParCoupon = new ArrayList<>();
        public Map<BigDecimal, BigDecimal> tvaParTaux = new LinkedHashMap<>();
    }

    public static ResultatCalcul calculer(List<LigneInput> lignes, List<CouponInput> coupons,
                                          BigDecimal fraisLivraisonHt, BigDecimal tauxTvaLivraison) {
        ResultatCalcul res = new ResultatCalcul();
        res.fraisLivraisonHt = safe(fraisLivraisonHt).setScale(SCALE, ROUNDING);
        BigDecimal tauxLiv = safe(tauxTvaLivraison);

        BigDecimal sousTotal = BigDecimal.ZERO;
        List<BigDecimal> lignesHt = new ArrayList<>();
        for (LigneInput l : lignes) {
            BigDecimal st = l.getSousTotalHt();
            lignesHt.add(st);
            sousTotal = sousTotal.add(st);
        }
        res.sousTotalHt = sousTotal.setScale(SCALE, ROUNDING);

            // O09 : coupons cumulables, appliqués séquentiellement par identifiant
            // sur le sous-total HT restant, plafonnés au sous-total global.
        BigDecimal sommeRemises = BigDecimal.ZERO;
        if (coupons != null && res.sousTotalHt.compareTo(BigDecimal.ZERO) > 0) {
            List<CouponInput> ordonnes = new ArrayList<>(coupons);
            ordonnes.sort((a, b) -> Integer.compare(a.idCoupon, b.idCoupon));
            for (CouponInput c : ordonnes) {
                BigDecimal resteDisponible = res.sousTotalHt.subtract(sommeRemises);
                if (resteDisponible.compareTo(BigDecimal.ZERO) <= 0) {
                    res.remisesParCoupon.add(BigDecimal.ZERO.setScale(SCALE, ROUNDING));
                    continue;
                }
                BigDecimal r;
                if ("POURCENTAGE".equalsIgnoreCase(c.typeRemise)) {
                    r = resteDisponible.multiply(c.valeur).divide(CENT, SCALE, ROUNDING);
                } else {
                    r = c.valeur.setScale(SCALE, ROUNDING);
                }
                if (r.compareTo(BigDecimal.ZERO) < 0) {
                    r = BigDecimal.ZERO.setScale(SCALE, ROUNDING);
                }
                if (r.compareTo(resteDisponible) > 0) {
                    r = resteDisponible;
                }
                res.remisesParCoupon.add(r);
                sommeRemises = sommeRemises.add(r);
            }
        }
        res.remiseTotaleHt = sommeRemises.setScale(SCALE, ROUNDING);

        // Répartition proportionnelle de la remise sur chaque ligne
        BigDecimal remiseRestante = res.remiseTotaleHt;
        for (int i = 0; i < lignes.size(); i++) {
            BigDecimal remiseLigne = BigDecimal.ZERO.setScale(SCALE, ROUNDING);
            if (res.remiseTotaleHt.compareTo(BigDecimal.ZERO) > 0 && res.sousTotalHt.compareTo(BigDecimal.ZERO) > 0) {
                if (i == lignes.size() - 1) {
                    remiseLigne = remiseRestante.max(BigDecimal.ZERO).setScale(SCALE, ROUNDING);
                } else {
                    remiseLigne = res.remiseTotaleHt.multiply(lignesHt.get(i))
                            .divide(res.sousTotalHt, SCALE, ROUNDING);
                    if (remiseLigne.compareTo(remiseRestante) > 0) {
                        remiseLigne = remiseRestante;
                    }
                    remiseRestante = remiseRestante.subtract(remiseLigne);
                }
            }
            res.remisesParLigne.add(remiseLigne);
        }

        // Regroupement des bases taxables par taux de TVA (W09)
        Map<BigDecimal, BigDecimal> basesParTaux = new LinkedHashMap<>();
        for (int i = 0; i < lignes.size(); i++) {
            BigDecimal baseLigne = lignesHt.get(i).subtract(res.remisesParLigne.get(i)).max(BigDecimal.ZERO);
            BigDecimal taux = lignes.get(i).tauxTva.setScale(SCALE, ROUNDING);
            basesParTaux.merge(taux, baseLigne, BigDecimal::add);
        }

        // Frais de livraison taxés au taux configuré sur la commande (W10)
        if (res.fraisLivraisonHt.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal tauxKey = tauxLiv.setScale(SCALE, ROUNDING);
            basesParTaux.merge(tauxKey, res.fraisLivraisonHt, BigDecimal::add);
        }

        // Calcul TVA par catégorie, arrondi à 3 décimales puis sommation (W09)
        BigDecimal tvaTotale = BigDecimal.ZERO;
        for (Map.Entry<BigDecimal, BigDecimal> entry : basesParTaux.entrySet()) {
            BigDecimal taux = entry.getKey();
            BigDecimal base = entry.getValue();
            BigDecimal tvaCat = base.multiply(taux).divide(CENT, SCALE, ROUNDING);
            res.tvaParTaux.put(taux, tvaCat);
            tvaTotale = tvaTotale.add(tvaCat);
        }

        res.montantHt = res.sousTotalHt.subtract(res.remiseTotaleHt).add(res.fraisLivraisonHt).setScale(SCALE, ROUNDING);
        res.montantTva = tvaTotale.setScale(SCALE, ROUNDING);
        res.montantTtc = res.montantHt.add(res.montantTva).setScale(SCALE, ROUNDING);
        return res;
    }

    /**
     * Calcul avec remises déjà ventilées par ligne (utilisé lors de la facturation depuis un BL).
     */
    public static ResultatCalcul calculerAvecRemisesLignes(List<LigneInput> lignes, List<BigDecimal> remisesLignes,
                                                           BigDecimal fraisLivraisonHt, BigDecimal tauxTvaLivraison) {
        ResultatCalcul res = new ResultatCalcul();
        res.fraisLivraisonHt = safe(fraisLivraisonHt).setScale(SCALE, ROUNDING);
        BigDecimal tauxLiv = safe(tauxTvaLivraison);

        BigDecimal sousTotal = BigDecimal.ZERO;
        BigDecimal sommeRemises = BigDecimal.ZERO;
        Map<BigDecimal, BigDecimal> basesParTaux = new LinkedHashMap<>();

        for (int i = 0; i < lignes.size(); i++) {
            LigneInput l = lignes.get(i);
            BigDecimal st = l.getSousTotalHt();
            BigDecimal rem = (remisesLignes != null && i < remisesLignes.size())
                    ? safe(remisesLignes.get(i)).setScale(SCALE, ROUNDING)
                    : BigDecimal.ZERO.setScale(SCALE, ROUNDING);
            if (rem.compareTo(st) > 0) {
                rem = st;
            }
            res.remisesParLigne.add(rem);
            sousTotal = sousTotal.add(st);
            sommeRemises = sommeRemises.add(rem);

            BigDecimal base = st.subtract(rem);
            BigDecimal tauxKey = l.tauxTva.setScale(SCALE, ROUNDING);
            basesParTaux.merge(tauxKey, base, BigDecimal::add);
        }

        if (res.fraisLivraisonHt.compareTo(BigDecimal.ZERO) > 0) {
            basesParTaux.merge(tauxLiv.setScale(SCALE, ROUNDING), res.fraisLivraisonHt, BigDecimal::add);
        }

        BigDecimal tvaTotale = BigDecimal.ZERO;
        for (Map.Entry<BigDecimal, BigDecimal> entry : basesParTaux.entrySet()) {
            BigDecimal tvaCat = entry.getValue().multiply(entry.getKey()).divide(CENT, SCALE, ROUNDING);
            res.tvaParTaux.put(entry.getKey(), tvaCat);
            tvaTotale = tvaTotale.add(tvaCat);
        }

        res.sousTotalHt = sousTotal.setScale(SCALE, ROUNDING);
        res.remiseTotaleHt = sommeRemises.setScale(SCALE, ROUNDING);
        res.montantHt = res.sousTotalHt.subtract(res.remiseTotaleHt).add(res.fraisLivraisonHt).setScale(SCALE, ROUNDING);
        res.montantTva = tvaTotale.setScale(SCALE, ROUNDING);
        res.montantTtc = res.montantHt.add(res.montantTva).setScale(SCALE, ROUNDING);
        return res;
    }

    public static BigDecimal safe(BigDecimal val) {
        return val == null ? BigDecimal.ZERO : val;
    }
}


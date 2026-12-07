package com.isgt.app.commerciale.beans;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * JavaBean LigneCommande : ligne d'une commande client avec prix et taux TVA historiques.
 */
public class LigneCommande implements Serializable {

    private int idLigneCommande;
    private int idCommande;
    private int idProduit;
    private String produitReference;
    private String produitDesignation;
    private String uniteMesure;
    private int quantiteCommandee;
    private int quantiteReservee;
    private int quantiteEnAttente;
    private int quantiteLivree;
    private int quantiteAnnulee;
    private BigDecimal prixUnitaireHt = BigDecimal.ZERO;
    private BigDecimal tauxTva = BigDecimal.ZERO;
    private BigDecimal remiseAlloueeHt = BigDecimal.ZERO;

    public LigneCommande() {
    }

    public int getIdLigneCommande() { return idLigneCommande; }
    public void setIdLigneCommande(int idLigneCommande) { this.idLigneCommande = idLigneCommande; }

    public int getIdCommande() { return idCommande; }
    public void setIdCommande(int idCommande) { this.idCommande = idCommande; }

    public int getIdProduit() { return idProduit; }
    public void setIdProduit(int idProduit) { this.idProduit = idProduit; }

    public String getProduitReference() { return produitReference; }
    public void setProduitReference(String produitReference) { this.produitReference = produitReference; }

    public String getProduitDesignation() { return produitDesignation; }
    public void setProduitDesignation(String produitDesignation) { this.produitDesignation = produitDesignation; }

    public String getUniteMesure() { return uniteMesure; }
    public void setUniteMesure(String uniteMesure) { this.uniteMesure = uniteMesure; }

    public int getQuantiteCommandee() { return quantiteCommandee; }
    public void setQuantiteCommandee(int quantiteCommandee) { this.quantiteCommandee = quantiteCommandee; }

    public int getQuantiteReservee() { return quantiteReservee; }
    public void setQuantiteReservee(int quantiteReservee) { this.quantiteReservee = quantiteReservee; }

    public int getQuantiteEnAttente() { return quantiteEnAttente; }
    public void setQuantiteEnAttente(int quantiteEnAttente) { this.quantiteEnAttente = quantiteEnAttente; }

    public int getQuantiteLivree() { return quantiteLivree; }
    public void setQuantiteLivree(int quantiteLivree) { this.quantiteLivree = quantiteLivree; }

    public int getQuantiteAnnulee() { return quantiteAnnulee; }
    public void setQuantiteAnnulee(int quantiteAnnulee) { this.quantiteAnnulee = quantiteAnnulee; }

    public int getQuantiteRestantALivrer() {
        return Math.max(0, quantiteCommandee - quantiteLivree - quantiteAnnulee);
    }

    public BigDecimal getPrixUnitaireHt() { return prixUnitaireHt; }
    public void setPrixUnitaireHt(BigDecimal prixUnitaireHt) { this.prixUnitaireHt = prixUnitaireHt; }

    public BigDecimal getTauxTva() { return tauxTva; }
    public void setTauxTva(BigDecimal tauxTva) { this.tauxTva = tauxTva; }

    public BigDecimal getRemiseAlloueeHt() { return remiseAlloueeHt; }
    public void setRemiseAlloueeHt(BigDecimal remiseAlloueeHt) { this.remiseAlloueeHt = remiseAlloueeHt; }

    public BigDecimal getSousTotalHt() {
        return prixUnitaireHt.multiply(BigDecimal.valueOf(quantiteCommandee));
    }
}

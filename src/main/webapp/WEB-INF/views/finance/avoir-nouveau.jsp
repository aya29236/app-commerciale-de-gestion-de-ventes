<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Nouvel avoir"/>
<c:set var="activeMenu" value="avoirs"/>
<%@ include file="../includes/header.jspf" %>

<div class="card">
    <h2>Facture <c:out value="${facture.numero}"/> — <c:out value="${facture.clientNom}"/></h2>
    <p class="muted mb-0">Solde dû : <fmt:formatNumber value="${facture.soldeRestant}" minFractionDigits="3" maxFractionDigits="3"/>. Sélectionnez les quantités à créditer.</p>
</div>

<form method="post" action="${ctx}/avoirs">
    <input type="hidden" name="action" value="creer">
    <input type="hidden" name="idFacture" value="${facture.idFacture}">

    <div class="card">
        <div class="form-grid">
            <div class="field">
                <label for="dateAvoir">Date de l'avoir</label>
                <input type="date" id="dateAvoir" name="dateAvoir">
            </div>
            <div class="field">
                <label for="idRetour">Retour validé associé (optionnel)</label>
                <select id="idRetour" name="idRetour">
                    <option value="">Aucun</option>
                    <c:forEach var="r" items="${retoursValides}">
                        <option value="${r.idRetour}"><c:out value="${r.numero}"/> — <c:out value="${r.clientNom}"/></option>
                    </c:forEach>
                </select>
            </div>
            <div class="field full">
                <label for="motif">Motif de l'avoir *</label>
                <input type="text" id="motif" name="motif" required maxlength="255">
            </div>
        </div>
    </div>

    <div class="card">
        <h2>Lignes à créditer</h2>
        <div class="table-wrap">
            <table>
                <thead><tr><th>Produit</th><th class="num">Facturé</th><th class="num">PU HT</th><th class="num">TVA</th><th style="width:160px;">Quantité créditée</th></tr></thead>
                <tbody>
                <c:forEach var="l" items="${facture.lignes}">
                    <tr>
                        <td>
                            <strong><c:out value="${l.produitReference}"/></strong><br>
                            <small><c:out value="${l.produitDesignation}"/></small>
                            <input type="hidden" name="idLigneFacture" value="${l.idLigneFacture}">
                        </td>
                        <td class="num">${l.quantiteFacturee}</td>
                        <td class="num money"><fmt:formatNumber value="${l.prixUnitaireHt}" minFractionDigits="3" maxFractionDigits="3"/></td>
                        <td class="num">${l.tauxTva} %</td>
                        <td><input type="number" name="quantiteCreditee" min="0" max="${l.quantiteFacturee}" value="0"></td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
        <label class="checkline mt-16">
            <input type="checkbox" name="emettreDirectement" value="true">
            Émettre immédiatement l'avoir (sinon brouillon)
        </label>
    </div>

    <div class="actions">
        <button class="btn btn-primary" type="submit">Créer l'avoir</button>
        <a class="btn btn-ghost" href="${ctx}/factures?id=${facture.idFacture}">Annuler</a>
    </div>
</form>

<script>
    (function () {
        var d = document.getElementById('dateAvoir');
        if (d && !d.value) { d.value = new Date().toISOString().slice(0, 10); }
    })();
</script>

<%@ include file="../includes/footer.jspf" %>

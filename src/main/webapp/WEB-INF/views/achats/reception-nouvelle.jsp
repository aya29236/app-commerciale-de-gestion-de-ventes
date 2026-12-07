<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Nouvelle réception"/>
<c:set var="activeMenu" value="receptions"/>
<%@ include file="../includes/header.jspf" %>

<div class="card">
    <h2>Commande d'achat <c:out value="${ca.numero}"/> — <c:out value="${ca.fournisseurNom}"/></h2>
    <p class="muted mb-0">Saisissez les quantités réellement reçues. Les quantités rejetées ou endommagées n'entrent pas en stock.</p>
</div>

<form method="post" action="${ctx}/receptions">
    <input type="hidden" name="action" value="creer">
    <input type="hidden" name="idCommandeAchat" value="${ca.idCommandeAchat}">

    <div class="card">
        <div class="form-grid">
            <div class="field">
                <label for="dateReception">Date de réception</label>
                <input type="date" id="dateReception" name="dateReception">
            </div>
            <div class="field">
                <label for="justificationSurlivraison">Justification en cas de surlivraison</label>
                <input type="text" id="justificationSurlivraison" name="justificationSurlivraison" maxlength="255">
            </div>
        </div>
    </div>

    <div class="card">
        <h2>Lignes de la commande</h2>
        <div class="table-wrap">
            <table>
                <thead>
                <tr>
                    <th>Produit</th><th class="num">Commandé</th><th class="num">Déjà reçu</th>
                    <th style="width:140px;">Quantité acceptée</th>
                    <th style="width:140px;">Quantité rejetée</th>
                    <th>Motif du rejet</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="l" items="${ca.lignes}">
                    <tr>
                        <td>
                            <strong><c:out value="${l.produitReference}"/></strong><br>
                            <small><c:out value="${l.produitDesignation}"/></small>
                            <input type="hidden" name="idLigneCa" value="${l.idLigneCa}">
                        </td>
                        <td class="num">${l.quantiteCommandee}</td>
                        <td class="num">${l.quantiteRecue}</td>
                        <td><input type="number" name="quantiteAcceptee" min="0" value="${l.quantiteCommandee - l.quantiteRecue}"></td>
                        <td><input type="number" name="quantiteRejetee" min="0" value="0"></td>
                        <td><input type="text" name="motifRejet" maxlength="255" placeholder="Si rejet"></td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
        <p class="muted mt-16 mb-0">
            Un écart (sous-livraison, surlivraison, rejet) est détecté automatiquement. Une surlivraison
            nécessite l'approbation de l'Administrateur avant validation définitive.
        </p>
    </div>

    <div class="actions">
        <button class="btn btn-primary" type="submit">Enregistrer la réception (brouillon)</button>
        <a class="btn btn-ghost" href="${ctx}/receptions">Annuler</a>
    </div>
</form>

<script>
    (function () {
        var d = document.getElementById('dateReception');
        if (d && !d.value) { d.value = new Date().toISOString().slice(0, 10); }
    })();
</script>

<%@ include file="../includes/footer.jspf" %>

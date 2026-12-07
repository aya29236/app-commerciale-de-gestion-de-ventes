<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="editMode" value="${not empty edition}"/>
<c:set var="pageTitle" value="${editMode ? 'Modifier BL brouillon' : 'Nouveau bon de livraison'}"/>
<c:set var="activeMenu" value="bls"/>
<%@ include file="../includes/header.jspf" %>

<c:set var="totalRestant" value="0"/>
<c:forEach var="l" items="${commande.lignes}">
    <c:set var="totalRestant" value="${totalRestant + l.quantiteRestantALivrer}"/>
</c:forEach>

<div class="card">
    <h2>Commande <c:out value="${commande.numero}"/></h2>
    <dl class="detail-list">
        <dt>Client</dt><dd><c:out value="${commande.clientNom}"/></dd>
        <dt>Date de commande</dt><dd><fmt:formatDate value="${commande.dateCommande}" pattern="dd/MM/yyyy"/></dd>
        <dt>Statut</dt><dd><span class="badge badge-${fn:toLowerCase(commande.statut)}"><c:out value="${commande.statut}"/></span></dd>
        <dt>Reste à livrer</dt><dd>${totalRestant} unité(s)</dd>
    </dl>
</div>

<form method="post" action="${ctx}/bons-livraison">
    <input type="hidden" name="action" value="${editMode ? 'modifier' : 'creer'}">
    <c:if test="${editMode}"><input type="hidden" name="idBl" value="${edition.idBl}"></c:if>
    <input type="hidden" name="idCommande" value="${commande.idCommande}">

    <div class="card">
        <h2>${editMode ? 'Modifier le brouillon ' : 'En-tête du bon de livraison'}${editMode ? edition.numero : ''}</h2>
        <div class="form-grid">
            <div class="field">
                <label for="dateBl">Date du BL</label>
                <input type="date" id="dateBl" name="dateBl" value="${editMode ? edition.dateBl : ''}">
            </div>
            <div class="field">
                <label for="fraisLivraisonHt">Frais de livraison HT</label>
                <input type="number" step="0.001" min="0" id="fraisLivraisonHt" name="fraisLivraisonHt" value="${editMode ? edition.fraisLivraisonHt : 0}">
            </div>
        </div>
    </div>

    <div class="card">
        <h2>Quantités à livrer</h2>
        <div class="table-wrap">
            <table>
                <thead><tr><th>Produit</th><th class="num">Commandé</th><th class="num">Réservé</th><th class="num">Déjà livré</th><th class="num">Reste</th><th style="width:170px;">Quantité livrée</th></tr></thead>
                <tbody>
                <c:forEach var="l" items="${commande.lignes}">
                    <c:if test="${l.quantiteRestantALivrer > 0}">
                        <tr>
                            <td>
                                <strong><c:out value="${l.produitReference}"/></strong><br>
                                <small><c:out value="${l.produitDesignation}"/></small>
                                <input type="hidden" name="idLigneCommande" value="${l.idLigneCommande}">
                            </td>
                            <td class="num">${l.quantiteCommandee}</td>
                            <td class="num">${l.quantiteReservee}</td>
                            <td class="num">${l.quantiteLivree}</td>
                            <td class="num"><strong>${l.quantiteRestantALivrer}</strong></td>
                            <td>
                                <c:set var="qInit" value="0"/>
                                <c:if test="${editMode}">
                                    <c:forEach var="lbl" items="${edition.lignes}">
                                        <c:if test="${lbl.idLigneCommande eq l.idLigneCommande}">
                                            <c:set var="qInit" value="${lbl.quantiteLivree}"/>
                                        </c:if>
                                    </c:forEach>
                                </c:if>
                                <input type="number" name="quantiteLivree" min="0" max="${l.quantiteRestantALivrer}" value="${qInit}">
                            </td>
                        </tr>
                    </c:if>
                </c:forEach>
                </tbody>
            </table>
        </div>
        <p class="muted mt-16 mb-0">
            Seules les quantités réservées sont livrables. La confirmation du BL déduira le stock physique
            et consommera les réservations de façon atomique.
        </p>
    </div>

    <div class="actions">
        <button class="btn btn-primary" type="submit">Enregistrer le brouillon</button>
        <a class="btn btn-ghost" href="${ctx}/bons-livraison">Annuler</a>
    </div>
</form>

<script>
    (function () {
        var d = document.getElementById('dateBl');
        if (d && !d.value) { d.value = new Date().toISOString().slice(0, 10); }
    })();
</script>

<%@ include file="../includes/footer.jspf" %>

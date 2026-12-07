<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Retour ${retour.numero}"/>
<c:set var="activeMenu" value="retours"/>
<%@ include file="../includes/header.jspf" %>

<div class="card">
    <div class="card-head">
        <h2>Retour <c:out value="${retour.numero}"/></h2>
        <span class="badge badge-${fn:toLowerCase(retour.statut)}"><c:out value="${retour.statut}"/></span>
    </div>
    <dl class="detail-list">
        <dt>Date</dt><dd><fmt:formatDate value="${retour.dateRetour}" pattern="dd/MM/yyyy"/></dd>
        <dt>BL d'origine</dt><dd><a href="${ctx}/bons-livraison?id=${retour.idBl}"><c:out value="${retour.blNumero}"/></a></dd>
        <dt>Client</dt><dd><c:out value="${retour.clientNom}"/></dd>
        <dt>Motif</dt><dd><c:out value="${retour.motif}"/></dd>
        <dt>Magasinier</dt><dd><c:out value="${retour.magasinierEmail}"/></dd>
        <dt>Décision</dt>
        <dd>
            <c:choose>
                <c:when test="${not empty retour.dateDecision}">
                    <fmt:formatDate value="${retour.dateDecision}" pattern="dd/MM/yyyy HH:mm"/>
                    — <c:out value="${retour.motifDecision}"/>
                </c:when>
                <c:otherwise><span class="muted">En attente d'inspection</span></c:otherwise>
            </c:choose>
        </dd>
    </dl>
</div>

<div class="card">
    <h2>Lignes retournées</h2>
    <div class="table-wrap">
        <table>
            <thead><tr><th>Produit</th><th class="num">Quantité</th><th>Classification</th><th class="num">Quantité créditée</th></tr></thead>
            <tbody>
            <c:forEach var="l" items="${retour.lignes}">
                <tr>
                    <td><strong><c:out value="${l.produitReference}"/></strong><br><small><c:out value="${l.produitDesignation}"/></small></td>
                    <td class="num">${l.quantiteRetournee}</td>
                    <td><span class="badge">${l.classification}</span></td>
                    <td class="num">${l.quantiteCreditee}</td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<c:if test="${u.role eq 'MAGASINIER' and retour.statut eq 'BROUILLON'}">
    <div class="card no-print">
        <h2>Décision d'inspection</h2>
        <form method="post" action="${ctx}/retours">
            <input type="hidden" name="action" value="decider">
            <input type="hidden" name="idRetour" value="${retour.idRetour}">
            <div class="field" style="margin-bottom:12px;">
                <label for="motifDecision">Motif / commentaire de décision</label>
                <input type="text" id="motifDecision" name="motifDecision" maxlength="255">
            </div>
            <div class="actions" style="margin-top:0;">
                <button class="btn btn-ok" type="submit" name="decision" value="valider">Valider le retour</button>
                <button class="btn btn-danger" type="submit" name="decision" value="rejeter">Rejeter le retour</button>
            </div>
        </form>
    </div>
</c:if>

<div class="actions">
    <a class="btn btn-ghost" href="${ctx}/retours">Retour à la liste</a>
</div>

<%@ include file="../includes/footer.jspf" %>

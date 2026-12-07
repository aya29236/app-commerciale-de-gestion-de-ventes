<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Produit — ${produit.reference}"/>
<c:set var="activeMenu" value="produits"/>
<%@ include file="../includes/header.jspf" %>

<jsp:useBean id="produit" class="com.isgt.app.commerciale.beans.Produit" scope="request"/>
<div class="two-col">
    <div>
        <div class="card">
            <div class="card-head">
                <h2><jsp:getProperty name="produit" property="reference"/> — <c:out value="${produit.designation}"/></h2>
                <span class="badge ${produit.actif ? 'badge-actif' : 'badge-inactif'}">${produit.actif ? 'Actif' : 'Inactif'}</span>
            </div>
            <dl class="detail-list">
                <dt>Catégorie</dt><dd><c:out value="${produit.categorieNom}"/></dd>
                <dt>Description</dt><dd><c:out value="${produit.description}"/></dd>
                <dt>Unité</dt><dd><c:out value="${produit.uniteMesure}"/></dd>
                <dt>Prix d'achat HT</dt><dd class="money"><fmt:formatNumber value="${produit.prixAchat}" minFractionDigits="3" maxFractionDigits="3"/></dd>
                <dt>Prix de vente HT</dt><dd class="money"><fmt:formatNumber value="${produit.prixVente}" minFractionDigits="3" maxFractionDigits="3"/></dd>
                <dt>TVA</dt><dd><c:out value="${produit.codeTva}"/> (${produit.tauxTva} %)</dd>
                <dt>Stock physique</dt><dd>${produit.stockPhysique}</dd>
                <dt>Stock réservé</dt><dd>${produit.stockReserve}</dd>
                <dt>Stock disponible</dt><dd><strong>${produit.stockDisponible}</strong></dd>
                <dt>Stock en quarantaine</dt><dd>${produit.stockQuarantaine}</dd>
                <dt>Seuil minimum</dt><dd>${produit.stockMinimum}</dd>
                <dt>Reliquat en attente</dt><dd>${produit.reliquatEnAttente}</dd>
            </dl>
            <c:if test="${produit.alerteStockFaible}">
                <div class="alert alert-warn mt-16 mb-0">
                    Stock faible : quantité d'achat suggérée = <strong>${produit.quantiteAchatSuggeree}</strong>.
                </div>
            </c:if>
            <div class="actions">
                <c:if test="${u.role eq 'ADMINISTRATEUR'}">
                    <a class="btn btn-primary" href="${ctx}/produits?edit=${produit.idProduit}">Modifier</a>
                </c:if>
                <a class="btn btn-ghost" href="${ctx}/produits">Retour au catalogue</a>
                <a class="btn btn-ghost" href="${ctx}/stock?idProduit=${produit.idProduit}">Mouvements de stock</a>
            </div>
        </div>

        <div class="card">
            <h2>Derniers mouvements de stock</h2>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>Date</th><th>Type</th><th class="num">Qté</th><th class="num">Avant</th><th class="num">Après</th><th>Document</th><th>Motif</th><th>Acteur</th></tr></thead>
                    <tbody>
                    <c:forEach var="m" items="${mouvements}">
                        <tr>
                            <td><fmt:formatDate value="${m.dateMouvement}" pattern="dd/MM/yyyy HH:mm"/></td>
                            <td><c:out value="${m.typeMouvement}"/></td>
                            <td class="num">${m.quantite}</td>
                            <td class="num">${m.stockPhysiqueAvant}</td>
                            <td class="num">${m.stockPhysiqueApres}</td>
                            <td><c:out value="${m.referenceDocument}"/></td>
                            <td><c:out value="${m.motif}"/></td>
                            <td><small><c:out value="${m.acteurEmail}"/></small></td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty mouvements}">
                        <tr><td colspan="8" class="empty">Aucun mouvement enregistré.</td></tr>
                    </c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <div class="card">
        <h2>Historique des prix</h2>
        <div class="table-wrap">
            <table>
                <thead><tr><th>Date d'effet</th><th class="num">Prix achat</th><th class="num">Prix vente</th><th>Acteur</th></tr></thead>
                <tbody>
                <c:forEach var="h" items="${historiquePrix}">
                    <tr>
                        <td><fmt:formatDate value="${h.dateEffet}" pattern="dd/MM/yyyy HH:mm"/></td>
                        <td class="num money"><fmt:formatNumber value="${h.prixAchat}" minFractionDigits="3" maxFractionDigits="3"/></td>
                        <td class="num money"><fmt:formatNumber value="${h.prixVente}" minFractionDigits="3" maxFractionDigits="3"/></td>
                        <td><small><c:out value="${h.acteurEmail}"/></small></td>
                    </tr>
                </c:forEach>
                <c:if test="${empty historiquePrix}">
                    <tr><td colspan="4" class="empty">Aucun historique.</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </div>
</div>

<%@ include file="../includes/footer.jspf" %>

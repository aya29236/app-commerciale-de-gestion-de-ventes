<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Réception ${reception.numero}"/>
<c:set var="activeMenu" value="receptions"/>
<%@ include file="../includes/header.jspf" %>

<div class="card">
    <div class="card-head">
        <h2>Réception <c:out value="${reception.numero}"/></h2>
        <span class="badge badge-${fn:toLowerCase(reception.statut)}"><c:out value="${reception.statut}"/></span>
    </div>
    <dl class="detail-list">
        <dt>Date</dt><dd><fmt:formatDate value="${reception.dateReception}" pattern="dd/MM/yyyy"/></dd>
        <dt>Commande d'achat</dt><dd><a href="${ctx}/achats?id=${reception.idCommandeAchat}"><c:out value="${reception.commandeAchatNumero}"/></a></dd>
        <dt>Fournisseur</dt><dd><c:out value="${reception.fournisseurNom}"/></dd>
        <dt>Magasinier</dt><dd><c:out value="${reception.magasinierEmail}"/></dd>
        <dt>Type d'écart</dt><dd><c:out value="${empty reception.typeEcart ? 'Aucun' : reception.typeEcart}"/></dd>
        <dt>Surlivraison approuvée</dt><dd>${reception.surlivraisonApprouvee ? 'Oui' : 'Non'}</dd>
        <dt>Justification surlivraison</dt><dd><c:out value="${reception.justificationSurlivraison}"/></dd>
        <dt>Validation</dt>
        <dd><c:if test="${not empty reception.dateValidation}"><fmt:formatDate value="${reception.dateValidation}" pattern="dd/MM/yyyy HH:mm"/></c:if></dd>
    </dl>
</div>

<div class="card">
    <h2>Lignes réceptionnées</h2>
    <div class="table-wrap">
        <table>
            <thead><tr><th>Produit</th><th class="num">Commandé</th><th class="num">Accepté</th><th class="num">Rejeté / endommagé</th><th class="num">Excédent</th><th>Motif</th></tr></thead>
            <tbody>
            <c:forEach var="l" items="${reception.lignes}">
                <tr>
                    <td><strong><c:out value="${l.produitReference}"/></strong><br><small><c:out value="${l.produitDesignation}"/></small></td>
                    <td class="num">${l.quantiteCommandee}</td>
                    <td class="num"><strong>${l.quantiteRecueAcceptee}</strong></td>
                    <td class="num">${l.quantiteEndommageeRejetee}</td>
                    <td class="num">${l.excedentSurlivraison}</td>
                    <td><small><c:out value="${l.motifRejet}"/></small></td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<div class="card no-print">
    <h2>Actions</h2>
    <div class="actions" style="margin-top:0;">
        <c:if test="${u.role eq 'ADMINISTRATEUR' and reception.statut eq 'BROUILLON' and reception.typeEcart eq 'SURLIVRAISON' and not reception.surlivraisonApprouvee}">
            <form method="post" action="${ctx}/receptions">
                <input type="hidden" name="action" value="approuver-surlivraison">
                <input type="hidden" name="idReception" value="${reception.idReception}">
                <input type="text" name="justification" placeholder="Justification de la surlivraison" required style="margin-bottom:6px;">
                <button class="btn btn-warn" type="submit">Approuver la surlivraison</button>
            </form>
        </c:if>

        <c:if test="${u.role eq 'MAGASINIER' and reception.statut eq 'BROUILLON'}">
            <form method="post" action="${ctx}/receptions" onsubmit="return confirm('Valider cette réception ? Le stock sera mis à jour.');">
                <input type="hidden" name="action" value="valider">
                <input type="hidden" name="idReception" value="${reception.idReception}">
                <button class="btn btn-ok" type="submit">Valider la réception</button>
            </form>
        </c:if>

        <c:if test="${u.role eq 'COMPTABLE' and reception.statut eq 'VALIDE'}">
            <a class="btn btn-primary" href="${ctx}/factures-fournisseurs">Enregistrer la facture fournisseur</a>
        </c:if>

        <button type="button" class="btn btn-ghost" onclick="window.print()">Imprimer</button>
        <a class="btn btn-ghost" href="${ctx}/receptions">Retour à la liste</a>
    </div>
</div>

<%@ include file="../includes/footer.jspf" %>

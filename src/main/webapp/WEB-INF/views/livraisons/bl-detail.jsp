<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Bon de livraison ${bl.numero}"/>
<c:set var="activeMenu" value="bls"/>
<%@ include file="../includes/header.jspf" %>

<c:set var="blHt" value="0"/>
<c:set var="blTva" value="0"/>
<c:forEach var="l" items="${bl.lignes}">
    <c:set var="lineHt" value="${l.quantiteLivree * l.prixUnitaireHt}"/>
    <c:set var="lineTva" value="${lineHt * l.tauxTva / 100}"/>
    <c:set var="blHt" value="${blHt + lineHt}"/>
    <c:set var="blTva" value="${blTva + lineTva}"/>
</c:forEach>
<c:set var="blHt" value="${blHt + bl.fraisLivraisonHt}"/>
<c:set var="blTva" value="${blTva + (bl.fraisLivraisonHt * bl.tauxTvaLivraison / 100)}"/>
<c:set var="blTtc" value="${blHt + blTva}"/>

<div class="card">
    <div class="card-head">
        <h2>BL <c:out value="${bl.numero}"/></h2>
        <span class="badge badge-${fn:toLowerCase(bl.statut)}"><c:out value="${bl.statut}"/></span>
    </div>
    <div class="grid grid-3">
        <dl class="detail-list" style="grid-template-columns:120px 1fr;">
            <dt>Date</dt><dd><fmt:formatDate value="${bl.dateBl}" pattern="dd/MM/yyyy"/></dd>
            <dt>Commande</dt><dd><a href="${ctx}/commandes?id=${bl.idCommande}"><c:out value="${bl.commandeNumero}"/></a></dd>
            <dt>Client</dt><dd><c:out value="${bl.clientNom}"/></dd>
        </dl>
        <dl class="detail-list" style="grid-template-columns:120px 1fr;">
            <dt>Préparé par</dt><dd><c:out value="${bl.magasinierEmail}"/></dd>
            <dt>Confirmé le</dt>
            <dd><c:if test="${not empty bl.dateConfirmation}"><fmt:formatDate value="${bl.dateConfirmation}" pattern="dd/MM/yyyy HH:mm"/></c:if></dd>
            <dt>Facture</dt>
            <dd>
                <c:choose>
                    <c:when test="${not empty bl.idFactureActive}"><span class="badge badge-emise">Facturé</span></c:when>
                    <c:otherwise><span class="muted">Non facturé</span></c:otherwise>
                </c:choose>
            </dd>
        </dl>
        <dl class="detail-list" style="grid-template-columns:120px 1fr;">
            <dt>Total HT</dt><dd class="money"><fmt:formatNumber value="${blHt}" minFractionDigits="3" maxFractionDigits="3"/></dd>
            <dt>TVA</dt><dd class="money"><fmt:formatNumber value="${blTva}" minFractionDigits="3" maxFractionDigits="3"/></dd>
            <dt>Total TTC</dt><dd class="money"><strong><fmt:formatNumber value="${blTtc}" minFractionDigits="3" maxFractionDigits="3"/></strong></dd>
        </dl>
    </div>
</div>

<div class="card">
    <h2>Lignes livrées</h2>
    <div class="table-wrap">
        <table>
            <thead><tr><th>Produit</th><th class="num">Quantité</th><th class="num">PU HT</th><th class="num">TVA</th><th class="num">Montant HT</th><th class="num">Montant TTC</th></tr></thead>
            <tbody>
            <c:forEach var="l" items="${bl.lignes}">
                <tr>
                    <td><strong><c:out value="${l.produitReference}"/></strong><br><small><c:out value="${l.produitDesignation}"/></small></td>
                    <td class="num">${l.quantiteLivree}</td>
                    <td class="num money"><fmt:formatNumber value="${l.prixUnitaireHt}" minFractionDigits="3" maxFractionDigits="3"/></td>
                    <td class="num">${l.tauxTva} %</td>
                    <td class="num money"><fmt:formatNumber value="${l.quantiteLivree * l.prixUnitaireHt}" minFractionDigits="3" maxFractionDigits="3"/></td>
                    <td class="num money"><fmt:formatNumber value="${l.quantiteLivree * l.prixUnitaireHt * (1 + l.tauxTva / 100)}" minFractionDigits="3" maxFractionDigits="3"/></td>
                </tr>
            </c:forEach>
            </tbody>
            <tfoot>
            <tr><td colspan="4" class="right">Frais de livraison HT</td><td class="num money"><fmt:formatNumber value="${bl.fraisLivraisonHt}" minFractionDigits="3" maxFractionDigits="3"/></td><td></td></tr>
            </tfoot>
        </table>
    </div>
</div>

<div class="card no-print">
    <h2>Actions</h2>
    <div class="actions" style="margin-top:0;">
        <c:if test="${u.role eq 'MAGASINIER' and bl.statut eq 'BROUILLON'}">
            <a class="btn btn-ghost" href="${ctx}/bons-livraison?edit=${bl.idBl}">Modifier le brouillon</a>
            <form method="post" action="${ctx}/bons-livraison" onsubmit="return confirm('Confirmer ce BL ? Le stock sera déduit définitivement.');">
                <input type="hidden" name="action" value="confirmer">
                <input type="hidden" name="idBl" value="${bl.idBl}">
                <button class="btn btn-ok" type="submit">Confirmer le BL</button>
            </form>
            <form method="post" action="${ctx}/bons-livraison" onsubmit="return confirm('Supprimer ce brouillon ?');">
                <input type="hidden" name="action" value="supprimer">
                <input type="hidden" name="idBl" value="${bl.idBl}">
                <button class="btn btn-danger" type="submit">Supprimer le brouillon</button>
            </form>
        </c:if>

        <c:if test="${u.role eq 'MAGASINIER' and bl.statut eq 'CONFIRME'}">
            <a class="btn btn-warn" href="${ctx}/retours?nouveauPourBl=${bl.idBl}">Créer un retour</a>
        </c:if>

        <c:if test="${u.role eq 'COMPTABLE' and bl.statut eq 'CONFIRME' and empty bl.idFactureActive}">
            <form method="post" action="${ctx}/factures" style="display:inline;">
                <input type="hidden" name="action" value="generer">
                <input type="hidden" name="idBl" value="${bl.idBl}">
                <button class="btn btn-primary" type="submit">Générer la facture</button>
            </form>
        </c:if>

        <button type="button" class="btn btn-ghost" onclick="window.print()">Imprimer</button>
        <a class="btn btn-ghost" href="${ctx}/bons-livraison">Retour à la liste</a>
    </div>
</div>

<%@ include file="../includes/footer.jspf" %>

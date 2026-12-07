<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Facture ${facture.numero}"/>
<c:set var="activeMenu" value="factures"/>
<%@ include file="../includes/header.jspf" %>

<div class="two-col">
    <div>
        <div class="card">
            <div class="card-head">
                <h2>Facture <c:out value="${facture.numero}"/></h2>
                <div>
                    <span class="badge badge-${fn:toLowerCase(facture.statutDocument)}"><c:out value="${facture.statutDocument}"/></span>
                    <span class="badge badge-${fn:toLowerCase(facture.statutPaiement)}"><c:out value="${facture.statutPaiement}"/></span>
                </div>
            </div>
            <div class="grid grid-3">
                <dl class="detail-list" style="grid-template-columns:120px 1fr;">
                    <dt>Client</dt><dd><c:out value="${facture.clientNom}"/></dd>
                    <dt>Date</dt><dd><fmt:formatDate value="${facture.dateFacture}" pattern="dd/MM/yyyy"/></dd>
                    <dt>BL</dt><dd><a href="${ctx}/bons-livraison?id=${facture.idBl}"><c:out value="${facture.blNumero}"/></a></dd>
                </dl>
                <dl class="detail-list" style="grid-template-columns:120px 1fr;">
                    <dt>Commande</dt><dd><a href="${ctx}/commandes?id=${facture.idCommande}"><c:out value="${facture.commandeNumero}"/></a></dd>
                    <dt>Comptable</dt><dd><c:out value="${facture.comptableEmail}"/></dd>
                    <dt>Créée le</dt><dd><fmt:formatDate value="${facture.dateCreation}" pattern="dd/MM/yyyy HH:mm"/></dd>
                </dl>
                <dl class="detail-list" style="grid-template-columns:120px 1fr;">
                    <dt class="money">Total TTC</dt><dd class="money"><strong><fmt:formatNumber value="${facture.montantTtc}" minFractionDigits="3" maxFractionDigits="3"/></strong></dd>
                    <dt class="money">Payé</dt><dd class="money"><fmt:formatNumber value="${facture.montantPaye}" minFractionDigits="3" maxFractionDigits="3"/></dd>
                    <dt class="money">Avoirs</dt><dd class="money"><fmt:formatNumber value="${facture.montantAvoirs}" minFractionDigits="3" maxFractionDigits="3"/></dd>
                    <dt class="money">Solde dû</dt><dd class="money"><strong><fmt:formatNumber value="${facture.soldeRestant}" minFractionDigits="3" maxFractionDigits="3"/></strong></dd>
                </dl>
            </div>
            <c:if test="${not empty facture.motifAnnulation}">
                <div class="alert alert-danger mt-16">
                    <strong>Annulée le</strong> <fmt:formatDate value="${facture.dateAnnulation}" pattern="dd/MM/yyyy HH:mm"/> —
                    motif : <c:out value="${facture.motifAnnulation}"/>
                </div>
            </c:if>
        </div>

        <div class="card">
            <h2>Lignes facturées</h2>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>Produit</th><th class="num">Qté</th><th class="num">PU HT</th><th class="num">Remise HT</th><th class="num">TVA</th><th class="num">Montant HT</th><th class="num">TVA</th><th class="num">TTC</th></tr></thead>
                    <tbody>
                    <c:forEach var="l" items="${facture.lignes}">
                        <tr>
                            <td><strong><c:out value="${l.produitReference}"/></strong><br><small><c:out value="${l.produitDesignation}"/></small></td>
                            <td class="num">${l.quantiteFacturee}</td>
                            <td class="num money"><fmt:formatNumber value="${l.prixUnitaireHt}" minFractionDigits="3" maxFractionDigits="3"/></td>
                            <td class="num money"><fmt:formatNumber value="${l.remiseHt}" minFractionDigits="3" maxFractionDigits="3"/></td>
                            <td class="num">${l.tauxTva} %</td>
                            <td class="num money"><fmt:formatNumber value="${l.montantHt}" minFractionDigits="3" maxFractionDigits="3"/></td>
                            <td class="num money"><fmt:formatNumber value="${l.montantTva}" minFractionDigits="3" maxFractionDigits="3"/></td>
                            <td class="num money"><fmt:formatNumber value="${l.montantTtc}" minFractionDigits="3" maxFractionDigits="3"/></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                    <tfoot>
                    <tr><td colspan="5" class="right">Sous-total HT</td><td class="num money" colspan="3"><fmt:formatNumber value="${facture.sousTotalHt}" minFractionDigits="3" maxFractionDigits="3"/></td></tr>
                    <tr><td colspan="5" class="right">Remise HT</td><td class="num money" colspan="3">- <fmt:formatNumber value="${facture.remiseHt}" minFractionDigits="3" maxFractionDigits="3"/></td></tr>
                    <tr><td colspan="5" class="right">Frais de livraison HT</td><td class="num money" colspan="3"><fmt:formatNumber value="${facture.fraisLivraisonHt}" minFractionDigits="3" maxFractionDigits="3"/></td></tr>
                    <tr><td colspan="5" class="right">Total HT</td><td class="num money" colspan="3"><fmt:formatNumber value="${facture.montantHt}" minFractionDigits="3" maxFractionDigits="3"/></td></tr>
                    <tr><td colspan="5" class="right">TVA</td><td class="num money" colspan="3"><fmt:formatNumber value="${facture.montantTva}" minFractionDigits="3" maxFractionDigits="3"/></td></tr>
                    <tr><td colspan="5" class="right">Total TTC</td><td class="num money" colspan="3"><strong><fmt:formatNumber value="${facture.montantTtc}" minFractionDigits="3" maxFractionDigits="3"/></strong></td></tr>
                    </tfoot>
                </table>
            </div>
        </div>

        <div class="card no-print">
            <h2>Actions</h2>
            <div class="actions" style="margin-top:0;">
                <c:if test="${u.role eq 'COMPTABLE' and facture.statutDocument eq 'EMISE'}">
                    <a class="btn btn-primary" href="${ctx}/avoirs?nouveauPourFacture=${facture.idFacture}">Créer un avoir</a>
                    <a class="btn btn-ok" href="${ctx}/paiements">Enregistrer un règlement</a>
                    <form method="post" action="${ctx}/factures" onsubmit="return confirm('Annuler cette facture ? Un motif est obligatoire.');">
                        <input type="hidden" name="action" value="annuler">
                        <input type="hidden" name="idFacture" value="${facture.idFacture}">
                        <input type="text" name="motifAnnulation" placeholder="Motif d'annulation" required style="margin-bottom:6px;">
                        <button class="btn btn-danger" type="submit">Annuler la facture</button>
                    </form>
                </c:if>
                <button type="button" class="btn btn-ghost" onclick="window.print()">Imprimer</button>
                <a class="btn btn-ghost" href="${ctx}/factures">Retour à la liste</a>
            </div>
            <p class="muted mt-16 mb-0">L'annulation est bloquée s'il existe des paiements actifs, des avoirs ou des remboursements (O06).</p>
        </div>
    </div>

    <div>
        <div class="card">
            <h2>Avoirs liés</h2>
            <c:forEach var="a" items="${avoirsFacture}">
                <div class="flex-between" style="padding:8px 0;border-bottom:1px solid var(--line);">
                    <div>
                        <strong><c:out value="${a.numero}"/></strong><br>
                        <small><fmt:formatDate value="${a.dateAvoir}" pattern="dd/MM/yyyy"/></small>
                    </div>
                    <span class="money"><fmt:formatNumber value="${a.montantTtc}" minFractionDigits="3" maxFractionDigits="3"/></span>
                    <span class="badge badge-${fn:toLowerCase(a.statut)}"><c:out value="${a.statut}"/></span>
                </div>
            </c:forEach>
            <c:if test="${empty avoirsFacture}">
                <p class="muted mb-0">Aucun avoir.</p>
            </c:if>
        </div>
        <div class="card">
            <h2>Paiements affectés</h2>
            <c:forEach var="p" items="${paiementsFacture}">
                <div class="flex-between" style="padding:8px 0;border-bottom:1px solid var(--line);">
                    <div>
                        <a href="${ctx}/paiements?id=${p.idPaiement}"><strong><c:out value="${p.numero}"/></strong></a><br>
                        <small><fmt:formatDate value="${p.datePaiement}" pattern="dd/MM/yyyy"/> · <c:out value="${p.moyenLibelle}"/></small>
                    </div>
                    <span class="money"><fmt:formatNumber value="${p.montantTotal}" minFractionDigits="3" maxFractionDigits="3"/></span>
                </div>
            </c:forEach>
            <c:if test="${empty paiementsFacture}">
                <p class="muted mb-0">Aucun paiement affecté.</p>
            </c:if>
        </div>
    </div>
</div>

<%@ include file="../includes/footer.jspf" %>

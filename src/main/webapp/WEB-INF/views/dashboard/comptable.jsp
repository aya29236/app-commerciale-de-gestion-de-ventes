<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Tableau de bord — Comptable"/>
<c:set var="activeMenu" value="dashboard"/>
<%@ include file="../includes/header.jspf" %>

<div class="grid grid-4">
    <div class="card kpi">
        <span class="kpi-label">Chiffre d'affaires facturé</span>
        <span class="kpi-value"><fmt:formatNumber value="${kpis.caFactureTtc}" minFractionDigits="3" maxFractionDigits="3"/></span>
        <span class="kpi-hint">TTC factures émises</span>
    </div>
    <div class="card kpi">
        <span class="kpi-label">Impayés</span>
        <span class="kpi-value"><fmt:formatNumber value="${kpis.montantImpayes}" minFractionDigits="3" maxFractionDigits="3"/></span>
        <span class="kpi-hint">${kpis.nbFacturesImpayees} facture(s)</span>
    </div>
    <div class="card kpi">
        <span class="kpi-label">Règlements encaissés</span>
        <span class="kpi-value"><fmt:formatNumber value="${kpis.totalReglements}" minFractionDigits="3" maxFractionDigits="3"/></span>
        <span class="kpi-hint">Tous moyens confondus</span>
    </div>
    <div class="card kpi">
        <span class="kpi-label">Paiements non affectés</span>
        <span class="kpi-value"><fmt:formatNumber value="${kpis.paiementsNonAffectes}" minFractionDigits="3" maxFractionDigits="3"/></span>
        <span class="kpi-hint">À imputer sur factures</span>
    </div>
</div>

<div class="grid grid-3">
    <div class="card kpi">
        <span class="kpi-label">BL à facturer</span>
        <span class="kpi-value">${kpis.nbBlAFacturer}</span>
        <span class="kpi-hint">Confirmés et non facturés</span>
    </div>
    <div class="card kpi">
        <span class="kpi-label">Remboursements en attente</span>
        <span class="kpi-value">${kpis.nbRemboursementsEnAttente}</span>
        <span class="kpi-hint">Approbation ou exécution</span>
    </div>
    <div class="card kpi">
        <span class="kpi-label">Alertes de stock</span>
        <span class="kpi-value">${kpis.nbAlertesStock}</span>
        <span class="kpi-hint">Produits sous seuil</span>
    </div>
</div>

<div class="two-col">
    <div>
        <div class="card">
            <div class="card-head">
                <h2>Bons de livraison à facturer</h2>
                <a class="btn btn-primary btn-sm" href="${ctx}/factures">Générer une facture</a>
            </div>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>BL</th><th>Date</th><th>Commande</th><th>Client</th><th></th></tr></thead>
                    <tbody>
                    <c:forEach var="bl" items="${blAFacturer}">
                        <tr>
                            <td><a href="${ctx}/bons-livraison?id=${bl.idBl}"><c:out value="${bl.numero}"/></a></td>
                            <td><fmt:formatDate value="${bl.dateBl}" pattern="dd/MM/yyyy"/></td>
                            <td><c:out value="${bl.commandeNumero}"/></td>
                            <td><c:out value="${bl.clientNom}"/></td>
                            <td>
                                <form method="post" action="${ctx}/factures">
                                    <input type="hidden" name="action" value="generer">
                                    <input type="hidden" name="idBl" value="${bl.idBl}">
                                    <button class="btn btn-sm btn-primary" type="submit">Facturer</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty blAFacturer}">
                        <tr><td colspan="5" class="empty">Aucun BL confirmé en attente de facturation.</td></tr>
                    </c:if>
                    </tbody>
                </table>
            </div>
        </div>

        <div class="card">
            <div class="card-head">
                <h2>Factures à suivre</h2>
                <a class="btn btn-sm btn-ghost" href="${ctx}/factures">Tout voir</a>
            </div>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>Numéro</th><th>Client</th><th>Statut</th><th class="num">Solde dû</th></tr></thead>
                    <tbody>
                    <c:forEach var="f" items="${facturesImpayees}">
                        <tr>
                            <td><a href="${ctx}/factures?id=${f.idFacture}"><c:out value="${f.numero}"/></a></td>
                            <td><c:out value="${f.clientNom}"/></td>
                            <td><span class="badge badge-${fn:toLowerCase(f.statutPaiement)}"><c:out value="${f.statutPaiement}"/></span></td>
                            <td class="num money"><fmt:formatNumber value="${f.soldeRestant}" minFractionDigits="3" maxFractionDigits="3"/></td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty facturesImpayees}">
                        <tr><td colspan="4" class="empty">Aucune facture impayée.</td></tr>
                    </c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <div>
        <div class="card">
            <h2>Tendance mensuelle</h2>
            <c:forEach var="row" items="${kpis.tendancesMensuelles}">
                <div class="flex-between" style="padding:7px 0;border-bottom:1px solid var(--line);">
                    <span><c:out value="${row[0]}"/></span>
                    <span class="muted"><c:out value="${row[1]}"/> cmd · <c:out value="${row[2]}"/></span>
                </div>
            </c:forEach>
            <c:if test="${empty kpis.tendancesMensuelles}">
                <p class="muted mb-0">Pas encore de données.</p>
            </c:if>
        </div>

        <div class="card">
            <h2>Accès rapides</h2>
            <div class="actions" style="margin-top:0;">
                <a class="btn btn-primary" href="${ctx}/paiements">Paiements</a>
                <a class="btn btn-ghost" href="${ctx}/avoirs">Avoirs</a>
                <a class="btn btn-ghost" href="${ctx}/remboursements">Remboursements</a>
                <a class="btn btn-ghost" href="${ctx}/audit">Audit</a>
            </div>
        </div>
    </div>
</div>

<%@ include file="../includes/footer.jspf" %>

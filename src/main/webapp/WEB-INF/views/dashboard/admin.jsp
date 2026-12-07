<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Tableau de bord — Administrateur"/>
<c:set var="activeMenu" value="dashboard"/>
<%@ include file="../includes/header.jspf" %>

<div class="grid grid-4">
    <div class="card kpi">
        <span class="kpi-label">Chiffre d'affaires facturé</span>
        <span class="kpi-value"><fmt:formatNumber value="${kpis.caFactureTtc}" minFractionDigits="3" maxFractionDigits="3"/></span>
        <span class="kpi-hint">TTC sur factures émises</span>
    </div>
    <div class="card kpi">
        <span class="kpi-label">Impayés clients</span>
        <span class="kpi-value"><fmt:formatNumber value="${kpis.montantImpayes}" minFractionDigits="3" maxFractionDigits="3"/></span>
        <span class="kpi-hint">${kpis.nbFacturesImpayees} facture(s) non soldée(s)</span>
    </div>
    <div class="card kpi">
        <span class="kpi-label">Commandes</span>
        <span class="kpi-value">${kpis.nbCommandesTotal}</span>
        <span class="kpi-hint">${kpis.nbCommandesEnAttente} en attente · ${kpis.nbCommandesALivrer} à livrer</span>
    </div>
    <div class="card kpi">
        <span class="kpi-label">Alertes de stock</span>
        <span class="kpi-value">${kpis.nbAlertesStock}</span>
        <span class="kpi-hint">Seuil minimum atteint</span>
    </div>
</div>

<div class="grid grid-3">
    <div class="card kpi">
        <span class="kpi-label">Exceptions de crédit</span>
        <span class="kpi-value">${kpis.nbExceptionsCredit}</span>
        <span class="kpi-hint">Décisions Administrateur en attente</span>
    </div>
    <div class="card kpi">
        <span class="kpi-label">Achats à approuver</span>
        <span class="kpi-value">${kpis.nbAchatsEnAttente}</span>
        <span class="kpi-hint">Commandes d'achat soumises</span>
    </div>
    <div class="card kpi">
        <span class="kpi-label">Corrections / quarantaine</span>
        <span class="kpi-value">${kpis.nbCorrectionsEnAttente}</span>
        <span class="kpi-hint">Demandes à arbitrer</span>
    </div>
</div>

<div class="two-col">
    <div>
        <div class="card">
            <div class="card-head">
                <h2>Commandes récentes</h2>
                <a class="btn btn-sm btn-ghost" href="${ctx}/commandes">Tout voir</a>
            </div>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>Numéro</th><th>Date</th><th>Client</th><th>Statut</th><th class="num">TTC</th></tr></thead>
                    <tbody>
                    <c:forEach var="c" items="${commandesRecentes}">
                        <tr>
                            <td><a href="${ctx}/commandes?id=${c.idCommande}"><c:out value="${c.numero}"/></a></td>
                            <td><fmt:formatDate value="${c.dateCommande}" pattern="dd/MM/yyyy"/></td>
                            <td><c:out value="${c.clientNom}"/></td>
                            <td><span class="badge badge-${fn:toLowerCase(c.statut)}"><c:out value="${c.statut}"/></span></td>
                            <td class="num money"><fmt:formatNumber value="${c.montantTtc}" minFractionDigits="3" maxFractionDigits="3"/></td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty commandesRecentes}">
                        <tr><td colspan="5" class="empty">Aucune commande enregistrée.</td></tr>
                    </c:if>
                    </tbody>
                </table>
            </div>
        </div>

        <div class="card">
            <div class="card-head">
                <h2>Achats en attente d'approbation</h2>
                <a class="btn btn-sm btn-ghost" href="${ctx}/achats?statut=EN_ATTENTE_APPROBATION">Ouvrir</a>
            </div>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>Numéro</th><th>Fournisseur</th><th>Statut</th><th class="num">TTC</th></tr></thead>
                    <tbody>
                    <c:forEach var="a" items="${achatsEnAttente}">
                        <tr>
                            <td><a href="${ctx}/achats?id=${a.idCommandeAchat}"><c:out value="${a.numero}"/></a></td>
                            <td><c:out value="${a.fournisseurNom}"/></td>
                            <td><span class="badge badge-${fn:toLowerCase(a.statut)}"><c:out value="${a.statut}"/></span></td>
                            <td class="num money"><fmt:formatNumber value="${a.montantTtc}" minFractionDigits="3" maxFractionDigits="3"/></td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty achatsEnAttente}">
                        <tr><td colspan="4" class="empty">Aucune commande d'achat en attente.</td></tr>
                    </c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <div>
        <div class="card">
            <h2>Alertes de stock</h2>
            <c:forEach var="p" items="${alertesStock}">
                <div class="flex-between" style="padding:8px 0;border-bottom:1px solid var(--line);">
                    <div>
                        <strong><c:out value="${p.reference}"/></strong><br>
                        <small><c:out value="${p.designation}"/></small>
                    </div>
                    <div class="right">
                        <span class="badge badge-haute">${p.stockPhysique} / ${p.stockMinimum}</span><br>
                        <small>suggéré : ${p.quantiteAchatSuggeree}</small>
                    </div>
                </div>
            </c:forEach>
            <c:if test="${empty alertesStock}">
                <p class="muted mb-0">Aucune alerte : tous les stocks sont au-dessus du seuil.</p>
            </c:if>
        </div>

        <div class="card">
            <h2>Accès rapides</h2>
            <div class="actions" style="margin-top:0;">
                <a class="btn btn-primary" href="${ctx}/admin/utilisateurs">Utilisateurs</a>
                <a class="btn btn-ghost" href="${ctx}/admin/parametres">TVA &amp; paiements</a>
                <a class="btn btn-ghost" href="${ctx}/audit">Journal d'audit</a>
                <a class="btn btn-ghost" href="${ctx}/rapports">Rapports</a>
            </div>
        </div>
    </div>
</div>

<%@ include file="../includes/footer.jspf" %>

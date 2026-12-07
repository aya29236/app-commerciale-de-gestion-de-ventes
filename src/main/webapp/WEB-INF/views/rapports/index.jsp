<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Rapports et exports"/>
<c:set var="activeMenu" value="rapports"/>
<%@ include file="../includes/header.jspf" %>

<div class="grid grid-4">
    <div class="card kpi">
        <span class="kpi-label">Chiffre d'affaires facturé</span>
        <span class="kpi-value"><fmt:formatNumber value="${kpis.caFactureTtc}" minFractionDigits="3" maxFractionDigits="3"/></span>
        <span class="kpi-hint">TTC</span>
    </div>
    <div class="card kpi">
        <span class="kpi-label">Impayés</span>
        <span class="kpi-value"><fmt:formatNumber value="${kpis.montantImpayes}" minFractionDigits="3" maxFractionDigits="3"/></span>
        <span class="kpi-hint">${kpis.nbFacturesImpayees} facture(s)</span>
    </div>
    <div class="card kpi">
        <span class="kpi-label">Commandes</span>
        <span class="kpi-value">${kpis.nbCommandesTotal}</span>
        <span class="kpi-hint">${kpis.nbCommandesEnAttente} en attente</span>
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
            <h2>Rapports opérationnels</h2>
            <p class="muted">Accessibles à tous les rôles. Chaque export est journalisé dans l'audit.</p>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>Rapport</th><th>Description</th><th class="num">PDF</th><th class="num">Excel</th></tr></thead>
                    <tbody>
                    <tr>
                        <td><strong>Commandes clients</strong></td>
                        <td>Toutes les commandes avec statut et montants HT / TVA / TTC.</td>
                        <td class="num"><a class="btn btn-sm btn-ghost" href="${ctx}/rapports?export=commandes&amp;format=pdf">PDF</a></td>
                        <td class="num"><a class="btn btn-sm btn-ghost" href="${ctx}/rapports?export=commandes&amp;format=xlsx">Excel</a></td>
                    </tr>
                    <tr>
                        <td><strong>Bons de livraison</strong></td>
                        <td>BL, commande d'origine, client et statut (brouillon / confirmé).</td>
                        <td class="num"><a class="btn btn-sm btn-ghost" href="${ctx}/rapports?export=livraisons&amp;format=pdf">PDF</a></td>
                        <td class="num"><a class="btn btn-sm btn-ghost" href="${ctx}/rapports?export=livraisons&amp;format=xlsx">Excel</a></td>
                    </tr>
                    <tr>
                        <td><strong>État des stocks</strong></td>
                        <td>Stock physique, réservé, disponible, quarantaine et seuil minimum.</td>
                        <td class="num"><a class="btn btn-sm btn-ghost" href="${ctx}/rapports?export=stock&amp;format=pdf">PDF</a></td>
                        <td class="num"><a class="btn btn-sm btn-ghost" href="${ctx}/rapports?export=stock&amp;format=xlsx">Excel</a></td>
                    </tr>
                    </tbody>
                </table>
            </div>
        </div>

        <c:if test="${accesFinancier}">
            <div class="card">
                <h2>Rapports financiers</h2>
                <p class="muted">Exports réservés à l'Administrateur et au Comptable (D080).</p>
                <div class="table-wrap">
                    <table>
                        <thead><tr><th>Rapport</th><th>Description</th><th class="num">PDF</th><th class="num">Excel</th></tr></thead>
                        <tbody>
                        <tr>
                            <td><strong>Factures clients</strong></td>
                            <td>Montants HT/TVA/TTC, payé, solde dû, statuts document et paiement.</td>
                            <td class="num"><a class="btn btn-sm btn-ghost" href="${ctx}/rapports?export=factures&amp;format=pdf">PDF</a></td>
                            <td class="num"><a class="btn btn-sm btn-ghost" href="${ctx}/rapports?export=factures&amp;format=xlsx">Excel</a></td>
                        </tr>
                        <tr>
                            <td><strong>Règlements clients</strong></td>
                            <td>Total, montant affecté, non affecté et statut d'affectation.</td>
                            <td class="num"><a class="btn btn-sm btn-ghost" href="${ctx}/rapports?export=paiements&amp;format=pdf">PDF</a></td>
                            <td class="num"><a class="btn btn-sm btn-ghost" href="${ctx}/rapports?export=paiements&amp;format=xlsx">Excel</a></td>
                        </tr>
                        </tbody>
                    </table>
                </div>
            </div>
        </c:if>
    </div>

    <div>
        <div class="card">
            <h2>Tendances mensuelles</h2>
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
            <h2>Meilleurs clients</h2>
            <c:forEach var="row" items="${kpis.meilleursClients}">
                <div class="flex-between" style="padding:7px 0;border-bottom:1px solid var(--line);">
                    <span><c:out value="${row[0]}"/></span>
                    <span class="muted"><c:out value="${row[1]}"/> cmd · <c:out value="${row[2]}"/></span>
                </div>
            </c:forEach>
            <c:if test="${empty kpis.meilleursClients}">
                <p class="muted mb-0">Pas encore de données.</p>
            </c:if>
        </div>
        <div class="card">
            <h2>Meilleurs produits</h2>
            <c:forEach var="row" items="${kpis.meilleursProduits}">
                <div class="flex-between" style="padding:7px 0;border-bottom:1px solid var(--line);">
                    <span><strong><c:out value="${row[0]}"/></strong> · <small><c:out value="${row[1]}"/></small></span>
                    <span class="badge">${row[2]} u.</span>
                </div>
            </c:forEach>
            <c:if test="${empty kpis.meilleursProduits}">
                <p class="muted mb-0">Pas encore de données.</p>
            </c:if>
        </div>
    </div>
</div>

<%@ include file="../includes/footer.jspf" %>

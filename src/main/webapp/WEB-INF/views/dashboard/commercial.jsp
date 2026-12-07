<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Tableau de bord — Commercial"/>
<c:set var="activeMenu" value="dashboard"/>
<%@ include file="../includes/header.jspf" %>

<div class="grid grid-4">
    <div class="card kpi">
        <span class="kpi-label">Mes commandes</span>
        <span class="kpi-value">${kpis.nbCommandesTotal}</span>
        <span class="kpi-hint">Toutes périodes</span>
    </div>
    <div class="card kpi">
        <span class="kpi-label">En attente de validation</span>
        <span class="kpi-value">${kpis.nbCommandesEnAttente}</span>
        <span class="kpi-hint">À valider ou annuler</span>
    </div>
    <div class="card kpi">
        <span class="kpi-label">À livrer</span>
        <span class="kpi-value">${kpis.nbCommandesALivrer}</span>
        <span class="kpi-hint">Validées, en cours de livraison</span>
    </div>
    <div class="card kpi">
        <span class="kpi-label">Alertes de stock</span>
        <span class="kpi-value">${kpis.nbAlertesStock}</span>
        <span class="kpi-hint">Produits sous le seuil</span>
    </div>
</div>

<div class="two-col">
    <div class="card">
        <div class="card-head">
            <h2>Mes commandes récentes</h2>
            <a class="btn btn-primary btn-sm" href="${ctx}/commandes?nouveau=1">Nouvelle commande</a>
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
                    <tr><td colspan="5" class="empty">Aucune commande. Créez votre première commande.</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </div>

    <div>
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
            <h2>Top produits</h2>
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

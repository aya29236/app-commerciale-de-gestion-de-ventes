<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Tableau de bord — Magasinier"/>
<c:set var="activeMenu" value="dashboard"/>
<%@ include file="../includes/header.jspf" %>

<div class="grid grid-4">
    <div class="card kpi">
        <span class="kpi-label">Commandes à préparer</span>
        <span class="kpi-value">${kpis.nbCommandesALivrer}</span>
        <span class="kpi-hint">Validées avec stock réservé</span>
    </div>
    <div class="card kpi">
        <span class="kpi-label">BL en brouillon</span>
        <span class="kpi-value">${kpis.nbBlBrouillons}</span>
        <span class="kpi-hint">À confirmer</span>
    </div>
    <div class="card kpi">
        <span class="kpi-label">BL à facturer</span>
        <span class="kpi-value">${kpis.nbBlAFacturer}</span>
        <span class="kpi-hint">Confirmés sans facture</span>
    </div>
    <div class="card kpi">
        <span class="kpi-label">Réservations expirantes</span>
        <span class="kpi-value">${kpis.nbReservationsExpirantes}</span>
        <span class="kpi-hint">Échéance sous 48 h</span>
    </div>
</div>

<div class="two-col">
    <div>
        <div class="card">
            <div class="card-head">
                <h2>Commandes validées à préparer</h2>
                <a class="btn btn-sm btn-ghost" href="${ctx}/commandes?statut=VALIDEE">Tout voir</a>
            </div>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>Numéro</th><th>Date</th><th>Client</th><th class="num">TTC</th><th></th></tr></thead>
                    <tbody>
                    <c:forEach var="c" items="${commandesAPreparer}">
                        <tr>
                            <td><a href="${ctx}/commandes?id=${c.idCommande}"><c:out value="${c.numero}"/></a></td>
                            <td><fmt:formatDate value="${c.dateCommande}" pattern="dd/MM/yyyy"/></td>
                            <td><c:out value="${c.clientNom}"/></td>
                            <td class="num money"><fmt:formatNumber value="${c.montantTtc}" minFractionDigits="3" maxFractionDigits="3"/></td>
                            <td><a class="btn btn-sm btn-primary" href="${ctx}/bons-livraison?nouveauPourCommande=${c.idCommande}">Préparer BL</a></td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty commandesAPreparer}">
                        <tr><td colspan="5" class="empty">Aucune commande validée en attente de préparation.</td></tr>
                    </c:if>
                    </tbody>
                </table>
            </div>
        </div>

        <div class="card">
            <div class="card-head">
                <h2>Brouillons de bons de livraison</h2>
                <a class="btn btn-sm btn-ghost" href="${ctx}/bons-livraison?statut=BROUILLON">Tout voir</a>
            </div>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>Numéro</th><th>Date</th><th>Commande</th><th>Client</th><th></th></tr></thead>
                    <tbody>
                    <c:forEach var="bl" items="${blBrouillons}">
                        <tr>
                            <td><a href="${ctx}/bons-livraison?id=${bl.idBl}"><c:out value="${bl.numero}"/></a></td>
                            <td><fmt:formatDate value="${bl.dateBl}" pattern="dd/MM/yyyy"/></td>
                            <td><c:out value="${bl.commandeNumero}"/></td>
                            <td><c:out value="${bl.clientNom}"/></td>
                            <td><a class="btn btn-sm btn-ok" href="${ctx}/bons-livraison?id=${bl.idBl}">Confirmer</a></td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty blBrouillons}">
                        <tr><td colspan="5" class="empty">Aucun brouillon.</td></tr>
                    </c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <div>
        <div class="card">
            <h2>Réservations actives</h2>
            <c:forEach var="r" items="${reservationsActives}">
                <div style="padding:8px 0;border-bottom:1px solid var(--line);">
                    <div class="flex-between">
                        <strong><c:out value="${r.commandeNumero}"/></strong>
                        <span class="badge ${r.expireeMaintenant ? 'badge-haute' : 'badge-actif'}">${r.quantiteRestante} u.</span>
                    </div>
                    <small><c:out value="${r.produitReference}"/> — <c:out value="${r.produitDesignation}"/></small><br>
                    <small>Expire le <fmt:formatDate value="${r.dateExpiration}" pattern="dd/MM/yyyy HH:mm"/></small>
                </div>
            </c:forEach>
            <c:if test="${empty reservationsActives}">
                <p class="muted mb-0">Aucune réservation active.</p>
            </c:if>
            <div class="actions">
                <form method="post" action="${ctx}/stock">
                    <input type="hidden" name="action" value="expirations">
                    <button class="btn btn-sm btn-warn" type="submit">Traiter les expirations</button>
                </form>
            </div>
        </div>

        <div class="card">
            <h2>Alertes de stock</h2>
            <c:forEach var="p" items="${alertesStock}">
                <div class="flex-between" style="padding:7px 0;border-bottom:1px solid var(--line);">
                    <span><strong><c:out value="${p.reference}"/></strong><br><small><c:out value="${p.designation}"/></small></span>
                    <span class="badge badge-haute">${p.stockPhysique} / ${p.stockMinimum}</span>
                </div>
            </c:forEach>
            <c:if test="${empty alertesStock}">
                <p class="muted mb-0">Aucune alerte.</p>
            </c:if>
        </div>
    </div>
</div>

<%@ include file="../includes/footer.jspf" %>

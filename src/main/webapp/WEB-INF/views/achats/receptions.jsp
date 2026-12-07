<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Réceptions fournisseurs"/>
<c:set var="activeMenu" value="receptions"/>
<%@ include file="../includes/header.jspf" %>

<div class="two-col">
    <div class="card">
        <div class="card-head">
            <h2>Bons de réception</h2>
            <form method="get" action="${ctx}/receptions" class="inline">
                <select name="statut" onchange="this.form.submit()">
                    <option value="">Tous</option>
                    <option value="BROUILLON" ${param.statut eq 'BROUILLON' ? 'selected' : ''}>Brouillon</option>
                    <option value="VALIDE" ${param.statut eq 'VALIDE' ? 'selected' : ''}>Validé</option>
                </select>
            </form>
        </div>
        <div class="table-wrap">
            <table>
                <thead><tr><th>Numéro</th><th>Date</th><th>Commande</th><th>Fournisseur</th><th>Statut</th><th>Écart</th><th></th></tr></thead>
                <tbody>
                <c:forEach var="r" items="${receptions}">
                    <tr>
                        <td><a href="${ctx}/receptions?id=${r.idReception}"><strong><c:out value="${r.numero}"/></strong></a></td>
                        <td><fmt:formatDate value="${r.dateReception}" pattern="dd/MM/yyyy"/></td>
                        <td><a href="${ctx}/achats?id=${r.idCommandeAchat}"><c:out value="${r.commandeAchatNumero}"/></a></td>
                        <td><c:out value="${r.fournisseurNom}"/></td>
                        <td><span class="badge badge-${fn:toLowerCase(r.statut)}"><c:out value="${r.statut}"/></span></td>
                        <td>
                            <c:choose>
                                <c:when test="${not empty r.typeEcart}"><span class="badge badge-haute"><c:out value="${r.typeEcart}"/></span></c:when>
                                <c:otherwise><span class="muted">—</span></c:otherwise>
                            </c:choose>
                        </td>
                        <td><a class="btn btn-sm btn-ghost" href="${ctx}/receptions?id=${r.idReception}">Détail</a></td>
                    </tr>
                </c:forEach>
                <c:if test="${empty receptions}">
                    <tr><td colspan="7" class="empty">Aucune réception.</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </div>

    <div>
        <c:if test="${u.role eq 'MAGASINIER'}">
            <div class="card">
                <h2>Commandes d'achat approuvées</h2>
                <c:forEach var="a" items="${achatsApprouves}">
                    <div class="flex-between" style="padding:8px 0;border-bottom:1px solid var(--line);">
                        <div>
                            <a href="${ctx}/achats?id=${a.idCommandeAchat}"><strong><c:out value="${a.numero}"/></strong></a><br>
                            <small><c:out value="${a.fournisseurNom}"/> · <fmt:formatDate value="${a.dateCommande}" pattern="dd/MM/yyyy"/></small>
                        </div>
                        <a class="btn btn-sm btn-primary" href="${ctx}/receptions?nouveauPourCa=${a.idCommandeAchat}">Réceptionner</a>
                    </div>
                </c:forEach>
                <c:if test="${empty achatsApprouves}">
                    <p class="muted mb-0">Aucune commande approuvée en attente de réception.</p>
                </c:if>
            </div>
        </c:if>
        <div class="card">
            <h2>Règles</h2>
            <p class="muted mb-0">
                Le Magasinier enregistre la réception (quantités acceptées, rejetées/endommagées, motif).
                La validation met à jour le stock, gère les surlivraisons (approbation Admin W11) et réalloue les réservations en attente (FIFO D071).
            </p>
        </div>
    </div>
</div>

<%@ include file="../includes/footer.jspf" %>

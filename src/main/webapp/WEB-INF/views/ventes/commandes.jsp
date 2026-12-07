<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Commandes clients"/>
<c:set var="activeMenu" value="commandes"/>
<%@ include file="../includes/header.jspf" %>

<div class="card">
    <div class="card-head">
        <h2>Rechercher des commandes</h2>
        <c:if test="${u.role eq 'COMMERCIAL'}">
            <a class="btn btn-primary" href="${ctx}/commandes?nouveau=1">Nouvelle commande</a>
        </c:if>
    </div>
    <form method="get" action="${ctx}/commandes" class="form-grid">
        <div class="field">
            <label for="q">Numéro ou client</label>
            <input type="text" id="q" name="q" value="<c:out value='${param.q}'/>">
        </div>
        <div class="field">
            <label for="idClient">Client</label>
            <select id="idClient" name="idClient">
                <option value="">Tous les clients</option>
                <c:forEach var="cl" items="${clients}">
                    <option value="${cl.idClient}" ${param.idClient eq cl.idClient ? 'selected' : ''}>
                        <c:out value="${cl.raisonSociale}"/>
                    </option>
                </c:forEach>
            </select>
        </div>
        <div class="field">
            <label for="statut">Statut</label>
            <select id="statut" name="statut">
                <option value="">Tous les statuts</option>
                <option value="EN_ATTENTE" ${param.statut eq 'EN_ATTENTE' ? 'selected' : ''}>En attente</option>
                <option value="VALIDEE" ${param.statut eq 'VALIDEE' ? 'selected' : ''}>Validée</option>
                <option value="EN_COURS_LIVRAISON" ${param.statut eq 'EN_COURS_LIVRAISON' ? 'selected' : ''}>En cours de livraison</option>
                <option value="LIVREE" ${param.statut eq 'LIVREE' ? 'selected' : ''}>Livrée</option>
                <option value="CLOTUREE_PARTIELLEMENT" ${param.statut eq 'CLOTUREE_PARTIELLEMENT' ? 'selected' : ''}>Clôturée partiellement</option>
                <option value="ANNULEE" ${param.statut eq 'ANNULEE' ? 'selected' : ''}>Annulée</option>
            </select>
        </div>
        <div class="field">
            <label for="dateDebut">Du</label>
            <input type="date" id="dateDebut" name="dateDebut" value="${param.dateDebut}">
        </div>
        <div class="field">
            <label for="dateFin">Au</label>
            <input type="date" id="dateFin" name="dateFin" value="${param.dateFin}">
        </div>
        <div class="field" style="justify-content:flex-end;">
            <button type="submit" class="btn btn-primary">Filtrer</button>
        </div>
    </form>
</div>

<div class="card">
    <div class="table-wrap">
        <table>
            <thead>
            <tr><th>Numéro</th><th>Date</th><th>Client</th><th>Statut</th><th class="num">TTC</th><th></th></tr>
            </thead>
            <tbody>
            <c:forEach var="c" items="${commandes}">
                <tr>
                    <td><a href="${ctx}/commandes?id=${c.idCommande}"><c:out value="${c.numero}"/></a></td>
                    <td><fmt:formatDate value="${c.dateCommande}" pattern="dd/MM/yyyy"/></td>
                    <td><c:out value="${c.clientNom}"/></td>
                    <td><span class="badge badge-${fn:toLowerCase(c.statut)}"><c:out value="${c.statut}"/></span></td>
                    <td class="num money"><fmt:formatNumber value="${c.montantTtc}" minFractionDigits="3" maxFractionDigits="3"/></td>
                    <td><a class="btn btn-sm btn-ghost" href="${ctx}/commandes?id=${c.idCommande}">Détail</a></td>
                </tr>
            </c:forEach>
            <c:if test="${empty commandes}">
                <tr><td colspan="6" class="empty">Aucune commande ne correspond aux critères.</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
    <c:url var="paginationUrl" value="/commandes">
        <c:param name="q" value="${param.q}"/>
        <c:param name="idClient" value="${param.idClient}"/>
        <c:param name="statut" value="${param.statut}"/>
        <c:param name="dateDebut" value="${param.dateDebut}"/>
        <c:param name="dateFin" value="${param.dateFin}"/>
    </c:url>
    <%@ include file="../includes/pagination.jspf" %>
</div>

<%@ include file="../includes/footer.jspf" %>

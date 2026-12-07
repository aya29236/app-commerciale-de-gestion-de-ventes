<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Bons de livraison"/>
<c:set var="activeMenu" value="bls"/>
<%@ include file="../includes/header.jspf" %>

<div class="card">
    <div class="card-head"><h2>Rechercher un bon de livraison</h2></div>
    <form method="get" action="${ctx}/bons-livraison" class="form-grid">
        <div class="field">
            <label for="q">Numéro, commande ou client</label>
            <input type="text" id="q" name="q" value="<c:out value='${param.q}'/>">
        </div>
        <div class="field">
            <label for="statut">Statut</label>
            <select id="statut" name="statut">
                <option value="">Tous</option>
                <option value="BROUILLON" ${param.statut eq 'BROUILLON' ? 'selected' : ''}>Brouillon</option>
                <option value="CONFIRME" ${param.statut eq 'CONFIRME' ? 'selected' : ''}>Confirmé</option>
            </select>
        </div>
        <div class="field">
            <label for="facturables">Facturation</label>
            <select id="facturables" name="facturables">
                <option value="">Tous</option>
                <option value="1" ${param.facturables eq '1' ? 'selected' : ''}>À facturer uniquement</option>
            </select>
        </div>
        <div class="field" style="justify-content:flex-end;">
            <button class="btn btn-primary" type="submit">Filtrer</button>
        </div>
    </form>
</div>

<div class="two-col">
    <div class="card">
        <h2>Bons de livraison</h2>
        <div class="table-wrap">
            <table>
                <thead><tr><th>Numéro</th><th>Date</th><th>Commande</th><th>Client</th><th>Statut</th><th>Facture</th><th></th></tr></thead>
                <tbody>
                <c:forEach var="bl" items="${bls}">
                    <tr>
                        <td><a href="${ctx}/bons-livraison?id=${bl.idBl}"><strong><c:out value="${bl.numero}"/></strong></a></td>
                        <td><fmt:formatDate value="${bl.dateBl}" pattern="dd/MM/yyyy"/></td>
                        <td><a href="${ctx}/commandes?id=${bl.idCommande}"><c:out value="${bl.commandeNumero}"/></a></td>
                        <td><c:out value="${bl.clientNom}"/></td>
                        <td><span class="badge badge-${fn:toLowerCase(bl.statut)}"><c:out value="${bl.statut}"/></span></td>
                        <td>
                            <c:choose>
                                <c:when test="${not empty bl.idFactureActive}"><span class="badge badge-emise">Facturé</span></c:when>
                                <c:otherwise><span class="muted">—</span></c:otherwise>
                            </c:choose>
                        </td>
                        <td><a class="btn btn-sm btn-ghost" href="${ctx}/bons-livraison?id=${bl.idBl}">Détail</a></td>
                    </tr>
                </c:forEach>
                <c:if test="${empty bls}">
                    <tr><td colspan="7" class="empty">Aucun bon de livraison.</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
        <c:url var="paginationUrl" value="/bons-livraison">
            <c:param name="q" value="${param.q}"/>
            <c:param name="statut" value="${param.statut}"/>
            <c:param name="facturables" value="${param.facturables}"/>
        </c:url>
        <%@ include file="../includes/pagination.jspf" %>
    </div>

    <c:if test="${u.role eq 'MAGASINIER'}">
        <div class="card">
            <h2>Commandes à préparer</h2>
            <c:forEach var="c" items="${commandesLivrables}">
                <div class="flex-between" style="padding:8px 0;border-bottom:1px solid var(--line);">
                    <div>
                        <a href="${ctx}/commandes?id=${c.idCommande}"><strong><c:out value="${c.numero}"/></strong></a><br>
                        <small><c:out value="${c.clientNom}"/></small>
                    </div>
                    <a class="btn btn-sm btn-primary" href="${ctx}/bons-livraison?nouveauPourCommande=${c.idCommande}">Préparer</a>
                </div>
            </c:forEach>
            <c:forEach var="c" items="${commandesEnCours}">
                <div class="flex-between" style="padding:8px 0;border-bottom:1px solid var(--line);">
                    <div>
                        <a href="${ctx}/commandes?id=${c.idCommande}"><strong><c:out value="${c.numero}"/></strong></a><br>
                        <small><c:out value="${c.clientNom}"/> · en cours</small>
                    </div>
                    <a class="btn btn-sm btn-primary" href="${ctx}/bons-livraison?nouveauPourCommande=${c.idCommande}">Préparer</a>
                </div>
            </c:forEach>
            <c:if test="${empty commandesLivrables and empty commandesEnCours}">
                <p class="muted mb-0">Aucune commande validée à préparer.</p>
            </c:if>
        </div>
    </c:if>
</div>

<%@ include file="../includes/footer.jspf" %>

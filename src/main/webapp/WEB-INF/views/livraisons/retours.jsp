<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Retours clients"/>
<c:set var="activeMenu" value="retours"/>
<%@ include file="../includes/header.jspf" %>

<div class="two-col">
    <div class="card">
        <div class="card-head">
            <h2>Bons de retour</h2>
            <form method="get" action="${ctx}/retours" class="inline">
                <select name="statut" onchange="this.form.submit()">
                    <option value="">Tous</option>
                    <option value="BROUILLON" ${param.statut eq 'BROUILLON' ? 'selected' : ''}>Brouillon</option>
                    <option value="VALIDE" ${param.statut eq 'VALIDE' ? 'selected' : ''}>Validé</option>
                    <option value="REJETE" ${param.statut eq 'REJETE' ? 'selected' : ''}>Rejeté</option>
                </select>
            </form>
        </div>
        <div class="table-wrap">
            <table>
                <thead><tr><th>Numéro</th><th>Date</th><th>BL</th><th>Client</th><th>Statut</th><th>Motif</th><th></th></tr></thead>
                <tbody>
                <c:forEach var="r" items="${retours}">
                    <tr>
                        <td><a href="${ctx}/retours?id=${r.idRetour}"><strong><c:out value="${r.numero}"/></strong></a></td>
                        <td><fmt:formatDate value="${r.dateRetour}" pattern="dd/MM/yyyy"/></td>
                        <td><a href="${ctx}/bons-livraison?id=${r.idBl}"><c:out value="${r.blNumero}"/></a></td>
                        <td><c:out value="${r.clientNom}"/></td>
                        <td><span class="badge badge-${fn:toLowerCase(r.statut)}"><c:out value="${r.statut}"/></span></td>
                        <td><small><c:out value="${r.motif}"/></small></td>
                        <td><a class="btn btn-sm btn-ghost" href="${ctx}/retours?id=${r.idRetour}">Détail</a></td>
                    </tr>
                </c:forEach>
                <c:if test="${empty retours}">
                    <tr><td colspan="7" class="empty">Aucun retour enregistré.</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </div>

    <c:if test="${u.role eq 'MAGASINIER'}">
        <div class="card">
            <h2>Créer un retour depuis un BL confirmé</h2>
            <c:forEach var="bl" items="${blsConfirmes}">
                <div class="flex-between" style="padding:8px 0;border-bottom:1px solid var(--line);">
                    <div>
                        <a href="${ctx}/bons-livraison?id=${bl.idBl}"><strong><c:out value="${bl.numero}"/></strong></a><br>
                        <small><c:out value="${bl.clientNom}"/> · <fmt:formatDate value="${bl.dateBl}" pattern="dd/MM/yyyy"/></small>
                    </div>
                    <a class="btn btn-sm btn-primary" href="${ctx}/retours?nouveauPourBl=${bl.idBl}">Retour</a>
                </div>
            </c:forEach>
            <c:if test="${empty blsConfirmes}">
                <p class="muted mb-0">Aucun BL confirmé disponible.</p>
            </c:if>
        </div>
    </c:if>
</div>

<%@ include file="../includes/footer.jspf" %>

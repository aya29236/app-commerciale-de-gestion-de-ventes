<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Factures clients"/>
<c:set var="activeMenu" value="factures"/>
<%@ include file="../includes/header.jspf" %>

<div class="card">
    <div class="card-head"><h2>Rechercher des factures</h2></div>
    <form method="get" action="${ctx}/factures" class="form-grid">
        <div class="field">
            <label for="q">Numéro, BL, commande ou client</label>
            <input type="text" id="q" name="q" value="<c:out value='${param.q}'/>">
        </div>
        <div class="field">
            <label for="idClient">Client</label>
            <select id="idClient" name="idClient">
                <option value="">Tous les clients</option>
                <c:forEach var="cl" items="${clients}">
                    <option value="${cl.idClient}" ${param.idClient eq cl.idClient ? 'selected' : ''}><c:out value="${cl.raisonSociale}"/></option>
                </c:forEach>
            </select>
        </div>
        <div class="field">
            <label for="statutPaiement">Statut de paiement</label>
            <select id="statutPaiement" name="statutPaiement">
                <option value="">Tous</option>
                <option value="NON_PAYEE" ${param.statutPaiement eq 'NON_PAYEE' ? 'selected' : ''}>Non payée</option>
                <option value="PARTIELLEMENT_PAYEE" ${param.statutPaiement eq 'PARTIELLEMENT_PAYEE' ? 'selected' : ''}>Partiellement payée</option>
                <option value="PAYEE" ${param.statutPaiement eq 'PAYEE' ? 'selected' : ''}>Payée</option>
            </select>
        </div>
        <div class="field">
            <label for="statutDocument">Statut document</label>
            <select id="statutDocument" name="statutDocument">
                <option value="">Tous</option>
                <option value="EMISE" ${param.statutDocument eq 'EMISE' ? 'selected' : ''}>Émise</option>
                <option value="ANNULEE" ${param.statutDocument eq 'ANNULEE' ? 'selected' : ''}>Annulée</option>
            </select>
        </div>
        <div class="field" style="justify-content:flex-end;">
            <button class="btn btn-primary" type="submit">Filtrer</button>
        </div>
    </form>
</div>

<div class="two-col">
    <div class="card">
        <h2>Factures</h2>
        <div class="table-wrap">
            <table>
                <thead><tr><th>Numéro</th><th>Date</th><th>Client</th><th>BL</th><th class="num">TTC</th><th class="num">Payé</th><th class="num">Solde</th><th>Paiement</th><th></th></tr></thead>
                <tbody>
                <c:forEach var="f" items="${factures}">
                    <tr>
                        <td><a href="${ctx}/factures?id=${f.idFacture}"><strong><c:out value="${f.numero}"/></strong></a>
                            <c:if test="${f.statutDocument eq 'ANNULEE'}"><br><span class="badge badge-annulee">Annulée</span></c:if>
                        </td>
                        <td><fmt:formatDate value="${f.dateFacture}" pattern="dd/MM/yyyy"/></td>
                        <td><c:out value="${f.clientNom}"/></td>
                        <td><a href="${ctx}/bons-livraison?id=${f.idBl}"><c:out value="${f.blNumero}"/></a></td>
                        <td class="num money"><fmt:formatNumber value="${f.montantTtc}" minFractionDigits="3" maxFractionDigits="3"/></td>
                        <td class="num money"><fmt:formatNumber value="${f.montantPaye}" minFractionDigits="3" maxFractionDigits="3"/></td>
                        <td class="num money"><fmt:formatNumber value="${f.soldeRestant}" minFractionDigits="3" maxFractionDigits="3"/></td>
                        <td><span class="badge badge-${fn:toLowerCase(f.statutPaiement)}"><c:out value="${f.statutPaiement}"/></span></td>
                        <td><a class="btn btn-sm btn-ghost" href="${ctx}/factures?id=${f.idFacture}">Détail</a></td>
                    </tr>
                </c:forEach>
                <c:if test="${empty factures}">
                    <tr><td colspan="9" class="empty">Aucune facture.</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
        <c:url var="paginationUrl" value="/factures">
            <c:param name="q" value="${param.q}"/>
            <c:param name="idClient" value="${param.idClient}"/>
            <c:param name="statutPaiement" value="${param.statutPaiement}"/>
            <c:param name="statutDocument" value="${param.statutDocument}"/>
        </c:url>
        <%@ include file="../includes/pagination.jspf" %>
    </div>

    <div>
        <c:if test="${u.role eq 'COMPTABLE'}">
            <div class="card">
                <h2>BL confirmés à facturer</h2>
                <c:forEach var="bl" items="${blFacturables}">
                    <div class="flex-between" style="padding:8px 0;border-bottom:1px solid var(--line);">
                        <div>
                            <a href="${ctx}/bons-livraison?id=${bl.idBl}"><strong><c:out value="${bl.numero}"/></strong></a><br>
                            <small><c:out value="${bl.clientNom}"/> · <fmt:formatDate value="${bl.dateBl}" pattern="dd/MM/yyyy"/></small>
                        </div>
                        <form method="post" action="${ctx}/factures">
                            <input type="hidden" name="action" value="generer">
                            <input type="hidden" name="idBl" value="${bl.idBl}">
                            <button class="btn btn-sm btn-primary" type="submit">Générer</button>
                        </form>
                    </div>
                </c:forEach>
                <c:if test="${empty blFacturables}">
                    <p class="muted mb-0">Aucun BL en attente de facturation.</p>
                </c:if>
            </div>
        </c:if>
        <div class="card">
            <h2>Règles</h2>
            <p class="muted mb-0">Une facture est générée depuis un BL confirmé (D001) ; prix et TVA historiques conservés. Une facture émise ne peut pas être supprimée (W07).</p>
        </div>
    </div>
</div>

<%@ include file="../includes/footer.jspf" %>

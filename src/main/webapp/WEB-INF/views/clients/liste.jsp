<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Clients"/>
<c:set var="activeMenu" value="clients"/>
<%@ include file="../includes/header.jspf" %>

<jsp:useBean id="filtreClient" class="com.isgt.app.commerciale.beans.Client" scope="request"/>
<jsp:setProperty name="filtreClient" property="typeClient" param="typeClient"/>
<c:set var="editMode" value="${not empty edition}"/>

<div class="two-col">
    <div>
        <div class="card">
            <div class="card-head">
                <h2>Liste des clients</h2>
            </div>
            <form method="get" action="${ctx}/clients" class="form-grid">
                <div class="field">
                    <label for="q">Raison sociale</label>
                    <input type="text" id="q" name="q" value="<c:out value='${param.q}'/>">
                </div>
                <div class="field">
                    <label for="typeClient">Type</label>
                    <select id="typeClient" name="typeClient">
                        <option value="">Tous</option>
                        <option value="PARTICULIER" ${param.typeClient eq 'PARTICULIER' ? 'selected' : ''}>Particulier</option>
                        <option value="PROFESSIONNEL" ${param.typeClient eq 'PROFESSIONNEL' ? 'selected' : ''}>Professionnel</option>
                    </select>
                </div>
                <div class="field">
                    <label for="actif">Statut</label>
                    <select id="actif" name="actif">
                        <option value="">Tous</option>
                        <option value="true" ${param.actif eq 'true' ? 'selected' : ''}>Actifs</option>
                        <option value="false" ${param.actif eq 'false' ? 'selected' : ''}>Inactifs</option>
                    </select>
                </div>
                <div class="field" style="justify-content:flex-end;">
                    <button class="btn btn-primary" type="submit">Filtrer</button>
                </div>
            </form>
            <div class="table-wrap mt-16">
                <table>
                    <thead><tr><th>Raison sociale</th><th>Type</th><th>Contact</th><th class="num">Plafond</th><th>Statut</th><th></th></tr></thead>
                    <tbody>
                    <c:forEach var="cl" items="${clients}">
                        <tr>
                            <td><a href="${ctx}/clients?id=${cl.idClient}"><strong><c:out value="${cl.raisonSociale}"/></strong></a></td>
                            <td><c:out value="${cl.typeClient}"/></td>
                            <td><c:out value="${cl.telephone}"/><br><small><c:out value="${cl.email}"/></small></td>
                            <td class="num money"><fmt:formatNumber value="${cl.plafondCredit}" minFractionDigits="3" maxFractionDigits="3"/></td>
                            <td><span class="badge ${cl.actif ? 'badge-actif' : 'badge-inactif'}">${cl.actif ? 'Actif' : 'Inactif'}</span></td>
                            <td class="nowrap">
                                <a class="btn btn-sm btn-ghost" href="${ctx}/clients?id=${cl.idClient}">Détail</a>
                                <c:if test="${u.role eq 'COMMERCIAL'}">
                                    <a class="btn btn-sm btn-ghost" href="${ctx}/clients?edit=${cl.idClient}">Modifier</a>
                                    <form method="post" action="${ctx}/clients" style="display:inline;">
                                        <input type="hidden" name="action" value="toggle">
                                        <input type="hidden" name="idClient" value="${cl.idClient}">
                                        <button class="btn btn-sm ${cl.actif ? 'btn-danger' : 'btn-ok'}" type="submit">
                                            ${cl.actif ? 'Désactiver' : 'Activer'}
                                        </button>
                                    </form>
                                </c:if>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty clients}">
                        <tr><td colspan="6" class="empty">Aucun client trouvé.</td></tr>
                    </c:if>
                    </tbody>
                </table>
            </div>
            <c:url var="paginationUrl" value="/clients">
                <c:param name="q" value="${param.q}"/>
                <c:param name="typeClient" value="${param.typeClient}"/>
                <c:param name="actif" value="${param.actif}"/>
            </c:url>
            <%@ include file="../includes/pagination.jspf" %>
        </div>
    </div>

    <div>
        <c:if test="${u.role eq 'COMMERCIAL'}">
            <div class="card">
                <h2>${editMode ? 'Modifier le client' : 'Nouveau client'}</h2>
                <form method="post" action="${ctx}/clients">
                    <input type="hidden" name="action" value="${editMode ? 'modifier' : 'creer'}">
                    <c:if test="${editMode}">
                        <input type="hidden" name="idClient" value="${edition.idClient}">
                    </c:if>
                    <div class="field" style="margin-bottom:12px;">
                        <label for="typeClientForm">Type de client *</label>
                        <select id="typeClientForm" name="typeClient" required>
                            <option value="PARTICULIER" ${edition.typeClient eq 'PARTICULIER' ? 'selected' : ''}>Particulier</option>
                            <option value="PROFESSIONNEL" ${edition.typeClient eq 'PROFESSIONNEL' ? 'selected' : ''}>Professionnel</option>
                        </select>
                    </div>
                    <div class="field" style="margin-bottom:12px;">
                        <label for="raisonSociale">Raison sociale *</label>
                        <input type="text" id="raisonSociale" name="raisonSociale" required maxlength="180" value="<c:out value='${edition.raisonSociale}'/>">
                    </div>
                    <div class="field" style="margin-bottom:12px;">
                        <label for="adresse">Adresse *</label>
                        <input type="text" id="adresse" name="adresse" required maxlength="255" value="<c:out value='${edition.adresse}'/>">
                    </div>
                    <div class="field" style="margin-bottom:12px;">
                        <label for="telephone">Téléphone *</label>
                        <input type="text" id="telephone" name="telephone" required maxlength="40" value="<c:out value='${edition.telephone}'/>">
                    </div>
                    <div class="field" style="margin-bottom:12px;">
                        <label for="email">E-mail *</label>
                        <input type="email" id="email" name="email" required maxlength="180" value="<c:out value='${edition.email}'/>">
                    </div>
                    <div class="field" style="margin-bottom:12px;">
                        <label for="identifiantFiscal">Identifiant fiscal (obligatoire pour un professionnel)</label>
                        <input type="text" id="identifiantFiscal" name="identifiantFiscal" maxlength="80" value="<c:out value='${edition.identifiantFiscal}'/>">
                    </div>
                    <div class="field" style="margin-bottom:12px;">
                        <label for="plafondCredit">Plafond de crédit</label>
                        <input type="number" step="0.001" min="0" id="plafondCredit" name="plafondCredit"
                               value="${empty edition ? '0' : edition.plafondCredit}">
                    </div>
                    <label class="checkline" style="margin-bottom:14px;">
                        <input type="checkbox" name="actif" value="true" ${empty edition or edition.actif ? 'checked' : ''}>
                        Client actif
                    </label>
                    <div class="actions" style="margin-top:0;">
                        <button class="btn btn-primary" type="submit">${editMode ? 'Enregistrer' : 'Créer le client'}</button>
                        <c:if test="${editMode}">
                            <a class="btn btn-ghost" href="${ctx}/clients">Annuler</a>
                        </c:if>
                    </div>
                </form>
            </div>
        </c:if>

        <div class="card">
            <h2>Règles</h2>
            <p class="muted mb-0">
                Type, raison sociale, adresse, téléphone et e-mail sont obligatoires.
                L'identifiant fiscal n'est requis que pour un client professionnel (O10).
                La désactivation conserve tout l'historique.
            </p>
        </div>
    </div>
</div>

<%@ include file="../includes/footer.jspf" %>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Fournisseurs"/>
<c:set var="activeMenu" value="fournisseurs"/>
<%@ include file="../includes/header.jspf" %>

<c:set var="editMode" value="${not empty edition}"/>

<div class="two-col">
    <div class="card">
        <div class="card-head"><h2>Répertoire fournisseurs</h2></div>
        <form method="get" action="${ctx}/fournisseurs" class="form-grid">
            <div class="field">
                <label for="q">Raison sociale, contact ou e-mail</label>
                <input type="text" id="q" name="q" value="<c:out value='${param.q}'/>">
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
                <thead><tr><th>Raison sociale</th><th>Contact</th><th>Téléphone</th><th>E-mail</th><th>Statut</th><th></th></tr></thead>
                <tbody>
                <c:forEach var="f" items="${fournisseurs}">
                    <tr>
                        <td><strong><c:out value="${f.raisonSociale}"/></strong><br><small><c:out value="${f.identifiantFiscal}"/></small></td>
                        <td><c:out value="${f.personneContact}"/></td>
                        <td><c:out value="${f.telephone}"/></td>
                        <td><c:out value="${f.email}"/></td>
                        <td><span class="badge ${f.actif ? 'badge-actif' : 'badge-inactif'}">${f.actif ? 'Actif' : 'Inactif'}</span></td>
                        <td>
                            <c:if test="${u.role eq 'COMMERCIAL' or u.role eq 'ADMINISTRATEUR'}">
                                <a class="btn btn-sm btn-ghost" href="${ctx}/fournisseurs?edit=${f.idFournisseur}">Modifier</a>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty fournisseurs}">
                    <tr><td colspan="6" class="empty">Aucun fournisseur trouvé.</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
        <c:url var="paginationUrl" value="/fournisseurs">
            <c:param name="q" value="${param.q}"/>
            <c:param name="actif" value="${param.actif}"/>
        </c:url>
        <%@ include file="../includes/pagination.jspf" %>
    </div>

    <div>
        <c:if test="${u.role eq 'COMMERCIAL' or u.role eq 'ADMINISTRATEUR'}">
            <div class="card">
                <h2>${editMode ? 'Modifier le fournisseur' : 'Nouveau fournisseur'}</h2>
                <form method="post" action="${ctx}/fournisseurs">
                    <input type="hidden" name="action" value="${editMode ? 'modifier' : 'creer'}">
                    <c:if test="${editMode}"><input type="hidden" name="idFournisseur" value="${edition.idFournisseur}"></c:if>
                    <div class="field" style="margin-bottom:10px;">
                        <label for="raisonSociale">Raison sociale *</label>
                        <input type="text" id="raisonSociale" name="raisonSociale" required maxlength="180" value="<c:out value='${edition.raisonSociale}'/>">
                    </div>
                    <div class="field" style="margin-bottom:10px;">
                        <label for="personneContact">Personne de contact *</label>
                        <input type="text" id="personneContact" name="personneContact" required maxlength="120" value="<c:out value='${edition.personneContact}'/>">
                    </div>
                    <div class="field" style="margin-bottom:10px;">
                        <label for="telephone">Téléphone *</label>
                        <input type="text" id="telephone" name="telephone" required maxlength="40" value="<c:out value='${edition.telephone}'/>">
                    </div>
                    <div class="field" style="margin-bottom:10px;">
                        <label for="email">E-mail *</label>
                        <input type="email" id="email" name="email" required maxlength="180" value="<c:out value='${edition.email}'/>">
                    </div>
                    <div class="field" style="margin-bottom:10px;">
                        <label for="adresse">Adresse *</label>
                        <input type="text" id="adresse" name="adresse" required maxlength="255" value="<c:out value='${edition.adresse}'/>">
                    </div>
                    <div class="field" style="margin-bottom:10px;">
                        <label for="identifiantFiscal">Identifiant fiscal *</label>
                        <input type="text" id="identifiantFiscal" name="identifiantFiscal" required maxlength="80" value="<c:out value='${edition.identifiantFiscal}'/>">
                    </div>
                    <label class="checkline" style="margin-bottom:14px;">
                        <input type="checkbox" name="actif" value="true" ${empty edition or edition.actif ? 'checked' : ''}>
                        Fournisseur actif
                    </label>
                    <div class="actions" style="margin-top:0;">
                        <button class="btn btn-primary" type="submit">${editMode ? 'Enregistrer' : 'Créer le fournisseur'}</button>
                        <c:if test="${editMode}"><a class="btn btn-ghost" href="${ctx}/fournisseurs">Annuler</a></c:if>
                    </div>
                </form>
            </div>
        </c:if>
    </div>
</div>

<%@ include file="../includes/footer.jspf" %>

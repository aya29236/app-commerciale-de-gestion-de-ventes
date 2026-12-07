<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Catégories"/>
<c:set var="activeMenu" value="categories"/>
<%@ include file="../includes/header.jspf" %>

<c:set var="editMode" value="${not empty edition}"/>

<div class="two-col">
    <div class="card">
        <div class="card-head"><h2>Catégories de produits</h2></div>
        <div class="table-wrap">
            <table>
                <thead><tr><th>Nom</th><th>Description</th><th>Statut</th><th></th></tr></thead>
                <tbody>
                <c:forEach var="cat" items="${categories}">
                    <tr>
                        <td><strong><c:out value="${cat.nom}"/></strong></td>
                        <td><c:out value="${cat.description}"/></td>
                        <td><span class="badge ${cat.actif ? 'badge-actif' : 'badge-inactif'}">${cat.actif ? 'Active' : 'Inactive'}</span></td>
                        <td>
                            <c:if test="${u.role eq 'ADMINISTRATEUR'}">
                                <a class="btn btn-sm btn-ghost" href="${ctx}/categories?edit=${cat.idCategorie}">Modifier</a>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty categories}">
                    <tr><td colspan="4" class="empty">Aucune catégorie.</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </div>

    <div>
        <c:if test="${u.role eq 'ADMINISTRATEUR'}">
            <div class="card">
                <h2>${editMode ? 'Modifier la catégorie' : 'Nouvelle catégorie'}</h2>
                <form method="post" action="${ctx}/categories">
                    <input type="hidden" name="action" value="${editMode ? 'modifier' : 'creer'}">
                    <c:if test="${editMode}"><input type="hidden" name="idCategorie" value="${edition.idCategorie}"></c:if>
                    <div class="field" style="margin-bottom:12px;">
                        <label for="nom">Nom *</label>
                        <input type="text" id="nom" name="nom" required maxlength="100" value="<c:out value='${edition.nom}'/>">
                    </div>
                    <div class="field" style="margin-bottom:12px;">
                        <label for="description">Description</label>
                        <textarea id="description" name="description"><c:out value="${edition.description}"/></textarea>
                    </div>
                    <label class="checkline" style="margin-bottom:14px;">
                        <input type="checkbox" name="actif" value="true" ${empty edition or edition.actif ? 'checked' : ''}>
                        Catégorie active
                    </label>
                    <div class="actions" style="margin-top:0;">
                        <button class="btn btn-primary" type="submit">${editMode ? 'Enregistrer' : 'Créer'}</button>
                        <c:if test="${editMode}"><a class="btn btn-ghost" href="${ctx}/categories">Annuler</a></c:if>
                    </div>
                </form>
            </div>
        </c:if>

        <div class="card">
            <h2>Règle</h2>
            <p class="muted mb-0">Seul l'Administrateur crée ou modifie les catégories (O01).</p>
        </div>
    </div>
</div>

<%@ include file="../includes/footer.jspf" %>

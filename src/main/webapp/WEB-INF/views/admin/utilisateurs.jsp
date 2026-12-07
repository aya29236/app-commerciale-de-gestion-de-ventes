<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Utilisateurs"/>
<c:set var="activeMenu" value="utilisateurs"/>
<%@ include file="../includes/header.jspf" %>

<c:set var="editMode" value="${not empty edition}"/>

<div class="two-col">
    <div class="card">
        <div class="card-head"><h2>Comptes utilisateurs</h2></div>
        <form method="get" action="${ctx}/admin/utilisateurs" class="form-grid">
            <div class="field">
                <label for="q">Nom ou e-mail</label>
                <input type="text" id="q" name="q" value="<c:out value='${param.q}'/>">
            </div>
            <div class="field">
                <label for="role">Rôle</label>
                <select id="role" name="role">
                    <option value="">Tous</option>
                    <c:forEach var="r" items="${roles}">
                        <option value="${r}" ${param.role eq r ? 'selected' : ''}><c:out value="${r}"/></option>
                    </c:forEach>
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
                <thead><tr><th>Nom</th><th>E-mail</th><th>Rôle</th><th>Statut</th><th>Dernière connexion</th><th></th></tr></thead>
                <tbody>
                <c:forEach var="usr" items="${utilisateurs}">
                    <tr>
                        <td><strong><c:out value="${usr.nomComplet}"/></strong></td>
                        <td><c:out value="${usr.email}"/></td>
                        <td><span class="badge"><c:out value="${usr.role}"/></span></td>
                        <td><span class="badge ${usr.actif ? 'badge-actif' : 'badge-inactif'}">${usr.actif ? 'Actif' : 'Inactif'}</span></td>
                        <td><c:if test="${not empty usr.dernierLogin}"><fmt:formatDate value="${usr.dernierLogin}" pattern="dd/MM/yyyy HH:mm"/></c:if></td>
                        <td class="nowrap">
                            <a class="btn btn-sm btn-ghost" href="${ctx}/admin/utilisateurs?edit=${usr.idUtilisateur}">Modifier</a>
                            <form method="post" action="${ctx}/admin/utilisateurs" style="display:inline;">
                                <input type="hidden" name="action" value="reset-token">
                                <input type="hidden" name="emailCible" value="${usr.email}">
                                <button class="btn btn-sm btn-warn" type="submit">Jeton</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty utilisateurs}">
                    <tr><td colspan="6" class="empty">Aucun utilisateur.</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
        <c:url var="paginationUrl" value="/admin/utilisateurs">
            <c:param name="q" value="${param.q}"/>
            <c:param name="role" value="${param.role}"/>
            <c:param name="actif" value="${param.actif}"/>
        </c:url>
        <%@ include file="../includes/pagination.jspf" %>
    </div>

    <div>
        <div class="card">
            <h2>${editMode ? 'Modifier l\'utilisateur' : 'Nouvel utilisateur'}</h2>
            <form method="post" action="${ctx}/admin/utilisateurs">
                <input type="hidden" name="action" value="${editMode ? 'modifier' : 'creer'}">
                <c:if test="${editMode}"><input type="hidden" name="idUtilisateur" value="${edition.idUtilisateur}"></c:if>
                <div class="form-grid">
                    <div class="field">
                        <label for="nom">Nom *</label>
                        <input type="text" id="nom" name="nom" required maxlength="80" value="<c:out value='${edition.nom}'/>">
                    </div>
                    <div class="field">
                        <label for="prenom">Prénom *</label>
                        <input type="text" id="prenom" name="prenom" required maxlength="80" value="<c:out value='${edition.prenom}'/>">
                    </div>
                    <div class="field full">
                        <label for="email">Adresse e-mail *</label>
                        <input type="email" id="email" name="email" required maxlength="180" value="<c:out value='${edition.email}'/>">
                    </div>
                    <div class="field">
                        <label for="roleForm">Rôle * (unique)</label>
                        <select id="roleForm" name="role" required>
                            <c:forEach var="r" items="${roles}">
                                <option value="${r}" ${edition.role eq r ? 'selected' : ''}><c:out value="${r}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                    <c:if test="${not editMode}">
                        <div class="field">
                            <label for="motDePasse">Mot de passe initial *</label>
                            <input type="password" id="motDePasse" name="motDePasse" required minlength="8">
                        </div>
                    </c:if>
                </div>
                <label class="checkline" style="margin:12px 0;">
                    <input type="checkbox" name="actif" value="true" ${empty edition or edition.actif ? 'checked' : ''}>
                    Compte actif
                </label>
                <div class="actions" style="margin-top:0;">
                    <button class="btn btn-primary" type="submit">${editMode ? 'Enregistrer' : 'Créer le compte'}</button>
                    <c:if test="${editMode}"><a class="btn btn-ghost" href="${ctx}/admin/utilisateurs">Annuler</a></c:if>
                </div>
            </form>
        </div>

        <div class="card">
            <h2>Règles</h2>
            <p class="muted mb-0">
                Chaque utilisateur possède exactement un rôle parmi Administrateur, Commercial, Magasinier et Comptable (O01).
                Les mots de passe sont hachés ; la réinitialisation génère un jeton valable 30 minutes, tracé dans l'audit.
            </p>
        </div>
    </div>
</div>

<%@ include file="../includes/footer.jspf" %>

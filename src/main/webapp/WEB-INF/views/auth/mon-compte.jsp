<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Mon compte"/>
<c:set var="activeMenu" value="compte"/>
<%@ include file="../includes/header.jspf" %>

<div class="two-col">
    <div>
        <div class="card">
            <h2>Changer mon mot de passe</h2>
            <c:if test="${not empty succes}">
                <div class="flash flash-success"><c:out value="${succes}"/></div>
            </c:if>
            <c:if test="${not empty erreur}">
                <div class="flash flash-error"><c:out value="${erreur}"/></div>
            </c:if>
            <form method="post" action="${ctx}/mon-compte">
                <div class="form-grid">
                    <div class="field full">
                        <label for="ancienMotDePasse">Mot de passe actuel</label>
                        <input type="password" id="ancienMotDePasse" name="ancienMotDePasse" required>
                    </div>
                    <div class="field">
                        <label for="nouveauMotDePasse">Nouveau mot de passe</label>
                        <input type="password" id="nouveauMotDePasse" name="nouveauMotDePasse" required minlength="8">
                    </div>
                    <div class="field">
                        <label for="confirmationMotDePasse">Confirmation</label>
                        <input type="password" id="confirmationMotDePasse" name="confirmationMotDePasse" required minlength="8">
                    </div>
                </div>
                <div class="actions">
                    <button type="submit" class="btn btn-primary">Enregistrer le nouveau mot de passe</button>
                </div>
            </form>
        </div>
    </div>

    <div>
        <jsp:useBean id="utilisateurConnecte" class="com.isgt.app.commerciale.beans.Utilisateur" scope="session"/>
        <div class="card">
            <h2>Informations du compte</h2>
            <dl class="detail-list">
                <dt>Nom complet</dt><dd><c:out value="${u.nomComplet}"/></dd>
                <dt>E-mail</dt><dd><jsp:getProperty name="utilisateurConnecte" property="email"/></dd>
                <dt>Rôle</dt><dd><span class="badge"><jsp:getProperty name="utilisateurConnecte" property="role"/></span></dd>
                <dt>Statut</dt><dd>${u.actif ? 'Actif' : 'Inactif'}</dd>
                <dt>Dernière connexion</dt>
                <dd><fmt:formatDate value="${u.dernierLogin}" pattern="dd/MM/yyyy HH:mm"/></dd>
                <dt>Compte créé le</dt>
                <dd><fmt:formatDate value="${u.dateCreation}" pattern="dd/MM/yyyy HH:mm"/></dd>
            </dl>
        </div>
        <div class="card">
            <h3>Bonnes pratiques</h3>
            <p class="muted mb-0">
                Utilisez un mot de passe d'au moins 8 caractères, différent de votre mot de passe initial.
                Toute modification est enregistrée dans le journal d'audit.
            </p>
        </div>
    </div>
</div>

<%@ include file="../includes/footer.jspf" %>

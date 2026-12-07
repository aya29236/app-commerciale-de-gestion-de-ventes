<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Mot de passe oublié"/>
<%@ include file="../includes/auth-header.jspf" %>

<h1>Réinitialiser le mot de passe</h1>
<p class="muted">
    Saisissez votre adresse e-mail pour générer un jeton temporaire, puis utilisez ce jeton pour choisir un nouveau mot de passe.
</p>

<h2 style="margin-top:18px;">1. Demander un jeton</h2>
<form method="post" action="${ctx}/mot-de-passe-oublie">
    <input type="hidden" name="action" value="demander">
    <div class="field" style="margin-bottom:14px;">
        <label for="email">Adresse e-mail du compte</label>
        <input type="email" id="email" name="email" required placeholder="prenom.nom@entreprise.local">
    </div>
    <button type="submit" class="btn btn-primary" style="width:100%;">Générer un jeton</button>
</form>

<h2 style="margin-top:24px;">2. Utiliser le jeton</h2>
<form method="post" action="${ctx}/mot-de-passe-oublie">
    <input type="hidden" name="action" value="reinitialiser">
    <div class="field" style="margin-bottom:12px;">
        <label for="jeton">Jeton reçu (ou communiqué par l'Administrateur)</label>
        <input type="text" id="jeton" name="jeton" required>
    </div>
    <div class="field" style="margin-bottom:12px;">
        <label for="nouveauMotDePasse">Nouveau mot de passe</label>
        <input type="password" id="nouveauMotDePasse" name="nouveauMotDePasse" required minlength="8">
    </div>
    <div class="field" style="margin-bottom:16px;">
        <label for="confirmationMotDePasse">Confirmation</label>
        <input type="password" id="confirmationMotDePasse" name="confirmationMotDePasse" required minlength="8">
    </div>
    <button type="submit" class="btn btn-primary" style="width:100%;">Réinitialiser</button>
</form>

<div class="auth-links">
    <a href="${ctx}/connexion">Retour à la connexion</a>
</div>

<%@ include file="../includes/auth-footer.jspf" %>

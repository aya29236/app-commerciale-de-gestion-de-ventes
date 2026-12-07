<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Connexion"/>
<%@ include file="../includes/auth-header.jspf" %>

<h1>Connexion</h1>
<p class="muted">Accédez à votre espace selon votre rôle : Administrateur, Commercial, Magasinier ou Comptable.</p>

<form method="post" action="${ctx}/connexion" autocomplete="on">
    <div class="field" style="margin-bottom:14px;">
        <label for="email">Adresse e-mail</label>
        <input type="email" id="email" name="email" required
               value="<c:out value='${emailSaisi}'/>" placeholder="prenom.nom@entreprise.local">
    </div>
    <div class="field" style="margin-bottom:18px;">
        <label for="motDePasse">Mot de passe</label>
        <input type="password" id="motDePasse" name="motDePasse" required placeholder="••••••••">
    </div>
    <button type="submit" class="btn btn-primary" style="width:100%;">Se connecter</button>
</form>

<div class="auth-links">
    <a href="${ctx}/mot-de-passe-oublie">Mot de passe oublié ?</a>
</div>

<div class="auth-demo">
    <strong>Comptes de démonstration</strong> (créés automatiquement au premier démarrage)
    <table>
        <tr><th>Rôle</th><th>E-mail</th><th>Mot de passe</th></tr>
        <tr><td>Administrateur</td><td>admin@entreprise.local</td><td>Admin123!</td></tr>
        <tr><td>Commercial</td><td>commercial@entreprise.local</td><td>Comm123!</td></tr>
        <tr><td>Magasinier</td><td>magasinier@entreprise.local</td><td>Maga123!</td></tr>
        <tr><td>Comptable</td><td>comptable@entreprise.local</td><td>Comp123!</td></tr>
    </table>
</div>

<%@ include file="../includes/auth-footer.jspf" %>

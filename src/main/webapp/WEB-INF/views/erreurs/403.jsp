<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Accès refusé — Application Commerciale</title>
    <link rel="stylesheet" href="${ctx}/assets/css/app.css">
</head>
<body>
<div class="auth-wrap">
    <div class="auth-card">
        <h1>403 — Accès refusé</h1>
        <p>Votre rôle ne permet pas d'accéder à cette page. Le contrôle d'accès est appliqué côté serveur.</p>
        <div class="actions">
            <a class="btn btn-primary" href="${ctx}/tableau-de-bord">Retour au tableau de bord</a>
            <a class="btn btn-ghost" href="${ctx}/deconnexion">Se déconnecter</a>
        </div>
    </div>
</div>
</body>
</html>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Journal d'audit"/>
<c:set var="activeMenu" value="audit"/>
<%@ include file="../includes/header.jspf" %>

<c:if test="${financierSeulement}">
    <div class="alert alert-info">
        En tant que Comptable, vous visualisez uniquement les événements à portée financière (D026).
    </div>
</c:if>

<div class="card">
    <div class="card-head"><h2>Rechercher dans le journal</h2></div>
    <form method="get" action="${ctx}/audit" class="form-grid">
        <div class="field">
            <label for="q">Action, référence ou acteur</label>
            <input type="text" id="q" name="q" value="<c:out value='${param.q}'/>">
        </div>
        <div class="field">
            <label for="typeObjet">Type d'objet</label>
            <select id="typeObjet" name="typeObjet">
                <option value="">Tous</option>
                <option value="COMMANDE" ${param.typeObjet eq 'COMMANDE' ? 'selected' : ''}>Commande</option>
                <option value="BON_LIVRAISON" ${param.typeObjet eq 'BON_LIVRAISON' ? 'selected' : ''}>Bon de livraison</option>
                <option value="FACTURE_CLIENT" ${param.typeObjet eq 'FACTURE_CLIENT' ? 'selected' : ''}>Facture client</option>
                <option value="PAIEMENT_CLIENT" ${param.typeObjet eq 'PAIEMENT_CLIENT' ? 'selected' : ''}>Paiement client</option>
                <option value="AFFECTATION_PAIEMENT" ${param.typeObjet eq 'AFFECTATION_PAIEMENT' ? 'selected' : ''}>Affectation paiement</option>
                <option value="AVOIR_CLIENT" ${param.typeObjet eq 'AVOIR_CLIENT' ? 'selected' : ''}>Avoir client</option>
                <option value="REMBOURSEMENT" ${param.typeObjet eq 'REMBOURSEMENT' ? 'selected' : ''}>Remboursement</option>
                <option value="BON_RETOUR" ${param.typeObjet eq 'BON_RETOUR' ? 'selected' : ''}>Retour client</option>
                <option value="CORRECTION_STOCK" ${param.typeObjet eq 'CORRECTION_STOCK' ? 'selected' : ''}>Correction stock / quarantaine</option>
                <option value="COMMANDE_ACHAT" ${param.typeObjet eq 'COMMANDE_ACHAT' ? 'selected' : ''}>Commande d'achat</option>
                <option value="BON_RECEPTION" ${param.typeObjet eq 'BON_RECEPTION' ? 'selected' : ''}>Réception fournisseur</option>
                <option value="FACTURE_FOURNISSEUR" ${param.typeObjet eq 'FACTURE_FOURNISSEUR' ? 'selected' : ''}>Facture fournisseur</option>
                <option value="CLIENT" ${param.typeObjet eq 'CLIENT' ? 'selected' : ''}>Client</option>
                <option value="PRODUIT" ${param.typeObjet eq 'PRODUIT' ? 'selected' : ''}>Produit</option>
                <option value="COUPON" ${param.typeObjet eq 'COUPON' ? 'selected' : ''}>Coupon</option>
                <option value="EXCEPTION_CREDIT" ${param.typeObjet eq 'EXCEPTION_CREDIT' ? 'selected' : ''}>Exception crédit</option>
                <option value="UTILISATEUR" ${param.typeObjet eq 'UTILISATEUR' ? 'selected' : ''}>Utilisateur</option>
                <option value="AUTHENTIFICATION" ${param.typeObjet eq 'AUTHENTIFICATION' ? 'selected' : ''}>Authentification</option>
            </select>
        </div>
        <div class="field">
            <label for="dateDebut">Du</label>
            <input type="date" id="dateDebut" name="dateDebut" value="${param.dateDebut}">
        </div>
        <div class="field">
            <label for="dateFin">Au</label>
            <input type="date" id="dateFin" name="dateFin" value="${param.dateFin}">
        </div>
        <div class="field" style="justify-content:flex-end;">
            <button class="btn btn-primary" type="submit">Filtrer</button>
        </div>
    </form>
</div>

<div class="card">
    <div class="table-wrap">
        <table>
            <thead><tr><th>Date</th><th>Acteur</th><th>Rôle</th><th>Action</th><th>Objet</th><th>Détails</th><th>IP</th></tr></thead>
            <tbody>
            <c:forEach var="e" items="${evenements}">
                <tr>
                    <td class="nowrap"><fmt:formatDate value="${e.dateEvenement}" pattern="dd/MM/yyyy HH:mm:ss"/></td>
                    <td><c:out value="${e.acteurEmail}"/></td>
                    <td><span class="badge"><c:out value="${e.acteurRole}"/></span></td>
                    <td><strong><c:out value="${e.action}"/></strong></td>
                    <td>
                        <c:out value="${e.typeObjet}"/>
                        <c:if test="${not empty e.referenceObjet}"><br><small><c:out value="${e.referenceObjet}"/></small></c:if>
                    </td>
                    <td><small><c:out value="${e.details}"/></small></td>
                    <td><small><c:out value="${e.adresseIp}"/></small></td>
                </tr>
            </c:forEach>
            <c:if test="${empty evenements}">
                <tr><td colspan="7" class="empty">Aucun événement pour ces critères.</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
    <c:url var="paginationUrl" value="/audit">
        <c:param name="q" value="${param.q}"/>
        <c:param name="typeObjet" value="${param.typeObjet}"/>
        <c:param name="dateDebut" value="${param.dateDebut}"/>
        <c:param name="dateFin" value="${param.dateFin}"/>
    </c:url>
    <%@ include file="../includes/pagination.jspf" %>
</div>

<%@ include file="../includes/footer.jspf" %>

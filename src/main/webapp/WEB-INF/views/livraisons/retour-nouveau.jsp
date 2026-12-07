<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Nouveau retour"/>
<c:set var="activeMenu" value="retours"/>
<%@ include file="../includes/header.jspf" %>

<div class="card">
    <h2>BL <c:out value="${bl.numero}"/> — <c:out value="${bl.clientNom}"/></h2>
    <p class="muted mb-0">Sélectionnez les quantités retournées et leur classification. Le retour sera inspecté avant validation.</p>
</div>

<form method="post" action="${ctx}/retours">
    <input type="hidden" name="action" value="creer">
    <input type="hidden" name="idBl" value="${bl.idBl}">

    <div class="card">
        <div class="form-grid">
            <div class="field">
                <label for="dateRetour">Date du retour</label>
                <input type="date" id="dateRetour" name="dateRetour">
            </div>
            <div class="field">
                <label for="motif">Motif du retour *</label>
                <input type="text" id="motif" name="motif" required maxlength="255">
            </div>
        </div>
    </div>

    <div class="card">
        <h2>Lignes retournées</h2>
        <div class="table-wrap">
            <table>
                <thead><tr><th>Produit</th><th class="num">Livré</th><th style="width:150px;">Quantité retournée</th><th style="width:220px;">Classification</th></tr></thead>
                <tbody>
                <c:forEach var="l" items="${bl.lignes}">
                    <tr>
                        <td>
                            <strong><c:out value="${l.produitReference}"/></strong><br>
                            <small><c:out value="${l.produitDesignation}"/></small>
                            <input type="hidden" name="idLigneBl" value="${l.idLigneBl}">
                        </td>
                        <td class="num">${l.quantiteLivree}</td>
                        <td><input type="number" name="quantiteRetournee" min="0" max="${l.quantiteLivree}" value="0"></td>
                        <td>
                            <select name="classification">
                                <option value="BON_ETAT">Bon état (réintégré au stock)</option>
                                <option value="ENDOMMAGE">Endommagé (hors stock)</option>
                                <option value="QUARANTAINE">Quarantaine</option>
                            </select>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
        <p class="muted mt-16 mb-0">
            Les produits en bon état réintègrent le stock disponible après validation ; les produits endommagés
            ou en quarantaine n'entrent pas dans le stock vendable (W03/W04, O11).
        </p>
    </div>

    <div class="actions">
        <button class="btn btn-primary" type="submit">Créer le brouillon de retour</button>
        <a class="btn btn-ghost" href="${ctx}/retours">Annuler</a>
    </div>
</form>

<script>
    (function () {
        var d = document.getElementById('dateRetour');
        if (d && !d.value) { d.value = new Date().toISOString().slice(0, 10); }
    })();
</script>

<%@ include file="../includes/footer.jspf" %>

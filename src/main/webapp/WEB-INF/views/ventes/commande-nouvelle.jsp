<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="editMode" value="${not empty edition}"/>
<c:set var="pageTitle" value="${editMode ? 'Modifier la commande' : 'Nouvelle commande'}"/>
<c:set var="activeMenu" value="commandes"/>
<%@ include file="../includes/header.jspf" %>

<form method="post" action="${ctx}/commandes">
    <input type="hidden" name="action" value="${editMode ? 'modifier' : 'creer'}">
    <c:if test="${editMode}"><input type="hidden" name="idCommande" value="${edition.idCommande}"></c:if>

    <div class="card">
        <h2>${editMode ? 'Modifier la commande ' : 'Informations générales'}${editMode ? edition.numero : ''}</h2>
        <div class="form-grid">
            <div class="field">
                <label for="idClient">Client <span class="muted">*</span></label>
                <select id="idClient" name="idClient" required>
                    <option value="">— Sélectionner —</option>
                    <c:forEach var="cl" items="${clients}">
                        <option value="${cl.idClient}" ${editMode and edition.idClient eq cl.idClient ? 'selected' : ''}>
                            <c:out value="${cl.raisonSociale}"/> (<c:out value="${cl.typeClient}"/>)
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="field">
                <label for="dateCommande">Date de la commande</label>
                <input type="date" id="dateCommande" name="dateCommande" value="${editMode ? edition.dateCommande : now}">
            </div>
            <div class="field">
                <label for="fraisLivraisonHt">Frais de livraison HT</label>
                <input type="number" step="0.001" min="0" id="fraisLivraisonHt" name="fraisLivraisonHt" value="${editMode ? edition.fraisLivraisonHt : 0}">
            </div>
            <div class="field">
                <label for="idTauxTvaLivraison">TVA sur frais de livraison</label>
                <select id="idTauxTvaLivraison" name="idTauxTvaLivraison">
                    <option value="0">Aucune / 0 %</option>
                    <c:forEach var="t" items="${tauxTvaListe}">
                        <option value="${t.idTva}" ${editMode and edition.idTauxTvaLivraison eq t.idTva ? 'selected' : ''}><c:out value="${t.code}"/> — <c:out value="${t.libelle}"/></option>
                    </c:forEach>
                </select>
            </div>
        </div>
    </div>

    <div class="card">
        <div class="card-head">
            <h2>Lignes de commande</h2>
            <button type="button" class="btn btn-sm btn-ghost" onclick="ajouterLigne()">+ Ajouter une ligne</button>
        </div>
        <div class="table-wrap">
            <table>
                <thead><tr><th style="width:60%;">Produit</th><th style="width:20%;">Quantité</th><th></th></tr></thead>
                <tbody id="lignesBody">
                <c:choose>
                    <c:when test="${editMode and not empty edition.lignes}">
                        <c:forEach var="lc" items="${edition.lignes}">
                            <tr>
                                <td>
                                    <select name="idProduit" required>
                                        <option value="">— Sélectionner un produit —</option>
                                        <c:forEach var="p" items="${produits}">
                                            <option value="${p.idProduit}" ${lc.idProduit eq p.idProduit ? 'selected' : ''}>
                                                <c:out value="${p.reference}"/> — <c:out value="${p.designation}"/>
                                                (prix <fmt:formatNumber value="${p.prixVente}" minFractionDigits="3" maxFractionDigits="3"/> HT,
                                                stock dispo ${p.stockDisponible})
                                            </option>
                                        </c:forEach>
                                    </select>
                                </td>
                                <td><input type="number" name="quantite" min="1" step="1" value="${lc.quantiteCommandee}" required></td>
                                <td><button type="button" class="btn btn-sm btn-danger" onclick="this.closest('tr').remove()">Retirer</button></td>
                            </tr>
                        </c:forEach>
                    </c:when>
                    <c:otherwise>
                        <tr>
                            <td>
                                <select name="idProduit" required>
                                    <option value="">— Sélectionner un produit —</option>
                                    <c:forEach var="p" items="${produits}">
                                        <option value="${p.idProduit}">
                                            <c:out value="${p.reference}"/> — <c:out value="${p.designation}"/>
                                            (prix <fmt:formatNumber value="${p.prixVente}" minFractionDigits="3" maxFractionDigits="3"/> HT,
                                            stock dispo ${p.stockDisponible})
                                        </option>
                                    </c:forEach>
                                </select>
                            </td>
                            <td><input type="number" name="quantite" min="1" step="1" value="1" required></td>
                            <td><button type="button" class="btn btn-sm btn-danger" onclick="this.closest('tr').remove()">Retirer</button></td>
                        </tr>
                    </c:otherwise>
                </c:choose>
                </tbody>
            </table>
        </div>
        <p class="muted mt-16 mb-0">
            Les prix unitaires, remises et montants sont calculés côté serveur à partir de la fiche produit
            (le prix historique est figé au moment de la commande).
        </p>
    </div>

    <div class="card">
        <h2>Coupons</h2>
        <c:choose>
            <c:when test="${empty coupons}">
                <p class="muted mb-0">Aucun coupon actif n'est disponible.</p>
            </c:when>
            <c:otherwise>
                <p class="muted">Les coupons sont combinables. Ils s'appliquent dans l'ordre de création sur le sous-total HT restant (règle O09).</p>
                <div class="grid grid-2">
                    <c:forEach var="cp" items="${coupons}">
                        <c:set var="cpSelected" value="false"/>
                        <c:if test="${editMode}">
                            <c:forEach var="selId" items="${edition.idCoupons}">
                                <c:if test="${selId eq cp.idCoupon}"><c:set var="cpSelected" value="true"/></c:if>
                            </c:forEach>
                        </c:if>
                        <label class="checkline" style="border:1px solid var(--line);border-radius:8px;padding:10px;">
                            <input type="checkbox" name="idCoupon" value="${cp.idCoupon}" ${cpSelected ? 'checked' : ''}>
                            <span>
                                <strong><c:out value="${cp.code}"/></strong> — <c:out value="${cp.libelle}"/><br>
                                <small class="muted">
                                    <c:choose>
                                        <c:when test="${cp.typeRemise eq 'POURCENTAGE'}">${cp.valeur} %</c:when>
                                        <c:otherwise><fmt:formatNumber value="${cp.valeur}" minFractionDigits="3" maxFractionDigits="3"/> HT</c:otherwise>
                                    </c:choose>
                                    · type <c:out value="${cp.typeCoupon}"/>
                                </small>
                            </span>
                        </label>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </div>

    <div class="actions">
        <button type="submit" class="btn btn-primary">Enregistrer la commande</button>
        <a class="btn btn-ghost" href="${ctx}/commandes">Annuler</a>
    </div>
</form>

<script>
    function ajouterLigne() {
        var body = document.getElementById('lignesBody');
        var row = body.rows[0].cloneNode(true);
        row.querySelector('select').value = '';
        row.querySelector('input[name="quantite"]').value = 1;
        body.appendChild(row);
    }
    // Date du jour par défaut si le champ est vide.
    (function () {
        var d = document.getElementById('dateCommande');
        if (d && !d.value) {
            d.value = new Date().toISOString().slice(0, 10);
        }
    })();
</script>

<%@ include file="../includes/footer.jspf" %>

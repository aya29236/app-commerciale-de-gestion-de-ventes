<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Produits"/>
<c:set var="activeMenu" value="produits"/>
<%@ include file="../includes/header.jspf" %>

<c:set var="editMode" value="${not empty edition}"/>

<div class="two-col">
    <div>
        <div class="card">
            <div class="card-head"><h2>Catalogue</h2></div>
            <form method="get" action="${ctx}/produits" class="form-grid">
                <div class="field">
                    <label for="q">Référence ou désignation</label>
                    <input type="text" id="q" name="q" value="<c:out value='${param.q}'/>">
                </div>
                <div class="field">
                    <label for="idCategorie">Catégorie</label>
                    <select id="idCategorie" name="idCategorie">
                        <option value="">Toutes</option>
                        <c:forEach var="cat" items="${categories}">
                            <option value="${cat.idCategorie}" ${param.idCategorie eq cat.idCategorie ? 'selected' : ''}><c:out value="${cat.nom}"/></option>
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
                <div class="field">
                    <label for="alerte">Alerte de stock</label>
                    <select id="alerte" name="alerte">
                        <option value="">Tous</option>
                        <option value="1" ${param.alerte eq '1' ? 'selected' : ''}>Sous le seuil uniquement</option>
                    </select>
                </div>
                <div class="field" style="justify-content:flex-end;">
                    <button class="btn btn-primary" type="submit">Filtrer</button>
                </div>
            </form>

            <div class="table-wrap mt-16">
                <table>
                    <thead>
                    <tr><th>Référence</th><th>Désignation</th><th>Catégorie</th><th class="num">Prix vente</th>
                        <th class="num">Stock</th><th class="num">Réservé</th><th class="num">Dispo</th><th class="num">Quarantaine</th><th>Statut</th><th></th></tr>
                    </thead>
                    <tbody>
                    <c:forEach var="p" items="${produits}">
                        <tr class="${p.alerteStockFaible ? 'row-alert' : ''}">
                            <td><a href="${ctx}/produits?id=${p.idProduit}"><strong><c:out value="${p.reference}"/></strong></a></td>
                            <td><c:out value="${p.designation}"/></td>
                            <td><c:out value="${p.categorieNom}"/></td>
                            <td class="num money"><fmt:formatNumber value="${p.prixVente}" minFractionDigits="3" maxFractionDigits="3"/></td>
                            <td class="num">${p.stockPhysique}</td>
                            <td class="num">${p.stockReserve}</td>
                            <td class="num"><strong>${p.stockDisponible}</strong></td>
                            <td class="num">${p.stockQuarantaine}</td>
                            <td>
                                <span class="badge ${p.actif ? 'badge-actif' : 'badge-inactif'}">${p.actif ? 'Actif' : 'Inactif'}</span>
                                <c:if test="${p.alerteStockFaible}"><span class="badge badge-haute">Alerte</span></c:if>
                            </td>
                            <td class="nowrap">
                                <a class="btn btn-sm btn-ghost" href="${ctx}/produits?id=${p.idProduit}">Détail</a>
                                <c:if test="${u.role eq 'ADMINISTRATEUR'}">
                                    <a class="btn btn-sm btn-ghost" href="${ctx}/produits?edit=${p.idProduit}">Modifier</a>
                                </c:if>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty produits}">
                        <tr><td colspan="10" class="empty">Aucun produit trouvé.</td></tr>
                    </c:if>
                    </tbody>
                </table>
            </div>
            <c:url var="paginationUrl" value="/produits">
                <c:param name="q" value="${param.q}"/>
                <c:param name="idCategorie" value="${param.idCategorie}"/>
                <c:param name="actif" value="${param.actif}"/>
                <c:param name="alerte" value="${param.alerte}"/>
            </c:url>
            <%@ include file="../includes/pagination.jspf" %>
        </div>
    </div>

    <div>
        <c:if test="${u.role eq 'ADMINISTRATEUR'}">
            <div class="card">
                <h2>${editMode ? 'Modifier le produit' : 'Nouveau produit'}</h2>
                <form method="post" action="${ctx}/produits">
                    <input type="hidden" name="action" value="${editMode ? 'modifier' : 'creer'}">
                    <c:if test="${editMode}"><input type="hidden" name="idProduit" value="${edition.idProduit}"></c:if>
                    <div class="field" style="margin-bottom:10px;">
                        <label for="reference">Référence *</label>
                        <input type="text" id="reference" name="reference" required maxlength="60" value="<c:out value='${edition.reference}'/>">
                    </div>
                    <div class="field" style="margin-bottom:10px;">
                        <label for="designation">Désignation *</label>
                        <input type="text" id="designation" name="designation" required maxlength="180" value="<c:out value='${edition.designation}'/>">
                    </div>
                    <div class="field" style="margin-bottom:10px;">
                        <label for="idCategorieForm">Catégorie *</label>
                        <select id="idCategorieForm" name="idCategorie" required>
                            <option value="">— Sélectionner —</option>
                            <c:forEach var="cat" items="${categories}">
                                <option value="${cat.idCategorie}" ${edition.idCategorie eq cat.idCategorie ? 'selected' : ''}><c:out value="${cat.nom}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="field" style="margin-bottom:10px;">
                        <label for="description">Description</label>
                        <textarea id="description" name="description"><c:out value="${edition.description}"/></textarea>
                    </div>
                    <div class="grid grid-2">
                        <div class="field">
                            <label for="prixAchat">Prix d'achat HT *</label>
                            <input type="number" step="0.001" min="0" id="prixAchat" name="prixAchat" required value="${edition.prixAchat}">
                        </div>
                        <div class="field">
                            <label for="prixVente">Prix de vente HT *</label>
                            <input type="number" step="0.001" min="0" id="prixVente" name="prixVente" required value="${edition.prixVente}">
                        </div>
                    </div>
                    <div class="field" style="margin:10px 0;">
                        <label for="uniteMesure">Unité de mesure</label>
                        <input type="text" id="uniteMesure" name="uniteMesure" maxlength="30" value="${empty edition ? 'Unité' : edition.uniteMesure}">
                    </div>
                    <div class="field" style="margin-bottom:10px;">
                        <label for="idTauxTva">Taux de TVA *</label>
                        <select id="idTauxTva" name="idTauxTva" required>
                            <option value="">— Sélectionner —</option>
                            <c:forEach var="t" items="${tauxTvaListe}">
                                <option value="${t.idTva}" ${edition.idTauxTva eq t.idTva ? 'selected' : ''}><c:out value="${t.code}"/> — <c:out value="${t.libelle}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                    <c:choose>
                        <c:when test="${editMode}">
                            <p class="muted">Stock actuel : <strong>${edition.stockPhysique}</strong> (modifiable uniquement via les mouvements de stock).</p>
                        </c:when>
                        <c:otherwise>
                            <div class="field" style="margin-bottom:10px;">
                                <label for="stockInitial">Stock initial</label>
                                <input type="number" min="0" id="stockInitial" name="stockInitial" value="0">
                            </div>
                        </c:otherwise>
                    </c:choose>
                    <div class="field" style="margin-bottom:10px;">
                        <label for="stockMinimum">Seuil minimum d'alerte</label>
                        <input type="number" min="0" id="stockMinimum" name="stockMinimum" value="${empty edition ? '0' : edition.stockMinimum}">
                    </div>
                    <label class="checkline" style="margin-bottom:14px;">
                        <input type="checkbox" name="actif" value="true" ${empty edition or edition.actif ? 'checked' : ''}>
                        Produit actif
                    </label>
                    <div class="actions" style="margin-top:0;">
                        <button class="btn btn-primary" type="submit">${editMode ? 'Enregistrer' : 'Créer le produit'}</button>
                        <c:if test="${editMode}"><a class="btn btn-ghost" href="${ctx}/produits">Annuler</a></c:if>
                    </div>
                </form>
            </div>
        </c:if>

        <div class="card">
            <h2>Règles</h2>
            <p class="muted mb-0">
                Seul l'Administrateur gère le catalogue, les prix et la TVA (O01). Les autres rôles consultent.
                Chaque changement de prix est historisé ; les documents passés conservent leurs prix d'origine.
            </p>
        </div>
    </div>
</div>

<%@ include file="../includes/footer.jspf" %>

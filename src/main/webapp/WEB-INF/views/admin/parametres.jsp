<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Paramètres TVA et paiement"/>
<c:set var="activeMenu" value="parametres"/>
<%@ include file="../includes/header.jspf" %>

<div class="two-col">
    <div>
        <div class="card">
            <h2>Taux de TVA</h2>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>Code</th><th>Libellé</th><th class="num">Taux</th><th>Actif</th><th></th></tr></thead>
                    <tbody>
                    <c:forEach var="t" items="${tauxTvaListe}">
                        <tr>
                            <td><strong><c:out value="${t.code}"/></strong></td>
                            <td><c:out value="${t.libelle}"/></td>
                            <td class="num">${t.taux} %</td>
                            <td><span class="badge ${t.actif ? 'badge-actif' : 'badge-inactif'}">${t.actif ? 'Actif' : 'Inactif'}</span></td>
                            <td>
                                <form method="post" action="${ctx}/admin/parametres" class="form-grid" style="grid-template-columns:1fr 100px 90px;">
                                    <input type="hidden" name="action" value="modifier-tva">
                                    <input type="hidden" name="idTva" value="${t.idTva}">
                                    <input type="text" name="libelle" value="<c:out value='${t.libelle}'/>" required>
                                    <input type="number" step="0.001" min="0" name="taux" value="${t.taux}" required>
                                    <label class="checkline"><input type="checkbox" name="actif" value="true" ${t.actif ? 'checked' : ''}> Actif</label>
                                    <button class="btn btn-sm btn-primary" type="submit" style="grid-column:1/-1;">Enregistrer</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty tauxTvaListe}">
                        <tr><td colspan="5" class="empty">Aucun taux de TVA.</td></tr>
                    </c:if>
                    </tbody>
                </table>
            </div>
        </div>

        <div class="card">
            <h2>Nouveau taux de TVA</h2>
            <form method="post" action="${ctx}/admin/parametres" class="form-grid">
                <input type="hidden" name="action" value="creer-tva">
                <div class="field">
                    <label for="codeTva">Code *</label>
                    <input type="text" id="codeTva" name="code" required maxlength="20" placeholder="TVA19">
                </div>
                <div class="field">
                    <label for="libelleTva">Libellé *</label>
                    <input type="text" id="libelleTva" name="libelle" required maxlength="80" placeholder="TVA 19 %">
                </div>
                <div class="field">
                    <label for="tauxTva">Taux (%) *</label>
                    <input type="number" step="0.001" min="0" id="tauxTva" name="taux" required>
                </div>
                <div class="field" style="justify-content:flex-end;">
                    <button class="btn btn-primary" type="submit">Ajouter</button>
                </div>
            </form>
        </div>

        <div class="card">
            <h2>Historique des taux</h2>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>Code</th><th class="num">Ancien</th><th class="num">Nouveau</th><th>Date d'effet</th><th>Acteur</th></tr></thead>
                    <tbody>
                    <c:forEach var="h" items="${historiqueTva}">
                        <tr>
                            <td><c:out value="${h.codeTva}"/></td>
                            <td class="num">${h.ancienTaux} %</td>
                            <td class="num"><strong>${h.nouveauTaux} %</strong></td>
                            <td><fmt:formatDate value="${h.dateEffet}" pattern="dd/MM/yyyy HH:mm"/></td>
                            <td><small><c:out value="${h.acteurEmail}"/></small></td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty historiqueTva}">
                        <tr><td colspan="5" class="empty">Aucun historique.</td></tr>
                    </c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <div>
        <div class="card">
            <h2>Moyens de paiement</h2>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>Code</th><th>Libellé</th><th>Statut</th><th></th></tr></thead>
                    <tbody>
                    <c:forEach var="m" items="${moyensPaiement}">
                        <tr>
                            <td><strong><c:out value="${m.code}"/></strong></td>
                            <td><c:out value="${m.libelle}"/></td>
                            <td><span class="badge ${m.actif ? 'badge-actif' : 'badge-inactif'}">${m.actif ? 'Actif' : 'Inactif'}</span></td>
                            <td>
                                <form method="post" action="${ctx}/admin/parametres">
                                    <input type="hidden" name="action" value="toggle-moyen">
                                    <input type="hidden" name="idMoyen" value="${m.idMoyen}">
                                    <button class="btn btn-sm ${m.actif ? 'btn-danger' : 'btn-ok'}" type="submit">${m.actif ? 'Désactiver' : 'Activer'}</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty moyensPaiement}">
                        <tr><td colspan="4" class="empty">Aucun moyen de paiement.</td></tr>
                    </c:if>
                    </tbody>
                </table>
            </div>

            <h3 class="section-title">Ajouter un moyen</h3>
            <form method="post" action="${ctx}/admin/parametres">
                <input type="hidden" name="action" value="creer-moyen">
                <div class="field" style="margin-bottom:10px;">
                    <label for="codeMoyen">Code *</label>
                    <input type="text" id="codeMoyen" name="code" required maxlength="30" placeholder="VIREMENT">
                </div>
                <div class="field" style="margin-bottom:12px;">
                    <label for="libelleMoyen">Libellé *</label>
                    <input type="text" id="libelleMoyen" name="libelle" required maxlength="80" placeholder="Virement bancaire">
                </div>
                <button class="btn btn-primary" type="submit">Ajouter le moyen</button>
            </form>
        </div>

        <div class="card">
            <h2>Traçabilité</h2>
            <p class="muted mb-0">
                Toute modification de taux est historisée et s'applique aux nouveaux documents uniquement :
                les factures et BL déjà émis conservent le taux d'origine (O01, D012).
            </p>
        </div>
    </div>
</div>

<%@ include file="../includes/footer.jspf" %>

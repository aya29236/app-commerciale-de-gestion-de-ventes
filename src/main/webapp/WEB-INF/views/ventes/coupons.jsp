<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Coupons"/>
<c:set var="activeMenu" value="coupons"/>
<%@ include file="../includes/header.jspf" %>

<div class="two-col">
    <div>
        <div class="card">
            <div class="card-head">
                <h2>Liste des coupons</h2>
                <form method="get" action="${ctx}/coupons" class="inline">
                    <select name="statut" onchange="this.form.submit()">
                        <option value="">Tous les statuts</option>
                        <option value="EN_ATTENTE_APPROBATION" ${param.statut eq 'EN_ATTENTE_APPROBATION' ? 'selected' : ''}>En attente d'approbation</option>
                        <option value="APPROUVE" ${param.statut eq 'APPROUVE' ? 'selected' : ''}>Approuvé</option>
                        <option value="ACTIF" ${param.statut eq 'ACTIF' ? 'selected' : ''}>Actif</option>
                        <option value="INACTIF" ${param.statut eq 'INACTIF' ? 'selected' : ''}>Inactif</option>
                        <option value="REJETE" ${param.statut eq 'REJETE' ? 'selected' : ''}>Rejeté</option>
                        <option value="EXPIRE" ${param.statut eq 'EXPIRE' ? 'selected' : ''}>Expiré</option>
                    </select>
                </form>
            </div>
            <div class="table-wrap">
                <table>
                    <thead>
                    <tr><th>Code</th><th>Libellé</th><th>Remise</th><th class="num">Limite</th><th class="num">Utilisé</th><th>Expiration</th><th>Statut</th><th>Créateur</th><th></th></tr>
                    </thead>
                    <tbody>
                    <c:forEach var="cp" items="${coupons}">
                        <tr>
                            <td><strong><c:out value="${cp.code}"/></strong></td>
                            <td><c:out value="${cp.libelle}"/></td>
                            <td>
                                <c:choose>
                                    <c:when test="${cp.typeRemise eq 'POURCENTAGE'}">${cp.valeur} %</c:when>
                                    <c:otherwise><fmt:formatNumber value="${cp.valeur}" minFractionDigits="3" maxFractionDigits="3"/> HT</c:otherwise>
                                </c:choose>
                                <br><small class="muted"><c:out value="${cp.typeCoupon}"/></small>
                            </td>
                            <td class="num">${empty cp.limiteGlobale ? '—' : cp.limiteGlobale}</td>
                            <td class="num">${cp.utilisationsActuelles}</td>
                            <td><c:if test="${not empty cp.dateExpiration}"><fmt:formatDate value="${cp.dateExpiration}" pattern="dd/MM/yyyy"/></c:if></td>
                            <td><span class="badge badge-${fn:toLowerCase(cp.statut)}"><c:out value="${cp.statut}"/></span></td>
                            <td><small><c:out value="${cp.createurEmail}"/></small></td>
                            <td>
                                <c:if test="${(u.role eq 'COMPTABLE' or u.role eq 'ADMINISTRATEUR') and cp.statut ne 'EXPIRE'}">
                                    <form method="post" action="${ctx}/coupons">
                                        <input type="hidden" name="action" value="statut">
                                        <input type="hidden" name="idCoupon" value="${cp.idCoupon}">
                                        <select name="nouveauStatut" style="margin-bottom:6px;">
                                            <option value="APPROUVE">Approuver</option>
                                            <option value="ACTIF">Activer</option>
                                            <option value="INACTIF">Désactiver</option>
                                            <option value="REJETE">Rejeter</option>
                                        </select>
                                        <input type="text" name="motif" placeholder="Motif (optionnel)" style="margin-bottom:6px;">
                                        <button class="btn btn-sm btn-primary" type="submit">Appliquer</button>
                                    </form>
                                </c:if>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty coupons}">
                        <tr><td colspan="9" class="empty">Aucun coupon enregistré.</td></tr>
                    </c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <div>
        <c:if test="${u.role eq 'COMMERCIAL'}">
            <div class="card">
                <h2>Proposer un coupon</h2>
                <form method="post" action="${ctx}/coupons">
                    <input type="hidden" name="action" value="proposer">
                    <div class="field" style="margin-bottom:12px;">
                        <label for="code">Code</label>
                        <input type="text" id="code" name="code" required maxlength="40" placeholder="EX: RENTREE2026">
                    </div>
                    <div class="field" style="margin-bottom:12px;">
                        <label for="libelle">Libellé</label>
                        <input type="text" id="libelle" name="libelle" required maxlength="150">
                    </div>
                    <div class="field" style="margin-bottom:12px;">
                        <label for="typeCoupon">Type</label>
                        <select id="typeCoupon" name="typeCoupon" required>
                            <option value="ORDINAIRE">Ordinaire</option>
                            <option value="SPECIAL">Spécial</option>
                        </select>
                    </div>
                    <div class="field" style="margin-bottom:12px;">
                        <label for="typeRemise">Type de remise</label>
                        <select id="typeRemise" name="typeRemise" required>
                            <option value="POURCENTAGE">Pourcentage</option>
                            <option value="MONTANT_FIXE">Montant fixe HT</option>
                        </select>
                    </div>
                    <div class="field" style="margin-bottom:12px;">
                        <label for="valeur">Valeur</label>
                        <input type="number" step="0.001" min="0.001" id="valeur" name="valeur" required>
                    </div>
                    <div class="field" style="margin-bottom:12px;">
                        <label for="limiteGlobale">Limite globale d'utilisations</label>
                        <input type="number" min="0" id="limiteGlobale" name="limiteGlobale" placeholder="Illimitée si vide">
                    </div>
                    <div class="field" style="margin-bottom:12px;">
                        <label for="dateExpiration">Date d'expiration</label>
                        <input type="date" id="dateExpiration" name="dateExpiration">
                    </div>
                    <div class="field" style="margin-bottom:12px;">
                        <label for="motif">Motif / justification</label>
                        <textarea id="motif" name="motif"></textarea>
                    </div>
                    <button class="btn btn-primary" type="submit">Soumettre à l'approbation</button>
                </form>
            </div>
        </c:if>

        <div class="card">
            <h2>Règles de gestion</h2>
            <p class="muted mb-0">
                Un coupon est proposé par le Commercial, approuvé par le Comptable, puis activé.
                Les coupons sont combinables : application séquentielle sur le sous-total HT restant,
                dans l'ordre de création (règle O09).
            </p>
        </div>
    </div>
</div>

<%@ include file="../includes/footer.jspf" %>

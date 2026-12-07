<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Paiements clients"/>
<c:set var="activeMenu" value="paiements"/>
<%@ include file="../includes/header.jspf" %>

<div class="card">
    <div class="card-head"><h2>Rechercher des règlements</h2></div>
    <form method="get" action="${ctx}/paiements" class="form-grid">
        <div class="field">
            <label for="idClient">Client</label>
            <select id="idClient" name="idClient">
                <option value="">Tous les clients</option>
                <c:forEach var="cl" items="${clients}">
                    <option value="${cl.idClient}" ${param.idClient eq cl.idClient ? 'selected' : ''}><c:out value="${cl.raisonSociale}"/></option>
                </c:forEach>
            </select>
        </div>
        <div class="field">
            <label for="statutAffectation">Affectation</label>
            <select id="statutAffectation" name="statutAffectation">
                <option value="">Toutes</option>
                <option value="TOTALEMENT_AFFECTE" ${param.statutAffectation eq 'TOTALEMENT_AFFECTE' ? 'selected' : ''}>Totalement affecté</option>
                <option value="PARTIELLEMENT_AFFECTE" ${param.statutAffectation eq 'PARTIELLEMENT_AFFECTE' ? 'selected' : ''}>Partiellement affecté</option>
                <option value="NON_AFFECTE" ${param.statutAffectation eq 'NON_AFFECTE' ? 'selected' : ''}>Non affecté</option>
            </select>
        </div>
        <div class="field" style="justify-content:flex-end;">
            <button class="btn btn-primary" type="submit">Filtrer</button>
        </div>
    </form>
</div>

<div class="two-col">
    <div class="card">
        <h2>Règlements</h2>
        <div class="table-wrap">
            <table>
                <thead><tr><th>Numéro</th><th>Date</th><th>Client</th><th>Moyen</th><th class="num">Total</th><th class="num">Affecté</th><th class="num">Non affecté</th><th>Statut</th><th></th></tr></thead>
                <tbody>
                <c:forEach var="p" items="${paiements}">
                    <tr>
                        <td><a href="${ctx}/paiements?id=${p.idPaiement}"><strong><c:out value="${p.numero}"/></strong></a></td>
                        <td><fmt:formatDate value="${p.datePaiement}" pattern="dd/MM/yyyy"/></td>
                        <td><c:out value="${p.clientNom}"/></td>
                        <td><c:out value="${p.moyenLibelle}"/></td>
                        <td class="num money"><fmt:formatNumber value="${p.montantTotal}" minFractionDigits="3" maxFractionDigits="3"/></td>
                        <td class="num money"><fmt:formatNumber value="${p.montantAffecte}" minFractionDigits="3" maxFractionDigits="3"/></td>
                        <td class="num money"><fmt:formatNumber value="${p.montantNonAffecte}" minFractionDigits="3" maxFractionDigits="3"/></td>
                        <td><span class="badge badge-${fn:toLowerCase(p.statutAffectation)}"><c:out value="${p.statutAffectation}"/></span></td>
                        <td><a class="btn btn-sm btn-ghost" href="${ctx}/paiements?id=${p.idPaiement}">Détail</a></td>
                    </tr>
                </c:forEach>
                <c:if test="${empty paiements}">
                    <tr><td colspan="9" class="empty">Aucun paiement.</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </div>

    <div>
        <c:if test="${u.role eq 'COMPTABLE'}">
            <div class="card">
                <h2>Enregistrer un règlement</h2>
                <form method="post" action="${ctx}/paiements">
                    <input type="hidden" name="action" value="enregistrer">
                    <div class="field" style="margin-bottom:10px;">
                        <label for="idClientPay">Client *</label>
                        <select id="idClientPay" name="idClient" required>
                            <option value="">— Sélectionner —</option>
                            <c:forEach var="cl" items="${clients}">
                                <option value="${cl.idClient}"><c:out value="${cl.raisonSociale}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="form-grid" style="margin-bottom:10px;">
                        <div class="field">
                            <label for="datePaiement">Date</label>
                            <input type="date" id="datePaiement" name="datePaiement">
                        </div>
                        <div class="field">
                            <label for="idMoyenPaiement">Moyen *</label>
                            <select id="idMoyenPaiement" name="idMoyenPaiement" required>
                                <option value="">— Sélectionner —</option>
                                <c:forEach var="m" items="${moyensPaiement}">
                                    <option value="${m.idMoyen}"><c:out value="${m.libelle}"/></option>
                                </c:forEach>
                            </select>
                        </div>
                    </div>
                    <div class="form-grid" style="margin-bottom:10px;">
                        <div class="field">
                            <label for="montantTotal">Montant total *</label>
                            <input type="number" step="0.001" min="0.001" id="montantTotal" name="montantTotal" required>
                        </div>
                        <div class="field">
                            <label for="referenceExterne">Référence externe</label>
                            <input type="text" id="referenceExterne" name="referenceExterne" maxlength="80">
                        </div>
                    </div>
                    <div class="field" style="margin-bottom:10px;">
                        <label for="modeAffectation">Mode d'affectation</label>
                        <select id="modeAffectation" name="modeAffectation">
                            <option value="FIFO">Automatique FIFO (D083)</option>
                            <option value="MANUEL">Manuel (montants ci-dessous)</option>
                            <option value="AUCUNE">Laisser non affecté</option>
                        </select>
                    </div>

                    <div class="field" style="margin-bottom:12px;">
                        <label>Factures émises (affectation manuelle)</label>
                        <c:forEach var="f" items="${facturesImpayees}">
                            <div class="inline" style="margin-bottom:5px;">
                                <input type="hidden" name="idFactureAffect" value="${f.idFacture}">
                                <span style="flex:2;"><c:out value="${f.numero}"/> (<c:out value="${f.clientNom}"/>) — solde <fmt:formatNumber value="${f.soldeRestant}" minFractionDigits="3" maxFractionDigits="3"/></span>
                                <input type="number" step="0.001" min="0" name="montantAffect" value="0" style="flex:1;">
                            </div>
                        </c:forEach>
                        <c:if test="${empty facturesImpayees}">
                            <p class="muted mb-0">Aucune facture impayée pour ce client.</p>
                        </c:if>
                    </div>

                    <button class="btn btn-primary" type="submit">Enregistrer le règlement</button>
                </form>
            </div>
        </c:if>
        <div class="card">
            <h2>Règles</h2>
            <p class="muted mb-0">Un paiement peut rester non affecté puis être imputé plus tard (D076). L'annulation d'un paiement est réservée à l'Administrateur (D059).</p>
        </div>
    </div>
</div>

<script>
    (function () {
        var d = document.getElementById('datePaiement');
        if (d && !d.value) { d.value = new Date().toISOString().slice(0, 10); }
    })();
</script>

<%@ include file="../includes/footer.jspf" %>

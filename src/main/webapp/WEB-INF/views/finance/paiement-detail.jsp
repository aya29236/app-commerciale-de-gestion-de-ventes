<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Paiement ${paiement.numero}"/>
<c:set var="activeMenu" value="paiements"/>
<%@ include file="../includes/header.jspf" %>

<div class="two-col">
    <div>
        <div class="card">
            <div class="card-head">
                <h2>Règlement <c:out value="${paiement.numero}"/></h2>
                <span class="badge badge-${fn:toLowerCase(paiement.statutAffectation)}"><c:out value="${paiement.statutAffectation}"/></span>
            </div>
            <dl class="detail-list">
                <dt>Client</dt><dd><c:out value="${paiement.clientNom}"/></dd>
                <dt>Date</dt><dd><fmt:formatDate value="${paiement.datePaiement}" pattern="dd/MM/yyyy"/></dd>
                <dt>Moyen</dt><dd><c:out value="${paiement.moyenLibelle}"/></dd>
                <dt>Référence externe</dt><dd><c:out value="${paiement.referenceExterne}"/></dd>
                <dt>Montant total</dt><dd class="money"><fmt:formatNumber value="${paiement.montantTotal}" minFractionDigits="3" maxFractionDigits="3"/></dd>
                <dt>Montant affecté</dt><dd class="money"><fmt:formatNumber value="${paiement.montantAffecte}" minFractionDigits="3" maxFractionDigits="3"/></dd>
                <dt>Montant non affecté</dt><dd class="money"><fmt:formatNumber value="${paiement.montantNonAffecte}" minFractionDigits="3" maxFractionDigits="3"/></dd>
                <dt>Comptable</dt><dd><c:out value="${paiement.comptableEmail}"/></dd>
                <dt>Enregistré le</dt><dd><fmt:formatDate value="${paiement.dateCreation}" pattern="dd/MM/yyyy HH:mm"/></dd>
                <c:if test="${not empty paiement.motifAnnulation}">
                    <dt>Motif d'annulation</dt><dd><c:out value="${paiement.motifAnnulation}"/></dd>
                </c:if>
            </dl>
        </div>

        <div class="card">
            <h2>Affectations</h2>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>Facture</th><th class="num">Montant affecté</th><th>Mode</th><th>Statut</th><th>Date</th></tr></thead>
                    <tbody>
                    <c:forEach var="a" items="${paiement.affectations}">
                        <tr>
                            <td><a href="${ctx}/factures?id=${a.idFacture}"><c:out value="${a.factureNumero}"/></a></td>
                            <td class="num money"><fmt:formatNumber value="${a.montantAffecte}" minFractionDigits="3" maxFractionDigits="3"/></td>
                            <td><c:out value="${a.modeAffectation}"/></td>
                            <td><span class="badge"><c:out value="${a.statut}"/></span></td>
                            <td><fmt:formatDate value="${a.dateAffectation}" pattern="dd/MM/yyyy HH:mm"/></td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty paiement.affectations}">
                        <tr><td colspan="5" class="empty">Aucune affectation.</td></tr>
                    </c:if>
                    </tbody>
                </table>
            </div>
        </div>

        <c:if test="${u.role eq 'COMPTABLE' and paiement.montantNonAffecte > 0}">
            <div class="card no-print">
                <h2>Affecter le solde non affecté</h2>
                <form method="post" action="${ctx}/paiements">
                    <input type="hidden" name="action" value="affecter">
                    <input type="hidden" name="idPaiement" value="${paiement.idPaiement}">
                    <div class="field" style="margin-bottom:10px;">
                        <label for="modeAffectation">Mode</label>
                        <select id="modeAffectation" name="modeAffectation">
                            <option value="FIFO">Automatique FIFO</option>
                            <option value="MANUEL">Manuel</option>
                        </select>
                    </div>
                    <c:forEach var="f" items="${facturesImpayees}">
                        <div class="inline" style="margin-bottom:5px;">
                            <input type="hidden" name="idFactureAffect" value="${f.idFacture}">
                            <span style="flex:2;"><c:out value="${f.numero}"/> — solde <fmt:formatNumber value="${f.soldeRestant}" minFractionDigits="3" maxFractionDigits="3"/></span>
                            <input type="number" step="0.001" min="0" name="montantAffect" value="0" style="flex:1;">
                        </div>
                    </c:forEach>
                    <button class="btn btn-primary" type="submit" style="margin-top:10px;">Affecter</button>
                </form>
            </div>
        </c:if>
    </div>

    <div>
        <div class="card no-print">
            <h2>Actions</h2>
            <div class="actions" style="margin-top:0;">
                <c:if test="${u.role eq 'ADMINISTRATEUR' and paiement.statut ne 'ANNULE'}">
                    <form method="post" action="${ctx}/paiements" onsubmit="return confirm('Annuler ce paiement ? Les soldes seront recalculés.');">
                        <input type="hidden" name="action" value="annuler">
                        <input type="hidden" name="idPaiement" value="${paiement.idPaiement}">
                        <input type="text" name="motifAnnulation" placeholder="Motif d'annulation" required style="margin-bottom:6px;">
                        <button class="btn btn-danger" type="submit">Annuler le paiement</button>
                    </form>
                </c:if>
                <a class="btn btn-ghost" href="${ctx}/paiements">Retour à la liste</a>
            </div>
        </div>
        <div class="card">
            <h2>Factures impayées du client</h2>
            <c:forEach var="f" items="${facturesImpayees}">
                <div class="flex-between" style="padding:8px 0;border-bottom:1px solid var(--line);">
                    <div>
                        <a href="${ctx}/factures?id=${f.idFacture}"><strong><c:out value="${f.numero}"/></strong></a><br>
                        <small><fmt:formatDate value="${f.dateFacture}" pattern="dd/MM/yyyy"/></small>
                    </div>
                    <span class="money"><fmt:formatNumber value="${f.soldeRestant}" minFractionDigits="3" maxFractionDigits="3"/></span>
                </div>
            </c:forEach>
            <c:if test="${empty facturesImpayees}">
                <p class="muted mb-0">Aucune facture impayée.</p>
            </c:if>
        </div>
    </div>
</div>

<%@ include file="../includes/footer.jspf" %>

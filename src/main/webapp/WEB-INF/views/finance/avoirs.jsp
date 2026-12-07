<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Avoirs clients"/>
<c:set var="activeMenu" value="avoirs"/>
<%@ include file="../includes/header.jspf" %>

<div class="two-col">
    <div class="card">
        <div class="card-head">
            <h2>Avoirs</h2>
            <form method="get" action="${ctx}/avoirs" class="inline">
                <select name="statut" onchange="this.form.submit()">
                    <option value="">Tous</option>
                    <option value="BROUILLON" ${param.statut eq 'BROUILLON' ? 'selected' : ''}>Brouillon</option>
                    <option value="EMIS" ${param.statut eq 'EMIS' ? 'selected' : ''}>Émis</option>
                    <option value="ANNULE" ${param.statut eq 'ANNULE' ? 'selected' : ''}>Annulé</option>
                </select>
            </form>
        </div>
        <div class="table-wrap">
            <table>
                <thead><tr><th>Numéro</th><th>Date</th><th>Client</th><th>Facture</th><th class="num">TTC</th><th class="num">Appliqué</th><th class="num">Excédent</th><th>Statut</th><th></th></tr></thead>
                <tbody>
                <c:forEach var="a" items="${avoirs}">
                    <tr>
                        <td><strong><c:out value="${a.numero}"/></strong></td>
                        <td><fmt:formatDate value="${a.dateAvoir}" pattern="dd/MM/yyyy"/></td>
                        <td><c:out value="${a.clientNom}"/></td>
                        <td><a href="${ctx}/factures?id=${a.idFacture}"><c:out value="${a.factureNumero}"/></a></td>
                        <td class="num money"><fmt:formatNumber value="${a.montantTtc}" minFractionDigits="3" maxFractionDigits="3"/></td>
                        <td class="num money"><fmt:formatNumber value="${a.montantAppliqueFacture}" minFractionDigits="3" maxFractionDigits="3"/></td>
                        <td class="num money"><fmt:formatNumber value="${a.montantExcedentRemboursable}" minFractionDigits="3" maxFractionDigits="3"/></td>
                        <td><span class="badge badge-${fn:toLowerCase(a.statut)}"><c:out value="${a.statut}"/></span></td>
                        <td>
                            <c:if test="${u.role eq 'COMPTABLE' and a.statut eq 'BROUILLON'}">
                                <form method="post" action="${ctx}/avoirs">
                                    <input type="hidden" name="action" value="emettre">
                                    <input type="hidden" name="idAvoir" value="${a.idAvoir}">
                                    <button class="btn btn-sm btn-ok" type="submit">Émettre</button>
                                </form>
                            </c:if>
                            <c:if test="${u.role eq 'ADMINISTRATEUR' and a.statut eq 'EMIS'}">
                                <form method="post" action="${ctx}/avoirs" onsubmit="return confirm('Annuler cet avoir ?');">
                                    <input type="hidden" name="action" value="annuler">
                                    <input type="hidden" name="idAvoir" value="${a.idAvoir}">
                                    <input type="text" name="motifAnnulation" placeholder="Motif" required style="margin-bottom:6px;">
                                    <button class="btn btn-sm btn-danger" type="submit">Annuler</button>
                                </form>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty avoirs}">
                    <tr><td colspan="9" class="empty">Aucun avoir.</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </div>

    <div>
        <c:if test="${u.role eq 'COMPTABLE'}">
            <div class="card">
                <h2>Créer un avoir depuis une facture émise</h2>
                <c:forEach var="f" items="${facturesEmises}">
                    <div class="flex-between" style="padding:8px 0;border-bottom:1px solid var(--line);">
                        <div>
                            <strong><c:out value="${f.numero}"/></strong><br>
                            <small><c:out value="${f.clientNom}"/> · solde <fmt:formatNumber value="${f.soldeRestant}" minFractionDigits="3" maxFractionDigits="3"/></small>
                        </div>
                        <a class="btn btn-sm btn-primary" href="${ctx}/avoirs?nouveauPourFacture=${f.idFacture}">Avoir</a>
                    </div>
                </c:forEach>
                <c:if test="${empty facturesEmises}">
                    <p class="muted mb-0">Aucune facture émise.</p>
                </c:if>
            </div>
        </c:if>
        <div class="card">
            <h2>Règles</h2>
            <p class="muted mb-0">
                Un avoir est créé par le Comptable sur une facture émise, éventuellement lié à un retour validé.
                L'émission l'impute au solde de la facture ; l'excédent devient remboursable (O05). Seul l'Administrateur annule un avoir (O02).
            </p>
        </div>
    </div>
</div>

<%@ include file="../includes/footer.jspf" %>

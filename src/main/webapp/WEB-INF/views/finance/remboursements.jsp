<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Remboursements"/>
<c:set var="activeMenu" value="remboursements"/>
<%@ include file="../includes/header.jspf" %>

<div class="two-col">
    <div class="card">
        <div class="card-head">
            <h2>Demandes de remboursement</h2>
            <form method="get" action="${ctx}/remboursements" class="inline">
                <select name="statut" onchange="this.form.submit()">
                    <option value="">Toutes</option>
                    <option value="EN_ATTENTE_APPROBATION" ${param.statut eq 'EN_ATTENTE_APPROBATION' ? 'selected' : ''}>En attente d'approbation</option>
                    <option value="APPROUVE" ${param.statut eq 'APPROUVE' ? 'selected' : ''}>Approuvée</option>
                    <option value="EXECUTE" ${param.statut eq 'EXECUTE' ? 'selected' : ''}>Exécutée</option>
                    <option value="REFUSE" ${param.statut eq 'REFUSE' ? 'selected' : ''}>Refusée</option>
                    <option value="ANNULE" ${param.statut eq 'ANNULE' ? 'selected' : ''}>Annulée</option>
                </select>
            </form>
        </div>
        <div class="table-wrap">
            <table>
                <thead><tr><th>Numéro</th><th>Date</th><th>Client</th><th>Facture / avoir</th><th class="num">Montant</th><th>Statut</th><th></th></tr></thead>
                <tbody>
                <c:forEach var="r" items="${remboursements}">
                    <tr>
                        <td><strong><c:out value="${r.numero}"/></strong></td>
                        <td><fmt:formatDate value="${r.dateDemande}" pattern="dd/MM/yyyy"/></td>
                        <td><c:out value="${r.clientNom}"/></td>
                        <td>
                            <c:if test="${not empty r.factureNumero}"><c:out value="${r.factureNumero}"/></c:if>
                            <c:if test="${not empty r.avoirNumero}"><br><small>Avoir <c:out value="${r.avoirNumero}"/></small></c:if>
                        </td>
                        <td class="num money"><fmt:formatNumber value="${r.montant}" minFractionDigits="3" maxFractionDigits="3"/></td>
                        <td><span class="badge badge-${fn:toLowerCase(r.statut)}"><c:out value="${r.statut}"/></span></td>
                        <td>
                            <c:if test="${u.role eq 'ADMINISTRATEUR' and r.statut eq 'EN_ATTENTE_APPROBATION'}">
                                <form method="post" action="${ctx}/remboursements">
                                    <input type="hidden" name="action" value="decider">
                                    <input type="hidden" name="idRemboursement" value="${r.idRemboursement}">
                                    <input type="text" name="motifDecision" placeholder="Motif" style="margin-bottom:6px;">
                                    <button class="btn btn-sm btn-ok" type="submit" name="decision" value="approuver">Approuver</button>
                                    <button class="btn btn-sm btn-danger" type="submit" name="decision" value="refuser">Refuser</button>
                                </form>
                            </c:if>
                            <c:if test="${u.role eq 'COMPTABLE' and r.statut eq 'APPROUVE'}">
                                <form method="post" action="${ctx}/remboursements">
                                    <input type="hidden" name="action" value="executer">
                                    <input type="hidden" name="idRemboursement" value="${r.idRemboursement}">
                                    <select name="idMoyenPaiement" required style="margin-bottom:6px;">
                                        <option value="">Moyen</option>
                                        <c:forEach var="m" items="${moyensPaiement}">
                                            <option value="${m.idMoyen}"><c:out value="${m.libelle}"/></option>
                                        </c:forEach>
                                    </select>
                                    <input type="text" name="referenceExecution" placeholder="Référence" style="margin-bottom:6px;">
                                    <input type="text" name="preuveNote" placeholder="Note / preuve" style="margin-bottom:6px;">
                                    <button class="btn btn-sm btn-primary" type="submit">Exécuter</button>
                                </form>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty remboursements}">
                    <tr><td colspan="7" class="empty">Aucun remboursement.</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </div>

    <div>
        <c:if test="${u.role eq 'COMPTABLE'}">
            <div class="card">
                <h2>Nouvelle demande de remboursement</h2>
                <form method="post" action="${ctx}/remboursements">
                    <input type="hidden" name="action" value="creer">
                    <div class="field" style="margin-bottom:10px;">
                        <label for="idClientRmb">Client *</label>
                        <select id="idClientRmb" name="idClient" required>
                            <option value="">— Sélectionner —</option>
                            <c:forEach var="cl" items="${clients}">
                                <option value="${cl.idClient}"><c:out value="${cl.raisonSociale}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="field" style="margin-bottom:10px;">
                        <label for="idAvoir">Avoir émis source (optionnel)</label>
                        <select id="idAvoir" name="idAvoir">
                            <option value="">Aucun</option>
                            <c:forEach var="a" items="${avoirsEmis}">
                                <c:if test="${a.montantExcedentRemboursable > 0}">
                                    <option value="${a.idAvoir}"><c:out value="${a.numero}"/> — excédent <fmt:formatNumber value="${a.montantExcedentRemboursable}" minFractionDigits="3" maxFractionDigits="3"/></option>
                                </c:if>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="field" style="margin-bottom:10px;">
                        <label for="montantRmb">Montant *</label>
                        <input type="number" step="0.001" min="0.001" id="montantRmb" name="montant" required>
                    </div>
                    <div class="field" style="margin-bottom:12px;">
                        <label for="motifRmb">Motif *</label>
                        <textarea id="motifRmb" name="motif" required></textarea>
                    </div>
                    <button class="btn btn-primary" type="submit">Soumettre la demande</button>
                </form>
            </div>
        </c:if>
        <div class="card">
            <h2>Règles</h2>
            <p class="muted mb-0">
                Le Comptable crée la demande ; l'Administrateur approuve ou refuse ; le Comptable exécute
                avec un moyen, une référence et une preuve (O05). Aucun remboursement sans approbation préalable.
            </p>
        </div>
    </div>
</div>

<%@ include file="../includes/footer.jspf" %>

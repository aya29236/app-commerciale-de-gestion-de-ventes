<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Factures fournisseurs"/>
<c:set var="activeMenu" value="factures-fournisseurs"/>
<%@ include file="../includes/header.jspf" %>

<div class="two-col">
    <div class="card">
        <div class="card-head"><h2>Factures fournisseurs</h2></div>
        <div class="table-wrap">
            <table>
                <thead><tr><th>Numéro interne</th><th>N° fournisseur</th><th>Date</th><th>Réception</th><th>Fournisseur</th><th class="num">TTC</th><th>Écart</th><th>Statut</th><th></th></tr></thead>
                <tbody>
                <c:forEach var="f" items="${facturesFournisseurs}">
                    <tr>
                        <td><strong><c:out value="${f.numero}"/></strong></td>
                        <td><c:out value="${f.numeroFournisseur}"/></td>
                        <td><fmt:formatDate value="${f.dateFacture}" pattern="dd/MM/yyyy"/></td>
                        <td><a href="${ctx}/receptions?id=${f.idReception}"><c:out value="${f.receptionNumero}"/></a></td>
                        <td><c:out value="${f.fournisseurNom}"/></td>
                        <td class="num money"><fmt:formatNumber value="${f.montantTtc}" minFractionDigits="3" maxFractionDigits="3"/></td>
                        <td>
                            <c:choose>
                                <c:when test="${f.ecartDetecte}">
                                    <span class="badge badge-haute">Écart</span><br>
                                    <small class="muted"><c:out value="${f.ecartDetails}"/></small>
                                </c:when>
                                <c:otherwise><span class="badge badge-ok">Conforme</span></c:otherwise>
                            </c:choose>
                        </td>
                        <td><span class="badge badge-${fn:toLowerCase(f.statut)}"><c:out value="${f.statut}"/></span></td>
                        <td>
                            <c:if test="${u.role eq 'ADMINISTRATEUR' and f.ecartDetecte and f.statut ne 'VALIDEE'}">
                                <form method="post" action="${ctx}/factures-fournisseurs">
                                    <input type="hidden" name="action" value="approuver-ecart">
                                    <input type="hidden" name="idFactureFournisseur" value="${f.idFactureFournisseur}">
                                    <input type="text" name="justification" placeholder="Justification" required style="margin-bottom:6px;">
                                    <button class="btn btn-sm btn-warn" type="submit">Approuver l'écart</button>
                                </form>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty facturesFournisseurs}">
                    <tr><td colspan="9" class="empty">Aucune facture fournisseur.</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </div>

    <div>
        <c:if test="${u.role eq 'COMPTABLE'}">
            <div class="card">
                <h2>Enregistrer une facture fournisseur</h2>
                <form method="post" action="${ctx}/factures-fournisseurs">
                    <input type="hidden" name="action" value="enregistrer">
                    <div class="field" style="margin-bottom:10px;">
                        <label for="idReception">Réception validée *</label>
                        <select id="idReception" name="idReception" required>
                            <option value="">— Sélectionner —</option>
                            <c:forEach var="r" items="${receptionsValides}">
                                <option value="${r.idReception}"><c:out value="${r.numero}"/> — <c:out value="${r.fournisseurNom}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="field" style="margin-bottom:10px;">
                        <label for="numeroFournisseur">Numéro de facture du fournisseur *</label>
                        <input type="text" id="numeroFournisseur" name="numeroFournisseur" required maxlength="80">
                    </div>
                    <div class="field" style="margin-bottom:10px;">
                        <label for="dateFacture">Date de la facture</label>
                        <input type="date" id="dateFacture" name="dateFacture">
                    </div>
                    <div class="grid grid-3">
                        <div class="field">
                            <label for="montantHt">Montant HT</label>
                            <input type="number" step="0.001" min="0" id="montantHt" name="montantHt" required>
                        </div>
                        <div class="field">
                            <label for="montantTva">TVA</label>
                            <input type="number" step="0.001" min="0" id="montantTva" name="montantTva" required>
                        </div>
                        <div class="field">
                            <label for="montantTtc">TTC</label>
                            <input type="number" step="0.001" min="0" id="montantTtc" name="montantTtc" required>
                        </div>
                    </div>
                    <button class="btn btn-primary" type="submit" style="margin-top:12px;">Enregistrer et rapprocher</button>
                </form>
            </div>
        </c:if>

        <div class="card">
            <h2>Rapprochement</h2>
            <p class="muted mb-0">
                La facture est rapprochée de la commande d'achat et de la réception (quantités et montants).
                Tout écart bloquant doit être justifié et approuvé par l'Administrateur.
            </p>
        </div>
    </div>
</div>

<script>
    (function () {
        var d = document.getElementById('dateFacture');
        if (d && !d.value) { d.value = new Date().toISOString().slice(0, 10); }
    })();
</script>

<%@ include file="../includes/footer.jspf" %>

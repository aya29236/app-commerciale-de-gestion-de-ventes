<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Client — ${client.raisonSociale}"/>
<c:set var="activeMenu" value="clients"/>
<%@ include file="../includes/header.jspf" %>

<jsp:useBean id="client" class="com.isgt.app.commerciale.beans.Client" scope="request"/>
<div class="two-col">
    <div>
        <div class="card">
            <div class="card-head">
                <h2><c:out value="${client.raisonSociale}"/></h2>
                <span class="badge ${client.actif ? 'badge-actif' : 'badge-inactif'}">${client.actif ? 'Actif' : 'Inactif'}</span>
            </div>
            <dl class="detail-list">
                <dt>Type</dt><dd><jsp:getProperty name="client" property="typeClient"/></dd>
                <dt>Adresse</dt><dd><c:out value="${client.adresse}"/></dd>
                <dt>Téléphone</dt><dd><c:out value="${client.telephone}"/></dd>
                <dt>E-mail</dt><dd><c:out value="${client.email}"/></dd>
                <dt>Identifiant fiscal</dt><dd><c:out value="${client.identifiantFiscal}"/></dd>
                <dt>Plafond de crédit</dt><dd class="money"><fmt:formatNumber value="${client.plafondCredit}" minFractionDigits="3" maxFractionDigits="3"/></dd>
                <dt>Créé le</dt><dd><fmt:formatDate value="${client.dateCreation}" pattern="dd/MM/yyyy"/></dd>
            </dl>
            <div class="actions">
                <c:if test="${u.role eq 'COMMERCIAL'}">
                    <a class="btn btn-primary" href="${ctx}/clients?edit=${client.idClient}">Modifier la fiche</a>
                </c:if>
                <a class="btn btn-ghost" href="${ctx}/clients">Retour à la liste</a>
            </div>
        </div>

        <div class="card">
            <h2>Commandes du client</h2>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>Numéro</th><th>Date</th><th>Statut</th><th class="num">TTC</th><th></th></tr></thead>
                    <tbody>
                    <c:forEach var="c" items="${commandesClient}">
                        <tr>
                            <td><a href="${ctx}/commandes?id=${c.idCommande}"><c:out value="${c.numero}"/></a></td>
                            <td><fmt:formatDate value="${c.dateCommande}" pattern="dd/MM/yyyy"/></td>
                            <td><span class="badge badge-${fn:toLowerCase(c.statut)}"><c:out value="${c.statut}"/></span></td>
                            <td class="num money"><fmt:formatNumber value="${c.montantTtc}" minFractionDigits="3" maxFractionDigits="3"/></td>
                            <td><a class="btn btn-sm btn-ghost" href="${ctx}/commandes?id=${c.idCommande}">Détail</a></td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty commandesClient}">
                        <tr><td colspan="5" class="empty">Aucune commande pour ce client.</td></tr>
                    </c:if>
                    </tbody>
                </table>
            </div>
        </div>

        <c:if test="${accesFinancier}">
            <div class="card">
                <h2>Factures</h2>
                <div class="table-wrap">
                    <table>
                        <thead><tr><th>Numéro</th><th>Date</th><th>Statut</th><th class="num">TTC</th><th class="num">Solde dû</th></tr></thead>
                        <tbody>
                        <c:forEach var="f" items="${facturesClient}">
                            <tr>
                                <td><a href="${ctx}/factures?id=${f.idFacture}"><c:out value="${f.numero}"/></a></td>
                                <td><fmt:formatDate value="${f.dateFacture}" pattern="dd/MM/yyyy"/></td>
                                <td><span class="badge badge-${fn:toLowerCase(f.statutPaiement)}"><c:out value="${f.statutPaiement}"/></span></td>
                                <td class="num money"><fmt:formatNumber value="${f.montantTtc}" minFractionDigits="3" maxFractionDigits="3"/></td>
                                <td class="num money"><fmt:formatNumber value="${f.soldeRestant}" minFractionDigits="3" maxFractionDigits="3"/></td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty facturesClient}">
                            <tr><td colspan="5" class="empty">Aucune facture.</td></tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>
            </div>

            <div class="card">
                <h2>Paiements</h2>
                <div class="table-wrap">
                    <table>
                        <thead><tr><th>Numéro</th><th>Date</th><th>Moyen</th><th class="num">Total</th><th class="num">Non affecté</th><th>Statut</th></tr></thead>
                        <tbody>
                        <c:forEach var="p" items="${paiementsClient}">
                            <tr>
                                <td><a href="${ctx}/paiements?id=${p.idPaiement}"><c:out value="${p.numero}"/></a></td>
                                <td><fmt:formatDate value="${p.datePaiement}" pattern="dd/MM/yyyy"/></td>
                                <td><c:out value="${p.moyenLibelle}"/></td>
                                <td class="num money"><fmt:formatNumber value="${p.montantTotal}" minFractionDigits="3" maxFractionDigits="3"/></td>
                                <td class="num money"><fmt:formatNumber value="${p.montantNonAffecte}" minFractionDigits="3" maxFractionDigits="3"/></td>
                                <td><span class="badge badge-${fn:toLowerCase(p.statut)}"><c:out value="${p.statut}"/></span></td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty paiementsClient}">
                            <tr><td colspan="6" class="empty">Aucun paiement.</td></tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>
            </div>

            <div class="card">
                <h2>Avoirs clients</h2>
                <div class="table-wrap">
                    <table>
                        <thead><tr><th>Numéro</th><th>Date</th><th>Facture</th><th class="num">TTC</th><th class="num">Excédent</th><th>Statut</th></tr></thead>
                        <tbody>
                        <c:forEach var="a" items="${avoirsClient}">
                            <tr>
                                <td><strong><c:out value="${a.numero}"/></strong></td>
                                <td><fmt:formatDate value="${a.dateAvoir}" pattern="dd/MM/yyyy"/></td>
                                <td><a href="${ctx}/factures?id=${a.idFacture}"><c:out value="${a.factureNumero}"/></a></td>
                                <td class="num money"><fmt:formatNumber value="${a.montantTtc}" minFractionDigits="3" maxFractionDigits="3"/></td>
                                <td class="num money"><fmt:formatNumber value="${a.montantExcedentRemboursable}" minFractionDigits="3" maxFractionDigits="3"/></td>
                                <td><span class="badge badge-${fn:toLowerCase(a.statut)}"><c:out value="${a.statut}"/></span></td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty avoirsClient}">
                            <tr><td colspan="6" class="empty">Aucun avoir.</td></tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>
            </div>

            <div class="card">
                <h2>Remboursements</h2>
                <div class="table-wrap">
                    <table>
                        <thead><tr><th>Numéro</th><th>Date</th><th>Avoir</th><th class="num">Montant</th><th>Statut</th></tr></thead>
                        <tbody>
                        <c:forEach var="r" items="${remboursementsClient}">
                            <tr>
                                <td><strong><c:out value="${r.numero}"/></strong></td>
                                <td><fmt:formatDate value="${r.dateDemande}" pattern="dd/MM/yyyy"/></td>
                                <td><c:out value="${r.avoirNumero}"/></td>
                                <td class="num money"><fmt:formatNumber value="${r.montant}" minFractionDigits="3" maxFractionDigits="3"/></td>
                                <td><span class="badge badge-${fn:toLowerCase(r.statut)}"><c:out value="${r.statut}"/></span></td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty remboursementsClient}">
                            <tr><td colspan="5" class="empty">Aucun remboursement.</td></tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>
            </div>
        </c:if>
    </div>

    <div>
        <div class="card">
            <h2>Exposition de crédit</h2>
            <dl class="detail-list" style="grid-template-columns:1fr auto;">
                <dt>Livré non facturé</dt><dd class="money"><fmt:formatNumber value="${exposition.valeurLivreeNonFacturee}" minFractionDigits="3" maxFractionDigits="3"/></dd>
                <dt>Reste à livrer</dt><dd class="money"><fmt:formatNumber value="${exposition.valeurResteALivrer}" minFractionDigits="3" maxFractionDigits="3"/></dd>
                <dt>Soldes impayés</dt><dd class="money"><fmt:formatNumber value="${exposition.soldesFacturesImpayees}" minFractionDigits="3" maxFractionDigits="3"/></dd>
                <dt>Avoirs / excédents</dt><dd class="money">- <fmt:formatNumber value="${exposition.avoirsExcedents}" minFractionDigits="3" maxFractionDigits="3"/></dd>
                <dt>Paiements non affectés</dt><dd class="money">- <fmt:formatNumber value="${exposition.paiementsNonAffectes}" minFractionDigits="3" maxFractionDigits="3"/></dd>
                <dt><strong>Exposition nette</strong></dt>
                <dd class="money"><strong><fmt:formatNumber value="${exposition.expositionNette}" minFractionDigits="3" maxFractionDigits="3"/></strong></dd>
                <dt>Plafond</dt><dd class="money"><fmt:formatNumber value="${exposition.plafondCredit}" minFractionDigits="3" maxFractionDigits="3"/></dd>
            </dl>
            <c:if test="${exposition.expositionNette > exposition.plafondCredit}">
                <div class="alert alert-danger mt-16 mb-0">Le plafond de crédit est dépassé.</div>
            </c:if>
        </div>

        <div class="card">
            <h2>Répartition</h2>
            <div class="bar" title="Exposition / plafond">
                <c:set var="ratio" value="${exposition.plafondCredit > 0 ? (exposition.expositionNette * 100 / exposition.plafondCredit) : 0}"/>
                <span style="width:${ratio > 100 ? 100 : ratio}%;background:${ratio > 100 ? '#b91c1c' : '#0e7490'};"></span>
            </div>
            <p class="muted mt-16 mb-0">Exposition nette / plafond de crédit.</p>
        </div>
    </div>
</div>

<%@ include file="../includes/footer.jspf" %>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Commande ${commande.numero}"/>
<c:set var="activeMenu" value="commandes"/>
<%@ include file="../includes/header.jspf" %>

<c:set var="reliquat" value="0"/>
<c:forEach var="l" items="${commande.lignes}">
    <c:set var="reliquat" value="${reliquat + l.quantiteRestantALivrer}"/>
</c:forEach>

<div class="two-col">
    <div>
        <div class="card">
            <div class="card-head">
                <h2>Commande <c:out value="${commande.numero}"/></h2>
                <span class="badge badge-${fn:toLowerCase(commande.statut)}"><c:out value="${commande.statut}"/></span>
            </div>
            <dl class="detail-list">
                <dt>Client</dt><dd><c:out value="${commande.clientNom}"/></dd>
                <dt>Date de commande</dt><dd><fmt:formatDate value="${commande.dateCommande}" pattern="dd/MM/yyyy"/></dd>
                <dt>Créée par</dt><dd><c:out value="${commande.createurEmail}"/></dd>
                <dt>Date de validation</dt>
                <dd><c:if test="${not empty commande.dateValidation}"><fmt:formatDate value="${commande.dateValidation}" pattern="dd/MM/yyyy HH:mm"/></c:if></dd>
                <dt>Exception de crédit</dt><dd><c:out value="${commande.exceptionCreditStatut}"/></dd>
                <c:if test="${not empty commande.exceptionCreditMotif}">
                    <dt>Motif crédit</dt><dd><c:out value="${commande.exceptionCreditMotif}"/></dd>
                </c:if>
                <dt>Reste à livrer</dt><dd>${reliquat} unité(s)</dd>
            </dl>
        </div>

        <div class="card">
            <h2>Lignes</h2>
            <div class="table-wrap">
                <table>
                    <thead>
                    <tr>
                        <th>Produit</th><th class="num">Commandé</th><th class="num">Réservé</th>
                        <th class="num">Livré</th><th class="num">Annulé</th><th class="num">Reste</th>
                        <th class="num">PU HT</th><th class="num">TVA</th><th class="num">Total HT</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="l" items="${commande.lignes}">
                        <tr>
                            <td>
                                <strong><c:out value="${l.produitReference}"/></strong><br>
                                <small><c:out value="${l.produitDesignation}"/></small>
                            </td>
                            <td class="num">${l.quantiteCommandee}</td>
                            <td class="num">${l.quantiteReservee}</td>
                            <td class="num">${l.quantiteLivree}</td>
                            <td class="num">${l.quantiteAnnulee}</td>
                            <td class="num">${l.quantiteRestantALivrer}</td>
                            <td class="num money"><fmt:formatNumber value="${l.prixUnitaireHt}" minFractionDigits="3" maxFractionDigits="3"/></td>
                            <td class="num">${l.tauxTva} %</td>
                            <td class="num money"><fmt:formatNumber value="${l.sousTotalHt}" minFractionDigits="3" maxFractionDigits="3"/></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                    <tfoot>
                    <tr><td colspan="8" class="right">Sous-total HT</td><td class="num money"><fmt:formatNumber value="${commande.sousTotalHt}" minFractionDigits="3" maxFractionDigits="3"/></td></tr>
                    <tr><td colspan="8" class="right">Remise coupons HT</td><td class="num money">- <fmt:formatNumber value="${commande.remiseTotaleHt}" minFractionDigits="3" maxFractionDigits="3"/></td></tr>
                    <tr><td colspan="8" class="right">Frais de livraison HT</td><td class="num money"><fmt:formatNumber value="${commande.fraisLivraisonHt}" minFractionDigits="3" maxFractionDigits="3"/></td></tr>
                    <tr><td colspan="8" class="right">Total HT</td><td class="num money"><fmt:formatNumber value="${commande.montantHt}" minFractionDigits="3" maxFractionDigits="3"/></td></tr>
                    <tr><td colspan="8" class="right">TVA</td><td class="num money"><fmt:formatNumber value="${commande.montantTva}" minFractionDigits="3" maxFractionDigits="3"/></td></tr>
                    <tr><td colspan="8" class="right">Total TTC</td><td class="num money"><fmt:formatNumber value="${commande.montantTtc}" minFractionDigits="3" maxFractionDigits="3"/></td></tr>
                    </tfoot>
                </table>
            </div>
            <c:if test="${not empty commande.codesCoupons}">
                <p class="mt-16"><strong>Coupons appliqués :</strong>
                    <c:forEach var="code" items="${commande.codesCoupons}" varStatus="s"><span class="badge">${code}</span><c:if test="${not s.last}"> </c:if></c:forEach>
                </p>
            </c:if>
        </div>

        <div class="card no-print">
            <h2>Actions</h2>
            <div class="actions" style="margin-top:0;">
                <c:if test="${u.role eq 'COMMERCIAL' and commande.statut eq 'EN_ATTENTE'}">
                    <a class="btn btn-ghost" href="${ctx}/commandes?edit=${commande.idCommande}">Modifier la commande</a>
                    <form method="post" action="${ctx}/commandes">
                        <input type="hidden" name="action" value="valider">
                        <input type="hidden" name="idCommande" value="${commande.idCommande}">
                        <button class="btn btn-primary" type="submit">Valider la commande</button>
                    </form>
                    <form method="post" action="${ctx}/commandes" onsubmit="return confirm('Annuler cette commande en attente ?');">
                        <input type="hidden" name="action" value="annuler-attente">
                        <input type="hidden" name="idCommande" value="${commande.idCommande}">
                        <button class="btn btn-danger" type="submit">Annuler la commande</button>
                    </form>
                </c:if>

                <c:if test="${u.role eq 'COMMERCIAL' and (commande.statut eq 'VALIDEE' or commande.statut eq 'EN_COURS_LIVRAISON') and reliquat > 0}">
                    <form method="post" action="${ctx}/commandes" onsubmit="return confirm('Annuler définitivement les quantités non livrées ?');">
                        <input type="hidden" name="action" value="annuler-reliquat">
                        <input type="hidden" name="idCommande" value="${commande.idCommande}">
                        <button class="btn btn-warn" type="submit">Annuler le reliquat (${reliquat})</button>
                    </form>
                </c:if>

                <c:if test="${u.role eq 'MAGASINIER' and (commande.statut eq 'VALIDEE' or commande.statut eq 'EN_COURS_LIVRAISON') and reliquat > 0}">
                    <a class="btn btn-ok" href="${ctx}/bons-livraison?nouveauPourCommande=${commande.idCommande}">Préparer un bon de livraison</a>
                </c:if>

                <c:if test="${(u.role eq 'COMPTABLE') and commande.statut eq 'EN_ATTENTE' and commande.exceptionCreditStatut eq 'EN_ATTENTE'}">
                    <form method="post" action="${ctx}/commandes">
                        <input type="hidden" name="action" value="recommander-credit">
                        <input type="hidden" name="idCommande" value="${commande.idCommande}">
                        <div class="field"><label>Motif de recommandation</label><input type="text" name="motif" required></div>
                        <button class="btn btn-warn mt-16" type="submit">Recommander l'exception de crédit</button>
                    </form>
                </c:if>

                <c:if test="${u.role eq 'ADMINISTRATEUR' and commande.statut eq 'EN_ATTENTE' and (commande.exceptionCreditStatut eq 'RECOMMANDEE' or commande.exceptionCreditStatut eq 'EN_ATTENTE')}">
                    <form method="post" action="${ctx}/commandes">
                        <input type="hidden" name="action" value="decider-credit">
                        <input type="hidden" name="idCommande" value="${commande.idCommande}">
                        <div class="field"><label>Motif de décision</label><input type="text" name="motif" required></div>
                        <div class="actions">
                            <button class="btn btn-ok" type="submit" name="decision" value="approuver">Approuver</button>
                            <button class="btn btn-danger" type="submit" name="decision" value="refuser">Refuser</button>
                        </div>
                    </form>
                </c:if>

                <a class="btn btn-ghost" href="${ctx}/commandes">Retour à la liste</a>
            </div>
        </div>
    </div>

    <div>
        <div class="card">
            <h2>Exposition du client</h2>
            <dl class="detail-list" style="grid-template-columns:1fr auto;">
                <dt>Livré non facturé</dt><dd class="money"><fmt:formatNumber value="${exposition.valeurLivreeNonFacturee}" minFractionDigits="3" maxFractionDigits="3"/></dd>
                <dt>Reste à livrer</dt><dd class="money"><fmt:formatNumber value="${exposition.valeurResteALivrer}" minFractionDigits="3" maxFractionDigits="3"/></dd>
                <dt>Soldes impayés</dt><dd class="money"><fmt:formatNumber value="${exposition.soldesFacturesImpayees}" minFractionDigits="3" maxFractionDigits="3"/></dd>
                <dt>Avoirs / excédents</dt><dd class="money">- <fmt:formatNumber value="${exposition.avoirsExcedents}" minFractionDigits="3" maxFractionDigits="3"/></dd>
                <dt>Paiements non affectés</dt><dd class="money">- <fmt:formatNumber value="${exposition.paiementsNonAffectes}" minFractionDigits="3" maxFractionDigits="3"/></dd>
                <dt><strong>Exposition nette</strong></dt>
                <dd class="money"><strong><fmt:formatNumber value="${exposition.expositionNette}" minFractionDigits="3" maxFractionDigits="3"/></strong></dd>
                <dt>Plafond de crédit</dt><dd class="money"><fmt:formatNumber value="${exposition.plafondCredit}" minFractionDigits="3" maxFractionDigits="3"/></dd>
            </dl>
        </div>

        <div class="card">
            <h2>Bons de livraison</h2>
            <c:forEach var="bl" items="${blsCommande}">
                <div class="flex-between" style="padding:8px 0;border-bottom:1px solid var(--line);">
                    <div>
                        <a href="${ctx}/bons-livraison?id=${bl.idBl}"><strong><c:out value="${bl.numero}"/></strong></a><br>
                        <small><fmt:formatDate value="${bl.dateBl}" pattern="dd/MM/yyyy"/></small>
                    </div>
                    <span class="badge badge-${fn:toLowerCase(bl.statut)}"><c:out value="${bl.statut}"/></span>
                </div>
            </c:forEach>
            <c:if test="${empty blsCommande}">
                <p class="muted mb-0">Aucun bon de livraison pour cette commande.</p>
            </c:if>
        </div>
    </div>
</div>

<%@ include file="../includes/footer.jspf" %>

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Commande d'achat ${ca.numero}"/>
<c:set var="activeMenu" value="achats"/>
<%@ include file="../includes/header.jspf" %>

<div class="two-col">
    <div>
        <div class="card">
            <div class="card-head">
                <h2>Commande <c:out value="${ca.numero}"/></h2>
                <span class="badge badge-${fn:toLowerCase(ca.statut)}"><c:out value="${ca.statut}"/></span>
            </div>
            <dl class="detail-list">
                <dt>Fournisseur</dt><dd><c:out value="${ca.fournisseurNom}"/></dd>
                <dt>Date</dt><dd><fmt:formatDate value="${ca.dateCommande}" pattern="dd/MM/yyyy"/></dd>
                <dt>Créée par</dt><dd><c:out value="${ca.createurEmail}"/></dd>
                <dt>Approbateur</dt><dd><c:out value="${ca.approbateurEmail}"/></dd>
                <dt>Date d'approbation</dt>
                <dd><c:if test="${not empty ca.dateApprobation}"><fmt:formatDate value="${ca.dateApprobation}" pattern="dd/MM/yyyy HH:mm"/></c:if></dd>
                <dt>Sous-livraison ajustée</dt><dd>${ca.sousLivraisonAjustement ? 'Oui' : 'Non'} ${ca.sousLivraisonApprouvee ? '(approuvée)' : '(à approuver)'}</dd>
                <c:if test="${not empty ca.motifAnnulation}">
                    <dt>Motif d'annulation</dt><dd><c:out value="${ca.motifAnnulation}"/></dd>
                </c:if>
            </dl>
        </div>

        <div class="card">
            <h2>Lignes</h2>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>Produit</th><th class="num">Commandé</th><th class="num">Reçu</th><th class="num">PU HT</th><th class="num">TVA</th><th class="num">Total HT</th></tr></thead>
                    <tbody>
                    <c:forEach var="l" items="${ca.lignes}">
                        <tr>
                            <td><strong><c:out value="${l.produitReference}"/></strong><br><small><c:out value="${l.produitDesignation}"/></small></td>
                            <td class="num">${l.quantiteCommandee}</td>
                            <td class="num">${l.quantiteRecue}</td>
                            <td class="num money"><fmt:formatNumber value="${l.prixUnitaireHt}" minFractionDigits="3" maxFractionDigits="3"/></td>
                            <td class="num">${l.tauxTva} %</td>
                            <td class="num money"><fmt:formatNumber value="${l.quantiteCommandee * l.prixUnitaireHt}" minFractionDigits="3" maxFractionDigits="3"/></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                    <tfoot>
                    <tr><td colspan="5" class="right">Total HT</td><td class="num money"><fmt:formatNumber value="${ca.montantHt}" minFractionDigits="3" maxFractionDigits="3"/></td></tr>
                    <tr><td colspan="5" class="right">TVA</td><td class="num money"><fmt:formatNumber value="${ca.montantTva}" minFractionDigits="3" maxFractionDigits="3"/></td></tr>
                    <tr><td colspan="5" class="right">Total TTC</td><td class="num money"><fmt:formatNumber value="${ca.montantTtc}" minFractionDigits="3" maxFractionDigits="3"/></td></tr>
                    </tfoot>
                </table>
            </div>
        </div>

        <div class="card no-print">
            <h2>Actions</h2>
            <div class="actions" style="margin-top:0;">
                <c:if test="${u.role eq 'COMMERCIAL' and ca.statut eq 'BROUILLON'}">
                    <form method="post" action="${ctx}/achats">
                        <input type="hidden" name="action" value="soumettre">
                        <input type="hidden" name="idCommandeAchat" value="${ca.idCommandeAchat}">
                        <button class="btn btn-primary" type="submit">Soumettre à l'approbation</button>
                    </form>
                </c:if>

                <c:if test="${u.role eq 'ADMINISTRATEUR' and ca.statut eq 'EN_ATTENTE_APPROBATION'}">
                    <form method="post" action="${ctx}/achats">
                        <input type="hidden" name="action" value="approuver">
                        <input type="hidden" name="idCommandeAchat" value="${ca.idCommandeAchat}">
                        <button class="btn btn-ok" type="submit">Approuver la commande</button>
                    </form>
                </c:if>

                <c:if test="${u.role eq 'COMMERCIAL' and (ca.statut eq 'BROUILLON' or ca.statut eq 'EN_ATTENTE_APPROBATION' or ca.statut eq 'APPROUVE') and not ca.demandeAnnulation}">
                    <form method="post" action="${ctx}/achats">
                        <input type="hidden" name="action" value="demander-annulation">
                        <input type="hidden" name="idCommandeAchat" value="${ca.idCommandeAchat}">
                        <input type="text" name="motifAnnulation" placeholder="Motif d'annulation" required style="margin-bottom:6px;">
                        <button class="btn btn-warn" type="submit">Demander l'annulation</button>
                    </form>
                </c:if>

                <c:if test="${u.role eq 'ADMINISTRATEUR' and ca.demandeAnnulation}">
                    <form method="post" action="${ctx}/achats">
                        <input type="hidden" name="action" value="decider-annulation">
                        <input type="hidden" name="idCommandeAchat" value="${ca.idCommandeAchat}">
                        <button class="btn btn-danger" type="submit" name="decision" value="approuver">Approuver l'annulation</button>
                        <button class="btn btn-ghost" type="submit" name="decision" value="refuser">Refuser</button>
                    </form>
                </c:if>

                <c:if test="${(u.role eq 'COMMERCIAL') and ca.statut eq 'APPROUVE' and not ca.sousLivraisonAjustement}">
                    <form method="post" action="${ctx}/achats">
                        <input type="hidden" name="action" value="ajuster-sous-livraison">
                        <input type="hidden" name="idCommandeAchat" value="${ca.idCommandeAchat}">
                        <p class="muted">Nouvelles quantités commandées (sous-livraison) :</p>
                        <c:forEach var="l" items="${ca.lignes}">
                            <div class="inline" style="margin-bottom:6px;">
                                <input type="hidden" name="idLigneCa" value="${l.idLigneCa}">
                                <span style="flex:1;"><c:out value="${l.produitReference}"/></span>
                                <input type="number" name="nouvelleQuantite" min="0" value="${l.quantiteCommandee}" style="width:100px;">
                            </div>
                        </c:forEach>
                        <button class="btn btn-warn" type="submit" style="margin-top:8px;">Soumettre l'ajustement</button>
                    </form>
                </c:if>

                <c:if test="${u.role eq 'ADMINISTRATEUR' and ca.sousLivraisonAjustement and not ca.sousLivraisonApprouvee}">
                    <form method="post" action="${ctx}/achats">
                        <input type="hidden" name="action" value="approuver-sous-livraison">
                        <input type="hidden" name="idCommandeAchat" value="${ca.idCommandeAchat}">
                        <button class="btn btn-ok" type="submit">Approuver la sous-livraison</button>
                    </form>
                </c:if>

                <c:if test="${u.role eq 'MAGASINIER' and ca.statut eq 'APPROUVE'}">
                    <a class="btn btn-primary" href="${ctx}/receptions?nouveauPourCa=${ca.idCommandeAchat}">Enregistrer une réception</a>
                </c:if>

                <a class="btn btn-ghost" href="${ctx}/achats">Retour à la liste</a>
            </div>
        </div>
    </div>

    <div>
        <div class="card">
            <h2>Réceptions liées</h2>
            <c:forEach var="r" items="${receptionsCa}">
                <div class="flex-between" style="padding:8px 0;border-bottom:1px solid var(--line);">
                    <div>
                        <a href="${ctx}/receptions?id=${r.idReception}"><strong><c:out value="${r.numero}"/></strong></a><br>
                        <small><fmt:formatDate value="${r.dateReception}" pattern="dd/MM/yyyy"/></small>
                    </div>
                    <span class="badge badge-${fn:toLowerCase(r.statut)}"><c:out value="${r.statut}"/></span>
                </div>
            </c:forEach>
            <c:if test="${empty receptionsCa}">
                <p class="muted mb-0">Aucune réception enregistrée.</p>
            </c:if>
        </div>
    </div>
</div>

<%@ include file="../includes/footer.jspf" %>

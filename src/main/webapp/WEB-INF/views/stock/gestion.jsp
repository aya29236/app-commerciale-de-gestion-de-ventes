<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Stock et mouvements"/>
<c:set var="activeMenu" value="stock"/>
<%@ include file="../includes/header.jspf" %>

<div class="grid grid-3">
    <div class="card kpi">
        <span class="kpi-label">Produits suivis</span>
        <span class="kpi-value">${fn:length(produits)}</span>
        <span class="kpi-hint">Catalogue actif</span>
    </div>
    <div class="card kpi">
        <span class="kpi-label">Alertes de stock</span>
        <span class="kpi-value">${fn:length(alertesStock)}</span>
        <span class="kpi-hint">Sous le seuil minimum</span>
    </div>
    <div class="card kpi">
        <span class="kpi-label">Mouvements</span>
        <span class="kpi-value">${totalMvt}</span>
        <span class="kpi-hint">Selon les filtres</span>
    </div>
</div>

<div class="card">
    <div class="card-head">
        <h2>Filtrer les mouvements</h2>
        <form method="post" action="${ctx}/stock" class="inline">
            <input type="hidden" name="action" value="expirations">
            <button class="btn btn-sm btn-warn" type="submit">Traiter les réservations expirées</button>
        </form>
    </div>
    <form method="get" action="${ctx}/stock" class="form-grid">
        <div class="field">
            <label for="idProduit">Produit</label>
            <select id="idProduit" name="idProduit">
                <option value="">Tous les produits</option>
                <c:forEach var="p" items="${produits}">
                    <option value="${p.idProduit}" ${param.idProduit eq p.idProduit ? 'selected' : ''}>
                        <c:out value="${p.reference}"/> — <c:out value="${p.designation}"/>
                    </option>
                </c:forEach>
            </select>
        </div>
        <div class="field">
            <label for="typeMouvement">Type de mouvement</label>
            <select id="typeMouvement" name="typeMouvement">
                <option value="">Tous</option>
                <option value="ENTREE_ACHAT" ${param.typeMouvement eq 'ENTREE_ACHAT' ? 'selected' : ''}>Entrée achat</option>
                <option value="SORTIE_LIVRAISON" ${param.typeMouvement eq 'SORTIE_LIVRAISON' ? 'selected' : ''}>Sortie livraison</option>
                <option value="RETOUR_APTE" ${param.typeMouvement eq 'RETOUR_APTE' ? 'selected' : ''}>Retour apte</option>
                <option value="RETOUR_ENDOMMAGE" ${param.typeMouvement eq 'RETOUR_ENDOMMAGE' ? 'selected' : ''}>Retour endommagé</option>
                <option value="MISE_EN_QUARANTAINE" ${param.typeMouvement eq 'MISE_EN_QUARANTAINE' ? 'selected' : ''}>Mise en quarantaine</option>
                <option value="LIBERATION_QUARANTAINE" ${param.typeMouvement eq 'LIBERATION_QUARANTAINE' ? 'selected' : ''}>Libération quarantaine</option>
                <option value="REBUT_QUARANTAINE" ${param.typeMouvement eq 'REBUT_QUARANTAINE' ? 'selected' : ''}>Rebut quarantaine</option>
                <option value="CORRECTION_POSITIVE" ${param.typeMouvement eq 'CORRECTION_POSITIVE' ? 'selected' : ''}>Correction (+)</option>
                <option value="CORRECTION_NEGATIVE" ${param.typeMouvement eq 'CORRECTION_NEGATIVE' ? 'selected' : ''}>Correction (-)</option>
                <option value="RESERVATION" ${param.typeMouvement eq 'RESERVATION' ? 'selected' : ''}>Réservation</option>
                <option value="LIBERATION_RESERVATION" ${param.typeMouvement eq 'LIBERATION_RESERVATION' ? 'selected' : ''}>Libération réservation</option>
            </select>
        </div>
        <div class="field">
            <label for="dateDebut">Du</label>
            <input type="date" id="dateDebut" name="dateDebut" value="${param.dateDebut}">
        </div>
        <div class="field">
            <label for="dateFin">Au</label>
            <input type="date" id="dateFin" name="dateFin" value="${param.dateFin}">
        </div>
        <div class="field" style="justify-content:flex-end;">
            <button type="submit" class="btn btn-primary">Filtrer</button>
        </div>
    </form>
</div>

<div class="two-col">
    <div>
        <div class="card">
            <h2>Mouvements de stock</h2>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>Date</th><th>Produit</th><th>Type</th><th class="num">Qté</th><th class="num">Avant</th><th class="num">Après</th><th>Document</th><th>Acteur</th></tr></thead>
                    <tbody>
                    <c:forEach var="m" items="${mouvements}">
                        <tr>
                            <td class="nowrap"><fmt:formatDate value="${m.dateMouvement}" pattern="dd/MM/yyyy HH:mm"/></td>
                            <td>
                                <a href="${ctx}/produits?id=${m.idProduit}"><strong><c:out value="${m.produitReference}"/></strong></a><br>
                                <small><c:out value="${m.produitDesignation}"/></small>
                            </td>
                            <td><span class="badge">${m.typeMouvement}</span></td>
                            <td class="num">${m.quantite}</td>
                            <td class="num">${m.stockPhysiqueAvant}</td>
                            <td class="num"><strong>${m.stockPhysiqueApres}</strong></td>
                            <td>
                                <c:out value="${m.referenceDocument}"/><br>
                                <small class="muted"><c:out value="${m.motif}"/></small>
                            </td>
                            <td><small><c:out value="${m.acteurEmail}"/></small></td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty mouvements}">
                        <tr><td colspan="8" class="empty">Aucun mouvement pour ces critères.</td></tr>
                    </c:if>
                    </tbody>
                </table>
            </div>
            <c:set var="totalPages" value="${(totalMvt + 19) div 20}"/>
            <c:set var="totalPages" value="${totalPages - (totalPages % 1)}"/>
            <c:url var="paginationUrl" value="/stock">
                <c:param name="idProduit" value="${param.idProduit}"/>
                <c:param name="typeMouvement" value="${param.typeMouvement}"/>
                <c:param name="dateDebut" value="${param.dateDebut}"/>
                <c:param name="dateFin" value="${param.dateFin}"/>
            </c:url>
            <c:set var="total" value="${totalMvt}"/>
            <%@ include file="../includes/pagination.jspf" %>
        </div>

        <div class="card">
            <h2>Demandes de correction / quarantaine</h2>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>Numéro</th><th>Produit</th><th>Type</th><th class="num">Théorique</th><th class="num">Observé</th><th class="num">Écart</th><th>Statut</th><th></th></tr></thead>
                    <tbody>
                    <c:forEach var="d" items="${corrections}">
                        <tr>
                            <td><c:out value="${d.numero}"/></td>
                            <td><strong><c:out value="${d.produitReference}"/></strong><br><small><c:out value="${d.produitDesignation}"/></small></td>
                            <td><span class="badge">${d.typeDemande}</span></td>
                            <td class="num">${d.quantiteTheorique}</td>
                            <td class="num">${d.quantiteObservee}</td>
                            <td class="num"><strong>${d.difference}</strong></td>
                            <td><span class="badge badge-${fn:toLowerCase(d.statut)}"><c:out value="${d.statut}"/></span></td>
                            <td>
                                <c:if test="${u.role eq 'ADMINISTRATEUR' and d.statut eq 'EN_ATTENTE_APPROBATION'}">
                                    <form method="post" action="${ctx}/stock" class="no-print">
                                        <input type="hidden" name="action" value="decider-correction">
                                        <input type="hidden" name="idCorrection" value="${d.idCorrection}">
                                        <input type="text" name="motifDecision" placeholder="Motif" style="margin-bottom:6px;">
                                        <button class="btn btn-sm btn-ok" type="submit" name="decision" value="approuver">Approuver</button>
                                        <button class="btn btn-sm btn-danger" type="submit" name="decision" value="rejeter">Rejeter</button>
                                    </form>
                                </c:if>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty corrections}">
                        <tr><td colspan="8" class="empty">Aucune demande de correction.</td></tr>
                    </c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <div>
        <c:if test="${u.role eq 'MAGASINIER' or u.role eq 'ADMINISTRATEUR'}">
            <div class="card">
                <h2>Demander une correction</h2>
                <form method="post" action="${ctx}/stock">
                    <input type="hidden" name="action" value="demande-correction">
                    <div class="field" style="margin-bottom:10px;">
                        <label for="idProduitCorr">Produit *</label>
                        <select id="idProduitCorr" name="idProduit" required>
                            <option value="">— Sélectionner —</option>
                            <c:forEach var="p" items="${produits}">
                                <option value="${p.idProduit}"><c:out value="${p.reference}"/> — <c:out value="${p.designation}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="field" style="margin-bottom:10px;">
                        <label for="typeDemande">Type de demande *</label>
                        <select id="typeDemande" name="typeDemande" required>
                            <option value="CORRECTION_STOCK">Correction de stock (quantité observée)</option>
                            <option value="LIBERATION_QUARANTAINE">Libération de quarantaine (quantité libérée)</option>
                            <option value="MISE_AU_REBUT_QUARANTAINE">Mise au rebut quarantaine (quantité détruite)</option>
                        </select>
                    </div>
                    <div class="field" style="margin-bottom:10px;">
                        <label for="quantiteCorr">Quantité concernée *</label>
                        <input type="number" id="quantiteCorr" name="quantite" min="0" required>
                    </div>
                    <div class="field" style="margin-bottom:10px;">
                        <label for="justification">Justification *</label>
                        <textarea id="justification" name="justification" required></textarea>
                    </div>
                    <c:if test="${u.role eq 'ADMINISTRATEUR'}">
                        <label class="checkline" style="margin-bottom:12px;">
                            <input type="checkbox" name="validerDirectement" value="true">
                            Appliquer directement (sans approbation)
                        </label>
                    </c:if>
                    <button class="btn btn-primary" type="submit">Envoyer la demande</button>
                </form>
            </div>
        </c:if>

        <div class="card">
            <h2>Réservations actives</h2>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>Commande</th><th>Produit</th><th class="num">Restant</th><th>Expiration</th><th>Statut</th></tr></thead>
                    <tbody>
                    <c:forEach var="r" items="${reservations}">
                        <tr>
                            <td><a href="${ctx}/commandes?id=${r.idCommande}"><c:out value="${r.commandeNumero}"/></a></td>
                            <td><strong><c:out value="${r.produitReference}"/></strong><br><small><c:out value="${r.produitDesignation}"/></small></td>
                            <td class="num">${r.quantiteRestante}</td>
                            <td class="nowrap"><fmt:formatDate value="${r.dateExpiration}" pattern="dd/MM/yyyy HH:mm"/></td>
                            <td><span class="badge ${r.expireeMaintenant ? 'badge-haute' : 'badge-actif'}"><c:out value="${r.statut}"/></span></td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty reservations}">
                        <tr><td colspan="5" class="empty">Aucune réservation.</td></tr>
                    </c:if>
                    </tbody>
                </table>
            </div>
            <p class="muted mt-16 mb-0">Les réservations expirent après 7 jours (D084) et sont alors libérées automatiquement.</p>
        </div>

        <div class="card">
            <h2>Alertes de stock</h2>
            <c:forEach var="p" items="${alertesStock}">
                <div class="flex-between" style="padding:7px 0;border-bottom:1px solid var(--line);">
                    <div>
                        <a href="${ctx}/produits?id=${p.idProduit}"><strong><c:out value="${p.reference}"/></strong></a><br>
                        <small><c:out value="${p.designation}"/></small>
                    </div>
                    <div class="right">
                        <span class="badge badge-haute">${p.stockPhysique} / ${p.stockMinimum}</span><br>
                        <small>suggéré : ${p.quantiteAchatSuggeree}</small>
                    </div>
                </div>
            </c:forEach>
            <c:if test="${empty alertesStock}">
                <p class="muted mb-0">Aucune alerte.</p>
            </c:if>
        </div>
    </div>
</div>

<%@ include file="../includes/footer.jspf" %>

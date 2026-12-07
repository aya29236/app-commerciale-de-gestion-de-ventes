<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Commandes d'achat"/>
<c:set var="activeMenu" value="achats"/>
<%@ include file="../includes/header.jspf" %>

<div class="two-col">
    <div class="card">
        <div class="card-head">
            <h2>Commandes fournisseurs</h2>
            <form method="get" action="${ctx}/achats" class="inline">
                <select name="statut" onchange="this.form.submit()">
                    <option value="">Tous les statuts</option>
                    <option value="BROUILLON" ${param.statut eq 'BROUILLON' ? 'selected' : ''}>Brouillon</option>
                    <option value="EN_ATTENTE_APPROBATION" ${param.statut eq 'EN_ATTENTE_APPROBATION' ? 'selected' : ''}>En attente d'approbation</option>
                    <option value="APPROUVE" ${param.statut eq 'APPROUVE' ? 'selected' : ''}>Approuvée</option>
                    <option value="RECEPTIONNE" ${param.statut eq 'RECEPTIONNE' ? 'selected' : ''}>Réceptionnée</option>
                    <option value="CLOTURE" ${param.statut eq 'CLOTURE' ? 'selected' : ''}>Clôturée</option>
                    <option value="ANNULE" ${param.statut eq 'ANNULE' ? 'selected' : ''}>Annulée</option>
                </select>
            </form>
        </div>
        <div class="table-wrap">
            <table>
                <thead><tr><th>Numéro</th><th>Date</th><th>Fournisseur</th><th>Statut</th><th class="num">TTC</th><th></th></tr></thead>
                <tbody>
                <c:forEach var="a" items="${commandesAchat}">
                    <tr>
                        <td><a href="${ctx}/achats?id=${a.idCommandeAchat}"><strong><c:out value="${a.numero}"/></strong></a></td>
                        <td><fmt:formatDate value="${a.dateCommande}" pattern="dd/MM/yyyy"/></td>
                        <td><c:out value="${a.fournisseurNom}"/></td>
                        <td>
                            <span class="badge badge-${fn:toLowerCase(a.statut)}"><c:out value="${a.statut}"/></span>
                            <c:if test="${a.demandeAnnulation}"><span class="badge badge-haute">Annulation demandée</span></c:if>
                            <c:if test="${a.sousLivraisonAjustement and not a.sousLivraisonApprouvee}"><span class="badge badge-en_attente">Sous-livraison à approuver</span></c:if>
                        </td>
                        <td class="num money"><fmt:formatNumber value="${a.montantTtc}" minFractionDigits="3" maxFractionDigits="3"/></td>
                        <td><a class="btn btn-sm btn-ghost" href="${ctx}/achats?id=${a.idCommandeAchat}">Détail</a></td>
                    </tr>
                </c:forEach>
                <c:if test="${empty commandesAchat}">
                    <tr><td colspan="6" class="empty">Aucune commande d'achat.</td></tr>
                </c:if>
                </tbody>
            </table>
        </div>
    </div>

    <div>
        <c:if test="${u.role eq 'COMMERCIAL'}">
            <div class="card">
                <h2>Nouvelle commande d'achat</h2>
                <form method="post" action="${ctx}/achats">
                    <input type="hidden" name="action" value="creer">
                    <div class="field" style="margin-bottom:10px;">
                        <label for="idFournisseur">Fournisseur *</label>
                        <select id="idFournisseur" name="idFournisseur" required>
                            <option value="">— Sélectionner —</option>
                            <c:forEach var="f" items="${fournisseurs}">
                                <option value="${f.idFournisseur}"><c:out value="${f.raisonSociale}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="field" style="margin-bottom:10px;">
                        <label for="dateCommande">Date de la commande</label>
                        <input type="date" id="dateCommande" name="dateCommande">
                    </div>
                    <div class="field" style="margin-bottom:10px;">
                        <label>Lignes (produit et quantité)</label>
                        <div id="lignesAchat">
                            <div class="inline" style="margin-bottom:6px;">
                                <select name="idProduit" style="flex:2;">
                                    <option value="">— Produit —</option>
                                    <c:forEach var="p" items="${produits}">
                                        <option value="${p.idProduit}"><c:out value="${p.reference}"/> — <c:out value="${p.designation}"/></option>
                                    </c:forEach>
                                </select>
                                <input type="number" name="quantite" min="1" value="1" style="flex:1;">
                            </div>
                        </div>
                        <button type="button" class="btn btn-sm btn-ghost" onclick="ajouterLigneAchat()">+ Ajouter une ligne</button>
                    </div>
                    <label class="checkline" style="margin-bottom:12px;">
                        <input type="checkbox" name="soumettre" value="true">
                        Soumettre immédiatement à l'approbation de l'Administrateur
                    </label>
                    <button class="btn btn-primary" type="submit">Créer la commande d'achat</button>
                </form>
            </div>
        </c:if>

        <div class="card">
            <h2>Règles</h2>
            <p class="muted mb-0">
                Le Commercial crée et soumet la commande d'achat ; l'Administrateur l'approuve.
                Toute annulation ou sous-livraison doit être approuvée par l'Administrateur (W05, D065).
            </p>
        </div>
    </div>
</div>

<script>
    function ajouterLigneAchat() {
        var cont = document.getElementById('lignesAchat');
        var copie = cont.firstElementChild.cloneNode(true);
        copie.querySelector('select').value = '';
        copie.querySelector('input').value = 1;
        cont.appendChild(copie);
    }
    (function () {
        var d = document.getElementById('dateCommande');
        if (d && !d.value) { d.value = new Date().toISOString().slice(0, 10); }
    })();
</script>

<%@ include file="../includes/footer.jspf" %>

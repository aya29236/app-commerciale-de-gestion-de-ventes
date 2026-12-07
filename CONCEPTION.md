# Dossier de Conception Technique et Fonctionnelle — GestVentes JEE

## 1. Architecture MVC stricte (conforme au cours JEE)

L'application suit strictement le modèle **JSP → Servlet → JavaBean → JDBC (PostgreSQL)** sans couche DAO ni Service Layer séparée (`D036`) :

- **Présentation (Vue)** : Pages JSP + JSTL sous `src/main/webapp/WEB-INF/views/`, utilisant `<jsp:useBean>`, `<jsp:setProperty>` et `<jsp:getProperty>` dans les vues adaptées, sans aucune requête SQL ni logique métier.
- **Contrôle** : Servlets étendant `HttpServlet` (`src/main/java/com/isgt/app/commerciale/servlets/`) avec `doGet()` pour les consultations, `doPost()` pour les modifications, `HttpSession` pour la session, `RequestDispatcher.forward()` pour les vues et redirection Post-Redirect-Get après mutation.
- **Modèle & Accès aux données** : JavaBeans (`src/main/java/com/isgt/app/commerciale/beans/`) portant les données, les règles métier et les requêtes JDBC (`PreparedStatement`, `ResultSet`, transactions explicites `setAutoCommit(false)` / `commit()` / `rollback()`).
- **Pool de connexions** : `DataSource` PostgreSQL géré par Apache Tomcat (`java:comp/env/jdbc/AppCommercialeDB` dans `META-INF/context.xml`), fourni par la classe utilitaire légère `Connexion.java`.

## 2. Modèle relationnel et mécanismes métier clés

Le schéma PostgreSQL complet (`src/main/resources/sql/schema.sql`, 31 tables) garantit l'intégrité référentielle et financière :

### 2.1 Gestion des livraisons partielles
- `commande` → `ligne_commande` (`1..N`) stocke pour chaque ligne `quantite_commandee`, `quantite_reservee`, `quantite_en_attente`, `quantite_livree` et `quantite_annulee`, avec la contrainte SQL :
  `CHECK (quantite_livree + quantite_annulee <= quantite_commandee)` et `CHECK (quantite_reservee + quantite_livree + quantite_annulee <= quantite_commandee)`.
- `bon_livraison` → `ligne_bon_livraison` (`1..N`) référence `ligne_commande(id_ligne_commande)`. Une même commande validée peut donc donner lieu à plusieurs bons de livraison successifs.
- Lors de la création d'un BL `BROUILLON`, le système vérifie que la quantité demandée ne dépasse pas `quantite_commandee - quantite_livree - quantite_annulee - quantites_en_brouillon`.
- À la confirmation (`CONFIRME`), une transaction atomique (`FOR UPDATE`) vérifie l'idempotence, déduit `produit.stock_physique`, consomme `reservation_stock` FIFO, met à jour `ligne_commande.quantite_livree` et fait évoluer `commande.statut` vers `EN_COURS_LIVRAISON` ou `LIVREE`.

### 2.2 Facturation exclusive des quantités livrées (sans double facturation)
- Conformément à `D001` et `D004`, le Comptable génère manuellement une facture depuis un BL `CONFIRME`.
- `facture_client` référence `bon_livraison(id_bl)`, protégé par l'index unique partiel :
  `CREATE UNIQUE INDEX uq_facture_bl_emise ON facture_client(id_bl) WHERE statut_document = 'EMISE';`
  ce qui interdit au niveau applicatif **et** SQL toute double facturation d'un même BL tout en préservant l'historique en cas d'annulation contrôlée (`W07`).
- Chaque `ligne_facture` copie la quantité livrée, le prix unitaire HT historique, le taux de TVA historique (`D079`) et la part proportionnelle de remise coupon de `ligne_commande`.

### 2.3 Règlements partiels, affectations FIFO et avoirs
- `paiement_client` enregistre chaque versement (`montant_total`, `montant_affecte`, `montant_non_affecte`, `statut`, `statut_affectation`).
- La table d'association `affectation_paiement` (`N..M` entre `paiement_client` et `facture_client`) autorise plusieurs paiements partiels sur une même facture et la ventilation d'un paiement sur plusieurs factures (manuelle ou automatique FIFO par `date_facture ASC`, `D083`).
- Tout excédent reste disponible dans `paiement_client.montant_non_affecte` (`D076`).
- Après chaque affectation, annulation (`D059`) ou émission d'avoir (`D069`), `FactureClient.recalculerSoldes()` recalcule `montant_paye`, `montant_avoirs`, `solde_restant` et `statut_paiement` (`NON_PAYEE`, `PARTIELLEMENT_PAYEE`, `PAYEE`).

### 2.4 Réservations 7 jours, réallocation FIFO et exposition de crédit (`O07`, `O08`)
- `reservation_stock` trace chaque lot réservé avec `date_expiration = date_creation + 7 jours`.
- `ReservationStock.traiterExpirations()` annule entièrement une commande expirée sans aucune livraison (`W01`) et libère uniquement les réservations expirées d'une commande partiellement livrée (`W06`).
- `ReservationStock.reallouerPourProduit()` réalloue les entrées de stock (réception achat ou retour apte) par ancienneté (`date_validation ASC`, puis `numero ASC`, `D071`/`D088`).
- `Client.calculerExposition()` affiche séparément la **valeur livrée non facturée** et le **reste à livrer**, ajoutés aux soldes impayés des factures émises et diminués des excédents d'avoirs non remboursés et paiements non affectés (`O08`).

## 3. Matrice des droits d'accès (RBAC fixe — 4 rôles)

| Fonctionnalité / Opération | Administrateur | Commercial | Magasinier | Comptable |
|---|:---:|:---:|:---:|:---:|
| Utilisateurs, rôles, paramètres TVA & moyens de paiement | ✔ | ✖ | ✖ | ✖ |
| Clients (création, modification, désactivation) | Consultation | ✔ | ✖ | Consultation |
| Catalogue produits, catégories, prix, désactivation (`O01`) | ✔ | Consultation | Consultation | Consultation |
| Commandes clients (création, validation, annulation, reliquat) | Consultation | ✔ | Consultation | Consultation |
| Exception de dépassement de crédit (`D086`) | Approbation / Refus | Demande à validation | ✖ | Recommandation |
| Coupons (proposition vs approbation/activation `D012`) | Supervision | Proposition | ✖ | Approbation / Activation |
| Bons de livraison (brouillon, confirmation `D007`, `D087`) | Consultation | Consultation | ✔ | Consultation |
| Retours clients & inspection (`W03`, `W04`) | Consultation | Consultation | ✔ | Consultation |
| Corrections de stock & libération/rebut quarantaine (`D066`, `O03`) | Approbation / Direct | ✖ | Demande | ✖ |
| Factures clients (génération, annulation motivée `W07`, `O06`) | Consultation | Consultation | ✖ | ✔ |
| Paiements clients (enregistrement, affectation vs annulation `D059`) | Annulation motivée | ✖ | ✖ | Enregistrement / Affectation |
| Avoirs clients (`O02`) | Annulation | Consultation | ✖ | Création / Émission |
| Remboursements (`D077`, `O05`) | Approbation / Refus | ✖ | ✖ | Demande & Exécution |
| Commandes d'achat & sous-livraison (`D051`, `W05`, `D065`) | Approbation | Création / Ajustement | Consultation | ✖ |
| Réceptions fournisseurs & surlivraison (`W11`) | Approbation surlivraison | Consultation | ✔ | Consultation |
| Factures fournisseurs (`O04`, `O11`) | Approbation écart | ✖ | ✖ | Enregistrement / Vérif |
| Rapports & exports PDF/Excel (`D080`) | Tous | Opérationnels | Opérationnels | Tous |
| Journal d'audit (`D062`) | Complet | ✖ | ✖ | Financier |

## 4. Diagrammes UML et modèles consolidés (Annexe D)

### 4.1 Modèle Conceptuel des Données (Entités & Cardinalités principales)

```mermaid
erDiagram
    UTILISATEUR ||--o{ COMMANDE : "cree"
    UTILISATEUR ||--o{ JOURNAL_AUDIT : "journalise"
    CLIENT ||--o{ COMMANDE : "passe"
    CLIENT ||--o{ PAIEMENT_CLIENT : "verse"
    CATEGORIE ||--o{ PRODUIT : "classe"
    TAUX_TVA ||--o{ PRODUIT : "taxe"
    PRODUIT ||--o{ HISTORIQUE_PRIX_PRODUIT : "historise"
    PRODUIT ||--o{ MOUVEMENT_STOCK : "trace"
    COMMANDE ||--|{ LIGNE_COMMANDE : "contient"
    PRODUIT ||--o{ LIGNE_COMMANDE : "reference"
    COMMANDE ||--o{ BON_LIVRAISON : "donne_lieu"
    LIGNE_COMMANDE ||--o{ RESERVATION_STOCK : "reserve"
    BON_LIVRAISON ||--|{ LIGNE_BL : "detaille"
    BON_LIVRAISON ||--o| FACTURE_CLIENT : "facture_emise_unique"
    BON_LIVRAISON ||--o{ BON_RETOUR : "origine_retour"
    FACTURE_CLIENT ||--|{ LIGNE_FACTURE : "contient"
    PAIEMENT_CLIENT ||--o{ AFFECTATION_PAIEMENT : "imputee_via"
    FACTURE_CLIENT ||--o{ AFFECTATION_PAIEMENT : "recoit"
    FACTURE_CLIENT ||--o{ AVOIR_CLIENT : "compense"
    AVOIR_CLIENT ||--o{ REMBOURSEMENT : "genere_excedent"
    FOURNISSEUR ||--o{ COMMANDE_ACHAT : "recoit"
    COMMANDE_ACHAT ||--|{ LIGNE_COMMANDE_ACHAT : "contient"
    COMMANDE_ACHAT ||--o{ BON_RECEPTION : "receptionne"
    BON_RECEPTION ||--o| FACTURE_FOURNISSEUR : "rapproche"
```

### 4.2 Diagrammes d'états (Cycles de vie)

```mermaid
stateDiagram-v2
    [*] --> EN_ATTENTE : "Création Commercial"
    EN_ATTENTE --> ANNULEE : "Annulation avant validation"
    EN_ATTENTE --> VALIDEE : "Validation + réservation stock"
    VALIDEE --> EN_COURS_LIVRAISON : "1er BL confirmé (partiel)"
    VALIDEE --> LIVREE : "BL complet confirmé"
    VALIDEE --> CLOTUREE_PARTIELLEMENT : "Annulation reliquat (W02)"
    VALIDEE --> ANNULEE : "Expiration 7j sans livraison (W01)"
    EN_COURS_LIVRAISON --> LIVREE : "Solde livré"
    EN_COURS_LIVRAISON --> CLOTUREE_PARTIELLEMENT : "Annulation reliquat (W02)"
```

```mermaid
stateDiagram-v2
    [*] --> BROUILLON : "Préparation BL Magasinier"
    BROUILLON --> CONFIRME : "Confirmation atomique (D043, D073)"
    CONFIRME --> [*] : "Immuable"
```

```mermaid
stateDiagram-v2
    [*] --> EMISE : "Génération manuelle Comptable (D004)"
    EMISE --> ANNULEE : "Annulation motivée sans liens actifs (W07, O06)"
```

### 4.3 Diagramme de séquence — Confirmation de BL et Facturation atomique

```mermaid
sequenceDiagram
    actor M as Magasinier
    actor C as Comptable
    participant S as Servlet (BL / Facture)
    participant B as JavaBean (BonLivraison / FactureClient)
    participant DB as PostgreSQL (JDBC Transaction)

    M->>S: POST /bons-livraison (action=confirmer)
    S->>B: BonLivraison.confirmer(idBl, M, ip)
    B->>DB: BEGIN + SELECT bon_livraison FOR UPDATE
    alt Déjà CONFIRME (idempotence)
        B-->>S: false (aucune double déduction)
    else BROUILLON
        B->>DB: UPDATE produit (stock_physique, stock_reserve)
        B->>DB: UPDATE reservation_stock & ligne_commande
        B->>DB: INSERT mouvement_stock (SORTIE_LIVRAISON)
        B->>DB: UPDATE bon_livraison = CONFIRME + commande.statut
        B->>DB: COMMIT
        B-->>S: true
    end

    C->>S: POST /factures (action=generer)
    S->>B: FactureClient.genererDepuisBl(idBl, date, C, ip)
    B->>DB: BEGIN + Vérif BL CONFIRME & sans facture EMISE
    B->>B: TvaCalculUtil (TVA par catégorie arrondie 3 déc.)
    B->>DB: INSERT facture_client + ligne_facture + journal_audit
    B->>DB: COMMIT
    B-->>S: idFacture
```


# Application commerciale de gestion des ventes

Application web JEE (Jakarta EE 11) de gestion commerciale : commandes, livraisons, retours,
facturation, règlements, avoirs, remboursements, achats, stock, tableaux de bord, exports et audit.

L'application respecte strictement l'architecture MVC du cours :

- **Vue** : JSP + JSTL (`src/main/webapp/WEB-INF/views`), aucune règle métier dans les vues.
- **Contrôleur** : Servlets (`src/main/java/.../servlets`), orchestration et contrôle d'accès.
- **Modèle** : JavaBeans (`src/main/java/.../beans`) contenant les règles métier et l'accès JDBC.
- **Pas de couche DAO/Service**, pas de Spring, pas d'Hibernate/JPA.
- **Base** : PostgreSQL, pool JDBC déclaré dans Tomcat (JNDI `jdbc/AppCommercialeDB`).

## Prérequis

| Outil | Version utilisée |
|---|---|
| JDK | 17 |
| Maven | 3.9+ (ou Maven intégré à NetBeans) |
| PostgreSQL | 18 (port 5432) |
| Tomcat | 11.0.x |
| Navigateur | Chrome / Edge / Firefox récent |

## Base de données

1. Créer la base :

   ```sql
   CREATE DATABASE app_commerciale;
   ```

2. Appliquer le schéma (36 tables) puis le jeu de démonstration :

   ```powershell
   $env:PGPASSWORD='CHANGE_ME'
   & 'C:\Program Files\PostgreSQL\18\bin\psql.exe' -h localhost -U postgres -d app_commerciale -f src/main/resources/sql/schema.sql
   & 'C:\Program Files\PostgreSQL\18\bin\psql.exe' -h localhost -U postgres -d app_commerciale -f src/main/resources/sql/seed.sql
   ```

3. Configurer les identifiants PostgreSQL localement (remplacer `CHANGE_ME` par votre mot de passe réel sans le commiter) :
   - `src/main/webapp/META-INF/context.xml` : DataSource JNDI Tomcat `jdbc/AppCommercialeDB` (utilisateur `postgres`, mot de passe `CHANGE_ME`) ;
   - `src/main/resources/db.properties` : configuration JDBC de secours lorsque JNDI n'est pas disponible (ou passer `-Dapp.db.password=VOTRE_MOT_DE_PASSE` au lancement Maven).

Le pilote `postgresql-42.7.4.jar` doit être présent dans `$CATALINA_HOME/lib`
(ou est embarqué dans le WAR par Maven).

## Construction et déploiement

```powershell
mvn clean package
```

Copier `target/app-commerciale-de-gestion-de-ventes-1.0-SNAPSHOT.war` dans
`$CATALINA_HOME/webapps/app-commerciale-de-gestion-de-ventes.war`, puis démarrer Tomcat.

Ouvrir : <http://localhost:8080/app-commerciale-de-gestion-de-ventes/connexion>

Au premier démarrage, si la table `utilisateur` est vide, `AppStartupListener` crée les
quatre comptes de démonstration ci-dessous.

## Comptes de démonstration

| Rôle | E-mail | Mot de passe |
|---|---|---|
| Administrateur | `admin@entreprise.local` | `Admin123!` |
| Commercial | `commercial@entreprise.local` | `Comm123!` |
| Magasinier | `magasinier@entreprise.local` | `Maga123!` |
| Comptable | `comptable@entreprise.local` | `Comp123!` |

Chaque utilisateur possède **exactement un rôle** (O01). Les mots de passe sont hachés en
PBKDF2-HMAC-SHA256 avec sel aléatoire.

## Modules et droits

| Module | Administrateur | Commercial | Magasinier | Comptable |
|---|:---:|:---:|:---:|:---:|
| Tableau de bord | ✔ | ✔ | ✔ | ✔ |
| Clients / catalogue / catégories | ✔ | ✔ | consultation | consultation |
| Commandes clients, coupons | ✔ | ✔ | – | approbation coupons |
| Bons de livraison, retours | – | – | ✔ | – |
| Stock, réservations, corrections | ✔ | – | ✔ | – |
| Achats, fournisseurs, réceptions | ✔ (approbations) | ✔ | ✔ (réceptions) | – |
| Factures clients, avoirs, paiements, remboursements | ✔ (annulations) | – | – | ✔ |
| Factures fournisseurs | – | – | – | ✔ |
| Rapports / exports | ✔ | opérationnels | opérationnels | ✔ (dont financiers) |
| Journal d'audit | ✔ | – | – | financier |
| Paramètres TVA, utilisateurs | ✔ | – | – | – |

Le contrôle est appliqué côté serveur (`AuthFilter`, `SecurityUtil.hasRole`) **et** dans
chaque méthode métier sensible.

## Règles métier principales

- **O01** : un seul rôle par utilisateur ; historique des taux de TVA conservé sur les documents.
- **O02** : annulation d'avoir réservée à l'Administrateur ; facture annulée par le Comptable avec motif.
- **O03** : stock physique, réservé, disponible et quarantaine séparés ; seuls les retours aptes réintègrent le stock.
- **O05** : remboursement en trois temps (demande Comptable → approbation Administrateur → exécution Comptable).
- **O06** : annulation de facture bloquée en présence de paiements affectés actifs, d'avoirs actifs ou de remboursements actifs.
- **O07** : réservations de stock valables 7 jours ; traitement des expirations depuis le module Stock.
- **O08** : contrôle du plafond de crédit à la validation d'une commande, avec demande d'exception.
- **O09** : coupons cumulables appliqués séquentiellement par identifiant sur le HT restant,
  plafonnés au sous-total, répartis au prorata des lignes, TVA arrondie par taux à 3 décimales (HALF_UP).
- **O11** : réception avec sous-livraison (ajustement + approbation) et surlivraison (justification + approbation Admin).
- **O12** : statuts et transitions contrôlés ; pas d'état `EN_INSPECTION` ; BL uniquement `BROUILLON`/`CONFIRME`.

## Tests

```powershell
# Tests unitaires (les tests d'intégration DB sont ignorés si le mot de passe reste CHANGE_ME)
mvn test

# Suite complète incluant les tests d'intégration PostgreSQL
mvn test -Dapp.db.password=VOTRE_MOT_DE_PASSE
```

18 tests JUnit 5 couvrent :

- `TvaCalculUtilTest` (8 tests) : TVA simple, TVA multi-taux, arrondi `HALF_UP` à 3 décimales, coupons séquentiels sur montant restant, plafonnement, ventilation proportionnelle, frais de livraison taxés au taux de la commande ;
- `PasswordUtilTest` (4 tests) : hachage et vérification PBKDF2 et SHA-256 ;
- `SecurityUtilTest` (3 tests) : utilitaires de validation (`parseIntOrDefault`, `parseBigDecimalOrDefault`, `trimOrNull`) ;
- `WorkflowMetierIntegrationTest` (3 tests d'intégration PostgreSQL) : workflows métier bout-en-bout (commandes, livraisons/facturations/paiements, retours/avoirs).

## Scénarios de recette vérifiés manuellement

1. Connexion des quatre rôles et redirection vers le tableau de bord correspondant.
2. Commande avec stock suffisant → validation → réservation ; BL brouillon → confirmation → déduction atomique du stock.
3. Génération d'une facture depuis un BL confirmé ; blocage d'une seconde facturation du même BL.
4. Paiement partiel affecté en FIFO ; solde et statut de paiement recalculés.
5. Avoir inférieur au solde, puis avoir supérieur au solde avec excédent remboursable.
6. Remboursement : demande Comptable → approbation Administrateur → exécution Comptable ; blocage du double remboursement.
7. Commande avec stock partiel (réservation du disponible, reliquat en attente) et commande bloquée par le plafond de crédit.
8. Commande d'achat → approbation → réception sous-livrée (ajustement + approbation) et surlivrée (approbation Admin) → facture fournisseur.
9. Retour client : classification bon état / endommagé, réintégration des seuls articles aptes, traçabilité des mouvements.
10. Contrôles d'accès (403), pages d'erreur, exports PDF/Excel et journal d'audit.

## Stack technique et architecture

- **Architecture JEE MVC stricte** : `JSP → Servlet → JavaBean → JDBC` (sans framework externe type Spring ou Hibernate), avec utilisation de `<jsp:useBean>`, `<jsp:setProperty>` et `<jsp:getProperty>`.
- **Plateforme** : Java 17, Jakarta EE 11 (`web.xml` 6.0), JSTL 3.0.1, Apache Tomcat 11, PostgreSQL 18 (`postgresql` 42.7.4).
- **Exports & tests** : OpenPDF 1.3.39 (PDF), Apache POI OOXML 5.2.5 (Excel), JUnit Jupiter 5.10.2.
- **Conception détaillée** : consulter [CONCEPTION.md](CONCEPTION.md) pour l'architecture, les workflows partiels (livraison, facturation, paiement), la matrice RBAC et les diagrammes UML Mermaid (ER, états, séquence).
- **Fonctionnalités clés récentes** : modification des commandes en attente (`UC26`), brouillons de bons de livraison (`UC50`), historique client des avoirs et remboursements (`UC77`), filtrage d'authentification et journal d'audit.

## Arborescence utile

```text
pom.xml                       Configuration Maven WAR (Java 17, Jakarta EE 11, dépendances)
CONCEPTION.md                 Documentation d'architecture, RBAC et diagrammes Mermaid
src/main/java/com/isgt/app/commerciale/
  beans/                      JavaBeans métier + accès JDBC
  servlets/                   Contrôleurs MVC et filtre d'authentification
  utils/                      Connexion JNDI/JDBC, calculs TVA, sécurité, exports PDF/Excel, numérotation
src/main/resources/
  db.properties               Configuration JDBC de secours (mot de passe CHANGE_ME par défaut)
  sql/schema.sql              Schéma PostgreSQL (36 tables)
  sql/seed.sql                Données de démonstration (TVA, catégories, clients, produits…)
src/main/webapp/
  index.html                  Redirection d'entrée vers /connexion
  META-INF/context.xml        DataSource JNDI Tomcat (jdbc/AppCommercialeDB)
  WEB-INF/web.xml             Descripteur Jakarta EE, pages d'erreur (403, 404, 500)
  WEB-INF/views/              JSP organisées par module (achats, admin, clients, finance, livraisons, stock…)
  assets/css/                 Feuille de style unique
src/test/java/                Tests unitaires et tests d'intégration PostgreSQL (JUnit 5)
```

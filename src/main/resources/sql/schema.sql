-- =============================================================================
-- Schéma PostgreSQL — Application Commerciale de Gestion des Ventes (JEE)
-- Conforme Master Conception v1.0/v2.0 (D001-D089, W01-W11, O01-O12)
-- =============================================================================

CREATE TABLE IF NOT EXISTS utilisateur (
    id_utilisateur SERIAL PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    email VARCHAR(180) NOT NULL UNIQUE,
    mot_de_passe_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('ADMINISTRATEUR', 'COMMERCIAL', 'MAGASINIER', 'COMPTABLE')),
    actif BOOLEAN NOT NULL DEFAULT TRUE,
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    dernier_login TIMESTAMP
);

CREATE TABLE IF NOT EXISTS jeton_reinitialisation (
    id_jeton SERIAL PRIMARY KEY,
    id_utilisateur INTEGER NOT NULL REFERENCES utilisateur(id_utilisateur),
    jeton_hash VARCHAR(255) NOT NULL UNIQUE,
    date_expiration TIMESTAMP NOT NULL,
    utilise BOOLEAN NOT NULL DEFAULT FALSE,
    date_utilisation TIMESTAMP,
    cree_par_admin BOOLEAN NOT NULL DEFAULT FALSE,
    id_admin_initiateur INTEGER REFERENCES utilisateur(id_utilisateur),
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS journal_audit (
    id_audit SERIAL PRIMARY KEY,
    id_utilisateur INTEGER REFERENCES utilisateur(id_utilisateur),
    acteur_email VARCHAR(180),
    acteur_role VARCHAR(20),
    action VARCHAR(80) NOT NULL,
    type_objet VARCHAR(60) NOT NULL,
    id_objet INTEGER,
    reference_objet VARCHAR(80),
    details TEXT,
    adresse_ip VARCHAR(64),
    date_evenement TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_audit_date ON journal_audit(date_evenement DESC);
CREATE INDEX IF NOT EXISTS idx_audit_acteur ON journal_audit(id_utilisateur);
CREATE INDEX IF NOT EXISTS idx_audit_objet ON journal_audit(type_objet, id_objet);

CREATE TABLE IF NOT EXISTS compteur_document (
    type_document VARCHAR(30) NOT NULL,
    annee INTEGER NOT NULL,
    dernier_numero INTEGER NOT NULL DEFAULT 0 CHECK (dernier_numero >= 0),
    PRIMARY KEY (type_document, annee)
);

CREATE TABLE IF NOT EXISTS taux_tva (
    id_tva SERIAL PRIMARY KEY,
    code VARCHAR(30) NOT NULL UNIQUE,
    libelle VARCHAR(100) NOT NULL,
    taux NUMERIC(6,3) NOT NULL CHECK (taux >= 0 AND taux <= 100),
    actif BOOLEAN NOT NULL DEFAULT TRUE,
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS historique_taux_tva (
    id_historique SERIAL PRIMARY KEY,
    id_tva INTEGER NOT NULL REFERENCES taux_tva(id_tva),
    ancien_taux NUMERIC(6,3),
    nouveau_taux NUMERIC(6,3) NOT NULL,
    date_effet TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_utilisateur INTEGER REFERENCES utilisateur(id_utilisateur)
);

CREATE TABLE IF NOT EXISTS moyen_paiement (
    id_moyen SERIAL PRIMARY KEY,
    code VARCHAR(30) NOT NULL UNIQUE,
    libelle VARCHAR(100) NOT NULL,
    actif BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS client (
    id_client SERIAL PRIMARY KEY,
    type_client VARCHAR(20) NOT NULL CHECK (type_client IN ('PARTICULIER', 'PROFESSIONNEL')),
    raison_sociale VARCHAR(180) NOT NULL,
    adresse VARCHAR(255) NOT NULL,
    telephone VARCHAR(40) NOT NULL,
    email VARCHAR(180) NOT NULL,
    identifiant_fiscal VARCHAR(80),
    plafond_credit NUMERIC(14,3) NOT NULL DEFAULT 0 CHECK (plafond_credit >= 0),
    actif BOOLEAN NOT NULL DEFAULT TRUE,
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CHECK (type_client <> 'PROFESSIONNEL' OR (identifiant_fiscal IS NOT NULL AND length(trim(identifiant_fiscal)) > 0))
);

CREATE INDEX IF NOT EXISTS idx_client_nom ON client(raison_sociale);

CREATE TABLE IF NOT EXISTS categorie (
    id_categorie SERIAL PRIMARY KEY,
    nom VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255),
    actif BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS produit (
    id_produit SERIAL PRIMARY KEY,
    reference VARCHAR(60) NOT NULL UNIQUE,
    designation VARCHAR(180) NOT NULL,
    id_categorie INTEGER NOT NULL REFERENCES categorie(id_categorie),
    description TEXT,
    prix_achat NUMERIC(14,3) NOT NULL CHECK (prix_achat >= 0),
    prix_vente NUMERIC(14,3) NOT NULL CHECK (prix_vente >= 0),
    unite_mesure VARCHAR(30) NOT NULL DEFAULT 'Unité',
    stock_physique INTEGER NOT NULL DEFAULT 0 CHECK (stock_physique >= 0),
    stock_reserve INTEGER NOT NULL DEFAULT 0 CHECK (stock_reserve >= 0 AND stock_reserve <= stock_physique),
    stock_quarantaine INTEGER NOT NULL DEFAULT 0 CHECK (stock_quarantaine >= 0),
    stock_minimum INTEGER NOT NULL DEFAULT 0 CHECK (stock_minimum >= 0),
    id_taux_tva INTEGER NOT NULL REFERENCES taux_tva(id_tva),
    actif BOOLEAN NOT NULL DEFAULT TRUE,
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_produit_ref ON produit(reference);
CREATE INDEX IF NOT EXISTS idx_produit_designation ON produit(designation);

CREATE TABLE IF NOT EXISTS historique_prix_produit (
    id_historique_prix SERIAL PRIMARY KEY,
    id_produit INTEGER NOT NULL REFERENCES produit(id_produit),
    prix_achat NUMERIC(14,3) NOT NULL CHECK (prix_achat >= 0),
    prix_vente NUMERIC(14,3) NOT NULL CHECK (prix_vente >= 0),
    date_effet TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_utilisateur INTEGER REFERENCES utilisateur(id_utilisateur)
);

CREATE TABLE IF NOT EXISTS coupon (
    id_coupon SERIAL PRIMARY KEY,
    code VARCHAR(40) NOT NULL UNIQUE,
    libelle VARCHAR(150) NOT NULL,
    type_coupon VARCHAR(20) NOT NULL CHECK (type_coupon IN ('ORDINAIRE', 'SPECIAL')),
    type_remise VARCHAR(20) NOT NULL CHECK (type_remise IN ('POURCENTAGE', 'MONTANT_FIXE')),
    valeur NUMERIC(14,3) NOT NULL CHECK (valeur > 0),
    limite_globale INTEGER CHECK (limite_globale IS NULL OR limite_globale > 0),
    utilisations_actuelles INTEGER NOT NULL DEFAULT 0 CHECK (utilisations_actuelles >= 0),
    date_expiration DATE,
    statut VARCHAR(30) NOT NULL DEFAULT 'EN_ATTENTE_APPROBATION'
        CHECK (statut IN ('EN_ATTENTE_APPROBATION', 'REJETE', 'APPROUVE', 'ACTIF', 'INACTIF', 'EXPIRE')),
    id_createur INTEGER NOT NULL REFERENCES utilisateur(id_utilisateur),
    id_approbateur INTEGER REFERENCES utilisateur(id_utilisateur),
    motif TEXT,
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS commande (
    id_commande SERIAL PRIMARY KEY,
    numero VARCHAR(40) NOT NULL UNIQUE,
    date_commande DATE NOT NULL DEFAULT CURRENT_DATE,
    id_client INTEGER NOT NULL REFERENCES client(id_client),
    id_utilisateur INTEGER NOT NULL REFERENCES utilisateur(id_utilisateur),
    statut VARCHAR(30) NOT NULL DEFAULT 'EN_ATTENTE'
        CHECK (statut IN ('EN_ATTENTE', 'VALIDEE', 'EN_COURS_LIVRAISON', 'LIVREE', 'ANNULEE', 'CLOTUREE_PARTIELLEMENT')),
    frais_livraison_ht NUMERIC(14,3) NOT NULL DEFAULT 0 CHECK (frais_livraison_ht >= 0),
    id_taux_tva_livraison INTEGER REFERENCES taux_tva(id_tva),
    taux_tva_livraison NUMERIC(6,3) NOT NULL DEFAULT 0 CHECK (taux_tva_livraison >= 0),
    sous_total_ht NUMERIC(14,3) NOT NULL DEFAULT 0,
    remise_totale_ht NUMERIC(14,3) NOT NULL DEFAULT 0,
    montant_ht NUMERIC(14,3) NOT NULL DEFAULT 0,
    montant_tva NUMERIC(14,3) NOT NULL DEFAULT 0,
    montant_ttc NUMERIC(14,3) NOT NULL DEFAULT 0,
    exception_credit_statut VARCHAR(20) NOT NULL DEFAULT 'AUCUNE'
        CHECK (exception_credit_statut IN ('AUCUNE', 'EN_ATTENTE', 'RECOMMANDEE', 'APPROUVEE', 'REFUSEE')),
    exception_credit_motif TEXT,
    id_recommandant_credit INTEGER REFERENCES utilisateur(id_utilisateur),
    id_approbateur_credit INTEGER REFERENCES utilisateur(id_utilisateur),
    date_validation TIMESTAMP,
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_commande_client ON commande(id_client);
CREATE INDEX IF NOT EXISTS idx_commande_statut ON commande(statut);
CREATE INDEX IF NOT EXISTS idx_commande_date ON commande(date_commande DESC);

CREATE TABLE IF NOT EXISTS ligne_commande (
    id_ligne_commande SERIAL PRIMARY KEY,
    id_commande INTEGER NOT NULL REFERENCES commande(id_commande) ON DELETE CASCADE,
    id_produit INTEGER NOT NULL REFERENCES produit(id_produit),
    quantite_commandee INTEGER NOT NULL CHECK (quantite_commandee > 0),
    quantite_reservee INTEGER NOT NULL DEFAULT 0 CHECK (quantite_reservee >= 0),
    quantite_en_attente INTEGER NOT NULL DEFAULT 0 CHECK (quantite_en_attente >= 0),
    quantite_livree INTEGER NOT NULL DEFAULT 0 CHECK (quantite_livree >= 0),
    quantite_annulee INTEGER NOT NULL DEFAULT 0 CHECK (quantite_annulee >= 0),
    prix_unitaire_ht NUMERIC(14,3) NOT NULL CHECK (prix_unitaire_ht >= 0),
    taux_tva NUMERIC(6,3) NOT NULL CHECK (taux_tva >= 0),
    remise_allouee_ht NUMERIC(14,3) NOT NULL DEFAULT 0 CHECK (remise_allouee_ht >= 0),
    CHECK (quantite_livree + quantite_annulee <= quantite_commandee),
    CHECK (quantite_reservee + quantite_livree + quantite_annulee <= quantite_commandee)
);

CREATE TABLE IF NOT EXISTS utilisation_coupon (
    id_utilisation SERIAL PRIMARY KEY,
    id_coupon INTEGER NOT NULL REFERENCES coupon(id_coupon),
    id_commande INTEGER NOT NULL REFERENCES commande(id_commande) ON DELETE CASCADE,
    id_client INTEGER NOT NULL REFERENCES client(id_client),
    montant_remise_ht NUMERIC(14,3) NOT NULL DEFAULT 0 CHECK (montant_remise_ht >= 0),
    date_utilisation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (id_coupon, id_client)
);

CREATE TABLE IF NOT EXISTS reservation_stock (
    id_reservation SERIAL PRIMARY KEY,
    id_commande INTEGER NOT NULL REFERENCES commande(id_commande),
    id_ligne_commande INTEGER NOT NULL REFERENCES ligne_commande(id_ligne_commande),
    id_produit INTEGER NOT NULL REFERENCES produit(id_produit),
    quantite_initiale INTEGER NOT NULL CHECK (quantite_initiale > 0),
    quantite_restante INTEGER NOT NULL CHECK (quantite_restante >= 0 AND quantite_restante <= quantite_initiale),
    statut VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (statut IN ('ACTIVE', 'CONSOMMEE', 'LIBEREE', 'EXPIREE')),
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    date_expiration TIMESTAMP NOT NULL,
    date_cloture TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_reservation_exp ON reservation_stock(statut, date_expiration);

CREATE TABLE IF NOT EXISTS mouvement_stock (
    id_mouvement SERIAL PRIMARY KEY,
    id_produit INTEGER NOT NULL REFERENCES produit(id_produit),
    type_mouvement VARCHAR(30) NOT NULL CHECK (type_mouvement IN (
        'ENTREE_ACHAT', 'SORTIE_LIVRAISON', 'RETOUR_APTE', 'RETOUR_ENDOMMAGE',
        'MISE_EN_QUARANTAINE', 'LIBERATION_QUARANTAINE', 'REBUT_QUARANTAINE',
        'CORRECTION_POSITIVE', 'CORRECTION_NEGATIVE', 'RESERVATION', 'LIBERATION_RESERVATION', 'IMPORT_INITIAL'
    )),
    quantite INTEGER NOT NULL CHECK (quantite > 0),
    stock_physique_avant INTEGER NOT NULL,
    stock_physique_apres INTEGER NOT NULL,
    type_document VARCHAR(40),
    id_document INTEGER,
    reference_document VARCHAR(60),
    motif TEXT,
    id_utilisateur INTEGER REFERENCES utilisateur(id_utilisateur),
    date_mouvement TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_mvt_produit ON mouvement_stock(id_produit, date_mouvement DESC);

CREATE TABLE IF NOT EXISTS demande_correction_stock (
    id_correction SERIAL PRIMARY KEY,
    numero VARCHAR(40) NOT NULL UNIQUE,
    type_demande VARCHAR(30) NOT NULL DEFAULT 'CORRECTION_STOCK'
        CHECK (type_demande IN ('CORRECTION_STOCK', 'LIBERATION_QUARANTAINE', 'MISE_AU_REBUT_QUARANTAINE')),
    id_produit INTEGER NOT NULL REFERENCES produit(id_produit),
    quantite_theorique INTEGER NOT NULL,
    quantite_observee INTEGER NOT NULL,
    difference INTEGER NOT NULL,
    justification TEXT NOT NULL,
    statut VARCHAR(30) NOT NULL DEFAULT 'EN_ATTENTE_APPROBATION'
        CHECK (statut IN ('EN_ATTENTE_APPROBATION', 'VALIDEE', 'REJETEE')),
    motif_decision TEXT,
    id_demandeur INTEGER NOT NULL REFERENCES utilisateur(id_utilisateur),
    id_approbateur INTEGER REFERENCES utilisateur(id_utilisateur),
    date_demande TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    date_decision TIMESTAMP
);

CREATE TABLE IF NOT EXISTS bon_livraison (
    id_bl SERIAL PRIMARY KEY,
    numero VARCHAR(40) NOT NULL UNIQUE,
    date_bl DATE NOT NULL DEFAULT CURRENT_DATE,
    id_commande INTEGER NOT NULL REFERENCES commande(id_commande),
    id_client INTEGER NOT NULL REFERENCES client(id_client),
    statut VARCHAR(20) NOT NULL DEFAULT 'BROUILLON' CHECK (statut IN ('BROUILLON', 'CONFIRME')),
    frais_livraison_ht NUMERIC(14,3) NOT NULL DEFAULT 0 CHECK (frais_livraison_ht >= 0),
    taux_tva_livraison NUMERIC(6,3) NOT NULL DEFAULT 0 CHECK (taux_tva_livraison >= 0),
    id_magasinier INTEGER NOT NULL REFERENCES utilisateur(id_utilisateur),
    date_confirmation TIMESTAMP,
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS ligne_bon_livraison (
    id_ligne_bl SERIAL PRIMARY KEY,
    id_bl INTEGER NOT NULL REFERENCES bon_livraison(id_bl) ON DELETE CASCADE,
    id_ligne_commande INTEGER NOT NULL REFERENCES ligne_commande(id_ligne_commande),
    id_produit INTEGER NOT NULL REFERENCES produit(id_produit),
    quantite_livree INTEGER NOT NULL CHECK (quantite_livree > 0),
    prix_unitaire_ht NUMERIC(14,3) NOT NULL CHECK (prix_unitaire_ht >= 0),
    taux_tva NUMERIC(6,3) NOT NULL CHECK (taux_tva >= 0),
    UNIQUE (id_bl, id_ligne_commande)
);

CREATE TABLE IF NOT EXISTS bon_retour (
    id_retour SERIAL PRIMARY KEY,
    numero VARCHAR(40) NOT NULL UNIQUE,
    date_retour DATE NOT NULL DEFAULT CURRENT_DATE,
    id_bl INTEGER NOT NULL REFERENCES bon_livraison(id_bl),
    id_client INTEGER NOT NULL REFERENCES client(id_client),
    statut VARCHAR(20) NOT NULL DEFAULT 'BROUILLON' CHECK (statut IN ('BROUILLON', 'VALIDE', 'REJETE')),
    motif TEXT NOT NULL,
    motif_decision TEXT,
    id_magasinier INTEGER NOT NULL REFERENCES utilisateur(id_utilisateur),
    date_decision TIMESTAMP,
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS ligne_retour (
    id_ligne_retour SERIAL PRIMARY KEY,
    id_retour INTEGER NOT NULL REFERENCES bon_retour(id_retour) ON DELETE CASCADE,
    id_ligne_bl INTEGER NOT NULL REFERENCES ligne_bon_livraison(id_ligne_bl),
    id_produit INTEGER NOT NULL REFERENCES produit(id_produit),
    quantite_retournee INTEGER NOT NULL CHECK (quantite_retournee > 0),
    classification VARCHAR(20) NOT NULL CHECK (classification IN ('BON_ETAT', 'ENDOMMAGE', 'QUARANTAINE')),
    quantite_creditee INTEGER NOT NULL DEFAULT 0 CHECK (quantite_creditee >= 0 AND quantite_creditee <= quantite_retournee)
);

CREATE TABLE IF NOT EXISTS facture_client (
    id_facture SERIAL PRIMARY KEY,
    numero VARCHAR(40) NOT NULL UNIQUE,
    date_facture DATE NOT NULL DEFAULT CURRENT_DATE,
    id_bl INTEGER NOT NULL REFERENCES bon_livraison(id_bl),
    id_commande INTEGER NOT NULL REFERENCES commande(id_commande),
    id_client INTEGER NOT NULL REFERENCES client(id_client),
    sous_total_ht NUMERIC(14,3) NOT NULL,
    remise_ht NUMERIC(14,3) NOT NULL DEFAULT 0,
    frais_livraison_ht NUMERIC(14,3) NOT NULL DEFAULT 0,
    taux_tva_livraison NUMERIC(6,3) NOT NULL DEFAULT 0,
    montant_ht NUMERIC(14,3) NOT NULL,
    montant_tva NUMERIC(14,3) NOT NULL,
    montant_ttc NUMERIC(14,3) NOT NULL CHECK (montant_ttc >= 0),
    montant_paye NUMERIC(14,3) NOT NULL DEFAULT 0 CHECK (montant_paye >= 0),
    montant_avoirs NUMERIC(14,3) NOT NULL DEFAULT 0 CHECK (montant_avoirs >= 0),
    solde_restant NUMERIC(14,3) NOT NULL CHECK (solde_restant >= 0),
    statut_document VARCHAR(20) NOT NULL DEFAULT 'EMISE' CHECK (statut_document IN ('EMISE', 'ANNULEE')),
    statut_paiement VARCHAR(30) NOT NULL DEFAULT 'NON_PAYEE'
        CHECK (statut_paiement IN ('NON_PAYEE', 'PARTIELLEMENT_PAYEE', 'PAYEE')),
    motif_annulation TEXT,
    id_comptable INTEGER NOT NULL REFERENCES utilisateur(id_utilisateur),
    date_annulation TIMESTAMP,
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_facture_client ON facture_client(id_client);
CREATE INDEX IF NOT EXISTS idx_facture_statut ON facture_client(statut_document, statut_paiement);
CREATE UNIQUE INDEX IF NOT EXISTS uq_facture_bl_emise ON facture_client(id_bl) WHERE statut_document = 'EMISE';

CREATE TABLE IF NOT EXISTS ligne_facture (
    id_ligne_facture SERIAL PRIMARY KEY,
    id_facture INTEGER NOT NULL REFERENCES facture_client(id_facture) ON DELETE CASCADE,
    id_ligne_bl INTEGER NOT NULL REFERENCES ligne_bon_livraison(id_ligne_bl),
    id_produit INTEGER NOT NULL REFERENCES produit(id_produit),
    quantite_facturee INTEGER NOT NULL CHECK (quantite_facturee > 0),
    prix_unitaire_ht NUMERIC(14,3) NOT NULL,
    remise_ht NUMERIC(14,3) NOT NULL DEFAULT 0,
    taux_tva NUMERIC(6,3) NOT NULL,
    montant_ht NUMERIC(14,3) NOT NULL,
    montant_tva NUMERIC(14,3) NOT NULL,
    montant_ttc NUMERIC(14,3) NOT NULL
);

CREATE TABLE IF NOT EXISTS paiement_client (
    id_paiement SERIAL PRIMARY KEY,
    numero VARCHAR(40) NOT NULL UNIQUE,
    date_paiement DATE NOT NULL DEFAULT CURRENT_DATE,
    id_client INTEGER NOT NULL REFERENCES client(id_client),
    id_moyen_paiement INTEGER NOT NULL REFERENCES moyen_paiement(id_moyen),
    reference_externe VARCHAR(80),
    montant_total NUMERIC(14,3) NOT NULL CHECK (montant_total > 0),
    montant_affecte NUMERIC(14,3) NOT NULL DEFAULT 0 CHECK (montant_affecte >= 0 AND montant_affecte <= montant_total),
    montant_non_affecte NUMERIC(14,3) NOT NULL CHECK (montant_non_affecte >= 0),
    statut VARCHAR(20) NOT NULL DEFAULT 'ENREGISTRE' CHECK (statut IN ('ENREGISTRE', 'ANNULE')),
    statut_affectation VARCHAR(30) NOT NULL DEFAULT 'NON_AFFECTE'
        CHECK (statut_affectation IN ('NON_AFFECTE', 'PARTIELLEMENT_AFFECTE', 'TOTALEMENT_AFFECTE')),
    motif_annulation TEXT,
    id_comptable INTEGER NOT NULL REFERENCES utilisateur(id_utilisateur),
    id_annulateur INTEGER REFERENCES utilisateur(id_utilisateur),
    date_annulation TIMESTAMP,
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS affectation_paiement (
    id_affectation SERIAL PRIMARY KEY,
    id_paiement INTEGER NOT NULL REFERENCES paiement_client(id_paiement),
    id_facture INTEGER NOT NULL REFERENCES facture_client(id_facture),
    montant_affecte NUMERIC(14,3) NOT NULL CHECK (montant_affecte > 0),
    mode_affectation VARCHAR(20) NOT NULL CHECK (mode_affectation IN ('MANUEL', 'AUTOMATIQUE_FIFO')),
    statut VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (statut IN ('ACTIVE', 'ANNULEE')),
    date_affectation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_utilisateur INTEGER NOT NULL REFERENCES utilisateur(id_utilisateur)
);

CREATE TABLE IF NOT EXISTS avoir_client (
    id_avoir SERIAL PRIMARY KEY,
    numero VARCHAR(40) NOT NULL UNIQUE,
    date_avoir DATE NOT NULL DEFAULT CURRENT_DATE,
    id_facture INTEGER NOT NULL REFERENCES facture_client(id_facture),
    id_retour INTEGER REFERENCES bon_retour(id_retour),
    id_client INTEGER NOT NULL REFERENCES client(id_client),
    montant_ht NUMERIC(14,3) NOT NULL CHECK (montant_ht >= 0),
    montant_tva NUMERIC(14,3) NOT NULL CHECK (montant_tva >= 0),
    montant_ttc NUMERIC(14,3) NOT NULL CHECK (montant_ttc > 0),
    montant_applique_facture NUMERIC(14,3) NOT NULL DEFAULT 0 CHECK (montant_applique_facture >= 0),
    montant_excedent_remboursable NUMERIC(14,3) NOT NULL DEFAULT 0 CHECK (montant_excedent_remboursable >= 0),
    statut VARCHAR(20) NOT NULL DEFAULT 'BROUILLON' CHECK (statut IN ('BROUILLON', 'EMIS', 'ANNULE')),
    motif TEXT NOT NULL,
    motif_annulation TEXT,
    id_comptable INTEGER NOT NULL REFERENCES utilisateur(id_utilisateur),
    id_annulateur INTEGER REFERENCES utilisateur(id_utilisateur),
    date_emission TIMESTAMP,
    date_annulation TIMESTAMP,
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS ligne_avoir (
    id_ligne_avoir SERIAL PRIMARY KEY,
    id_avoir INTEGER NOT NULL REFERENCES avoir_client(id_avoir) ON DELETE CASCADE,
    id_ligne_facture INTEGER NOT NULL REFERENCES ligne_facture(id_ligne_facture),
    id_ligne_retour INTEGER REFERENCES ligne_retour(id_ligne_retour),
    id_produit INTEGER NOT NULL REFERENCES produit(id_produit),
    quantite_creditee INTEGER NOT NULL CHECK (quantite_creditee > 0),
    prix_unitaire_ht NUMERIC(14,3) NOT NULL,
    taux_tva NUMERIC(6,3) NOT NULL,
    montant_ht NUMERIC(14,3) NOT NULL,
    montant_tva NUMERIC(14,3) NOT NULL,
    montant_ttc NUMERIC(14,3) NOT NULL
);

CREATE TABLE IF NOT EXISTS remboursement (
    id_remboursement SERIAL PRIMARY KEY,
    numero VARCHAR(40) NOT NULL UNIQUE,
    date_demande DATE NOT NULL DEFAULT CURRENT_DATE,
    id_client INTEGER NOT NULL REFERENCES client(id_client),
    id_facture INTEGER REFERENCES facture_client(id_facture),
    id_avoir INTEGER REFERENCES avoir_client(id_avoir),
    montant NUMERIC(14,3) NOT NULL CHECK (montant > 0),
    statut VARCHAR(30) NOT NULL DEFAULT 'EN_ATTENTE_APPROBATION'
        CHECK (statut IN ('BROUILLON', 'EN_ATTENTE_APPROBATION', 'APPROUVE', 'REFUSE', 'EXECUTE', 'ANNULE')),
    motif TEXT NOT NULL,
    motif_decision TEXT,
    id_demandeur INTEGER NOT NULL REFERENCES utilisateur(id_utilisateur),
    id_approbateur INTEGER REFERENCES utilisateur(id_utilisateur),
    date_approbation TIMESTAMP,
    id_executeur INTEGER REFERENCES utilisateur(id_utilisateur),
    id_moyen_paiement INTEGER REFERENCES moyen_paiement(id_moyen),
    reference_execution VARCHAR(100),
    preuve_note TEXT,
    date_execution TIMESTAMP,
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS fournisseur (
    id_fournisseur SERIAL PRIMARY KEY,
    raison_sociale VARCHAR(180) NOT NULL,
    personne_contact VARCHAR(120) NOT NULL,
    telephone VARCHAR(40) NOT NULL,
    email VARCHAR(180) NOT NULL,
    adresse VARCHAR(255) NOT NULL,
    identifiant_fiscal VARCHAR(80) NOT NULL,
    actif BOOLEAN NOT NULL DEFAULT TRUE,
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS commande_achat (
    id_commande_achat SERIAL PRIMARY KEY,
    numero VARCHAR(40) NOT NULL UNIQUE,
    date_commande DATE NOT NULL DEFAULT CURRENT_DATE,
    id_fournisseur INTEGER NOT NULL REFERENCES fournisseur(id_fournisseur),
    statut VARCHAR(30) NOT NULL DEFAULT 'BROUILLON'
        CHECK (statut IN ('BROUILLON', 'EN_ATTENTE_APPROBATION', 'APPROUVE', 'RECEPTIONNE', 'CLOTURE', 'ANNULE')),
    demande_annulation BOOLEAN NOT NULL DEFAULT FALSE,
    motif_annulation TEXT,
    sous_livraison_ajustement BOOLEAN NOT NULL DEFAULT FALSE,
    sous_livraison_approuvee BOOLEAN NOT NULL DEFAULT FALSE,
    montant_ht NUMERIC(14,3) NOT NULL DEFAULT 0,
    montant_tva NUMERIC(14,3) NOT NULL DEFAULT 0,
    montant_ttc NUMERIC(14,3) NOT NULL DEFAULT 0,
    id_createur INTEGER NOT NULL REFERENCES utilisateur(id_utilisateur),
    id_approbateur INTEGER REFERENCES utilisateur(id_utilisateur),
    date_approbation TIMESTAMP,
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS ligne_commande_achat (
    id_ligne_ca SERIAL PRIMARY KEY,
    id_commande_achat INTEGER NOT NULL REFERENCES commande_achat(id_commande_achat) ON DELETE CASCADE,
    id_produit INTEGER NOT NULL REFERENCES produit(id_produit),
    quantite_commandee INTEGER NOT NULL CHECK (quantite_commandee > 0),
    quantite_initiale INTEGER NOT NULL CHECK (quantite_initiale > 0),
    quantite_recue INTEGER NOT NULL DEFAULT 0 CHECK (quantite_recue >= 0),
    prix_unitaire_ht NUMERIC(14,3) NOT NULL CHECK (prix_unitaire_ht >= 0),
    taux_tva NUMERIC(6,3) NOT NULL CHECK (taux_tva >= 0)
);

CREATE TABLE IF NOT EXISTS bon_reception (
    id_reception SERIAL PRIMARY KEY,
    numero VARCHAR(40) NOT NULL UNIQUE,
    date_reception DATE NOT NULL DEFAULT CURRENT_DATE,
    id_commande_achat INTEGER NOT NULL REFERENCES commande_achat(id_commande_achat),
    id_fournisseur INTEGER NOT NULL REFERENCES fournisseur(id_fournisseur),
    statut VARCHAR(20) NOT NULL DEFAULT 'BROUILLON' CHECK (statut IN ('BROUILLON', 'VALIDE')),
    type_ecart VARCHAR(20) NOT NULL DEFAULT 'EXACTE' CHECK (type_ecart IN ('EXACTE', 'SOUS_LIVRAISON', 'SURLIVRAISON')),
    surlivraison_approuvee BOOLEAN NOT NULL DEFAULT FALSE,
    justification_surlivraison TEXT,
    id_approbateur_surlivraison INTEGER REFERENCES utilisateur(id_utilisateur),
    date_approbation_surlivraison TIMESTAMP,
    id_magasinier INTEGER NOT NULL REFERENCES utilisateur(id_utilisateur),
    date_validation TIMESTAMP,
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS ligne_reception (
    id_ligne_reception SERIAL PRIMARY KEY,
    id_reception INTEGER NOT NULL REFERENCES bon_reception(id_reception) ON DELETE CASCADE,
    id_ligne_ca INTEGER NOT NULL REFERENCES ligne_commande_achat(id_ligne_ca),
    id_produit INTEGER NOT NULL REFERENCES produit(id_produit),
    quantite_commandee INTEGER NOT NULL CHECK (quantite_commandee > 0),
    quantite_recue_acceptee INTEGER NOT NULL DEFAULT 0 CHECK (quantite_recue_acceptee >= 0),
    quantite_endommagee_rejetee INTEGER NOT NULL DEFAULT 0 CHECK (quantite_endommagee_rejetee >= 0),
    excedent_surlivraison INTEGER NOT NULL DEFAULT 0 CHECK (excedent_surlivraison >= 0),
    motif_rejet TEXT
);

CREATE TABLE IF NOT EXISTS facture_fournisseur (
    id_facture_fournisseur SERIAL PRIMARY KEY,
    numero VARCHAR(40) NOT NULL UNIQUE,
    numero_fournisseur VARCHAR(60) NOT NULL,
    date_facture DATE NOT NULL DEFAULT CURRENT_DATE,
    id_commande_achat INTEGER NOT NULL REFERENCES commande_achat(id_commande_achat),
    id_reception INTEGER NOT NULL UNIQUE REFERENCES bon_reception(id_reception),
    id_fournisseur INTEGER NOT NULL REFERENCES fournisseur(id_fournisseur),
    montant_ht NUMERIC(14,3) NOT NULL CHECK (montant_ht >= 0),
    montant_tva NUMERIC(14,3) NOT NULL CHECK (montant_tva >= 0),
    montant_ttc NUMERIC(14,3) NOT NULL CHECK (montant_ttc >= 0),
    ecart_detecte BOOLEAN NOT NULL DEFAULT FALSE,
    ecart_details TEXT,
    statut VARCHAR(30) NOT NULL DEFAULT 'BROUILLON'
        CHECK (statut IN ('BROUILLON', 'EN_VERIFICATION', 'VALIDEE', 'REJETEE')),
    id_comptable INTEGER NOT NULL REFERENCES utilisateur(id_utilisateur),
    id_approbateur_ecart INTEGER REFERENCES utilisateur(id_utilisateur),
    justification_ecart TEXT,
    date_validation TIMESTAMP,
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS ligne_facture_fournisseur (
    id_ligne_ff SERIAL PRIMARY KEY,
    id_facture_fournisseur INTEGER NOT NULL REFERENCES facture_fournisseur(id_facture_fournisseur) ON DELETE CASCADE,
    id_produit INTEGER NOT NULL REFERENCES produit(id_produit),
    quantite_facturee INTEGER NOT NULL CHECK (quantite_facturee > 0),
    prix_unitaire_ht NUMERIC(14,3) NOT NULL CHECK (prix_unitaire_ht >= 0),
    taux_tva NUMERIC(6,3) NOT NULL CHECK (taux_tva >= 0)
);

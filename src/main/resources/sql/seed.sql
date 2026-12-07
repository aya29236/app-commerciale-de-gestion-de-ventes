-- ============================================================================
-- Jeu de données de démonstration — Application Commerciale de Gestion des Ventes
-- Idempotent : peut être exécuté plusieurs fois sans erreur.
-- ============================================================================

INSERT INTO taux_tva (code, libelle, taux, actif) VALUES
    ('TVA19', 'TVA standard 19 %', 19.000, TRUE),
    ('TVA13', 'TVA intermédiaire 13 %', 13.000, TRUE),
    ('TVA7',  'TVA réduite 7 %', 7.000, TRUE),
    ('TVA0',  'Exonéré de TVA 0 %', 0.000, TRUE)
ON CONFLICT (code) DO NOTHING;

INSERT INTO moyen_paiement (code, libelle, actif) VALUES
    ('ESPECES',  'Espèces', TRUE),
    ('CHEQUE',   'Chèque bancaire', TRUE),
    ('VIREMENT', 'Virement bancaire', TRUE),
    ('CARTE',    'Carte bancaire', TRUE)
ON CONFLICT (code) DO NOTHING;

INSERT INTO categorie (nom, description, actif) VALUES
    ('Informatique', 'Ordinateurs, écrans et accessoires', TRUE),
    ('Mobilier', 'Mobilier de bureau', TRUE),
    ('Fournitures', 'Fournitures et consommables de bureau', TRUE)
ON CONFLICT (nom) DO NOTHING;

INSERT INTO client (type_client, raison_sociale, adresse, telephone, email, identifiant_fiscal, plafond_credit, actif)
SELECT * FROM (VALUES
    ('PROFESSIONNEL', 'Société Alpha SARL', '12 rue du Lac, Tunis', '+216 71 000 111', 'contact@alpha.tn', 'MF-1234567/A/M/000', 25000.000, TRUE),
    ('PROFESSIONNEL', 'Bureau Tech SA', '45 avenue Habib Bourguiba, Sfax', '+216 74 222 333', 'achats@bureautch.tn', 'MF-7654321/B/M/000', 15000.000, TRUE),
    ('PARTICULIER', 'M. Sami Ben Ali', '8 rue des Oliviers, Sousse', '+216 98 444 555', 'sami.benali@mail.tn', NULL, 3000.000, TRUE)
) AS v(type_client, raison_sociale, adresse, telephone, email, identifiant_fiscal, plafond_credit, actif)
WHERE NOT EXISTS (SELECT 1 FROM client c WHERE c.raison_sociale = v.raison_sociale);

INSERT INTO fournisseur (raison_sociale, personne_contact, telephone, email, adresse, identifiant_fiscal, actif)
SELECT * FROM (VALUES
    ('Grossiste InfoPro', 'Mme Leïla Trabelsi', '+216 71 555 666', 'ventes@infopro.tn', 'Zone industrielle Charguia, Tunis', 'MF-1112223/C/M/000', TRUE),
    ('Papeterie Centrale', 'M. Karim Jaziri', '+216 73 777 888', 'commandes@papcentrale.tn', 'Route de Gremda, Sfax', 'MF-3334445/D/M/000', TRUE)
) AS v(raison_sociale, personne_contact, telephone, email, adresse, identifiant_fiscal, actif)
WHERE NOT EXISTS (SELECT 1 FROM fournisseur f WHERE f.raison_sociale = v.raison_sociale);

INSERT INTO produit (reference, designation, id_categorie, description, prix_achat, prix_vente, unite_mesure, stock_physique, stock_reserve, stock_quarantaine, stock_minimum, id_taux_tva, actif)
SELECT 'ORD-001', 'Ordinateur portable Pro 14"', c.id_categorie, 'PC portable 16 Go RAM, 512 Go SSD',
       1200.000, 1650.000, 'Unité', 20, 0, 0, 5, t.id_tva, TRUE
FROM categorie c, taux_tva t WHERE c.nom = 'Informatique' AND t.code = 'TVA19'
ON CONFLICT (reference) DO NOTHING;

INSERT INTO produit (reference, designation, id_categorie, description, prix_achat, prix_vente, unite_mesure, stock_physique, stock_reserve, stock_quarantaine, stock_minimum, id_taux_tva, actif)
SELECT 'ECR-001', 'Écran 27 pouces QHD', c.id_categorie, 'Écran IPS 2560x1440, HDMI/DisplayPort',
       350.000, 520.000, 'Unité', 35, 0, 0, 8, t.id_tva, TRUE
FROM categorie c, taux_tva t WHERE c.nom = 'Informatique' AND t.code = 'TVA19'
ON CONFLICT (reference) DO NOTHING;

INSERT INTO produit (reference, designation, id_categorie, description, prix_achat, prix_vente, unite_mesure, stock_physique, stock_reserve, stock_quarantaine, stock_minimum, id_taux_tva, actif)
SELECT 'CHA-001', 'Chaise de bureau ergonomique', c.id_categorie, 'Chaise réglable avec appui lombaire',
       180.000, 290.000, 'Unité', 15, 0, 0, 4, t.id_tva, TRUE
FROM categorie c, taux_tva t WHERE c.nom = 'Mobilier' AND t.code = 'TVA19'
ON CONFLICT (reference) DO NOTHING;

INSERT INTO produit (reference, designation, id_categorie, description, prix_achat, prix_vente, unite_mesure, stock_physique, stock_reserve, stock_quarantaine, stock_minimum, id_taux_tva, actif)
SELECT 'BUR-001', 'Bureau droit 160 cm', c.id_categorie, 'Bureau mélaminé avec caisson',
       250.000, 410.000, 'Unité', 10, 0, 0, 3, t.id_tva, TRUE
FROM categorie c, taux_tva t WHERE c.nom = 'Mobilier' AND t.code = 'TVA19'
ON CONFLICT (reference) DO NOTHING;

INSERT INTO produit (reference, designation, id_categorie, description, prix_achat, prix_vente, unite_mesure, stock_physique, stock_reserve, stock_quarantaine, stock_minimum, id_taux_tva, actif)
SELECT 'PAP-001', 'Ramette papier A4 500 feuilles', c.id_categorie, 'Papier blanc 80 g/m²',
       8.000, 12.500, 'Ramette', 200, 0, 0, 30, t.id_tva, TRUE
FROM categorie c, taux_tva t WHERE c.nom = 'Fournitures' AND t.code = 'TVA13'
ON CONFLICT (reference) DO NOTHING;

INSERT INTO produit (reference, designation, id_categorie, description, prix_achat, prix_vente, unite_mesure, stock_physique, stock_reserve, stock_quarantaine, stock_minimum, id_taux_tva, actif)
SELECT 'STY-001', 'Stylo bille bleu (boîte de 50)', c.id_categorie, 'Stylos bille pointe moyenne',
       10.000, 18.000, 'Boîte', 60, 0, 0, 10, t.id_tva, TRUE
FROM categorie c, taux_tva t WHERE c.nom = 'Fournitures' AND t.code = 'TVA7'
ON CONFLICT (reference) DO NOTHING;

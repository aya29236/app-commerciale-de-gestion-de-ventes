package com.isgt.app.commerciale.beans;

import com.isgt.app.commerciale.utils.Connexion;
import com.isgt.app.commerciale.utils.PasswordUtil;
import java.io.Serializable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * JavaBean Utilisateur : authentification, gestion des comptes, rôles fixes (D037/D038) et réinitialisation (D023).
 */
public class Utilisateur implements Serializable {

    public static final String ROLE_ADMINISTRATEUR = "ADMINISTRATEUR";
    public static final String ROLE_COMMERCIAL = "COMMERCIAL";
    public static final String ROLE_MAGASINIER = "MAGASINIER";
    public static final String ROLE_COMPTABLE = "COMPTABLE";
    public static final List<String> ROLES_VALIDES = Arrays.asList(
            ROLE_ADMINISTRATEUR, ROLE_COMMERCIAL, ROLE_MAGASINIER, ROLE_COMPTABLE);

    private int idUtilisateur;
    private String nom;
    private String prenom;
    private String email;
    private String motDePasseHash;
    private String role;
    private boolean actif = true;
    private Timestamp dateCreation;
    private Timestamp dernierLogin;

    public Utilisateur() {
    }

    public int getIdUtilisateur() { return idUtilisateur; }
    public void setIdUtilisateur(int idUtilisateur) { this.idUtilisateur = idUtilisateur; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getNomComplet() {
        return (prenom != null ? prenom : "") + " " + (nom != null ? nom : "");
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getMotDePasseHash() { return motDePasseHash; }
    public void setMotDePasseHash(String motDePasseHash) { this.motDePasseHash = motDePasseHash; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }

    public Timestamp getDateCreation() { return dateCreation; }
    public void setDateCreation(Timestamp dateCreation) { this.dateCreation = dateCreation; }

    public Timestamp getDernierLogin() { return dernierLogin; }
    public void setDernierLogin(Timestamp dernierLogin) { this.dernierLogin = dernierLogin; }

    private static Utilisateur map(ResultSet rs) throws SQLException {
        Utilisateur u = new Utilisateur();
        u.setIdUtilisateur(rs.getInt("id_utilisateur"));
        u.setNom(rs.getString("nom"));
        u.setPrenom(rs.getString("prenom"));
        u.setEmail(rs.getString("email"));
        u.setMotDePasseHash(rs.getString("mot_de_passe_hash"));
        u.setRole(rs.getString("role"));
        u.setActif(rs.getBoolean("actif"));
        u.setDateCreation(rs.getTimestamp("date_creation"));
        u.setDernierLogin(rs.getTimestamp("dernier_login"));
        return u;
    }

    public static Utilisateur authentifier(String email, String motDePasseClair, String ip) throws SQLException {
        if (email == null || email.isBlank() || motDePasseClair == null || motDePasseClair.isEmpty()) {
            return null;
        }
        String emailNorm = email.trim().toLowerCase();
        String sql = "SELECT * FROM utilisateur WHERE LOWER(email) = ?";
        try (Connection conn = Connexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, emailNorm);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    JournalAudit.enregistrer(conn, null, "ECHEC_CONNEXION", "AUTHENTIFICATION",
                            null, emailNorm, "Email inconnu", ip);
                    return null;
                }
                Utilisateur u = map(rs);
                if (!u.isActif()) {
                    JournalAudit.enregistrer(conn, u, "CONNEXION_REFUSEE_INACTIF", "AUTHENTIFICATION",
                            u.getIdUtilisateur(), u.getEmail(), "Compte désactivé", ip);
                    throw new IllegalStateException("Ce compte utilisateur est désactivé.");
                }
                if (!PasswordUtil.verifyPassword(motDePasseClair, u.getMotDePasseHash())) {
                    JournalAudit.enregistrer(conn, u, "ECHEC_CONNEXION", "AUTHENTIFICATION",
                            u.getIdUtilisateur(), u.getEmail(), "Mot de passe incorrect", ip);
                    return null;
                }
                try (PreparedStatement psUp = conn.prepareStatement(
                        "UPDATE utilisateur SET dernier_login = CURRENT_TIMESTAMP WHERE id_utilisateur = ?")) {
                    psUp.setInt(1, u.getIdUtilisateur());
                    psUp.executeUpdate();
                }
                u.setMotDePasseHash(null);
                JournalAudit.enregistrer(conn, u, "CONNEXION", "AUTHENTIFICATION",
                        u.getIdUtilisateur(), u.getEmail(), "Connexion réussie (" + u.getRole() + ")", ip);
                return u;
            }
        }
    }

    public static Utilisateur trouverParId(int id) throws SQLException {
        try (Connection conn = Connexion.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM utilisateur WHERE id_utilisateur = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Utilisateur u = map(rs);
                    u.setMotDePasseHash(null);
                    return u;
                }
            }
        }
        return null;
    }

    public static List<Utilisateur> rechercher(String motCle, String role, Boolean actif, int page, int taille) throws SQLException {
        List<Utilisateur> liste = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM utilisateur WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        appliquerFiltres(sql, params, motCle, role, actif);
        sql.append(" ORDER BY id_utilisateur ASC LIMIT ? OFFSET ?");
        params.add(taille);
        params.add((Math.max(1, page) - 1) * taille);

        try (Connection conn = Connexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Utilisateur u = map(rs);
                    u.setMotDePasseHash(null);
                    liste.add(u);
                }
            }
        }
        return liste;
    }

    public static int compter(String motCle, String role, Boolean actif) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM utilisateur WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        appliquerFiltres(sql, params, motCle, role, actif);
        try (Connection conn = Connexion.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private static void appliquerFiltres(StringBuilder sql, List<Object> params, String motCle, String role, Boolean actif) {
        if (motCle != null && !motCle.isBlank()) {
            String like = "%" + motCle.trim().toLowerCase() + "%";
            sql.append(" AND (LOWER(nom) LIKE ? OR LOWER(prenom) LIKE ? OR LOWER(email) LIKE ?) ");
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (role != null && !role.isBlank()) {
            sql.append(" AND role = ? ");
            params.add(role.trim());
        }
        if (actif != null) {
            sql.append(" AND actif = ? ");
            params.add(actif);
        }
    }

    public static int creer(Utilisateur u, String motDePasseClair, Utilisateur admin, String ip) throws SQLException {
        validerDonnees(u);
        if (motDePasseClair == null || motDePasseClair.length() < 6) {
            throw new IllegalArgumentException("Le mot de passe doit contenir au moins 6 caractères.");
        }
        String hash = PasswordUtil.hashPassword(motDePasseClair);
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psCheck = conn.prepareStatement("SELECT 1 FROM utilisateur WHERE LOWER(email) = ?")) {
                psCheck.setString(1, u.getEmail().trim().toLowerCase());
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (rs.next()) {
                        throw new IllegalArgumentException("Un compte utilise déjà cet email.");
                    }
                }
            }

            String sql = "INSERT INTO utilisateur (nom, prenom, email, mot_de_passe_hash, role, actif) "
                    + "VALUES (?, ?, ?, ?, ?, ?) RETURNING id_utilisateur";
            int newId;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, u.getNom().trim());
                ps.setString(2, u.getPrenom().trim());
                ps.setString(3, u.getEmail().trim().toLowerCase());
                ps.setString(4, hash);
                ps.setString(5, u.getRole());
                ps.setBoolean(6, u.isActif());
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    newId = rs.getInt(1);
                }
            }

            JournalAudit.enregistrer(conn, admin, "CREATION_UTILISATEUR", "UTILISATEUR", newId,
                    u.getEmail().trim().toLowerCase(), "Rôle attribué : " + u.getRole(), ip);
            conn.commit();
            return newId;
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    public static void modifier(Utilisateur u, Utilisateur admin, String ip) throws SQLException {
        validerDonnees(u);
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);

            if (admin != null && admin.getIdUtilisateur() == u.getIdUtilisateur() && !u.isActif()) {
                throw new IllegalArgumentException("Un administrateur ne peut pas désactiver son propre compte.");
            }
            if (!u.isActif() || !ROLE_ADMINISTRATEUR.equals(u.getRole())) {
                try (PreparedStatement psAdm = conn.prepareStatement(
                        "SELECT COUNT(*) FROM utilisateur WHERE role = 'ADMINISTRATEUR' AND actif = TRUE AND id_utilisateur <> ?")) {
                    psAdm.setInt(1, u.getIdUtilisateur());
                    try (ResultSet rs = psAdm.executeQuery()) {
                        if (rs.next() && rs.getInt(1) == 0) {
                            throw new IllegalArgumentException("Impossible de retirer le dernier administrateur actif.");
                        }
                    }
                }
            }

            try (PreparedStatement psCheck = conn.prepareStatement(
                    "SELECT 1 FROM utilisateur WHERE LOWER(email) = ? AND id_utilisateur <> ?")) {
                psCheck.setString(1, u.getEmail().trim().toLowerCase());
                psCheck.setInt(2, u.getIdUtilisateur());
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (rs.next()) {
                        throw new IllegalArgumentException("Cet email est déjà attribué à un autre utilisateur.");
                    }
                }
            }

            String sql = "UPDATE utilisateur SET nom = ?, prenom = ?, email = ?, role = ?, actif = ? WHERE id_utilisateur = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, u.getNom().trim());
                ps.setString(2, u.getPrenom().trim());
                ps.setString(3, u.getEmail().trim().toLowerCase());
                ps.setString(4, u.getRole());
                ps.setBoolean(5, u.isActif());
                ps.setInt(6, u.getIdUtilisateur());
                ps.executeUpdate();
            }

            JournalAudit.enregistrer(conn, admin, "MODIFICATION_UTILISATEUR", "UTILISATEUR",
                    u.getIdUtilisateur(), u.getEmail().trim().toLowerCase(),
                    "Rôle=" + u.getRole() + ", actif=" + u.isActif(), ip);
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    public static void changerMotDePasse(int idUtilisateur, String ancienMdp, String nouveauMdp, String ip) throws SQLException {
        if (nouveauMdp == null || nouveauMdp.length() < 6) {
            throw new IllegalArgumentException("Le nouveau mot de passe doit contenir au moins 6 caractères.");
        }
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);
            Utilisateur u;
            try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM utilisateur WHERE id_utilisateur = ?")) {
                ps.setInt(1, idUtilisateur);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Utilisateur introuvable.");
                    }
                    u = map(rs);
                }
            }
            if (!PasswordUtil.verifyPassword(ancienMdp, u.getMotDePasseHash())) {
                throw new IllegalArgumentException("L'ancien mot de passe est incorrect.");
            }
            String newHash = PasswordUtil.hashPassword(nouveauMdp);
            try (PreparedStatement psUp = conn.prepareStatement(
                    "UPDATE utilisateur SET mot_de_passe_hash = ? WHERE id_utilisateur = ?")) {
                psUp.setString(1, newHash);
                psUp.setInt(2, idUtilisateur);
                psUp.executeUpdate();
            }
            u.setMotDePasseHash(null);
            JournalAudit.enregistrer(conn, u, "CHANGEMENT_MOT_DE_PASSE", "AUTHENTIFICATION",
                    u.getIdUtilisateur(), u.getEmail(), "Modification par l'utilisateur", ip);
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    /**
     * Crée un jeton unique temporaire (D023). Ne révèle pas côté appelant public si l'email existe.
     * Retourne le jeton brut uniquement pour l'assistance Administrateur.
     */
    public static String creerJetonReinitialisation(String email, Utilisateur adminInitiateur, String ip) throws SQLException {
        if (email == null || email.isBlank()) {
            return null;
        }
        String emailNorm = email.trim().toLowerCase();
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);
            Utilisateur cible = null;
            try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM utilisateur WHERE LOWER(email) = ?")) {
                ps.setString(1, emailNorm);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        cible = map(rs);
                    }
                }
            }
            if (cible == null || !cible.isActif()) {
                JournalAudit.enregistrer(conn, adminInitiateur, "DEMANDE_REINITIALISATION_IGNOREE", "AUTHENTIFICATION",
                        null, emailNorm, "Compte inexistant ou inactif", ip);
                conn.commit();
                return null;
            }
            String rawToken = PasswordUtil.generateToken();
            String tokenHash = PasswordUtil.sha256Hex(rawToken);
            Timestamp expiration = Timestamp.valueOf(LocalDateTime.now().plusMinutes(30));

            try (PreparedStatement psInv = conn.prepareStatement(
                    "UPDATE jeton_reinitialisation SET utilise = TRUE WHERE id_utilisateur = ? AND utilise = FALSE")) {
                psInv.setInt(1, cible.getIdUtilisateur());
                psInv.executeUpdate();
            }

            String sqlIns = "INSERT INTO jeton_reinitialisation (id_utilisateur, jeton_hash, date_expiration, cree_par_admin, id_admin_initiateur) "
                    + "VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement psIns = conn.prepareStatement(sqlIns)) {
                psIns.setInt(1, cible.getIdUtilisateur());
                psIns.setString(2, tokenHash);
                psIns.setTimestamp(3, expiration);
                psIns.setBoolean(4, adminInitiateur != null);
                if (adminInitiateur != null) {
                    psIns.setInt(5, adminInitiateur.getIdUtilisateur());
                } else {
                    psIns.setNull(5, Types.INTEGER);
                }
                psIns.executeUpdate();
            }

            JournalAudit.enregistrer(conn, adminInitiateur != null ? adminInitiateur : cible,
                    adminInitiateur != null ? "REINITIALISATION_ASSISTEE_ADMIN" : "DEMANDE_RECUPERATION_MDP",
                    "AUTHENTIFICATION", cible.getIdUtilisateur(), cible.getEmail(),
                    "Jeton temporaire généré (validité 30 min)", ip);
            conn.commit();
            return rawToken;
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    public static void reinitialiserAvecJeton(String rawToken, String nouveauMotDePasse, String ip) throws SQLException {
        if (rawToken == null || rawToken.isBlank()) {
            throw new IllegalArgumentException("Jeton manquant ou invalide.");
        }
        if (nouveauMotDePasse == null || nouveauMotDePasse.length() < 6) {
            throw new IllegalArgumentException("Le mot de passe doit contenir au moins 6 caractères.");
        }
        String tokenHash = PasswordUtil.sha256Hex(rawToken.trim());
        Connection conn = null;
        try {
            conn = Connexion.getConnection();
            conn.setAutoCommit(false);

            int idJeton;
            int idUser;
            Timestamp exp;
            boolean utilise;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT id_jeton, id_utilisateur, date_expiration, utilise FROM jeton_reinitialisation WHERE jeton_hash = ? FOR UPDATE")) {
                ps.setString(1, tokenHash);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Jeton de réinitialisation invalide ou inconnu.");
                    }
                    idJeton = rs.getInt("id_jeton");
                    idUser = rs.getInt("id_utilisateur");
                    exp = rs.getTimestamp("date_expiration");
                    utilise = rs.getBoolean("utilise");
                }
            }
            if (utilise || exp.before(new Timestamp(System.currentTimeMillis()))) {
                throw new IllegalArgumentException("Ce jeton a déjà été utilisé ou est expiré.");
            }

            Utilisateur u = null;
            try (PreparedStatement psU = conn.prepareStatement("SELECT * FROM utilisateur WHERE id_utilisateur = ?")) {
                psU.setInt(1, idUser);
                try (ResultSet rs = psU.executeQuery()) {
                    if (rs.next()) {
                        u = map(rs);
                    }
                }
            }
            if (u == null || !u.isActif()) {
                throw new IllegalArgumentException("Compte utilisateur inactif ou introuvable.");
            }

            try (PreparedStatement psUpUser = conn.prepareStatement(
                    "UPDATE utilisateur SET mot_de_passe_hash = ? WHERE id_utilisateur = ?")) {
                psUpUser.setString(1, PasswordUtil.hashPassword(nouveauMotDePasse));
                psUpUser.setInt(2, idUser);
                psUpUser.executeUpdate();
            }
            try (PreparedStatement psUpTok = conn.prepareStatement(
                    "UPDATE jeton_reinitialisation SET utilise = TRUE, date_utilisation = CURRENT_TIMESTAMP WHERE id_jeton = ?")) {
                psUpTok.setInt(1, idJeton);
                psUpTok.executeUpdate();
            }

            u.setMotDePasseHash(null);
            JournalAudit.enregistrer(conn, u, "REINITIALISATION_MDP_JETON", "AUTHENTIFICATION",
                    u.getIdUtilisateur(), u.getEmail(), "Mot de passe réinitialisé via jeton unique", ip);
            conn.commit();
        } catch (SQLException | RuntimeException e) {
            Connexion.rollbackQuietly(conn);
            throw e;
        } finally {
            Connexion.closeQuietly(conn);
        }
    }

    private static void validerDonnees(Utilisateur u) {
        if (u == null || u.getNom() == null || u.getNom().isBlank()
                || u.getPrenom() == null || u.getPrenom().isBlank()
                || u.getEmail() == null || u.getEmail().isBlank()) {
            throw new IllegalArgumentException("Nom, prénom et email sont obligatoires.");
        }
        if (u.getRole() == null || !ROLES_VALIDES.contains(u.getRole())) {
            throw new IllegalArgumentException("Rôle invalide (4 rôles fixes autorisés : " + ROLES_VALIDES + ").");
        }
    }
}

package com.isgt.app.commerciale.servlets;

import com.isgt.app.commerciale.beans.Utilisateur;
import com.isgt.app.commerciale.utils.Connexion;
import com.isgt.app.commerciale.utils.PasswordUtil;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Initialise les comptes de démonstration si la table utilisateur est vide au démarrage.
 */
@WebListener
public class AppStartupListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try (Connection conn = Connexion.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM utilisateur");
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) == 0) {
                    insererUtilisateur(conn, "Admin", "Système", "admin@entreprise.local", "Admin123!", Utilisateur.ROLE_ADMINISTRATEUR);
                    insererUtilisateur(conn, "Bennani", "Karim", "commercial@entreprise.local", "Comm123!", Utilisateur.ROLE_COMMERCIAL);
                    insererUtilisateur(conn, "Mansouri", "Youssef", "magasinier@entreprise.local", "Maga123!", Utilisateur.ROLE_MAGASINIER);
                    insererUtilisateur(conn, "Trabelsi", "Salma", "comptable@entreprise.local", "Comp123!", Utilisateur.ROLE_COMPTABLE);
                }
            }
        } catch (SQLException ignored) {
            // La base n'est peut-être pas encore initialisée au premier déploiement ; ne pas bloquer Tomcat.
        }
    }

    private void insererUtilisateur(Connection conn, String nom, String prenom, String email,
                                    String mdp, String role) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO utilisateur (nom, prenom, email, mot_de_passe_hash, role, actif) VALUES (?, ?, ?, ?, ?, TRUE)")) {
            ps.setString(1, nom);
            ps.setString(2, prenom);
            ps.setString(3, email);
            ps.setString(4, PasswordUtil.hashPassword(mdp));
            ps.setString(5, role);
            ps.executeUpdate();
        }
    }
}

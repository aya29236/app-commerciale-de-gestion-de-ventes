package com.isgt.app.commerciale.utils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Year;

/**
 * Génération atomique sans collision des numéros séquentiels annuels par type de document (D027).
 */
public final class NumeroUtil {

    private NumeroUtil() {
    }

    public static String genererNumero(Connection conn, String typeDocument, String prefixe) throws SQLException {
        int annee = Year.now().getValue();
        String sql = "INSERT INTO compteur_document (type_document, annee, dernier_numero) "
                + "VALUES (?, ?, 1) "
                + "ON CONFLICT (type_document, annee) DO UPDATE "
                + "SET dernier_numero = compteur_document.dernier_numero + 1 "
                + "RETURNING dernier_numero";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, typeDocument);
            ps.setInt(2, annee);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    int seq = rs.getInt(1);
                    return String.format("%s-%d-%05d", prefixe, annee, seq);
                }
            }
        }
        throw new SQLException("Impossible de générer le numéro pour " + typeDocument);
    }
}

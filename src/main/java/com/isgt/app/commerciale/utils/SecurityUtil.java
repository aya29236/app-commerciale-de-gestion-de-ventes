package com.isgt.app.commerciale.utils;

import com.isgt.app.commerciale.beans.Utilisateur;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.Arrays;

/**
 * Utilitaires de contrôle de session, RBAC serveur et parsing sûr des paramètres HTTP.
 */
public final class SecurityUtil {

    public static final String SESSION_USER = "utilisateurConnecte";

    private SecurityUtil() {
    }

    public static Utilisateur getUtilisateurConnecte(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return null;
        }
        Object obj = session.getAttribute(SESSION_USER);
        return (obj instanceof Utilisateur) ? (Utilisateur) obj : null;
    }

    public static boolean hasRole(Utilisateur u, String... rolesAutorises) {
        if (u == null || !u.isActif() || u.getRole() == null) {
            return false;
        }
        return Arrays.stream(rolesAutorises).anyMatch(r -> r.equalsIgnoreCase(u.getRole()));
    }

    public static String getClientIp(HttpServletRequest req) {
        String fwd = req.getHeader("X-Forwarded-For");
        if (fwd != null && !fwd.isBlank()) {
            return fwd.split(",")[0].trim();
        }
        return req.getRemoteAddr();
    }

    public static int parseIntOrDefault(String s, int def) {
        if (s == null || s.isBlank()) {
            return def;
        }
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }

    public static BigDecimal parseBigDecimalOrDefault(String s, BigDecimal def) {
        if (s == null || s.isBlank()) {
            return def;
        }
        try {
            return new BigDecimal(s.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return def;
        }
    }

    public static String trimOrNull(String s) {
        if (s == null) {
            return null;
        }
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    public static String escapeHtml(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}

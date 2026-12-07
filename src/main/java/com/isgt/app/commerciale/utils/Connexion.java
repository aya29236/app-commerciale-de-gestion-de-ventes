package com.isgt.app.commerciale.utils;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;

/**
 * Utilitaire léger de connexion JDBC s'appuyant sur le DataSource Tomcat (JNDI)
 * avec repli sur db.properties en environnement hors conteneur (tests).
 */
public final class Connexion {

    private static final String JNDI_NAME = "java:comp/env/jdbc/AppCommercialeDB";
    private static volatile DataSource cachedDataSource;
    private static volatile boolean jndiChecked = false;

    private Connexion() {
    }

    public static Connection getConnection() throws SQLException {
        DataSource ds = getDataSource();
        if (ds != null) {
            return ds.getConnection();
        }
        return getDirectConnection();
    }

    private static DataSource getDataSource() {
        if (!jndiChecked) {
            synchronized (Connexion.class) {
                if (!jndiChecked) {
                    try {
                        Context initCtx = new InitialContext();
                        Object obj = initCtx.lookup(JNDI_NAME);
                        if (obj instanceof DataSource) {
                            cachedDataSource = (DataSource) obj;
                        }
                    } catch (NamingException ignored) {
                        cachedDataSource = null;
                    } finally {
                        jndiChecked = true;
                    }
                }
            }
        }
        return cachedDataSource;
    }

    private static Connection getDirectConnection() throws SQLException {
        Properties props = new Properties();
        try (InputStream in = Connexion.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            throw new SQLException("Impossible de lire db.properties", e);
        }
        String url = System.getProperty("app.db.url",
                props.getProperty("db.url", "jdbc:postgresql://localhost:5432/app_commerciale"));
        String user = System.getProperty("app.db.username",
                props.getProperty("db.username", "postgres"));
        String password = System.getProperty("app.db.password",
                props.getProperty("db.password", "postgres"));
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Pilote JDBC PostgreSQL introuvable", e);
        }
        return DriverManager.getConnection(url, user, password);
    }

    public static void closeQuietly(ResultSet rs) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException ignored) {
            }
        }
    }

    public static void closeQuietly(Statement st) {
        if (st != null) {
            try {
                st.close();
            } catch (SQLException ignored) {
            }
        }
    }

    public static void closeQuietly(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.getAutoCommit()) {
                    conn.setAutoCommit(true);
                }
            } catch (SQLException ignored) {
            }
            try {
                conn.close();
            } catch (SQLException ignored) {
            }
        }
    }

    public static void closeQuietly(ResultSet rs, Statement st, Connection conn) {
        closeQuietly(rs);
        closeQuietly(st);
        closeQuietly(conn);
    }

    public static void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
        }
    }
}

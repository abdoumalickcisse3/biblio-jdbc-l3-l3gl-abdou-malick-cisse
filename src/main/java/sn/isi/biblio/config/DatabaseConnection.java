package sn.isi.biblio.config;

import sn.isi.biblio.exception.DaoException;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConnection {

    private static final Properties PROPS = load();

    private DatabaseConnection() { }

    private static Properties load() {
        Properties p = new Properties();
        try (InputStream in = DatabaseConnection.class.getClassLoader()
                .getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new DaoException("db.properties introuvable dans le classpath");
            }
            p.load(in);
            return p;
        } catch (IOException ex) {
            throw new DaoException("Lecture de db.properties impossible", ex);
        }
    }

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(
                    PROPS.getProperty("db.url"),
                    PROPS.getProperty("db.user"),
                    PROPS.getProperty("db.password"));
        } catch (SQLException ex) {
            throw new DaoException("Connexion a la base impossible", ex);
        }
    }
}

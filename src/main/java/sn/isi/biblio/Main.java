package sn.isi.biblio;

import sn.isi.biblio.config.DatabaseConnection;
import sn.isi.biblio.exception.DaoException;
import sn.isi.biblio.ui.MainMenu;

import java.sql.Connection;
import java.sql.SQLException;

public class Main {

    public static void main(String[] args) {

        try (Connection cnx = DatabaseConnection.getConnection()) {
            System.out.println("Connecte a " + cnx.getMetaData().getURL());
        } catch (DaoException | SQLException ex) {
            System.err.println("Connexion impossible : " + ex.getMessage());
            System.err.println("Verifiez que le conteneur tourne (docker compose up -d) "
                    + "et que src/main/resources/db.properties est correct.");
            return;
        }
        new MainMenu().run();
    }
}

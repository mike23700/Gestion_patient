package cm.univyaounde.urgences.dao;


import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import cm.univyaounde.urgences.util.ConfigChargeur;

/**
 * Centralise l'ouverture d'une connexion JDBC vers MySQL.
 *
 * Chaque appelant doit fermer la connexion qu'il obtient (idéalement
 * via un try-with-resources) pour éviter les fuites de connexions.
 */
public class ConnexionBD {
    // Empêche l'instanciation : classe utilitaire à méthode statique unique.
    private ConnexionBD() {
    }

    /**
     * Ouvre une nouvelle connexion à la base MySQL, en lisant
     * l'URL, l'utilisateur et le mot de passe depuis config.properties.
     *
     * Le driver mysql-connector-j (placé dans lib/) s'enregistre
     * automatiquement depuis Java 6+ via le mécanisme ServiceLoader
     * (META-INF/services/java.sql.Driver) : il n'est pas nécessaire
     * d'appeler Class.forName("com.mysql.cj.jdbc.Driver") explicitement,
     * mais on le fait quand même ci-dessous pour rester explicite et
     * éviter toute surprise selon la version du driver utilisée.
     */
    public static Connection ouvrir() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(
                    "Driver MySQL introuvable. Vérifie lib/mysql-connector-j-8.4.0.jar dans le classpath.",
                    e
            );
        }

        String url = ConfigChargeur.getProprieteObligatoire("db.url");
        String utilisateur = ConfigChargeur.getProprieteObligatoire("db.user");
        String motDePasse = ConfigChargeur.getProprieteObligatoire("db.password");

        return DriverManager.getConnection(url, utilisateur, motDePasse);
    }
}

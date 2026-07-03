package dao;

/**
 * Centralise l'ouverture d'une connexion JDBC vers MySQL.
 *
 * Chaque appelant doit fermer la connexion qu'il obtient (idéalement
 * via un try-with-resources) pour éviter les fuites de connexions.
 */
public class ConnexionBD {
    // Empêche l'instanciation : classe utilitaire à méthode statique unique.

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
}

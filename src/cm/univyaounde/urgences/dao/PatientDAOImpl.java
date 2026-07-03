package dao;

/**
 * Implémentation JDBC de PatientDAO, utilisant des requêtes préparées
 * (PreparedStatement) pour se protéger des injections SQL.
 *
 * Chaque méthode ouvre sa propre connexion via ConnexionBD.ouvrir() et
 * la referme aussitôt (try-with-resources) : c'est volontairement
 * simple pour une application de bureau mono-utilisateur, pas besoin
 * d'un pool de connexions ici.
 */
public class PatientDAOImpl implements PatientDAO {

}

package cm.univyaounde.urgences.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import cm.univyaounde.urgences.modele.NiveauPriorite;
import cm.univyaounde.urgences.modele.Patient;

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
    private static final String SQL_INSERT =
            "INSERT INTO patients (id, nom, prenom, priorite, heure_arrivee, motif_admission, archive) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_SELECT_ALL =
            "SELECT id, nom, prenom, priorite, heure_arrivee, motif_admission, archive " +
            "FROM patients ORDER BY archive ASC, heure_arrivee ASC";

    private static final String SQL_SELECT_WAITING =
            "SELECT id, nom, prenom, priorite, heure_arrivee, motif_admission, archive " +
            "FROM patients WHERE archive = FALSE ORDER BY heure_arrivee ASC";

    private static final String SQL_UPDATE =
            "UPDATE patients SET nom = ?, prenom = ?, priorite = ?, motif_admission = ?, archive = ? " +
            "WHERE id = ?";

    private static final String SQL_DELETE =
            "DELETE FROM patients WHERE id = ?";

    @Override
    public void ajouter(Patient patient) throws SQLException {
        Objects.requireNonNull(patient, "Le patient ne peut pas être nul");

        try (Connection connexion = ConnexionBD.ouvrir();
             PreparedStatement statement = connexion.prepareStatement(SQL_INSERT)) {
            statement.setString(1, patient.getId());
            statement.setString(2, patient.getNom());
            statement.setString(3, patient.getPrenom());
            statement.setString(4, patient.getPriorite().name());
            statement.setTimestamp(5, Timestamp.valueOf(patient.getHeureArrivee()));
            statement.setString(6, patient.getMotifAdmission());
            statement.setBoolean(7, patient.isArchive());
            statement.executeUpdate();
        }
    }

    @Override
    public List<Patient> trouverTous() throws SQLException {
        try (Connection connexion = ConnexionBD.ouvrir();
             PreparedStatement statement = connexion.prepareStatement(SQL_SELECT_ALL);
             ResultSet resultat = statement.executeQuery()) {
            return extrairePatients(resultat);
        }
    }

    @Override
    public List<Patient> trouverEnAttente() throws SQLException {
        try (Connection connexion = ConnexionBD.ouvrir();
             PreparedStatement statement = connexion.prepareStatement(SQL_SELECT_WAITING);
             ResultSet resultat = statement.executeQuery()) {
            return extrairePatients(resultat);
        }
    }

    @Override
    public void archiver(Patient patient) throws SQLException {
        Objects.requireNonNull(patient, "Le patient ne peut pas être nul");
        patient.setArchive(true);
        executerMiseAJourPatient(patient);
    }

    @Override
    public void mettreAJour(Patient patient) throws SQLException {
        Objects.requireNonNull(patient, "Le patient ne peut pas être nul");
        executerMiseAJourPatient(patient);
    }

    @Override
    public void supprimerParId(String idPatient) throws SQLException {
        Objects.requireNonNull(idPatient, "L'identifiant du patient ne peut pas être nul");

        try (Connection connexion = ConnexionBD.ouvrir();
             PreparedStatement statement = connexion.prepareStatement(SQL_DELETE)) {
            statement.setString(1, idPatient);
            verifierMiseAJour(statement.executeUpdate(), idPatient);
        }
    }

    private void executerMiseAJourPatient(Patient patient) throws SQLException {
        try (Connection connexion = ConnexionBD.ouvrir();
             PreparedStatement statement = connexion.prepareStatement(SQL_UPDATE)) {
            statement.setString(1, patient.getNom());
            statement.setString(2, patient.getPrenom());
            statement.setString(3, patient.getPriorite().name());
            statement.setString(4, patient.getMotifAdmission());
            statement.setBoolean(5, patient.isArchive());
            statement.setString(6, patient.getId());
            verifierMiseAJour(statement.executeUpdate(), patient.getId());
        }
    }

    private List<Patient> extrairePatients(ResultSet resultat) throws SQLException {
        List<Patient> patients = new ArrayList<>();
        while (resultat.next()) {
            patients.add(new Patient(
                    resultat.getString("id"),
                    resultat.getString("nom"),
                    resultat.getString("prenom"),
                    NiveauPriorite.valueOf(resultat.getString("priorite")),
                    resultat.getTimestamp("heure_arrivee").toLocalDateTime(),
                    resultat.getString("motif_admission"),
                    resultat.getBoolean("archive")
            ));
        }
        return patients;
    }

    private void verifierMiseAJour(int lignesAffectees, String idPatient) throws SQLException {
        if (lignesAffectees == 0) {
            throw new SQLException("Aucun patient trouve pour l'identifiant : " + idPatient);
        }
    }
}

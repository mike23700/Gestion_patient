package cm.univyaounde.urgences.modele;

import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;

import cm.univyaounde.urgences.dao.PatientDAO;

/**
 * Classe métier centrale : gère la file d'attente des patients en
 * salle d'attente, triée automatiquement par priorité grâce à la
 * PriorityQueue qui s'appuie sur Comparable<Patient>.
 *
 * Sert d'intermédiaire entre l'IHM et la couche de persistance (DAO).
 */
public class GestionnaireUrgences {

    private final PriorityQueue<Patient> filePatients;
    private final PatientDAO patientDAO;

    public GestionnaireUrgences(PatientDAO patientDAO) {
        this.patientDAO = patientDAO;
        this.filePatients = new PriorityQueue<>();
    }

    public void chargerDepuisBaseDeDonnees() {
        rechargerDepuisBase();
    }

    public int getNombreEnAttente() {
        return filePatients.size();
    }

    public void admettrePatient(Patient patient) {
        ajouterPatient(patient);
    }

    /**
     * Ajoute un nouveau patient à la fois en mémoire (file de priorité)
     * et en persistance (base de données).
     */
    public void ajouterPatient(Patient patient) {
        if (patient == null) {
            throw new IllegalArgumentException("Le patient ne peut pas être nul.");
        }

        filePatients.add(patient);
        sauvegarderPatient(patient);
    }

    /**
     * Extrait et retourne le patient le plus urgent de la file
     * (utilisé par le bouton "Appeler prochain patient" de l'IHM).
     * Archive aussi le patient en base de données.
     * Retourne null si la file est vide.
     */
    public Patient appelerProchainPatient() {
        Patient patient = filePatients.isEmpty() ? null : filePatients.poll();
        if (patient != null && patientDAO != null) {
            try {
                patientDAO.archiver(patient);
            } catch (Exception exception) {
                // Échec silencieux de l'archivage
            }
        }
        return patient;
    }

    /**
     * Retourne la liste des patients actuellement en attente,
     * triée par ordre de priorité, sans les retirer de la file.
     */
    public List<Patient> getPatientsEnAttente() {
        List<Patient> patients = new ArrayList<>(filePatients);
        patients.sort(null);
        return patients;
    }

    /**
     * Recharge la file depuis la base de données au démarrage
     * de l'application (patients non encore archivés).
     */
    public void rechargerDepuisBase() {
        filePatients.clear();

        if (patientDAO == null) {
            return;
        }

        try {
            List<Patient> patients = patientDAO.trouverEnAttente();
            filePatients.addAll(patients);
        } catch (Exception exception) {
            filePatients.clear();
        }
    }

    private void sauvegarderPatient(Patient patient) {
        if (patientDAO == null) {
            return;
        }

        try {
            patientDAO.ajouter(patient);
        } catch (Exception exception) {
            // La persistance n'est pas encore implémentée dans le skeleton du projet.
        }
    }
}

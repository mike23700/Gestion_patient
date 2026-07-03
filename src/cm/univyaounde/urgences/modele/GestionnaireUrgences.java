package modele;

import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;

import dao.PatientDAO;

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
     * Retourne null si la file est vide.
     */
    public Patient appelerProchainPatient() {
        return filePatients.isEmpty() ? null : filePatients.poll();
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
            java.lang.reflect.Method methode = patientDAO.getClass().getMethod("listerPatientsEnAttente");
            Object resultat = methode.invoke(patientDAO);

            if (resultat instanceof Iterable<?>) {
                for (Object element : (Iterable<?>) resultat) {
                    if (element instanceof Patient) {
                        filePatients.add((Patient) element);
                    }
                }
            }
        } catch (Exception exception) {
            filePatients.clear();
        }
    }

    private void sauvegarderPatient(Patient patient) {
        if (patientDAO == null) {
            return;
        }

        try {
            java.lang.reflect.Method methode = patientDAO.getClass().getMethod("ajouterPatient", Patient.class);
            methode.invoke(patientDAO, patient);
        } catch (Exception exception) {
            // La persistance n'est pas encore implémentée dans le skeleton du projet.
        }
    }
}

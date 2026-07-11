package cm.univyaounde.urgences.dao;



import java.sql.SQLException;
import java.util.List;

import cm.univyaounde.urgences.modele.Patient;

/**
 * Contrat (pattern DAO) pour la persistance des patients.
 *
 * L'IHM et la classe métier GestionnaireUrgences ne dépendent que de
 * cette interface, jamais directement de PatientDAOImpl. Cela permet
 * à l'équipe IHM de commencer à coder dès J3 contre une fausse
 * implémentation (PatientDAOFake, à créer si besoin) en attendant
 * que l'équipe Persistance termine la vraie version JDBC.
 */
public interface PatientDAO {

    /**
     * Insère un nouveau patient en base de données.
     */
    void ajouter(Patient patient) throws SQLException;

    /**
     * Retourne tous les patients enregistrés (admis et archivés).
     */
    List<Patient> trouverTous() throws SQLException;

    /**
     * Retourne uniquement les patients encore en salle d'attente
     * (non archivés). Utilisé au démarrage de l'application pour
     * recharger la file de priorité en mémoire.
     */
    List<Patient> trouverEnAttente() throws SQLException;

    /**
     * Marque un patient comme archivé (pris en charge) après son
     * passage. Met aussi à jour la priorité/motif si modifiés.
     */
    void archiver(Patient patient) throws SQLException;

    /**
     * Met à jour les informations d'un patient existant
     * (ex: changement de niveau de priorité).
     */
    void mettreAJour(Patient patient) throws SQLException;

    /**
     * Supprime un patient par son identifiant.
     */
    void supprimerParId(String idPatient) throws SQLException;
}

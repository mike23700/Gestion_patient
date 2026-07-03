package dao;

/**
 * Contrat (pattern DAO) pour la persistance des patients.
 *
 * L'IHM et la classe métier GestionnaireUrgences ne dépendent que de
 * cette interface, jamais directement de PatientDAOImpl. Cela permet
 * à l'équipe IHM de commencer à coder dès J3 contre une fausse
 * implémentation (PatientDAOFake, à créer si besoin) en attendant
 * que l'équipe Persistance termine la vraie version JDBC.
 */
public enum PatientDAO {

     /**
     * Insère un nouveau patient en base de données.
     */

     /**
     * Retourne tous les patients enregistrés (admis et archivés).
     */

     /**
     * Retourne uniquement les patients encore en salle d'attente
     * (non archivés). Utilisé au démarrage de l'application pour
     * recharger la file de priorité en mémoire.
     */

     /**
     * Marque un patient comme archivé (pris en charge) après son
     * passage. Met aussi à jour la priorité/motif si modifiés.
     */

     /**
     * Met à jour les informations d'un patient existant
     * (ex: changement de niveau de priorité).
     */

     /**
     * Supprime un patient par son identifiant.
     */

}

package modele;

/**
 * Classe métier centrale : gère la file d'attente des patients en
 * salle d'attente, triée automatiquement par priorité grâce à la
 * PriorityQueue qui s'appuie sur Comparable<Patient>.
 *
 * Sert d'intermédiaire entre l'IHM et la couche de persistance (DAO).
 */
public class GestionnaireUrgences {

    /**
     * Ajoute un nouveau patient à la fois en mémoire (file de priorité)
     * et en persistance (base de données).
     */


     /**
     * Extrait et retourne le patient le plus urgent de la file
     * (utilisé par le bouton "Appeler prochain patient" de l'IHM).
     * Retourne null si la file est vide.
     */

     /**
     * Retourne la liste des patients actuellement en attente,
     * triée par ordre de priorité, sans les retirer de la file.
     */

      /**
     * Recharge la file depuis la base de données au démarrage
     * de l'application (patients non encore archivés).
     */
}

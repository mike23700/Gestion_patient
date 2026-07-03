package modele;

/**
 * Représente un patient admis aux urgences.
 *
 * Implémente Comparable<Patient> pour permettre le tri automatique
 * (PriorityQueue, Collections.sort, TreeSet) selon la sévérité de la
 * pathologie, puis selon l'heure d'arrivée en cas d'égalité de priorité.
 */
public class Patient implements Comparable<Patient> {


    /**
     * Constructeur utilisé par le DAO pour reconstruire un Patient
     * depuis une ligne de la base de données (où l'heure d'arrivée
     * et le statut archivé existent déjà).
     */


    /**
     * Compare ce patient à un autre selon la règle métier :
     * 1) le niveau de priorité (ROUGE avant ORANGE avant VERT)
     * 2) en cas d'égalité, l'heure d'arrivée la plus ancienne d'abord
     */

    // ----- Getters / Setters (encapsulation stricte) -----
}

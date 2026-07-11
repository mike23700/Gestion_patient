package cm.univyaounde.urgences.thread;

/**
 * Interface d'écoute (pattern Observer) permettant à l'IHM de se faire
 * notifier à chaque fois que le temps d'attente moyen est recalculé,
 * sans que le thread d'arrière-plan ait besoin de connaître l'IHM.
 *
 * L'équipe IHM implémente cette interface (souvent via une classe
 * anonyme ou une lambda) et l'enregistre auprès de ThreadHorloge.
 */
public interface EcouteurHorloge {
    /**
     * Appelé par ThreadHorloge chaque fois qu'un nouveau temps
     * d'attente moyen est calculé.
     *
     * @param tempsAttenteMoyenSecondes temps d'attente moyen, en secondes,
     *                                  des patients actuellement en salle d'attente
     * @param nombrePatientsEnAttente   nombre de patients actuellement en file
     */
    void actualiserTempsAttenteMoyen(long tempsAttenteMoyenSecondes, int nombrePatientsEnAttente);
}

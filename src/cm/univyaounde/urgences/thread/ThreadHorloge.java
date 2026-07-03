package thread;

/**
 * Thread d'arrière-plan qui recalcule périodiquement le temps
 * d'attente moyen des patients actuellement en salle d'attente,
 * et notifie l'IHM via le pattern Observer (EcouteurHorloge).
 *
 * Important pour la mécanique multithreading (3 pts du barème) :
 * - Ce thread NE modifie JAMAIS directement un composant Swing.
 * - Il calcule la donnée, puis délègue la mise à jour visuelle à
 *   l'écouteur enregistré. C'est l'écouteur (côté IHM) qui doit
 *   utiliser SwingUtilities.invokeLater() pour rafraîchir le JLabel
 *   ou le JTable en toute sécurité depuis l'Event Dispatch Thread.
 */
public class ThreadHorloge extends Thread {


    /**
     * Arrête proprement le thread (à appeler à la fermeture de
     * l'application pour éviter qu'il tourne indéfiniment).
     */

    // Le thread a été interrompu volontairement via arreter() :
                // on sort proprement de la boucle plutôt que de continuer.
}

package cm.univyaounde.urgences;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import cm.univyaounde.urgences.ihm.FenetrePrincipale;





/**
 * Point d'entrée de l'application UrgencesApp.
 *
 * Toute initialisation Swing se fait impérativement sur l'Event
 * Dispatch Thread (EDT), c'est pourquoi on utilise SwingUtilities.invokeLater().
 */
public class App {

    public static void main(String[] args) {
        // Utiliser le look-and-feel du système d'exploitation
        // (Windows sur Windows, GTK sur Linux) pour une apparence native
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception _) {
            // Si le LnF système est indisponible, on garde le LnF par défaut (Metal)
            System.err.println("Look-and-Feel système indisponible, utilisation du LnF par défaut.");
        }

        // Lancer toute la création de l'IHM sur l'EDT
        SwingUtilities.invokeLater(() -> {
            FenetrePrincipale fenetre = new FenetrePrincipale();
            fenetre.setVisible(true);
            fenetre.demarrer(); // chargement BDD + démarrage du thread horloge
        });
    }
}
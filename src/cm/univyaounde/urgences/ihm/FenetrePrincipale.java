package cm.univyaounde.urgences.ihm;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

import cm.univyaounde.urgences.dao.PatientDAOImpl;
import cm.univyaounde.urgences.modele.GestionnaireUrgences;
import cm.univyaounde.urgences.thread.EcouteurHorloge;
import cm.univyaounde.urgences.thread.ThreadHorloge;



/**
 * Fenêtre principale de l'application UrgencesApp.
 *
 * Structure (BorderLayout) :
 *  ┌─────────────────────────────────┐
 *  │          NORTH : en-tête        │
 *  ├──────────────────────┬──────────┤
 *  │   CENTER             │  EAST    │
 *  │   PanneauTableau     │ Panneau  │
 *  │   (JTable patients)  │Commandes │
 *  ├──────────────────────┴──────────┤
 *  │          SOUTH : barre statut   │
 *  └─────────────────────────────────┘
 *
 * Initialise toutes les couches de l'application :
 *  - GestionnaireUrgences (métier)
 *  - PatientDAOImpl (persistance)
 *  - ThreadHorloge (multithreading)
 *  - PanneauTableau + PanneauCommandes (IHM)
 */
public class FenetrePrincipale extends JFrame {

    private static final String POLICE_PRINCIPALE = "Arial";

    private final transient GestionnaireUrgences gestionnaire;
    private final PanneauTableau panneauTableau;
    private final transient ThreadHorloge threadHorloge;
    private final JLabel labelStatut;

    public FenetrePrincipale() {
        super("UrgencesApp — Gestion des Urgences Hospitalières");

        // ---------- Initialisation des couches ----------
        gestionnaire = new GestionnaireUrgences(new PatientDAOImpl());

        // ---------- Composants IHM ----------
        panneauTableau = new PanneauTableau();

        PanneauCommandes panneauCommandes = new PanneauCommandes(
            gestionnaire, panneauTableau, this
        );

        // ---------- En-tête ----------
        JPanel panneauEntete = new JPanel(new BorderLayout());
        panneauEntete.setBackground(new Color(30, 70, 140));
        panneauEntete.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel titreApp = new JLabel(
            "Logiciel de Planification Clinique et Gestion des Urgences",
            SwingConstants.LEFT
        );
        titreApp.setFont(new Font(POLICE_PRINCIPALE, Font.BOLD, 17));
        titreApp.setForeground(Color.WHITE);

        JLabel sousTitre = new JLabel(
            "Hôpital Central — Urgences", SwingConstants.RIGHT
        );
        sousTitre.setFont(new Font(POLICE_PRINCIPALE, Font.ITALIC, 13));
        sousTitre.setForeground(new Color(200, 215, 255));

        panneauEntete.add(titreApp, BorderLayout.WEST);
        panneauEntete.add(sousTitre, BorderLayout.EAST);

        // ---------- Barre de statut (SOUTH) ----------
        labelStatut = new JLabel("  Application démarrée. Connexion à la base de données...");
        labelStatut.setFont(new Font(POLICE_PRINCIPALE, Font.PLAIN, 11));
        labelStatut.setForeground(new Color(80, 80, 80));
        labelStatut.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(200, 210, 230)),
            BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));

        // ---------- Assemblage principal (BorderLayout) ----------
        setLayout(new BorderLayout());
        add(panneauEntete,     BorderLayout.NORTH);
        add(panneauTableau,    BorderLayout.CENTER);
        add(panneauCommandes,  BorderLayout.EAST);
        add(labelStatut,       BorderLayout.SOUTH);

        // ---------- Thread horloge + observer pattern ----------
        threadHorloge = new ThreadHorloge(gestionnaire);
        EcouteurHorloge ecouteur = panneauTableau::mettreAJourTempsAttente;
        threadHorloge.ajouterEcouteur(ecouteur);

        // ---------- Fermeture propre ----------
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                fermerApplication();
            }
        });

        // ---------- Configuration de la fenêtre ----------
        setSize(950, 600);
        setMinimumSize(new java.awt.Dimension(800, 500));
        setLocationRelativeTo(null); // centrer à l'écran
    }

    /**
     * Lance le chargement initial des données et démarre le thread d'horloge.
     * Appelée depuis App.main() après setVisible(true).
     */
    public void demarrer() {
        // Chargement initial des patients depuis la BDD
        try {
            gestionnaire.chargerDepuisBaseDeDonnees();
            panneauTableau.rafraichirPatients(gestionnaire.getPatientsEnAttente());
            mettreAJourStatut("Connexion réussie. "
                + gestionnaire.getNombreEnAttente() + " patient(s) en attente.");
        } catch (Exception ex) {
            mettreAJourStatut("⚠️  Erreur de connexion à la base de données : " + ex.getMessage());
            JOptionPane.showMessageDialog(
                this,
                "Impossible de se connecter à la base de données.\n\n"
                    + "Vérifiez que :\n"
                    + "  • Le serveur MySQL est démarré\n"
                    + "  • Le fichier resources/config.properties est correctement rempli\n"
                    + "  • Le script sql/schema.sql a bien été exécuté\n\n"
                    + "Détail : " + ex.getMessage(),
                "Erreur de connexion",
                JOptionPane.ERROR_MESSAGE
            );
        }

        // Démarrage du thread d'horloge
        threadHorloge.start();
    }

    /** Met à jour le texte de la barre de statut depuis n'importe quel thread. */
    public void mettreAJourStatut(String message) {
        SwingUtilities.invokeLater(() -> labelStatut.setText("  " + message));
    }

    private void fermerApplication() {
        int choix = JOptionPane.showConfirmDialog(
            this,
            "Voulez-vous quitter l'application ?",
            "Confirmation de fermeture",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        if (choix == JOptionPane.YES_OPTION) {
            threadHorloge.arreter();
            dispose();
            System.exit(0);
        }
    }
}
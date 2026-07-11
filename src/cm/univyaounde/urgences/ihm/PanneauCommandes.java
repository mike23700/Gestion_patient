package cm.univyaounde.urgences.ihm;


import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import cm.univyaounde.urgences.modele.GestionnaireUrgences;
import cm.univyaounde.urgences.modele.Patient;




/**
 * Panneau latéral (EAST dans BorderLayout) contenant les boutons d'action
 * du médecin : admettre un patient, appeler le prochain, rafraîchir.
 *
 * Ce panneau communique avec :
 *  - GestionnaireUrgences pour les opérations métier
 *  - PanneauTableau pour déclencher le rafraîchissement de la JTable
 *  - FenetrePrincipale (parent) pour ouvrir le formulaire d'admission
 */
public class PanneauCommandes extends JPanel {

    private final transient GestionnaireUrgences gestionnaire;
    private final transient PanneauTableau panneauTableau;
    private final transient FenetrePrincipale fenetrePrincipale;

    private final JButton btnAdmettre;
    private final JButton btnAppelerProchain;
    private final JButton btnRafraichir;

    public PanneauCommandes(GestionnaireUrgences gestionnaire,
                            PanneauTableau panneauTableau,
                            FenetrePrincipale fenetrePrincipale) {
        this.gestionnaire       = gestionnaire;
        this.panneauTableau     = panneauTableau;
        this.fenetrePrincipale  = fenetrePrincipale;

        setLayout(new GridLayout(6, 1, 0, 10));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, new Color(200, 210, 230)),
                BorderFactory.createEmptyBorder(20, 15, 20, 15)
        ));
        setPreferredSize(new Dimension(200, 0));
        setBackground(new Color(248, 250, 255));

        // ---------- Titre ----------
        JLabel titrePanneau = new JLabel("Actions", SwingConstants.CENTER);
        titrePanneau.setFont(new Font("Arial", Font.BOLD, 15));
        titrePanneau.setForeground(new Color(40, 80, 140));

        // ---------- Boutons ----------
        btnAdmettre = creerBouton(
            "➕  Admettre un patient",
            new Color(50, 120, 200),
            "Ouvrir le formulaire d'admission d'un nouveau patient"
        );

        btnAppelerProchain = creerBouton(
            "🔔  Appeler prochain patient",
            new Color(180, 80, 30),
            "Extraire et afficher le patient le plus urgent de la file"
        );

        btnRafraichir = creerBouton(
            "🔄  Rafraîchir la liste",
            new Color(60, 140, 60),
            "Recharger la liste des patients depuis la base de données"
        );

        // ---------- Assemblage ----------
        add(titrePanneau);
        add(btnAdmettre);
        add(btnAppelerProchain);
        add(btnRafraichir);
        add(new JLabel()); // espacement
        add(new JLabel()); // espacement

        // ---------- Événements ----------
        btnAdmettre.addActionListener(e -> ouvrirFormulaireAdmission());
        btnAppelerProchain.addActionListener(e -> appelerProchainPatient());
        btnRafraichir.addActionListener(e -> rafraichirListe());
    }

    // -------- Gestionnaires d'événements --------

    private void ouvrirFormulaireAdmission() {
        FormulaireAdmission formulaire = new FormulaireAdmission(fenetrePrincipale);
        formulaire.setVisible(true); // bloquant (modal)

        Patient nouveauPatient = formulaire.getPatientCree();
        if (nouveauPatient != null) {
            try {
                gestionnaire.admettrePatient(nouveauPatient);
                panneauTableau.rafraichirPatients(gestionnaire.getPatientsEnAttente());
                JOptionPane.showMessageDialog(
                    fenetrePrincipale,
                    "Patient " + nouveauPatient.getNom()
                        + " admis avec succès.\nPriorité : "
                        + nouveauPatient.getPriorite().getDescription(),
                    "Admission confirmée",
                    JOptionPane.INFORMATION_MESSAGE
                );
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                    fenetrePrincipale,
                    "Erreur lors de l'admission : " + ex.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    private void appelerProchainPatient() {
        if (gestionnaire.getNombreEnAttente() == 0) {
            JOptionPane.showMessageDialog(
                fenetrePrincipale,
                "La salle d'attente est vide.",
                "Aucun patient",
                JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(
            fenetrePrincipale,
            "Appeler le prochain patient (le plus urgent) ?",
            "Confirmation",
            JOptionPane.YES_NO_OPTION
        );

        if (confirmation != JOptionPane.YES_OPTION) return;

        try {
            Patient patient = gestionnaire.appelerProchainPatient();
            if (patient != null) {
                panneauTableau.rafraichirPatients(gestionnaire.getPatientsEnAttente());
                JOptionPane.showMessageDialog(
                    fenetrePrincipale,
                    "Patient appelé : " + patient.getNomComplet()
                        + "\nPriorité       : " + patient.getPriorite().getDescription()
                        + "\nMotif          : " + patient.getMotifAdmission(),
                    "Patient pris en charge",
                    JOptionPane.INFORMATION_MESSAGE
                );
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                fenetrePrincipale,
                "Erreur lors de l'appel du patient : " + ex.getMessage(),
                "Erreur",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void rafraichirListe() {
        try {
            gestionnaire.chargerDepuisBaseDeDonnees();
            panneauTableau.rafraichirPatients(gestionnaire.getPatientsEnAttente());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                fenetrePrincipale,
                "Impossible de rafraîchir la liste : " + ex.getMessage(),
                "Erreur de connexion",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // -------- Méthode privée utilitaire --------

    private JButton creerBouton(String texte, Color couleurFond, String infobulle) {
        JButton bouton = new JButton("<html><center>" + texte + "</center></html>");
        bouton.setBackground(couleurFond);
        bouton.setForeground(Color.WHITE);
        bouton.setFont(new Font("Arial", Font.BOLD, 12));
        bouton.setFocusPainted(false);
        bouton.setBorderPainted(false);
        bouton.setOpaque(true);
        bouton.setToolTipText(infobulle);
        bouton.setPreferredSize(new Dimension(170, 50));
        return bouton;
    }
}
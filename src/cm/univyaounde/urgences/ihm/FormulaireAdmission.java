package cm.univyaounde.urgences.ihm;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;
import java.util.UUID;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import cm.univyaounde.urgences.exception.PatientInvalideException;
import cm.univyaounde.urgences.modele.NiveauPriorite;
import cm.univyaounde.urgences.modele.Patient;




/**
 * Boîte de dialogue modale pour saisir un nouveau patient.
 * S'ouvre depuis PanneauCommandes via le bouton "Admettre un patient".
 */
public class FormulaireAdmission extends JDialog {

    private final JTextField champNom;
    private final JTextField champPrenom;
    private final JTextField champMotif;
    private final JComboBox<NiveauPriorite> comboPriorite;

    private Patient patientCree = null; // null si annulé

    public FormulaireAdmission(Window parent) {
        super(parent, "Admettre un nouveau patient", ModalityType.APPLICATION_MODAL);

        // ---------- Champs de saisie ----------
        champNom      = new JTextField(20);
        champPrenom   = new JTextField(20);
        champMotif    = new JTextField(20);
        comboPriorite = new JComboBox<>(NiveauPriorite.values());

        comboPriorite.setRenderer((list, valeur, index, estSelectionne, aFocus) -> {
            JLabel label = new JLabel(valeur == null ? "" : valeur.getDescription());
            label.setOpaque(true);
            if (valeur != null) {
                label.setBackground(switch (valeur) {
                    case ROUGE  -> new Color(255, 180, 180);
                    case ORANGE -> new Color(255, 220, 150);
                    case VERT   -> new Color(180, 230, 180);
                });
            }
            if (estSelectionne) label.setBackground(list.getSelectionBackground());
            return label;
        });

        // ---------- Panneau de formulaire (GridLayout) ----------
        JPanel panneauFormulaire = new JPanel(new GridLayout(4, 2, 8, 10));
        panneauFormulaire.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));

        panneauFormulaire.add(creerLabel("Nom * :"));
        panneauFormulaire.add(champNom);
        panneauFormulaire.add(creerLabel("Prénom :"));
        panneauFormulaire.add(champPrenom);
        panneauFormulaire.add(creerLabel("Motif d'admission :"));
        panneauFormulaire.add(champMotif);
        panneauFormulaire.add(creerLabel("Niveau de priorité * :"));
        panneauFormulaire.add(comboPriorite);

        // ---------- Boutons ----------
        JButton btnValider  = new JButton("Admettre");
        JButton btnAnnuler  = new JButton("Annuler");

        btnValider.setBackground(new Color(60, 130, 60));
        btnValider.setForeground(Color.WHITE);
        btnValider.setFont(new Font("Arial", Font.BOLD, 13));
        btnValider.setFocusPainted(false);

        btnAnnuler.setBackground(new Color(180, 60, 60));
        btnAnnuler.setForeground(Color.WHITE);
        btnAnnuler.setFont(new Font("Arial", Font.BOLD, 13));
        btnAnnuler.setFocusPainted(false);

        JPanel panneauBoutons = new JPanel();
        panneauBoutons.setBorder(BorderFactory.createEmptyBorder(5, 0, 15, 0));
        panneauBoutons.add(btnValider);
        panneauBoutons.add(btnAnnuler);

        // ---------- Titre interne ----------
        JLabel titre = new JLabel("Nouvelle admission aux urgences", SwingConstants.CENTER);
        titre.setFont(new Font("Arial", Font.BOLD, 14));
        titre.setForeground(new Color(40, 80, 140));
        titre.setBorder(BorderFactory.createEmptyBorder(15, 0, 5, 0));

        // ---------- Assemblage ----------
        add(titre, BorderLayout.NORTH);
        add(panneauFormulaire, BorderLayout.CENTER);
        add(panneauBoutons, BorderLayout.SOUTH);

        // ---------- Événements ----------
        btnValider.addActionListener(e -> valider());
        btnAnnuler.addActionListener(e -> dispose());

        // Valider avec la touche Entrée
        getRootPane().setDefaultButton(btnValider);

        // ---------- Configuration de la fenêtre ----------
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    private void valider() {
        String nom      = champNom.getText().trim();
        String prenom   = champPrenom.getText().trim();
        String motif    = champMotif.getText().trim();
        NiveauPriorite priorite = (NiveauPriorite) comboPriorite.getSelectedItem();

        try {
            String id = "PAT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            patientCree = new Patient(id, nom, prenom, priorite, motif);
            dispose();
        } catch (PatientInvalideException ex) {
            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Saisie invalide",
                JOptionPane.WARNING_MESSAGE
            );
        }
    }

    /**
     * Retourne le patient créé après validation du formulaire,
     * ou null si l'utilisateur a annulé.
     */
    public Patient getPatientCree() {
        return patientCree;
    }

    private JLabel creerLabel(String texte) {
        JLabel label = new JLabel(texte, SwingConstants.RIGHT);
        label.setFont(new Font("Arial", Font.PLAIN, 13));
        return label;
    }
}

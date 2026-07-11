package cm.univyaounde.urgences.ihm;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import cm.univyaounde.urgences.modele.Patient;





/**
 * Panneau contenant la JTable d'affichage des patients en salle d'attente.
 *
 * Responsabilités :
 *  - Afficher la liste des patients triée par priorité
 *  - Coloriser les lignes selon le niveau de priorité (via RenduPriorite)
 *  - Afficher le temps d'attente moyen mis à jour par le ThreadHorloge
 *
 * Ce panneau est mis à jour depuis le ThreadHorloge via
 * SwingUtilities.invokeLater() pour respecter l'Event Dispatch Thread.
 */
public class PanneauTableau extends JPanel {

    private final ModeleTablePatients modeleTable;
    private final JTable tablePatients;
    private final JLabel labelTempsAttente;
    private final JLabel labelNombrePatients;

    public PanneauTableau() {
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ---------- En-tête du panneau ----------
        JLabel titre = new JLabel("Patients en salle d'attente", SwingConstants.LEFT);
        titre.setFont(new Font("Arial", Font.BOLD, 16));
        titre.setForeground(new Color(40, 80, 140));

        // ---------- Statistiques (mises à jour par le thread) ----------
        JPanel panneauStats = new JPanel(new BorderLayout());
        panneauStats.setBackground(new Color(240, 244, 250));
        panneauStats.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 210, 230)),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));

        labelNombrePatients = new JLabel("Patients en attente : 0");
        labelNombrePatients.setFont(new Font("Arial", Font.PLAIN, 13));

        labelTempsAttente = new JLabel("Temps d'attente moyen : --");
        labelTempsAttente.setFont(new Font("Arial", Font.PLAIN, 13));
        labelTempsAttente.setHorizontalAlignment(SwingConstants.RIGHT);

        panneauStats.add(labelNombrePatients, BorderLayout.WEST);
        panneauStats.add(labelTempsAttente, BorderLayout.EAST);

        // ---------- JTable ----------
        modeleTable = new ModeleTablePatients();
        tablePatients = new JTable(modeleTable);
        tablePatients.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablePatients.setRowHeight(28);
        tablePatients.setFont(new Font("Arial", Font.PLAIN, 13));
        tablePatients.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        tablePatients.getTableHeader().setBackground(new Color(60, 100, 180));
        tablePatients.getTableHeader().setForeground(Color.WHITE);
        tablePatients.setGridColor(new Color(220, 225, 235));
        tablePatients.setShowGrid(true);

        // Appliquer le rendu coloré à toutes les colonnes
        RenduPriorite rendu = new RenduPriorite(modeleTable);
        for (int i = 0; i < modeleTable.getColumnCount(); i++) {
            tablePatients.getColumnModel().getColumn(i).setCellRenderer(rendu);
        }

        // Largeurs de colonnes
        tablePatients.getColumnModel().getColumn(0).setPreferredWidth(80);   // ID
        tablePatients.getColumnModel().getColumn(1).setPreferredWidth(160);  // Nom
        tablePatients.getColumnModel().getColumn(2).setPreferredWidth(120);  // Priorité
        tablePatients.getColumnModel().getColumn(3).setPreferredWidth(220);  // Motif
        tablePatients.getColumnModel().getColumn(4).setPreferredWidth(140);  // Heure

        JScrollPane scrollPane = new JScrollPane(tablePatients);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(180, 195, 220)));

        // ---------- Légende des couleurs ----------
        JPanel panneauLegende = new JPanel();
        panneauLegende.setBackground(getBackground());
        panneauLegende.add(creerLabelLegende("● ROUGE : urgence vitale", new Color(200, 60, 60)));
        panneauLegende.add(creerLabelLegende("   ● ORANGE : urgence relative", new Color(200, 120, 0)));
        panneauLegende.add(creerLabelLegende("   ● VERT : non urgent", new Color(60, 150, 60)));

        // ---------- Assemblage ----------
        JPanel panneauNord = new JPanel(new BorderLayout(0, 6));
        panneauNord.add(titre, BorderLayout.NORTH);
        panneauNord.add(panneauStats, BorderLayout.SOUTH);

        add(panneauNord, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(panneauLegende, BorderLayout.SOUTH);
    }

    // -------- API publique utilisée par FenetrePrincipale --------

    /**
     * Rafraîchit la JTable avec la liste fournie.
     * Doit être appelée depuis l'Event Dispatch Thread
     * (via SwingUtilities.invokeLater si appelée depuis un thread).
     */
    public void rafraichirPatients(List<Patient> patients) {
        modeleTable.setPatients(patients);
    }

    /**
     * Met à jour l'affichage du temps d'attente moyen.
     * Appelée depuis ThreadHorloge via SwingUtilities.invokeLater().
     */
    public void mettreAJourTempsAttente(long secondes, int nbPatients) {
        SwingUtilities.invokeLater(() -> {
            long minutes = secondes / 60;
            long sec     = secondes % 60;
            labelTempsAttente.setText(
                "Temps d'attente moyen : " + minutes + " min " + sec + " s"
            );
            labelNombrePatients.setText("Patients en attente : " + nbPatients);
        });
    }

    /** Retourne le patient sélectionné dans la table, ou null si aucun. */
    public Patient getPatientSelectionne() {
        int ligne = tablePatients.getSelectedRow();
        if (ligne < 0) return null;
        return modeleTable.getPatientLigne(ligne);
    }

    // -------- Méthode privée utilitaire --------

    private JLabel creerLabelLegende(String texte, Color couleur) {
        JLabel label = new JLabel(texte);
        label.setFont(new Font("Arial", Font.PLAIN, 11));
        label.setForeground(couleur);
        return label;
    }
}
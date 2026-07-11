package cm.univyaounde.urgences.ihm;

import java.awt.Color;
import java.awt.Component;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

import cm.univyaounde.urgences.modele.NiveauPriorite;
import cm.univyaounde.urgences.modele.Patient;




/**
 * Colorise les lignes de la JTable selon le niveau de priorité du patient :
 *  - ROUGE  → fond rouge clair
 *  - ORANGE → fond orange clair
 *  - VERT   → fond vert clair
 */
public class RenduPriorite extends DefaultTableCellRenderer {

    private static final Color COULEUR_ROUGE  = new Color(255, 180, 180);
    private static final Color COULEUR_ORANGE = new Color(255, 220, 150);
    private static final Color COULEUR_VERT   = new Color(180, 230, 180);

    private final ModeleTablePatients modele;

    public RenduPriorite(ModeleTablePatients modele) {
        this.modele = modele;
    }

    @Override
    public Component getTableCellRendererComponent(
            JTable table, Object valeur, boolean estSelectionne,
            boolean aFocus, int ligne, int colonne) {

        super.getTableCellRendererComponent(
                table, valeur, estSelectionne, aFocus, ligne, colonne);

        Patient patient = modele.getPatientLigne(ligne);

        if (!estSelectionne) {
            NiveauPriorite priorite = patient.getPriorite();
            Color couleurFond = switch (priorite) {
                case ROUGE  -> COULEUR_ROUGE;
                case ORANGE -> COULEUR_ORANGE;
                case VERT   -> COULEUR_VERT;
            };
            setBackground(couleurFond);
        } else {
            setBackground(table.getSelectionBackground());
        }

        return this;
    }
}

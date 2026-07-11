package cm.univyaounde.urgences.ihm;


import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

import cm.univyaounde.urgences.modele.Patient;



/**
 * Modèle de données pour la JTable des patients.
 * Étend AbstractTableModel pour contrôler exactement ce qu'affiche la table.
 */
public class ModeleTablePatients extends AbstractTableModel {

    private static final String[] COLONNES = {
        "ID", "Nom complet", "Priorité", "Motif d'admission", "Heure d'arrivée"
    };

    private static final DateTimeFormatter FORMATEUR =
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private List<Patient> patients = new ArrayList<>();

    /** Remplace toute la liste et rafraîchit la table. */
    public void setPatients(List<Patient> patients) {
        this.patients = new ArrayList<>(patients);
        fireTableDataChanged();
    }

    public Patient getPatientLigne(int ligne) {
        return patients.get(ligne);
    }

    @Override public int getRowCount()    { return patients.size(); }
    @Override public int getColumnCount() { return COLONNES.length; }
    @Override public String getColumnName(int col) { return COLONNES[col]; }
    @Override public boolean isCellEditable(int row, int col) { return false; }

    @Override
    public Object getValueAt(int ligne, int colonne) {
        Patient p = patients.get(ligne);
        return switch (colonne) {
            case 0 -> p.getId();
            case 1 -> p.getNomComplet();
            case 2 -> p.getPriorite().getDescription();
            case 3 -> p.getMotifAdmission();
            case 4 -> p.getHeureArrivee().format(FORMATEUR);
            default -> "";
        };
    }
}
package cm.univyaounde.urgences;

import modele.NiveauPriorite;
import modele.Patient;
import thread.EcouteurHorloge;
import thread.ThreadHorloge;

import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import java.util.LinkedList;
import java.util.Queue;

public class App implements EcouteurHorloge {

    private final JLabel labelTempsAttente = new JLabel("Temps d'attente moyen : 0 min");

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new App().demarrer());
    }

    public void demarrer() {
        Queue<Patient> salleDattente = new LinkedList<>();
        salleDattente.add(new Patient("Dupont", "Alice", NiveauPriorite.ROUGE, "Douleur thoracique"));

        ThreadHorloge threadHorloge = new ThreadHorloge(labelTempsAttente, salleDattente);
        threadHorloge.ajouterEcouteur(this);
        threadHorloge.demarrer();

        System.out.println("Horloge démarrée. L'application écoute les mises à jour du temps d'attente.");
    }

    @Override
    public void actualiserTempsAttenteMoyen(long tempsAttenteMoyenSecondes, int nombrePatientsEnAttente) {
        System.out.printf(
                "Mise à jour horloge : %d seconde(s) en moyenne pour %d patient(s) en attente%n",
                tempsAttenteMoyenSecondes,
                nombrePatientsEnAttente
        );
    }
}

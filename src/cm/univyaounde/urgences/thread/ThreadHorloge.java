package thread;

import modele.Patient;

import javax.swing.JLabel;
import javax.swing.Timer;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

public class ThreadHorloge {

    private final JLabel labelAffichage;
    private final Queue<Patient> salleDattente;
    private final Timer timer;
    private final List<EcouteurHorloge> ecouteurs = new ArrayList<>();

    public ThreadHorloge(JLabel labelAffichage, Queue<Patient> salleDattente) {
        this.labelAffichage = labelAffichage;
        this.salleDattente = salleDattente;

        this.timer = new Timer(1000, e -> calculerEtAfficherMoyenne());
    }

    public void ajouterEcouteur(EcouteurHorloge ecouteur) {
        if (ecouteur != null && !ecouteurs.contains(ecouteur)) {
            ecouteurs.add(ecouteur);
        }
    }

    public void retirerEcouteur(EcouteurHorloge ecouteur) {
        ecouteurs.remove(ecouteur);
    }

    public void demarrer() {
        if (!timer.isRunning()) {
            timer.start();
        }
    }

    public void arreter() {
        timer.stop();
    }

    private void calculerEtAfficherMoyenne() {
        if (labelAffichage == null) {
            return;
        }

        if (salleDattente == null || salleDattente.isEmpty()) {
            labelAffichage.setText("Temps d'attente moyen : 0 min");
            notifierEcouteurs(0, 0);
            return;
        }

        long sommeMinutes = 0;
        LocalDateTime maintenant = LocalDateTime.now();

        for (Patient patient : salleDattente) {
            Duration duree = Duration.between(patient.getHeureArrivee(), maintenant);
            sommeMinutes += Math.max(0, duree.toMinutes());
        }

        long moyenne = sommeMinutes / salleDattente.size();
        labelAffichage.setText("Temps d'attente moyen : " + moyenne + " min");
        notifierEcouteurs(moyenne * 60, salleDattente.size());
    }

    private void notifierEcouteurs(long tempsAttenteMoyenSecondes, int nombrePatientsEnAttente) {
        for (EcouteurHorloge ecouteur : ecouteurs) {
            ecouteur.actualiserTempsAttenteMoyen(tempsAttenteMoyenSecondes, nombrePatientsEnAttente);
        }
    }
}
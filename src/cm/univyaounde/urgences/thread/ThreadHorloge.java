package cm.univyaounde.urgences.thread;



import javax.swing.JLabel;
import javax.swing.Timer;

import cm.univyaounde.urgences.modele.GestionnaireUrgences;
import cm.univyaounde.urgences.modele.Patient;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

public class ThreadHorloge {

    private final JLabel labelAffichage;
    private final Queue<Patient> salleDattente;
    private final GestionnaireUrgences gestionnaire;
    private final Timer timer;
    private final List<EcouteurHorloge> ecouteurs = new ArrayList<>();

    public ThreadHorloge(JLabel labelAffichage, Queue<Patient> salleDattente) {
        this(labelAffichage, salleDattente, null);
    }

    public ThreadHorloge(GestionnaireUrgences gestionnaire) {
        this(null, null, gestionnaire);
    }

    private ThreadHorloge(JLabel labelAffichage, Queue<Patient> salleDattente, GestionnaireUrgences gestionnaire) {
        this.labelAffichage = labelAffichage;
        this.salleDattente = salleDattente;
        this.gestionnaire = gestionnaire;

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

    public void start() {
        demarrer();
    }

    public void arreter() {
        timer.stop();
    }

    private void calculerEtAfficherMoyenne() {
        List<Patient> patientsEnAttente = obtenirPatientsEnAttente();

        if (patientsEnAttente.isEmpty()) {
            if (labelAffichage != null) {
                labelAffichage.setText("Temps d'attente moyen : 0 min");
            }
            notifierEcouteurs(0, 0);
            return;
        }

        long sommeMinutes = 0;
        LocalDateTime maintenant = LocalDateTime.now();

        for (Patient patient : patientsEnAttente) {
            Duration duree = Duration.between(patient.getHeureArrivee(), maintenant);
            sommeMinutes += Math.max(0, duree.toMinutes());
        }

        long moyenne = sommeMinutes / patientsEnAttente.size();
        if (labelAffichage != null) {
            labelAffichage.setText("Temps d'attente moyen : " + moyenne + " min");
        }
        notifierEcouteurs(moyenne * 60, patientsEnAttente.size());
    }

    private List<Patient> obtenirPatientsEnAttente() {
        if (salleDattente != null && !salleDattente.isEmpty()) {
            return new ArrayList<>(salleDattente);
        }
        if (gestionnaire != null) {
            return gestionnaire.getPatientsEnAttente();
        }
        return new ArrayList<>();
    }

    private void notifierEcouteurs(long tempsAttenteMoyenSecondes, int nombrePatientsEnAttente) {
        for (EcouteurHorloge ecouteur : ecouteurs) {
            ecouteur.actualiserTempsAttenteMoyen(tempsAttenteMoyenSecondes, nombrePatientsEnAttente);
        }
    }
}
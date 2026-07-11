package cm.univyaounde.urgences.modele;

import java.time.LocalDateTime;
import java.util.UUID;

import cm.univyaounde.urgences.exception.PatientInvalideException;



/**
 * Représente un patient admis aux urgences.
 *
 * Implémente Comparable<Patient> pour permettre le tri automatique
 * (PriorityQueue, Collections.sort, TreeSet) selon la sévérité de la
 * pathologie, puis selon l'heure d'arrivée en cas d'égalité de priorité.
 */
public class Patient implements Comparable<Patient> {

    private final String id;
    private String nom;
    private String prenom;
    private NiveauPriorite priorite;
    private final LocalDateTime heureArrivee;
    private String motifAdmission;
    private boolean archive;

    public Patient(String nom, String prenom, NiveauPriorite priorite, String motifAdmission) {
        this.id = UUID.randomUUID().toString();
        this.heureArrivee = LocalDateTime.now();
        this.archive = false;
        setNom(nom);
        setPrenom(prenom);
        setPriorite(priorite);
        setMotifAdmission(motifAdmission);
    }

    /**
     * Constructeur utilisé par le DAO pour reconstruire un Patient
     * depuis une ligne de la base de données (où l'heure d'arrivée
     * et le statut archivé existent déjà).
     */
    public Patient(String id, String nom, String prenom, NiveauPriorite priorite,
                   LocalDateTime heureArrivee, String motifAdmission, boolean archive) {
        this.id = id;
        this.heureArrivee = heureArrivee;
        this.archive = archive;
        setNom(nom);
        setPrenom(prenom);
        setPriorite(priorite);
        setMotifAdmission(motifAdmission);
    }

    public Patient(String id, String nom, String prenom, NiveauPriorite priorite, String motifAdmission) {
        this(id, nom, prenom, priorite, LocalDateTime.now(), motifAdmission, false);
    }

    /**
     * Compare ce patient à un autre selon la règle métier :
     * 1) le niveau de priorité (ROUGE avant ORANGE avant VERT)
     * 2) en cas d'égalité, l'heure d'arrivée la plus ancienne d'abord
     */
    public int compareAvec(Patient autre) {
        int cmp = Integer.compare(this.priorite.getPoids(), autre.priorite.getPoids());
        if (cmp != 0) return cmp;
        return this.heureArrivee.compareTo(autre.heureArrivee);
    }

    @Override
    public int compareTo(Patient autre) {
        return compareAvec(autre);
    }



    // ----- Getters / Setters (encapsulation stricte) -----

    public String getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        if (nom == null || nom.isBlank()) {
            throw new PatientInvalideException("Le nom ne peut pas être vide");
        }
        this.nom = nom.trim();
    }

    public String getPrenom() {
        return prenom;
    }

    public String getNomComplet() {
        return nom + " " + prenom;
    }

    public void setPrenom(String prenom) {
        if (prenom == null || prenom.isBlank()) {
            throw new PatientInvalideException("Le prénom ne peut pas être vide");
        }
        this.prenom = prenom.trim();
    }

    public NiveauPriorite getPriorite() {
        return priorite;
    }

    public void setPriorite(NiveauPriorite priorite) {
        if (priorite == null) {
            throw new PatientInvalideException("La priorité ne peut pas être nulle");
        }
        this.priorite = priorite;
    }

    public LocalDateTime getHeureArrivee() {
        return heureArrivee;
    }

    public String getMotifAdmission() {
        return motifAdmission;
    }

    public void setMotifAdmission(String motifAdmission) {
        this.motifAdmission = motifAdmission;
    }

    public boolean isArchive() {
        return archive;
    }

    public void setArchive(boolean archive) {
        this.archive = archive;
    }

    @Override
    public String toString() {
        return "Patient{" +
                "id='" + id + '\'' +
                ", nom='" + nom + '\'' +
                ", prenom='" + prenom + '\'' +
                ", priorite=" + priorite +
                ", heureArrivee=" + heureArrivee +
                ", motifAdmission='" + motifAdmission + '\'' +
                ", archive=" + archive +
                '}';
    }
}

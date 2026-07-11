package cm.univyaounde.urgences.modele;


/**
 * Représente le niveau de gravité médicale d'un patient aux urgences.
 * L'ordre de déclaration (ROUGE, ORANGE, VERT) correspond à l'ordre
 * naturel de priorité décroissante : ROUGE est le plus urgent.
 */
public enum NiveauPriorite {

    ROUGE(1, "Urgence vitale immédiate"),
    ORANGE(2, "Urgence relative"),
    VERT(3, "Non urgent");

    private final int poids;
    private final String description;

    /**
     * Constructeur privé (implicite pour un enum) : appelé une seule fois
     * pour chaque constante lors de l'initialisation de la classe.
     */
    NiveauPriorite(int poids, String description) {
        this.poids = poids;
        this.description = description;
    }

    /**
     * Plus le poids est petit, plus le patient est prioritaire.
     * Utile pour la comparaison dans Patient.comparerAvec().
     */
    public int getPoids() {
        return poids;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return name() + " (" + description + ")";
    }
}
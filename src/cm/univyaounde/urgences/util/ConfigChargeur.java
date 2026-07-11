package cm.univyaounde.urgences.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Charge le fichier resources/config.properties (identifiants MySQL).
 *
 * Lit le fichier depuis le classpath (et non depuis un chemin disque en
 * dur), ce qui le rend portable entre Linux et Windows : peu importe où
 * le projet est cloné, tant que "resources" fait partie du classpath au
 * lancement (voir compile-run.sh / compile-run.bat), ce code fonctionne
 * de manière identique sur les deux OS.
 */
public class ConfigChargeur {

    private static final String FICHIER_CONFIG = "config.properties";
    private static Properties proprietes;

    // Empêche l'instanciation : classe utilitaire à méthodes statiques uniquement.
    private ConfigChargeur() {
    }

    public static synchronized String getProprieteObligatoire(String cle) {
        chargerSiNecessaire();

        String valeur = proprietes.getProperty(cle);
        if (valeur == null || valeur.isBlank()) {
            throw new IllegalStateException("Propriete de configuration manquante : " + cle);
        }

        return valeur.trim();
    }

    private static void chargerSiNecessaire() {
        if (proprietes != null) {
            return;
        }

        try (InputStream flux = ConfigChargeur.class.getClassLoader().getResourceAsStream(FICHIER_CONFIG)) {
            if (flux == null) {
                throw new IllegalStateException(
                        "Fichier " + FICHIER_CONFIG + " introuvable dans le classpath. " +
                        "Copie resources/config.properties.example vers resources/config.properties."
                );
            }

            Properties chargees = new Properties();
            chargees.load(flux);
            proprietes = chargees;
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de lire le fichier " + FICHIER_CONFIG, e);
        }
    }
}

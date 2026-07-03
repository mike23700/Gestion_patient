package util;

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
}

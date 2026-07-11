package cm.univyaounde.urgences.exception;


/**
 * Exception levée lorsqu'un patient est créé ou modifié avec des
 * données invalides (champs obligatoires manquants, priorité nulle, etc.).
 *
 * Hérite de RuntimeException pour ne pas obliger l'appelant à un
 * try-catch systématique ; elle doit cependant être capturée et
 * affichée proprement côté IHM via JOptionPane.
 */
public class PatientInvalideException extends RuntimeException {

    public PatientInvalideException(String message) {
        super(message);
    }

    public PatientInvalideException(String message, Throwable cause) {
        super(message, cause);
    }

}

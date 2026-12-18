package course.exceptions;

/** Levée quand un pseudo ne respecte pas le format attendu ou est déjà pris. */
public class PseudoInvalideException extends Exception {

    public PseudoInvalideException(String message) {
        super(message);
    }
}

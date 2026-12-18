package course.exceptions;

/** Levée quand un joueur veut miser plus de jetons qu'il n'en possède. */
public class SoldeInsuffisantException extends Exception {

    private final int solde;
    private final int mise;

    public SoldeInsuffisantException(int solde, int mise) {
        super("Solde insuffisant : vous voulez miser " + mise
                + " jetons mais vous n'en avez que " + solde + ".");
        this.solde = solde;
        this.mise = mise;
    }

    public int getSolde() {
        return solde;
    }

    public int getMise() {
        return mise;
    }
}

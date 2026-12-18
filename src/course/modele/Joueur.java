package course.modele;

import course.exceptions.PseudoInvalideException;
import course.exceptions.SoldeInsuffisantException;

import java.io.Serializable;
import java.util.regex.Pattern;

/**
 * Un joueur qui parie avec des jetons fictifs.
 * Sérialisable pour être sauvegardé entre deux lancements du jeu.
 */
public class Joueur implements Serializable, Comparable<Joueur> {

    private static final long serialVersionUID = 1L;

    public static final int SOLDE_INITIAL = 100;

    /** 3 à 15 caractères : lettres non accentuées, chiffres, _ ou -. */
    private static final Pattern FORMAT_PSEUDO = Pattern.compile("^[A-Za-z0-9_-]{3,15}$");

    private final String pseudo;
    private int solde;
    private int nbParisGagnes;

    /** Gain ou perte de la dernière course : inutile de le sauvegarder, d'où transient. */
    private transient int derniereVariation;

    public Joueur(String pseudo) throws PseudoInvalideException {
        if (pseudo == null || !FORMAT_PSEUDO.matcher(pseudo).matches()) {
            throw new PseudoInvalideException("Le pseudo doit contenir 3 à 15 caractères "
                    + "(lettres sans accent, chiffres, _ ou -).");
        }
        this.pseudo = pseudo;
        this.solde = SOLDE_INITIAL;
    }

    public void debiter(int montant) throws SoldeInsuffisantException {
        if (montant > solde) {
            throw new SoldeInsuffisantException(solde, montant);
        }
        solde -= montant;
    }

    public void crediter(int montant) {
        solde += montant;
    }

    public void enregistrerPariGagne() {
        nbParisGagnes++;
    }

    public String getPseudo() {
        return pseudo;
    }

    public int getSolde() {
        return solde;
    }

    public int getNbParisGagnes() {
        return nbParisGagnes;
    }

    public int getDerniereVariation() {
        return derniereVariation;
    }

    public void setDerniereVariation(int derniereVariation) {
        this.derniereVariation = derniereVariation;
    }

    /** Classement : le plus de jetons d'abord, puis ordre alphabétique. */
    @Override
    public int compareTo(Joueur autre) {
        int comparaison = Integer.compare(autre.solde, this.solde);
        return comparaison != 0 ? comparaison : pseudo.compareToIgnoreCase(autre.pseudo);
    }

    /** Deux joueurs sont égaux s'ils ont le même pseudo (sans tenir compte de la casse). */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Joueur)) {
            return false;
        }
        return pseudo.equalsIgnoreCase(((Joueur) o).pseudo);
    }

    @Override
    public int hashCode() {
        return pseudo.toLowerCase().hashCode();
    }

    @Override
    public String toString() {
        return pseudo + " (" + solde + " jetons)";
    }
}

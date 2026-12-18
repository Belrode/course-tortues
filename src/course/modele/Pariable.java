package course.modele;

/**
 * Tout ce sur quoi on peut parier possède une cote.
 * Le gain est calculé à partir de la mise et de la cote.
 */
public interface Pariable {

    /** Multiplicateur appliqué à la mise en cas de victoire. */
    double getCote();

    /** Somme reçue (mise comprise) si le pari est gagnant. */
    default int calculerGain(int mise) {
        return (int) Math.round(mise * getCote());
    }
}

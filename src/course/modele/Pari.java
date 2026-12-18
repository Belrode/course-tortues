package course.modele;

/** Le pari d'un joueur sur une tortue pour une course donnée. */
public class Pari {

    private final Joueur joueur;
    private final Tortue tortue;
    private final int mise;

    public Pari(Joueur joueur, Tortue tortue, int mise) {
        this.joueur = joueur;
        this.tortue = tortue;
        this.mise = mise;
    }

    public boolean estGagnant(Tortue gagnante) {
        return tortue == gagnante;
    }

    /** Somme reçue si la tortue gagne (mise comprise). */
    public int getGainPotentiel() {
        return tortue.calculerGain(mise);
    }

    /** Bénéfice (positif) ou perte (négative) une fois la course terminée. */
    public int getResultatNet(Tortue gagnante) {
        return estGagnant(gagnante) ? getGainPotentiel() - mise : -mise;
    }

    public Joueur getJoueur() {
        return joueur;
    }

    public Tortue getTortue() {
        return tortue;
    }

    public int getMise() {
        return mise;
    }
}

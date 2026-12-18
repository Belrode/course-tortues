package course.modele;

import java.util.Random;

/**
 * Classe abstraite commune à toutes les tortues.
 * <p>
 * La méthode {@link #avancer()} est la même pour toutes, mais elle appelle
 * {@link #calculerDeplacement()} qui est redéfinie dans chaque sous-classe :
 * c'est le polymorphisme qui donne à chaque tortue sa façon de courir.
 */
public abstract class Tortue implements Pariable {

    /** Distance à parcourir pour franchir la ligne d'arrivée. */
    public static final double DISTANCE_ARRIVEE = 1000;

    protected static final Random HASARD = new Random();

    private final String nom;
    private final CouleurTortue couleur;
    private double position;
    /** Petit bonus ou malus tiré au hasard à chaque course (entre 0.9 et 1.1). */
    private double forme = 1.0;

    protected Tortue(String nom, CouleurTortue couleur) {
        this.nom = nom;
        this.couleur = couleur;
    }

    /** Nom du type de tortue (Rapide, Régulière...). */
    public abstract String getType();

    /** Courte phrase qui décrit la façon de courir. */
    public abstract String getDescription();

    /** Distance parcourue pendant un tour de course (peut être négative). */
    protected abstract double calculerDeplacement();

    /** Fait avancer la tortue d'un tour, si elle n'est pas déjà arrivée. */
    public final void avancer() {
        if (!estArrivee()) {
            position = Math.max(0, position + calculerDeplacement() * forme);
        }
    }

    /** Remet la tortue sur la ligne de départ avant une nouvelle course. */
    public void reinitialiser() {
        position = 0;
        forme = 0.9 + HASARD.nextDouble() * 0.2;
    }

    public boolean estArrivee() {
        return position >= DISTANCE_ARRIVEE;
    }

    /** Avancement entre 0.0 (départ) et 1.0 (arrivée). */
    public double getProgression() {
        return Math.min(1.0, position / DISTANCE_ARRIVEE);
    }

    public double getPosition() {
        return position;
    }

    public String getNom() {
        return nom;
    }

    public CouleurTortue getCouleur() {
        return couleur;
    }

    @Override
    public String toString() {
        return nom + " (" + getType() + ")";
    }
}

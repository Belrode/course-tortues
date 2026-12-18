package course.modele;

/** Tortue qui part très vite mais se fatigue au fil de la course. */
public class TortueRapide extends Tortue {

    private double energie = 1.0;

    public TortueRapide(String nom, CouleurTortue couleur) {
        super(nom, couleur);
    }

    @Override
    public String getType() {
        return "Rapide";
    }

    @Override
    public String getDescription() {
        return "Démarre en trombe, puis s'essouffle";
    }

    @Override
    public double getCote() {
        return 3.5;
    }

    @Override
    protected double calculerDeplacement() {
        double deplacement = (7 + HASARD.nextDouble() * 2) * energie;
        energie = Math.max(0.45, energie - 0.005);
        return deplacement;
    }

    @Override
    public void reinitialiser() {
        super.reinitialiser();
        energie = 1.0;
    }
}

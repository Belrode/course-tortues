package course.modele;

/** Tortue qui garde à peu près la même vitesse du début à la fin. */
public class TortueReguliere extends Tortue {

    public TortueReguliere(String nom, CouleurTortue couleur) {
        super(nom, couleur);
    }

    @Override
    public String getType() {
        return "Régulière";
    }

    @Override
    public String getDescription() {
        return "Lente mais constante";
    }

    @Override
    public double getCote() {
        return 4.5;
    }

    @Override
    protected double calculerDeplacement() {
        return 4.4 + HASARD.nextDouble() * 0.8;
    }
}

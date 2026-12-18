package course.modele;

/** Tortue imprévisible : elle peut sprinter d'un coup... ou reculer. */
public class TortueImprevisible extends Tortue {

    public TortueImprevisible(String nom, CouleurTortue couleur) {
        super(nom, couleur);
    }

    @Override
    public String getType() {
        return "Imprévisible";
    }

    @Override
    public String getDescription() {
        return "Sprints soudains, parfois recule";
    }

    @Override
    public double getCote() {
        return 10.0;
    }

    @Override
    protected double calculerDeplacement() {
        double tirage = HASARD.nextDouble();
        if (tirage < 0.12) {
            return 6 + HASARD.nextDouble() * 10;   // sprint
        } else if (tirage < 0.22) {
            return -2;                             // demi-tour !
        }
        return 3.4 + HASARD.nextDouble() * 2;      // allure normale
    }
}

package course.modele;

/** Les différentes étapes de la vie d'une course. */
public enum EtatCourse {
    PREPARATION("Paris ouverts"),
    EN_COURS("Course en cours"),
    TERMINEE("Course terminée");

    private final String libelle;

    EtatCourse(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}

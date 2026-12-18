package course.modele;

import java.awt.Color;

/**
 * Couleurs possibles pour la carapace d'une tortue.
 * Chaque constante de l'enum porte un libellé et une couleur AWT.
 */
public enum CouleurTortue {
    ROUGE("Rouge", new Color(211, 47, 47)),
    BLEU("Bleu", new Color(30, 136, 229)),
    JAUNE("Jaune", new Color(251, 192, 45)),
    VIOLET("Violet", new Color(142, 36, 170)),
    ORANGE("Orange", new Color(245, 124, 0));

    private final String libelle;
    private final Color couleur;

    CouleurTortue(String libelle, Color couleur) {
        this.libelle = libelle;
        this.couleur = couleur;
    }

    public String getLibelle() {
        return libelle;
    }

    public Color getCouleur() {
        return couleur;
    }
}

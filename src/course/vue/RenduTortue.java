package course.vue;

import course.modele.Tortue;

import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Component;

/** Affiche une tortue dans une cellule de tableau : pastille de couleur + nom. */
class RenduTortue extends DefaultTableCellRenderer {

    @Override
    public Component getTableCellRendererComponent(JTable table, Object valeur, boolean selectionnee,
                                                   boolean focus, int ligne, int colonne) {
        super.getTableCellRendererComponent(table, valeur, selectionnee, focus, ligne, colonne);
        if (valeur instanceof Tortue) {
            Tortue tortue = (Tortue) valeur;
            setText(tortue.getNom());
            setIcon(Style.creerPastille(tortue.getCouleur().getCouleur()));
        } else {
            setIcon(null);
        }
        return this;
    }
}

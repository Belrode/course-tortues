package course;

import course.modele.Jeu;
import course.vue.FenetrePrincipale;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Lance le jeu. */
public class Main {

    public static void main(String[] args) {
        try {
            // Apparence du système (Windows, macOS...) plutôt que celle de Java par défaut.
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Apparence système indisponible, apparence par défaut utilisée.");
        }
        // Toute l'interface Swing doit être créée dans le thread de Swing (EDT).
        SwingUtilities.invokeLater(() -> new FenetrePrincipale(new Jeu()).setVisible(true));
    }
}

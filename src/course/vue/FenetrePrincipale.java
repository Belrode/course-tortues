package course.vue;

import course.modele.Jeu;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * La fenêtre unique de l'application. Elle utilise un CardLayout :
 * chaque écran est une « carte » et on passe de l'une à l'autre.
 */
public class FenetrePrincipale extends JFrame {

    private static final String ACCUEIL = "accueil";
    private static final String PARIS = "paris";
    private static final String COURSE = "course";
    private static final String RESULTATS = "resultats";
    private static final String HISTORIQUE = "historique";

    private final Jeu jeu;
    private final CardLayout cartes = new CardLayout();
    private final JPanel conteneur = new JPanel(cartes);

    private final PanneauAccueil panneauAccueil;
    private final PanneauParis panneauParis;
    private final PanneauCourse panneauCourse;
    private final PanneauResultats panneauResultats;
    private final PanneauHistorique panneauHistorique;

    public FenetrePrincipale(Jeu jeu) {
        super("Course de tortues");
        this.jeu = jeu;

        panneauAccueil = new PanneauAccueil(this, jeu);
        panneauParis = new PanneauParis(this, jeu);
        panneauCourse = new PanneauCourse(this, jeu);
        panneauResultats = new PanneauResultats(this, jeu);
        panneauHistorique = new PanneauHistorique(this, jeu);

        conteneur.add(panneauAccueil, ACCUEIL);
        conteneur.add(panneauParis, PARIS);
        conteneur.add(panneauCourse, COURSE);
        conteneur.add(panneauResultats, RESULTATS);
        conteneur.add(panneauHistorique, HISTORIQUE);
        getContentPane().add(conteneur);

        // On gère nous-mêmes la fermeture pour sauvegarder avant de quitter.
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                quitter();
            }
        });

        setSize(1050, 700);
        setMinimumSize(new Dimension(900, 620));
        setLocationRelativeTo(null);
        afficherAccueil();
    }

    // ------------------------------------------------------------ navigation

    public void afficherAccueil() {
        panneauAccueil.rafraichir();
        cartes.show(conteneur, ACCUEIL);
    }

    public void afficherParis() {
        if (jeu.getJoueurs().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ajoutez au moins un joueur avant de préparer une course.",
                    "Aucun joueur", JOptionPane.WARNING_MESSAGE);
            return;
        }
        jeu.nouvelleCourse();
        panneauParis.preparer();
        cartes.show(conteneur, PARIS);
    }

    public void lancerCourse() {
        cartes.show(conteneur, COURSE);
        panneauCourse.demarrer();
    }

    public void afficherResultats() {
        panneauResultats.rafraichir();
        cartes.show(conteneur, RESULTATS);
    }

    public void afficherHistorique() {
        panneauHistorique.rafraichir();
        cartes.show(conteneur, HISTORIQUE);
    }

    public void quitter() {
        if (panneauCourse.estEnCours()) {
            int reponse = JOptionPane.showConfirmDialog(this,
                    "Une course est en cours : elle sera annulée et les mises remboursées.\nQuitter quand même ?",
                    "Quitter", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (reponse != JOptionPane.YES_OPTION) {
                return;
            }
            panneauCourse.arreter();
        }
        jeu.fermer();
        dispose();
        System.exit(0);
    }
}

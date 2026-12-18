package course.vue;

import course.modele.Course;
import course.modele.EtatCourse;
import course.modele.Jeu;
import course.modele.Pari;
import course.modele.Tortue;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Écran de la course. Un javax.swing.Timer déclenche un « tour » toutes les
 * 30 ms : le modèle avance, puis on demande à la piste de se redessiner.
 */
class PanneauCourse extends JPanel {

    private static final int DELAI_MS = 30;

    private final FenetrePrincipale fenetre;
    private final Jeu jeu;

    private final JLabel titre = Style.creerTitre(" ");
    private final JLabel labelEtat = Style.creerSousTitre(" ");
    private final PisteCourse piste = new PisteCourse();
    private final JProgressBar barreProgression = new JProgressBar(0, 100);
    private final JTextArea zoneParis = new JTextArea();
    private final JButton boutonResultats = Style.creerBouton("Voir les résultats  >");
    private final Timer timer = new Timer(DELAI_MS, new AnimateurCourse());

    private Course course;

    PanneauCourse(FenetrePrincipale fenetre, Jeu jeu) {
        this.fenetre = fenetre;
        this.jeu = jeu;

        setLayout(new BorderLayout(10, 10));
        setBackground(Style.FOND);
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JPanel entete = Style.creerPanneau(new GridLayout(2, 1));
        entete.add(titre);
        entete.add(labelEtat);
        add(entete, BorderLayout.NORTH);

        piste.setBorder(BorderFactory.createLineBorder(Style.VERT_FONCE, 3));
        add(piste, BorderLayout.CENTER);

        zoneParis.setEditable(false);
        zoneParis.setFont(Style.POLICE_TEXTE);
        zoneParis.setBackground(new Color(250, 247, 238));
        zoneParis.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        JScrollPane defilement = new JScrollPane(zoneParis);
        defilement.setPreferredSize(new Dimension(210, 0));
        JPanel panneauParis = Style.creerPanneau(new BorderLayout());
        panneauParis.setBorder(Style.creerBordure("Les paris"));
        panneauParis.add(defilement, BorderLayout.CENTER);
        add(panneauParis, BorderLayout.EAST);

        barreProgression.setStringPainted(true);
        barreProgression.setFont(Style.POLICE_BOUTON);
        barreProgression.setForeground(Style.VERT_GAIN);
        boutonResultats.addActionListener(e -> fenetre.afficherResultats());
        JPanel bas = Style.creerPanneau(new BorderLayout(15, 0));
        bas.add(barreProgression, BorderLayout.CENTER);
        bas.add(boutonResultats, BorderLayout.EAST);
        add(bas, BorderLayout.SOUTH);
    }

    void demarrer() {
        course = jeu.getCourseCourante();
        course.demarrer();
        piste.setCourse(course);

        titre.setText("Course n°" + course.getNumero());
        labelEtat.setForeground(Color.DARK_GRAY);
        labelEtat.setText("Partez !");
        barreProgression.setValue(0);
        barreProgression.setString("Tête de course : 0 %");
        remplirZoneParis();

        // L'interface est « gelée » pendant l'animation : impossible de quitter l'écran.
        boutonResultats.setEnabled(false);
        timer.start();
    }

    boolean estEnCours() {
        return timer.isRunning();
    }

    void arreter() {
        timer.stop();
    }

    private void remplirZoneParis() {
        StringBuilder texte = new StringBuilder();
        if (course.getParis().isEmpty()) {
            texte.append("Aucun pari pour\ncette course.");
        }
        for (Pari pari : course.getParis()) {
            texte.append(pari.getJoueur().getPseudo())
                    .append("\n  -> ").append(pari.getTortue().getNom())
                    .append(" (").append(pari.getMise()).append(" jetons)\n");
        }
        zoneParis.setText(texte.toString());
    }

    /** Classe interne : l'écouteur du Timer, appelé à chaque « tic ». */
    private class AnimateurCourse implements ActionListener {

        @Override
        public void actionPerformed(ActionEvent e) {
            course.avancerUnTour();

            Tortue enTete = course.getClassement().get(0);
            int pourcentage = (int) Math.round(enTete.getProgression() * 100);
            barreProgression.setValue(pourcentage);
            barreProgression.setString("Tête de course : " + pourcentage + " %");
            labelEtat.setText("En tête : " + enTete.getNom());
            piste.repaint();

            if (course.getEtat() == EtatCourse.TERMINEE) {
                timer.stop();
                jeu.terminerCourse();
                labelEtat.setForeground(Style.VERT_GAIN);
                labelEtat.setText(course.getGagnante().getNom() + " remporte la course !");
                boutonResultats.setEnabled(true);
            }
        }
    }
}

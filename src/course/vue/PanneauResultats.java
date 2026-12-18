package course.vue;

import course.modele.Course;
import course.modele.Jeu;
import course.modele.Pari;
import course.modele.Tortue;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

/** Écran des résultats : arrivée des tortues et gains des joueurs. */
class PanneauResultats extends JPanel {

    private final Jeu jeu;

    private final JLabel titre = Style.creerTitre(" ");
    private final JLabel sousTitre = Style.creerSousTitre(" ");
    private final DefaultTableModel modeleArrivee =
            Style.creerModele("Place", "Tortue", "Type", "Distance parcourue");
    private final DefaultTableModel modeleGains =
            Style.creerModele("Joueur", "Tortue choisie", "Mise", "Résultat", "Nouveau solde");

    PanneauResultats(FenetrePrincipale fenetre, Jeu jeu) {
        this.jeu = jeu;

        setLayout(new BorderLayout(15, 15));
        setBackground(Style.FOND);
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JPanel entete = Style.creerPanneau(new GridLayout(2, 1));
        entete.add(titre);
        entete.add(sousTitre);
        add(entete, BorderLayout.NORTH);

        JTable tableArrivee = Style.creerTable(modeleArrivee);
        tableArrivee.getColumnModel().getColumn(0).setMaxWidth(60);
        tableArrivee.getColumnModel().getColumn(1).setCellRenderer(new RenduTortue());

        JTable tableGains = Style.creerTable(modeleGains);
        tableGains.getColumnModel().getColumn(1).setCellRenderer(new RenduTortue());
        // Résultat en vert si positif, en rouge si négatif.
        tableGains.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object valeur, boolean selectionnee,
                                                           boolean focus, int ligne, int colonne) {
                super.getTableCellRendererComponent(table, valeur, selectionnee, focus, ligne, colonne);
                if (valeur instanceof Integer) {
                    int resultat = (Integer) valeur;
                    setText(Style.formaterVariation(resultat));
                    setForeground(resultat >= 0 ? Style.VERT_GAIN : Style.ROUGE_PERTE);
                }
                return this;
            }
        });

        JPanel panneauArrivee = Style.creerPanneau(new BorderLayout());
        panneauArrivee.setBorder(Style.creerBordure("Ordre d'arrivée"));
        panneauArrivee.add(new JScrollPane(tableArrivee));
        JPanel panneauGains = Style.creerPanneau(new BorderLayout());
        panneauGains.setBorder(Style.creerBordure("Bilan des paris"));
        panneauGains.add(new JScrollPane(tableGains));

        JPanel centre = Style.creerPanneau(new GridLayout(1, 2, 20, 0));
        centre.add(panneauArrivee);
        centre.add(panneauGains);
        add(centre, BorderLayout.CENTER);

        JPanel bas = Style.creerPanneau(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton boutonAccueil = Style.creerBouton("Accueil");
        JButton boutonRejouer = Style.creerBouton("Nouvelle course  >");
        boutonAccueil.addActionListener(e -> fenetre.afficherAccueil());
        boutonRejouer.addActionListener(e -> fenetre.afficherParis());
        bas.add(boutonAccueil);
        bas.add(boutonRejouer);
        add(bas, BorderLayout.SOUTH);
    }

    void rafraichir() {
        Course course = jeu.getCourseCourante();
        Tortue gagnante = course.getGagnante();
        titre.setText("Victoire de " + gagnante.getNom() + " !");
        sousTitre.setText("Course n°" + course.getNumero() + " - tortue " + gagnante.getType().toLowerCase()
                + ", cote " + Style.formaterCote(gagnante.getCote()));

        modeleArrivee.setRowCount(0);
        List<Tortue> classement = course.getClassement();
        for (int i = 0; i < classement.size(); i++) {
            Tortue tortue = classement.get(i);
            modeleArrivee.addRow(new Object[]{
                    i + 1, tortue, tortue.getType(), Math.round(tortue.getProgression() * 100) + " %"});
        }

        modeleGains.setRowCount(0);
        for (Pari pari : course.getParis()) {
            modeleGains.addRow(new Object[]{
                    pari.getJoueur().getPseudo(), pari.getTortue(), pari.getMise(),
                    pari.getResultatNet(gagnante), pari.getJoueur().getSolde()});
        }
    }
}

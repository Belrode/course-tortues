package course.vue;

import course.modele.Jeu;
import course.modele.ResultatCourse;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.util.List;

/** Écran de l'historique des courses (relu depuis le fichier sauvegardé). */
class PanneauHistorique extends JPanel {

    private final Jeu jeu;
    private final DefaultTableModel modele =
            Style.creerModele("N°", "Date", "Gagnante", "Type", "Paris", "Jetons misés", "Jetons versés");
    private final JLabel resume = new JLabel(" ");

    PanneauHistorique(FenetrePrincipale fenetre, Jeu jeu) {
        this.jeu = jeu;

        setLayout(new BorderLayout(15, 15));
        setBackground(Style.FOND);
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        add(Style.creerTitre("Historique des courses"), BorderLayout.NORTH);

        JTable table = Style.creerTable(modele);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(160);
        JPanel centre = Style.creerPanneau(new BorderLayout());
        centre.setBorder(Style.creerBordure("Les plus récentes en premier"));
        centre.add(new JScrollPane(table));
        add(centre, BorderLayout.CENTER);

        resume.setFont(Style.POLICE_TEXTE);
        JButton boutonRetour = Style.creerBouton("<  Accueil");
        boutonRetour.addActionListener(e -> fenetre.afficherAccueil());
        JPanel bas = Style.creerPanneau(new BorderLayout());
        bas.add(resume, BorderLayout.CENTER);
        bas.add(boutonRetour, BorderLayout.EAST);
        add(bas, BorderLayout.SOUTH);
    }

    void rafraichir() {
        modele.setRowCount(0);
        List<ResultatCourse> historique = jeu.getHistorique();
        int totalMises = 0;
        for (int i = historique.size() - 1; i >= 0; i--) {
            ResultatCourse r = historique.get(i);
            totalMises += r.getTotalMises();
            modele.addRow(new Object[]{
                    r.getNumero(), r.getDateFormatee(), r.getGagnante(), r.getTypeGagnante(),
                    r.getNbParis(), r.getTotalMises(), r.getTotalGainsVerses()});
        }
        resume.setText(historique.size() + " course(s) disputée(s), " + totalMises + " jetons misés au total.");
    }
}

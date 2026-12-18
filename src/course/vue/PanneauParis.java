package course.vue;

import course.exceptions.SoldeInsuffisantException;
import course.modele.Course;
import course.modele.Jeu;
import course.modele.Joueur;
import course.modele.Pari;
import course.modele.Tortue;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ItemEvent;
import java.text.ParseException;

/** Écran des paris : on choisit un joueur, une tortue et une mise. */
class PanneauParis extends JPanel {

    private final FenetrePrincipale fenetre;
    private final Jeu jeu;

    private final JLabel titre = Style.creerTitre(" ");
    private final DefaultTableModel modeleTortues = Style.creerModele("Tortue", "Type", "Style de course", "Cote");
    private final DefaultTableModel modeleParis = Style.creerModele("Joueur", "Tortue", "Mise", "Gain si victoire");
    private final JComboBox<Joueur> choixJoueur = new JComboBox<>();
    private final JComboBox<Tortue> choixTortue = new JComboBox<>();
    private final JSpinner spinnerMise = new JSpinner(new SpinnerNumberModel(10, 1, 1_000_000, 5));
    private final JLabel labelGain = new JLabel(" ");

    private Course course;

    PanneauParis(FenetrePrincipale fenetre, Jeu jeu) {
        this.fenetre = fenetre;
        this.jeu = jeu;

        setLayout(new BorderLayout(15, 15));
        setBackground(Style.FOND);
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        add(titre, BorderLayout.NORTH);

        // --- Haut du centre : les tortues engagées
        JPanel panneauTortues = Style.creerPanneau(new BorderLayout());
        panneauTortues.setBorder(Style.creerBordure("Les concurrentes"));
        JTable tableTortues = Style.creerTable(modeleTortues);
        tableTortues.getColumnModel().getColumn(0).setCellRenderer(new RenduTortue());
        tableTortues.getColumnModel().getColumn(2).setPreferredWidth(260);
        panneauTortues.add(new JScrollPane(tableTortues), BorderLayout.CENTER);

        // --- Bas du centre : formulaire à gauche, paris placés à droite
        JPanel panneauParis = Style.creerPanneau(new BorderLayout());
        panneauParis.setBorder(Style.creerBordure("Paris placés"));
        JTable tableParis = Style.creerTable(modeleParis);
        tableParis.getColumnModel().getColumn(1).setCellRenderer(new RenduTortue());
        panneauParis.add(new JScrollPane(tableParis), BorderLayout.CENTER);

        JPanel bas = Style.creerPanneau(new GridLayout(1, 2, 15, 0));
        bas.add(creerFormulaire());
        bas.add(panneauParis);

        JPanel centre = Style.creerPanneau(new GridLayout(2, 1, 0, 15));
        centre.add(panneauTortues);
        centre.add(bas);
        add(centre, BorderLayout.CENTER);

        // --- Navigation
        JPanel navigation = Style.creerPanneau(new BorderLayout());
        JButton boutonRetour = Style.creerBouton("<  Accueil");
        JButton boutonLancer = Style.creerBouton("Lancer la course !");
        boutonRetour.addActionListener(e -> retour());
        boutonLancer.addActionListener(e -> lancer());
        navigation.add(boutonRetour, BorderLayout.WEST);
        navigation.add(boutonLancer, BorderLayout.EAST);
        add(navigation, BorderLayout.SOUTH);
    }

    private JPanel creerFormulaire() {
        JPanel formulaire = Style.creerPanneau(new GridBagLayout());
        formulaire.setBorder(Style.creerBordure("Votre pari"));

        // Affiche chaque tortue de la liste déroulante avec sa pastille de couleur.
        choixTortue.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> liste, Object valeur, int index,
                                                          boolean selectionne, boolean focus) {
                super.getListCellRendererComponent(liste, valeur, index, selectionne, focus);
                if (valeur instanceof Tortue) {
                    Tortue tortue = (Tortue) valeur;
                    setText(tortue.getNom() + "  (" + Style.formaterCote(tortue.getCote()) + ")");
                    setIcon(Style.creerPastille(tortue.getCouleur().getCouleur()));
                }
                return this;
            }
        });

        choixTortue.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                majGainPotentiel();
            }
        });
        spinnerMise.addChangeListener(e -> majGainPotentiel());
        labelGain.setFont(Style.POLICE_BOUTON);
        labelGain.setForeground(Style.VERT_GAIN);

        JButton boutonParier = Style.creerBouton("Parier");
        JButton boutonAnnuler = Style.creerBouton("Annuler son pari");
        boutonParier.addActionListener(e -> parier());
        boutonAnnuler.addActionListener(e -> annulerPari());

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 8, 5, 8);
        c.anchor = GridBagConstraints.WEST;

        ajouterLigne(formulaire, c, 0, "Joueur :", choixJoueur);
        ajouterLigne(formulaire, c, 1, "Tortue :", choixTortue);
        ajouterLigne(formulaire, c, 2, "Mise :", spinnerMise);

        c.gridx = 0;
        c.gridy = 3;
        c.gridwidth = 2;
        formulaire.add(labelGain, c);

        JPanel boutons = Style.creerPanneau(new FlowLayout(FlowLayout.LEFT, 10, 0));
        boutons.add(boutonParier);
        boutons.add(boutonAnnuler);
        c.gridy = 4;
        formulaire.add(boutons, c);
        return formulaire;
    }

    private void ajouterLigne(JPanel panneau, GridBagConstraints c, int ligne, String texte, Component champ) {
        c.gridy = ligne;
        c.gridwidth = 1;
        c.gridx = 0;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        JLabel label = new JLabel(texte);
        label.setFont(Style.POLICE_TEXTE);
        panneau.add(label, c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        panneau.add(champ, c);
    }

    /** Appelé à chaque nouvelle course. */
    void preparer() {
        course = jeu.getCourseCourante();
        titre.setText("Course n°" + course.getNumero() + " - Placez vos paris");

        choixJoueur.removeAllItems();
        for (Joueur joueur : jeu.getJoueurs()) {
            choixJoueur.addItem(joueur);
        }
        choixTortue.removeAllItems();
        modeleTortues.setRowCount(0);
        for (Tortue tortue : course.getTortues()) {
            choixTortue.addItem(tortue);
            modeleTortues.addRow(new Object[]{
                    tortue, tortue.getType(), tortue.getDescription(), Style.formaterCote(tortue.getCote())});
        }
        rafraichirParis();
        majGainPotentiel();
    }

    private void majGainPotentiel() {
        Tortue tortue = (Tortue) choixTortue.getSelectedItem();
        if (tortue == null) {
            labelGain.setText(" ");
            return;
        }
        int mise = (Integer) spinnerMise.getValue();
        labelGain.setText("Gain si " + tortue.getNom() + " gagne : " + tortue.calculerGain(mise) + " jetons");
    }

    private void parier() {
        try {
            spinnerMise.commitEdit();   // prend en compte une valeur tapée au clavier
        } catch (ParseException ex) {
            JOptionPane.showMessageDialog(this, "La mise doit être un nombre entier.",
                    "Mise invalide", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Joueur joueur = (Joueur) choixJoueur.getSelectedItem();
        Tortue tortue = (Tortue) choixTortue.getSelectedItem();
        int mise = (Integer) spinnerMise.getValue();
        try {
            course.placerPari(joueur, tortue, mise);
            rafraichirParis();
        } catch (SoldeInsuffisantException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Pari refusé", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Pari refusé", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void annulerPari() {
        Joueur joueur = (Joueur) choixJoueur.getSelectedItem();
        if (joueur != null) {
            course.annulerPari(joueur);
            rafraichirParis();
        }
    }

    private void rafraichirParis() {
        modeleParis.setRowCount(0);
        for (Pari pari : course.getParis()) {
            modeleParis.addRow(new Object[]{
                    pari.getJoueur().getPseudo(), pari.getTortue(), pari.getMise(), pari.getGainPotentiel()});
        }
        choixJoueur.repaint();   // le solde affiché dans la liste a changé
    }

    private void retour() {
        if (!course.getParis().isEmpty()) {
            int reponse = JOptionPane.showConfirmDialog(this,
                    "Les paris seront annulés et les mises remboursées. Continuer ?",
                    "Retour à l'accueil", JOptionPane.YES_NO_OPTION);
            if (reponse != JOptionPane.YES_OPTION) {
                return;
            }
        }
        jeu.abandonnerCourse();
        fenetre.afficherAccueil();
    }

    private void lancer() {
        if (course.getParis().isEmpty()) {
            int reponse = JOptionPane.showConfirmDialog(this,
                    "Personne n'a parié. Lancer la course quand même ?",
                    "Aucun pari", JOptionPane.YES_NO_OPTION);
            if (reponse != JOptionPane.YES_OPTION) {
                return;
            }
        }
        fenetre.lancerCourse();
    }
}

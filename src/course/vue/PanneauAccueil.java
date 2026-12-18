package course.vue;

import course.exceptions.PseudoInvalideException;
import course.modele.Jeu;
import course.modele.Joueur;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Écran d'accueil : gestion des joueurs et classement. */
class PanneauAccueil extends JPanel {

    private final FenetrePrincipale fenetre;
    private final Jeu jeu;

    private final DefaultListModel<Joueur> modeleJoueurs = new DefaultListModel<>();
    private final JList<Joueur> listeJoueurs = new JList<>(modeleJoueurs);
    private final JTextField champPseudo = new JTextField(12);
    private final DefaultTableModel modeleClassement =
            Style.creerModele("Rang", "Joueur", "Jetons", "Paris gagnés", "Dernière course");

    PanneauAccueil(FenetrePrincipale fenetre, Jeu jeu) {
        this.fenetre = fenetre;
        this.jeu = jeu;

        setLayout(new BorderLayout(15, 15));
        setBackground(Style.FOND);
        setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        // --- En-tête
        JPanel entete = Style.creerPanneau(new GridLayout(2, 1));
        entete.add(Style.creerTitre("Course de tortues"));
        JLabel sousTitre = new JLabel(
                "Inscrivez des joueurs, pariez sur une tortue et regardez la course !", SwingConstants.CENTER);
        sousTitre.setFont(Style.POLICE_TEXTE);
        entete.add(sousTitre);
        add(entete, BorderLayout.NORTH);

        // --- Centre : joueurs à gauche, classement à droite
        JPanel centre = Style.creerPanneau(new GridLayout(1, 2, 20, 0));
        centre.add(creerPanneauJoueurs());
        centre.add(creerPanneauClassement());
        add(centre, BorderLayout.CENTER);

        // --- Bas : navigation
        JPanel bas = Style.creerPanneau(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton boutonHistorique = Style.creerBouton("Historique");
        JButton boutonQuitter = Style.creerBouton("Quitter");
        JButton boutonCourse = Style.creerBouton("Préparer une course  >");
        boutonHistorique.addActionListener(e -> fenetre.afficherHistorique());
        boutonQuitter.addActionListener(e -> fenetre.quitter());
        boutonCourse.addActionListener(e -> fenetre.afficherParis());
        bas.add(boutonHistorique);
        bas.add(boutonQuitter);
        bas.add(boutonCourse);
        add(bas, BorderLayout.SOUTH);
    }

    private JPanel creerPanneauJoueurs() {
        JPanel panneau = Style.creerPanneau(new BorderLayout(5, 5));
        panneau.setBorder(Style.creerBordure("Joueurs"));

        listeJoueurs.setFont(Style.POLICE_TEXTE);
        listeJoueurs.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listeJoueurs.setToolTipText("Double-cliquez sur un joueur pour voir sa fiche");
        // Adaptateur : on ne redéfinit que la méthode qui nous intéresse.
        listeJoueurs.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    afficherFicheJoueur();
                }
            }
        });
        panneau.add(new JScrollPane(listeJoueurs), BorderLayout.CENTER);

        JPanel formulaire = Style.creerPanneau(new GridLayout(2, 1));
        JPanel ligneAjout = Style.creerPanneau(new FlowLayout(FlowLayout.LEFT));
        JPanel ligneActions = Style.creerPanneau(new FlowLayout(FlowLayout.LEFT));

        champPseudo.setFont(Style.POLICE_TEXTE);
        champPseudo.setToolTipText("3 à 15 caractères : lettres sans accent, chiffres, _ ou -");
        JButton boutonAjouter = Style.creerBouton("Ajouter");
        JButton boutonSupprimer = Style.creerBouton("Supprimer");
        JButton boutonRecharger = Style.creerBouton("Recharger +" + Jeu.MONTANT_RECHARGE);
        boutonRecharger.setToolTipText("Pour les joueurs qui ont moins de " + Jeu.SEUIL_RECHARGE + " jetons");

        champPseudo.addActionListener(e -> ajouterJoueur());   // touche Entrée
        boutonAjouter.addActionListener(e -> ajouterJoueur());
        boutonSupprimer.addActionListener(e -> supprimerJoueur());
        boutonRecharger.addActionListener(e -> rechargerJoueur());

        JLabel labelPseudo = new JLabel("Pseudo :");
        labelPseudo.setFont(Style.POLICE_TEXTE);
        ligneAjout.add(labelPseudo);
        ligneAjout.add(champPseudo);
        ligneAjout.add(boutonAjouter);
        ligneActions.add(boutonSupprimer);
        ligneActions.add(boutonRecharger);
        formulaire.add(ligneAjout);
        formulaire.add(ligneActions);
        panneau.add(formulaire, BorderLayout.SOUTH);
        return panneau;
    }

    private JPanel creerPanneauClassement() {
        JPanel panneau = Style.creerPanneau(new BorderLayout());
        panneau.setBorder(Style.creerBordure("Classement"));
        JTable table = Style.creerTable(modeleClassement);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(4).setPreferredWidth(120);
        panneau.add(new JScrollPane(table), BorderLayout.CENTER);
        return panneau;
    }

    /** Recharge la liste et le classement depuis le modèle. */
    void rafraichir() {
        modeleJoueurs.clear();
        for (Joueur joueur : jeu.getJoueurs()) {
            modeleJoueurs.addElement(joueur);
        }
        modeleClassement.setRowCount(0);
        int rang = 1;
        for (Joueur joueur : jeu.getClassementJoueurs()) {
            modeleClassement.addRow(new Object[]{
                    rang++, joueur.getPseudo(), joueur.getSolde(), joueur.getNbParisGagnes(),
                    Style.formaterVariation(joueur.getDerniereVariation())});
        }
    }

    private void ajouterJoueur() {
        try {
            jeu.ajouterJoueur(champPseudo.getText());
            champPseudo.setText("");
            rafraichir();
        } catch (PseudoInvalideException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Pseudo invalide", JOptionPane.WARNING_MESSAGE);
        }
        champPseudo.requestFocusInWindow();
    }

    private Joueur joueurSelectionne() {
        Joueur joueur = listeJoueurs.getSelectedValue();
        if (joueur == null) {
            JOptionPane.showMessageDialog(this, "Sélectionnez d'abord un joueur dans la liste.",
                    "Aucun joueur sélectionné", JOptionPane.INFORMATION_MESSAGE);
        }
        return joueur;
    }

    private void supprimerJoueur() {
        Joueur joueur = joueurSelectionne();
        if (joueur == null) {
            return;
        }
        int reponse = JOptionPane.showConfirmDialog(this, "Supprimer " + joueur.getPseudo() + " ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (reponse == JOptionPane.YES_OPTION) {
            jeu.supprimerJoueur(joueur);
            rafraichir();
        }
    }

    private void rechargerJoueur() {
        Joueur joueur = joueurSelectionne();
        if (joueur == null) {
            return;
        }
        try {
            jeu.recharger(joueur);
            rafraichir();
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Recharge refusée", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void afficherFicheJoueur() {
        Joueur joueur = listeJoueurs.getSelectedValue();
        if (joueur == null) {
            return;
        }
        JOptionPane.showMessageDialog(this,
                "Pseudo : " + joueur.getPseudo()
                        + "\nJetons : " + joueur.getSolde()
                        + "\nParis gagnés : " + joueur.getNbParisGagnes()
                        + "\nDernière course : " + Style.formaterVariation(joueur.getDerniereVariation()),
                "Fiche de " + joueur.getPseudo(), JOptionPane.INFORMATION_MESSAGE);
    }
}

package course.vue;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;

/** Couleurs, polices et petites méthodes communes à tous les écrans. */
final class Style {

    static final Color FOND = new Color(240, 234, 214);
    static final Color VERT_FONCE = new Color(46, 94, 46);
    static final Color VERT_GAIN = new Color(27, 128, 52);
    static final Color ROUGE_PERTE = new Color(190, 40, 40);

    static final Font POLICE_TITRE = new Font("SansSerif", Font.BOLD, 28);
    static final Font POLICE_SOUS_TITRE = new Font("SansSerif", Font.BOLD, 18);
    static final Font POLICE_BOUTON = new Font("SansSerif", Font.BOLD, 14);
    static final Font POLICE_TEXTE = new Font("SansSerif", Font.PLAIN, 14);

    private Style() {
    }

    static JLabel creerTitre(String texte) {
        JLabel titre = new JLabel(texte, SwingConstants.CENTER);
        titre.setFont(POLICE_TITRE);
        titre.setForeground(VERT_FONCE);
        return titre;
    }

    static JLabel creerSousTitre(String texte) {
        JLabel label = new JLabel(texte, SwingConstants.CENTER);
        label.setFont(POLICE_SOUS_TITRE);
        return label;
    }

    static JButton creerBouton(String texte) {
        JButton bouton = new JButton(texte);
        bouton.setFont(POLICE_BOUTON);
        bouton.setFocusPainted(false);
        return bouton;
    }

    /** Panneau transparent, pour laisser voir la couleur de fond de l'écran. */
    static JPanel creerPanneau(LayoutManager layout) {
        JPanel panneau = new JPanel(layout);
        panneau.setOpaque(false);
        return panneau;
    }

    static TitledBorder creerBordure(String titre) {
        TitledBorder bordure = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(VERT_FONCE, 2, true), titre);
        bordure.setTitleFont(POLICE_BOUTON);
        bordure.setTitleColor(VERT_FONCE);
        return bordure;
    }

    /** Modèle de tableau dont les cellules ne sont pas modifiables. */
    static DefaultTableModel creerModele(String... colonnes) {
        return new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int ligne, int colonne) {
                return false;
            }
        };
    }

    static JTable creerTable(DefaultTableModel modele) {
        JTable table = new JTable(modele);
        table.setRowHeight(26);
        table.setFont(POLICE_TEXTE);
        table.getTableHeader().setFont(POLICE_BOUTON);
        table.getTableHeader().setReorderingAllowed(false);
        table.setFillsViewportHeight(true);
        return table;
    }

    /** « +20 », « -10 » ou « - » pour zéro. */
    static String formaterVariation(int variation) {
        if (variation > 0) {
            return "+" + variation;
        }
        return variation < 0 ? String.valueOf(variation) : "-";
    }

    static String formaterCote(double cote) {
        return "x" + String.valueOf(cote).replace('.', ',');
    }

    /** Petite pastille ronde de couleur, utilisée comme icône. */
    static Icon creerPastille(Color couleur) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(couleur);
                g2.fillOval(x + 1, y + 1, 14, 14);
                g2.setColor(couleur.darker());
                g2.drawOval(x + 1, y + 1, 14, 14);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return 16;
            }

            @Override
            public int getIconHeight() {
                return 16;
            }
        };
    }
}

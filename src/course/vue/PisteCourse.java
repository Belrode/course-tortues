package course.vue;

import course.modele.Course;
import course.modele.EtatCourse;
import course.modele.Tortue;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.util.List;

/**
 * La piste dessinée à la main avec paintComponent.
 * <p>
 * Comme vu en cours, on ne dessine JAMAIS ailleurs que dans paintComponent :
 * le Timer modifie l'état de la course, puis appelle repaint(), et
 * paintComponent dessine la piste à partir de cet état.
 */
class PisteCourse extends JPanel {

    private static final int MARGE_HAUT = 15;
    private static final int MARGE_BAS = 15;
    private static final int LARGEUR_NOMS = 120;
    private static final int MARGE_DROITE = 40;
    private static final int TAILLE_CASE_DAMIER = 8;

    private static final Color HERBE = new Color(104, 159, 56);
    private static final Color SABLE_CLAIR = new Color(236, 213, 160);
    private static final Color SABLE_FONCE = new Color(225, 199, 140);
    private static final Color PEAU = new Color(120, 150, 70);

    private Course course;

    PisteCourse() {
        setPreferredSize(new Dimension(760, 380));
        setBackground(HERBE);
        // Info-bulle qui suit la souris : nom et avancement de la tortue survolée.
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                majInfoBulle(e.getY());
            }
        });
    }

    void setCourse(Course course) {
        this.course = course;
        repaint();
    }

    private int hauteurCouloir() {
        return (getHeight() - MARGE_HAUT - MARGE_BAS) / course.getTortues().size();
    }

    private void majInfoBulle(int y) {
        if (course == null || y < MARGE_HAUT) {
            setToolTipText(null);
            return;
        }
        int index = (y - MARGE_HAUT) / hauteurCouloir();
        if (index >= course.getTortues().size()) {
            setToolTipText(null);
            return;
        }
        Tortue tortue = course.getTortues().get(index);
        setToolTipText(tortue.getNom() + " (" + tortue.getType() + ") : "
                + Math.round(tortue.getProgression() * 100) + " % du parcours");
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (course == null) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        List<Tortue> tortues = course.getTortues();
        int nb = tortues.size();
        int hauteur = hauteurCouloir();
        int basPiste = MARGE_HAUT + nb * hauteur;
        int xDepart = LARGEUR_NOMS;
        int xArrivee = getWidth() - MARGE_DROITE;

        // Couloirs
        for (int i = 0; i < nb; i++) {
            g2.setColor(i % 2 == 0 ? SABLE_CLAIR : SABLE_FONCE);
            g2.fillRect(0, MARGE_HAUT + i * hauteur, getWidth(), hauteur);
        }
        g2.setColor(new Color(255, 255, 255, 140));
        for (int i = 1; i < nb; i++) {
            int y = MARGE_HAUT + i * hauteur;
            g2.drawLine(0, y, getWidth(), y);
        }

        // Ligne de départ
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(3));
        g2.drawLine(xDepart, MARGE_HAUT, xDepart, basPiste);
        g2.setStroke(new BasicStroke(1));

        // Ligne d'arrivée en damier
        for (int y = MARGE_HAUT; y < basPiste; y += TAILLE_CASE_DAMIER) {
            for (int colonne = 0; colonne < 2; colonne++) {
                boolean noir = ((y - MARGE_HAUT) / TAILLE_CASE_DAMIER + colonne) % 2 == 0;
                g2.setColor(noir ? Color.BLACK : Color.WHITE);
                g2.fillRect(xArrivee + colonne * TAILLE_CASE_DAMIER, y,
                        TAILLE_CASE_DAMIER, Math.min(TAILLE_CASE_DAMIER, basPiste - y));
            }
        }

        // Noms des tortues à gauche
        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        for (int i = 0; i < nb; i++) {
            Tortue tortue = tortues.get(i);
            int yCentre = MARGE_HAUT + i * hauteur + hauteur / 2;
            g2.setColor(tortue.getCouleur().getCouleur());
            g2.fillOval(10, yCentre - 7, 14, 14);
            g2.setColor(Color.DARK_GRAY);
            g2.drawString(tortue.getNom(), 30, yCentre + 5);
        }

        // Les tortues
        int rayon = Math.max(8, Math.min(24, (int) (hauteur * 0.32)));
        boolean phase = (course.getNbTours() / 5) % 2 == 0;
        for (int i = 0; i < nb; i++) {
            Tortue tortue = tortues.get(i);
            int yCentre = MARGE_HAUT + i * hauteur + hauteur / 2;
            double parcours = xArrivee - xDepart - rayon * 2.9;
            int xCentre = (int) (xDepart + rayon * 1.4 + tortue.getProgression() * parcours);
            boolean enMouvement = course.getEtat() == EtatCourse.EN_COURS && !tortue.estArrivee();
            // Les pattes ne bougent que pendant la course, et pas toutes en même temps.
            boolean pattesEnAvant = enMouvement && (phase ^ (i % 2 == 0));
            dessinerTortue(g2, xCentre, yCentre, rayon, tortue.getCouleur().getCouleur(), pattesEnAvant);
        }

        // Bandeau de victoire
        if (course.getEtat() == EtatCourse.TERMINEE && course.getGagnante() != null) {
            dessinerBandeau(g2, "Victoire de " + course.getGagnante().getNom() + " !");
        }
        g2.dispose();
    }

    private void dessinerTortue(Graphics2D g2, int cx, int cy, int r, Color couleur, boolean pattesEnAvant) {
        int decalage = pattesEnAvant ? r / 4 : -r / 4;
        int taillePatte = r / 2 + 3;
        int hauteurCarapace = (int) (r * 1.4);
        int yPatteHaut = cy - (int) (r * 0.6) - taillePatte / 2;
        int yPatteBas = cy + (int) (r * 0.6) - taillePatte / 2;
        int xAvant = cx + r / 2 - taillePatte / 2;
        int xArriere = cx - r / 2 - taillePatte / 2;

        // Pattes (dessinées avant la carapace pour qu'elle les recouvre en partie)
        g2.setColor(PEAU);
        g2.fillOval(xAvant + decalage, yPatteHaut, taillePatte, taillePatte);
        g2.fillOval(xArriere + decalage, yPatteBas, taillePatte, taillePatte);
        g2.fillOval(xAvant - decalage, yPatteBas, taillePatte, taillePatte);
        g2.fillOval(xArriere - decalage, yPatteHaut, taillePatte, taillePatte);

        // Queue
        Polygon queue = new Polygon(
                new int[]{cx - r + 3, cx - r - r / 3, cx - r + 3},
                new int[]{cy - r / 6, cy, cy + r / 6}, 3);
        g2.fillPolygon(queue);

        // Tête et oeil
        int tailleTete = (int) (r * 0.8);
        int xTete = cx + r - tailleTete / 3;
        g2.fillOval(xTete, cy - tailleTete / 2, tailleTete, tailleTete);
        g2.setColor(Color.BLACK);
        int tailleOeil = Math.max(3, r / 6);
        g2.fillOval(xTete + tailleTete / 2, cy - tailleTete / 4, tailleOeil, tailleOeil);

        // Carapace
        g2.setColor(couleur);
        g2.fillOval(cx - r, cy - hauteurCarapace / 2, 2 * r, hauteurCarapace);
        g2.setColor(couleur.darker());
        g2.setStroke(new BasicStroke(2));
        g2.drawOval(cx - r, cy - hauteurCarapace / 2, 2 * r, hauteurCarapace);
        g2.drawOval(cx - r / 2, cy - hauteurCarapace / 4, r, hauteurCarapace / 2);
        g2.drawLine(cx, cy - hauteurCarapace / 4, cx, cy - hauteurCarapace / 2);
        g2.drawLine(cx, cy + hauteurCarapace / 4, cx, cy + hauteurCarapace / 2);
        g2.drawLine(cx - r / 2, cy, cx - r, cy);
        g2.drawLine(cx + r / 2, cy, cx + r, cy);
        g2.setStroke(new BasicStroke(1));

        // Reflet
        g2.setColor(new Color(255, 255, 255, 70));
        g2.fillOval(cx - r / 2, cy - hauteurCarapace / 2 + 3, r, hauteurCarapace / 3);
    }

    private void dessinerBandeau(Graphics2D g2, String texte) {
        g2.setFont(new Font("SansSerif", Font.BOLD, 30));
        FontMetrics mesures = g2.getFontMetrics();
        int largeur = mesures.stringWidth(texte) + 50;
        int hauteur = 60;
        int x = (getWidth() - largeur) / 2;
        int y = (getHeight() - hauteur) / 2;
        g2.setColor(new Color(0, 0, 0, 170));
        g2.fillRoundRect(x, y, largeur, hauteur, 25, 25);
        g2.setColor(Color.WHITE);
        g2.drawString(texte, x + 25, y + (hauteur + mesures.getAscent() - mesures.getDescent()) / 2);
    }
}

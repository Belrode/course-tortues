package course.modele;

import course.exceptions.PseudoInvalideException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.SortedSet;
import java.util.TreeSet;

/**
 * Point d'entrée du modèle : les joueurs, les tortues, la course en cours
 * et l'historique. L'interface graphique ne passe que par cette classe.
 */
public class Jeu {

    private static final String DOSSIER = "donnees";
    private static final String FICHIER_JOUEURS = DOSSIER + "/joueurs.ser";
    private static final String FICHIER_HISTORIQUE = DOSSIER + "/historique.ser";
    private static final String FICHIER_JOURNAL = DOSSIER + "/journal.txt";

    /** Un joueur peut recharger son compte quand il lui reste moins de ce nombre de jetons. */
    public static final int SEUIL_RECHARGE = 10;
    public static final int MONTANT_RECHARGE = 50;

    private final ArrayList<Joueur> joueurs;
    private final ArrayList<ResultatCourse> historique;
    private final List<Tortue> tortues = new ArrayList<>();
    private Course courseCourante;

    public Jeu() {
        joueurs = Sauvegarde.charger(FICHIER_JOUEURS, new ArrayList<Joueur>());
        historique = Sauvegarde.charger(FICHIER_HISTORIQUE, new ArrayList<ResultatCourse>());

        tortues.add(new TortueRapide("Fusée", CouleurTortue.ROUGE));
        tortues.add(new TortueReguliere("Pépère", CouleurTortue.BLEU));
        tortues.add(new TortueImprevisible("Zigzag", CouleurTortue.JAUNE));
        tortues.add(new TortueRapide("Turbo", CouleurTortue.VIOLET));
        tortues.add(new TortueReguliere("Métronome", CouleurTortue.ORANGE));
    }

    // --------------------------------------------------------------- joueurs

    public Joueur ajouterJoueur(String pseudo) throws PseudoInvalideException {
        Joueur joueur = new Joueur(pseudo == null ? null : pseudo.trim());
        if (joueurs.contains(joueur)) {
            throw new PseudoInvalideException("Le pseudo « " + joueur.getPseudo() + " » est déjà pris.");
        }
        joueurs.add(joueur);
        sauvegarder();
        return joueur;
    }

    public void supprimerJoueur(Joueur joueur) {
        joueurs.remove(joueur);
        sauvegarder();
    }

    /** Redonne des jetons à un joueur presque ruiné. */
    public void recharger(Joueur joueur) {
        if (joueur.getSolde() >= SEUIL_RECHARGE) {
            throw new IllegalStateException(joueur.getPseudo() + " a encore " + joueur.getSolde()
                    + " jetons : la recharge est réservée aux joueurs qui ont moins de "
                    + SEUIL_RECHARGE + " jetons.");
        }
        joueur.crediter(MONTANT_RECHARGE);
        sauvegarder();
    }

    public List<Joueur> getJoueurs() {
        return Collections.unmodifiableList(joueurs);
    }

    /** Joueurs triés du plus riche au moins riche (voir Joueur.compareTo). */
    public SortedSet<Joueur> getClassementJoueurs() {
        return new TreeSet<>(joueurs);
    }

    // ---------------------------------------------------------------- course

    public Course nouvelleCourse() {
        courseCourante = new Course(historique.size() + 1, tortues);
        return courseCourante;
    }

    /** Abandon avant le départ : on rend les mises. */
    public void abandonnerCourse() {
        if (courseCourante != null && courseCourante.getEtat() != EtatCourse.TERMINEE) {
            courseCourante.annulerTousLesParis();
        }
        courseCourante = null;
    }

    /** À appeler une fois la course terminée : gains, historique et sauvegarde. */
    public void terminerCourse() {
        for (Joueur joueur : joueurs) {
            joueur.setDerniereVariation(0);
        }
        courseCourante.distribuerGains();
        ResultatCourse resultat = new ResultatCourse(courseCourante);
        historique.add(resultat);
        Sauvegarde.ajouterLigne(FICHIER_JOURNAL, resultat.versLigne());
        sauvegarder();
    }

    public Course getCourseCourante() {
        return courseCourante;
    }

    public List<Tortue> getTortues() {
        return Collections.unmodifiableList(tortues);
    }

    public List<ResultatCourse> getHistorique() {
        return Collections.unmodifiableList(historique);
    }

    // ----------------------------------------------------------- sauvegarde

    public void sauvegarder() {
        Sauvegarde.sauvegarder(joueurs, FICHIER_JOUEURS);
        Sauvegarde.sauvegarder(historique, FICHIER_HISTORIQUE);
    }

    /** À la fermeture : rembourse une course non terminée puis sauvegarde. */
    public void fermer() {
        abandonnerCourse();
        sauvegarder();
    }
}

package course.modele;

import course.exceptions.SoldeInsuffisantException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Une course : les tortues engagées, les paris des joueurs et l'avancement.
 * Cette classe ne connaît pas Swing : l'interface se contente de l'afficher.
 */
public class Course {

    private final int numero;
    private final List<Tortue> tortues;
    private final Map<Joueur, Pari> paris = new HashMap<>();
    private EtatCourse etat = EtatCourse.PREPARATION;
    private Tortue gagnante;
    private int nbTours;
    private boolean gainsDistribues;

    public Course(int numero, List<Tortue> tortues) {
        this.numero = numero;
        this.tortues = new ArrayList<>(tortues);
        for (Tortue tortue : this.tortues) {
            tortue.reinitialiser();
        }
    }

    // ----------------------------------------------------------------- paris

    /**
     * Place (ou remplace) le pari d'un joueur. Si le joueur avait déjà parié,
     * son ancienne mise lui est rendue avant de prendre la nouvelle.
     */
    public void placerPari(Joueur joueur, Tortue tortue, int mise) throws SoldeInsuffisantException {
        if (etat != EtatCourse.PREPARATION) {
            throw new IllegalStateException("Les paris sont fermés.");
        }
        if (mise <= 0) {
            throw new IllegalArgumentException("La mise doit être d'au moins 1 jeton.");
        }
        Pari ancien = paris.get(joueur);
        int miseRendue = (ancien == null) ? 0 : ancien.getMise();
        if (mise > joueur.getSolde() + miseRendue) {
            throw new SoldeInsuffisantException(joueur.getSolde() + miseRendue, mise);
        }
        joueur.crediter(miseRendue);
        joueur.debiter(mise);
        paris.put(joueur, new Pari(joueur, tortue, mise));
    }

    /** Annule le pari d'un joueur et lui rend sa mise. */
    public void annulerPari(Joueur joueur) {
        Pari pari = paris.remove(joueur);
        if (pari != null) {
            joueur.crediter(pari.getMise());
        }
    }

    /** Rend toutes les mises (course abandonnée ou jeu fermé pendant la course). */
    public void annulerTousLesParis() {
        for (Joueur joueur : new ArrayList<>(paris.keySet())) {
            annulerPari(joueur);
        }
    }

    // ---------------------------------------------------------------- course

    public void demarrer() {
        if (etat != EtatCourse.PREPARATION) {
            throw new IllegalStateException("La course a déjà été lancée.");
        }
        for (Tortue tortue : tortues) {
            tortue.reinitialiser();
        }
        nbTours = 0;
        etat = EtatCourse.EN_COURS;
    }

    /** Un « tour » de course : chaque tortue avance une fois. Appelé par le Timer de la vue. */
    public void avancerUnTour() {
        if (etat != EtatCourse.EN_COURS) {
            return;
        }
        nbTours++;
        for (Tortue tortue : tortues) {
            tortue.avancer();
        }
        Tortue enTete = getClassement().get(0);
        if (enTete.estArrivee()) {
            gagnante = enTete;
            etat = EtatCourse.TERMINEE;
        }
    }

    /** Crédite les joueurs gagnants. Ne fait rien si c'est déjà fait. */
    public void distribuerGains() {
        if (etat != EtatCourse.TERMINEE || gainsDistribues) {
            return;
        }
        for (Pari pari : paris.values()) {
            Joueur joueur = pari.getJoueur();
            if (pari.estGagnant(gagnante)) {
                joueur.crediter(pari.getGainPotentiel());
                joueur.enregistrerPariGagne();
            }
            joueur.setDerniereVariation(pari.getResultatNet(gagnante));
        }
        gainsDistribues = true;
    }

    // --------------------------------------------------------------- lecture

    /** Les tortues triées de la plus avancée à la moins avancée. */
    public List<Tortue> getClassement() {
        List<Tortue> classement = new ArrayList<>(tortues);
        classement.sort(Comparator.comparingDouble(Tortue::getPosition).reversed());
        return classement;
    }

    /** Les paris triés par pseudo. */
    public List<Pari> getParis() {
        List<Pari> liste = new ArrayList<>(paris.values());
        liste.sort(Comparator.comparing(p -> p.getJoueur().getPseudo().toLowerCase()));
        return liste;
    }

    public int getTotalMises() {
        int total = 0;
        for (Pari pari : paris.values()) {
            total += pari.getMise();
        }
        return total;
    }

    public int getTotalGainsVerses() {
        int total = 0;
        for (Pari pari : paris.values()) {
            if (pari.estGagnant(gagnante)) {
                total += pari.getGainPotentiel();
            }
        }
        return total;
    }

    public List<Tortue> getTortues() {
        return Collections.unmodifiableList(tortues);
    }

    public int getNumero() {
        return numero;
    }

    public EtatCourse getEtat() {
        return etat;
    }

    public Tortue getGagnante() {
        return gagnante;
    }

    public int getNbTours() {
        return nbTours;
    }
}

package course.modele;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.Date;

/** Résumé d'une course terminée, conservé dans l'historique. */
public class ResultatCourse implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int numero;
    private final Date date;
    private final String gagnante;
    private final String typeGagnante;
    private final int nbParis;
    private final int totalMises;
    private final int totalGainsVerses;

    public ResultatCourse(Course course) {
        this.numero = course.getNumero();
        this.date = new Date();
        this.gagnante = course.getGagnante().getNom();
        this.typeGagnante = course.getGagnante().getType();
        this.nbParis = course.getParis().size();
        this.totalMises = course.getTotalMises();
        this.totalGainsVerses = course.getTotalGainsVerses();
    }

    public String getDateFormatee() {
        return new SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(date);
    }

    /** Ligne écrite dans le journal texte. */
    public String versLigne() {
        return "[" + getDateFormatee() + "] Course n°" + numero + " : victoire de " + gagnante
                + " (" + typeGagnante + ") - " + nbParis + " pari(s), " + totalMises
                + " jetons misés, " + totalGainsVerses + " jetons versés";
    }

    public int getNumero() {
        return numero;
    }

    public Date getDate() {
        return date;
    }

    public String getGagnante() {
        return gagnante;
    }

    public String getTypeGagnante() {
        return typeGagnante;
    }

    public int getNbParis() {
        return nbParis;
    }

    public int getTotalMises() {
        return totalMises;
    }

    public int getTotalGainsVerses() {
        return totalGainsVerses;
    }
}

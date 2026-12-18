package course.modele;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;

/**
 * Lecture et écriture des fichiers du jeu.
 * Les méthodes génériques fonctionnent pour n'importe quel objet sérialisable.
 */
public final class Sauvegarde {

    private Sauvegarde() {
        // classe utilitaire : pas d'instance
    }

    /** Sérialise un objet dans un fichier. */
    public static <T extends Serializable> void sauvegarder(T objet, String chemin) {
        File fichier = new File(chemin);
        creerDossierParent(fichier);
        try (ObjectOutputStream sortie = new ObjectOutputStream(new FileOutputStream(fichier))) {
            sortie.writeObject(objet);
        } catch (IOException e) {
            System.err.println("Sauvegarde impossible dans " + chemin + " : " + e.getMessage());
        }
    }

    /** Relit un objet sérialisé, ou renvoie la valeur par défaut si le fichier est absent ou illisible. */
    @SuppressWarnings("unchecked")
    public static <T extends Serializable> T charger(String chemin, T parDefaut) {
        File fichier = new File(chemin);
        if (!fichier.exists()) {
            return parDefaut;
        }
        try (ObjectInputStream entree = new ObjectInputStream(new FileInputStream(fichier))) {
            return (T) entree.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Lecture impossible de " + chemin + " : " + e.getMessage());
            return parDefaut;
        }
    }

    /** Ajoute une ligne à la fin d'un fichier texte (le crée s'il n'existe pas). */
    public static void ajouterLigne(String chemin, String ligne) {
        File fichier = new File(chemin);
        creerDossierParent(fichier);
        try (BufferedWriter ecrivain = new BufferedWriter(
                new FileWriter(fichier, StandardCharsets.UTF_8, true))) {
            ecrivain.write(ligne);
            ecrivain.newLine();
        } catch (IOException e) {
            System.err.println("Écriture impossible dans " + chemin + " : " + e.getMessage());
        }
    }

    private static void creerDossierParent(File fichier) {
        File dossier = fichier.getAbsoluteFile().getParentFile();
        if (dossier != null && !dossier.exists()) {
            dossier.mkdirs();
        }
    }
}

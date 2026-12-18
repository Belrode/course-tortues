# Course de tortues

Mini-projet Java + Swing : des joueurs parient des jetons (fictifs) sur des tortues,
puis regardent la course animée. Les joueurs, leurs jetons et l'historique sont
sauvegardés entre deux lancements.

## Lancer le jeu

Depuis le dossier `CourseTortues` (JDK 17 ou plus) :

```powershell
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
```

```powershell
java -cp out course.Main
```

Avec un IDE (IntelliJ, Eclipse, VS Code) : ouvrir le dossier, déclarer `src` comme
dossier de sources et lancer `course.Main`.

Les sauvegardes sont écrites dans un dossier `donnees/` créé à côté du projet :
`joueurs.ser`, `historique.ser` (sérialisation) et `journal.txt` (texte lisible).

## Déroulement

1. **Accueil** : on ajoute des joueurs (100 jetons au départ) et on voit le classement.
2. **Paris** : chaque joueur choisit une tortue et une mise ; le gain possible s'affiche.
3. **Course** : la piste est animée, la barre de progression suit la tortue en tête.
4. **Résultats** : ordre d'arrivée et gains / pertes de chaque joueur.
5. **Historique** : toutes les courses passées.

| Tortue    | Type         | Style                                 | Cote  | Victoires (simulées) |
|-----------|--------------|---------------------------------------|-------|----------------------|
| Fusée     | Rapide       | Démarre en trombe, puis s'essouffle   | x3,5  | ~25 %                |
| Turbo     | Rapide       | idem                                  | x3,5  | ~25 %                |
| Pépère    | Régulière    | Lente mais constante                  | x4,5  | ~21 %                |
| Métronome | Régulière    | idem                                  | x4,5  | ~21 %                |
| Zigzag    | Imprévisible | Sprints soudains, parfois recule      | x10   | ~8 %                 |

Les cotes ont été réglées en simulant 20 000 courses : un pari rapporte en moyenne
un peu moins que la mise (comme chez un vrai bookmaker).

## Organisation du code

```
src/course/
├── Main.java                  lancement (look & feel système + EDT)
├── exceptions/                exceptions personnalisées
│   ├── PseudoInvalideException
│   └── SoldeInsuffisantException
├── modele/                    logique du jeu, sans aucun import Swing
│   ├── Pariable               interface (cote + méthode par défaut calculerGain)
│   ├── Tortue                 classe abstraite
│   ├── TortueRapide / TortueReguliere / TortueImprevisible
│   ├── CouleurTortue, EtatCourse   enums
│   ├── Joueur                 Serializable + Comparable, pseudo vérifié par regex
│   ├── Pari, Course           paris (HashMap) et déroulement de la course
│   ├── ResultatCourse         résumé daté d'une course (historique)
│   ├── Sauvegarde             méthodes génériques de sérialisation + fichier texte
│   └── Jeu                    point d'entrée du modèle pour la vue
└── vue/                       interface Swing
    ├── FenetrePrincipale      JFrame + CardLayout (un écran = une carte)
    ├── PanneauAccueil / PanneauParis / PanneauCourse / PanneauResultats / PanneauHistorique
    ├── PisteCourse            dessin dans paintComponent
    ├── RenduTortue            rendu de cellule de JTable (pastille + nom)
    └── Style                  couleurs, polices, fabriques de composants
```

Le **modèle ne connaît pas la vue** : on pourrait refaire une version console sans
toucher au package `modele`.

## Notions du cours utilisées

| Cours | Notion | Où |
|---|---|---|
| 1-2 | Classes, objets, constructeurs, `static`, `final` | partout |
| 1-2 | Enums | `CouleurTortue`, `EtatCourse` |
| 2 | Boucles, opérateurs (ternaire, `^`, `%`) | `Course`, `PisteCourse` |
| 3 | Dates (`Date`, `SimpleDateFormat`) | `ResultatCourse` |
| 3 | Expressions régulières (`Pattern`) | `Joueur` (format du pseudo) |
| 3 | Fichiers (`FileWriter`, `BufferedWriter`) | `Sauvegarde.ajouterLigne` |
| 3 | Exceptions personnalisées, `try/catch`, multi-catch | `exceptions/`, `PanneauParis` |
| 3 | Classes internes et anonymes | `PanneauCourse.AnimateurCourse`, `Style.creerPastille` |
| 4 | Héritage, `super`, classe abstraite | `Tortue` et ses 3 sous-classes |
| 4 | Polymorphisme / méthodes redéfinies | `calculerDeplacement()`, `getCote()` |
| 4 | Encapsulation (privé + getters) | `Joueur` (le solde ne change que via `debiter`/`crediter`) |
| 4 | Interface (avec méthode par défaut) | `Pariable` |
| 4 | Packages et imports | `modele`, `vue`, `exceptions` |
| 5 | Collections : `ArrayList`, `HashMap`, `TreeSet` | `Jeu`, `Course` |
| 5 | `equals` / `hashCode` / `Comparable` | `Joueur` (clé de HashMap, tri du classement) |
| 5 | Généricité | `Sauvegarde.<T>charger / sauvegarder` |
| 5 | Sérialisation, `transient` | `Joueur`, `ResultatCourse`, `Sauvegarde` |
| 6 | `JFrame`, `getContentPane`, `setDefaultCloseOperation` | `FenetrePrincipale` |
| 6 | Layouts : Border, Flow, Grid, GridBag, Card | tous les panneaux |
| 6 | Écouteurs : Action, Item, Change, lambdas | `PanneauParis`, `PanneauAccueil` |
| 6 | Adaptateurs : `WindowAdapter`, `MouseAdapter`, `MouseMotionAdapter` | fenêtre, liste des joueurs, piste |
| 6 | Composants : `JTable`, `JList`, `JComboBox`, `JSpinner`, `JProgressBar`, `JTextArea`, `JOptionPane` | panneaux |
| 6 | Bordures, info-bulles, icônes | `Style`, `PisteCourse` |
| 6 | Dessin : `paintComponent`, `Graphics2D`, `repaint()` | `PisteCourse` |
| 6 | Animation avec `javax.swing.Timer` (diapos 95-96) | `PanneauCourse` |
| 6 | Interface gelée pendant l'animation (diapo 98) | bouton « Voir les résultats » désactivé |

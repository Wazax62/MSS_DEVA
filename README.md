# STPSIV — Simulateur de test de performance (projet MSS, 8INF851)

Version : **DEV V4 — bilan complet, enregistrement, plans de test JSON, comparaison**

## Prérequis

- Java 17 ou plus
- Maven 3.9 (ou IntelliJ, qui l'intègre)

## Compiler, tester, exécuter

```bash
mvn test                                  # tests JUnit 5 (+ rapport JaCoCo dans target/site/jacoco)
mvn package                               # produit target/stpsiv-1.0.0-DEV4.jar
java -jar target/stpsiv-1.0.0-DEV4.jar    # lance STPSIV en console
```

Dans IntelliJ : ouvrir le dossier comme projet Maven, puis lancer `mss.Main`.

## Utilisation

```text
MENU PRINCIPAL
1. Gérer les composants        afficher les composants, créer un composant personnalisé
2. Gérer les ordinateurs       afficher, créer un ordinateur personnalisé, sélectionner
3. Effectuer un traitement     choisir l'ordinateur, charger (CSV) ou générer des matrices,
   manuel                      ajouter des opérations, lancer le traitement
4. Charger un plan de test     fichier JSON, choix d'un ou de plusieurs ordinateurs, exécution
0. Quitter
```

Dans tous les menus, `0` revient à l'écran précédent. Pendant une saisie de nom ou de matrice,
`0` annule. Une saisie invalide est toujours redemandée.

Exemple rapide : `3` (traitement manuel), `1` (Ordinateur1), `2` puis
`donnees/matrices/exemple_A.csv`, `3` puis `2` (matrice aléatoire 4x4), `4` puis `4`, `A`, `B`
(multiplication), `5` (lancer). Le log affiche `Coût cumulé : 147`, comme l'annexe A.

**Plan de test (option 4).** Le fichier JSON est validé en entier avant tout calcul : au premier
défaut, le plan est refusé avec la raison et on peut choisir un autre fichier. Une fois le plan
accepté, on coche un ou plusieurs ordinateurs (un second choix retire la coche; on peut aussi en
créer un). L'option « Exécuter » lance le plan sur chacun, avec un bilan par ordinateur, puis
affiche le tableau comparatif s'il y en a au moins deux. Modèle : `donnees/plans/plan_modele.json`
(annexe C de la SEL). Un contre-exemple refusé est dans `plan_invalide_dimensions.json`.

```text
{
  "nom": "Plan_test_1",
  "matrices": { "M1": { "mode_entree": "CSV" ou "aleatoire", "valeurs": [[1, 2], [3, 4]] } },
  "operations": [
    { "type": "addition | multiplication | rotation | miroir | determinant",
      "matrices": ["M1", "M2"], "nombre_rotations": 2 }
  ]
}
```

`nombre_rotations` est facultatif (1 par défaut) et ne sert qu'aux rotations. Les noms de type
acceptent aussi « effet miroir » et ignorent majuscules et accents. Le fichier doit être en UTF-8.

**Bilan.** À la fin de chaque traitement, le bilan complet est affiché (SEL 4.11) : ordinateur et
ses quatre composants, matrices d'entrée, puis, pour l'acquisition et pour chaque opération, le
tableau des actions pondérées (composant, action, exécutions, poids unitaire, coût), le résultat
et le coût total. Si le contrôleur de sortie le permet (Sortie2 : TXT, Sortie3 : JSON, ou un
contrôleur personnalisé), le bilan est aussi enregistré automatiquement dans le dossier `bilans/`
(nom : `bilan_<ordinateur>_<date>_<heure>.txt` ou `.json`, un fichier par bilan). Le fichier
contient les mêmes informations que la console, au format TXT ou JSON.

## Contenu

| Élément | Section SEL | Classes | Version |
| --- | --- | --- | --- |
| Matrices 2x2 à 16x16, blocs 2x2, décomposition récursive | 4.4, 4.8 | `model.*` | V1 |
| 4 composants abstraits, poids 1 à 15, 12 composants et 3 ordinateurs prédéfinis | 4.1 à 4.3 | `component.*`, `computer.*` | V1 |
| 6 opérations de bas niveau de l'UT | 4.7 | `ProcessingUnit` | V1 |
| Chargement CSV validé, génération aléatoire | 4.4.1, 4.4.2 | `StandardInputManager` | V1 |
| Addition, rotation, effet miroir | 4.6.2 à 4.6.4 | `operation.*` | V1 |
| Multiplication (annexe A : 147 sur Ordinateur1) | 4.6.5 | `Multiplication` | V2 |
| Déterminant 2x2 à 16x16 (Laplace, sous-déterminants réutilisés) | 4.6.1 | `Determinant` | V2 |
| Logs de suivi pondérés avec coût cumulé | 4.10 | `OutputManager.showLog` | V1 |
| Menus console : pile de vues, contrôleurs, options | 3.1, 4.14 | `view.*`, `view.menu.*` | V3 |
| Composants personnalisés des 4 types, nom unique par type | 4.3.4, 4.3.5 | `ComponentWizard` | V3 |
| Ordinateurs personnalisés : étapes, retour, récapitulatif, modification | 4.1, annexe D | `ComputerCreationController` | V3 |
| Registres de session (prédéfinis + personnalisés, non sauvegardés) | 4.14 | `registry.*` | V3 |
| Traitement manuel : matrices A, B, ..., séquence d'opérations validée | 4.4, 4.6 | `OperationBuilder`, `OperationController` | V3 |
| Détail des coûts par étape et par action | 4.11 | `CostTracker`, `CostSection`, `ActionLine` | V4 |
| Bilan complet affiché en console (remplace l'affichage provisoire) | 4.11, annexe B | `Report`, `ReportText` | V4 |
| Enregistrement automatique du bilan (TXT ou JSON), poids ajouté au coût | 4.3.4, 4.11 | `ReportService`, `ReportJson` | V4 |
| Plans de test JSON validés en entier, matrices et opérations intégrées | 4.12, annexe C | `TestPlanReader`, `TestPlan`, `json.*` | V4 |
| Choix d'un ou de plusieurs ordinateurs et exécution du plan sur chacun | 4.12 | `PlanLoadController`, `PlanComputersController` | V4 |
| Tableau comparatif par ordre croissant de coût total | 4.13 | `ComputerComparison` | V4 |

## Règles appliquées

- **Coûts :** acquisition d'une entrée (gestionnaire de saisie) puis stockage (mémoire). Chaque
  bloc utilisé par l'UT : chargement + opération + stockage du résultat. Décomposition et
  reconstruction sans poids. Un log par opération de haut niveau, plus l'affichage de la matrice
  résultat si le contrôleur le permet.
- **Noms uniques :** comparés sans tenir compte des majuscules ni des espaces autour
  (`ut1` est refusé car `UT1` existe). Le nom `0` est réservé à l'annulation.
- **Déterminant exact :** les calculs du déterminant utilisent des entiers de taille illimitée
  (`BigInteger`). Le déterminant d'une matrice 8x8 ou 16x16 dépasse souvent la capacité d'un
  `int`, et la SEL (4.6.1) exige un résultat correct pour toutes les tailles. Le coût ne change
  pas : il dépend du nombre d'opérations, pas de la taille des nombres.
- **Coût de l'enregistrement du bilan :** le poids d'enregistrement (4 pour Sortie2, 2 pour
  Sortie3) est ajouté au coût avant la production du bilan. Le bilan affiché, le fichier et le
  tableau comparatif donnent donc le même coût total, et l'étape « Enregistrement du bilan »
  apparaît dans le détail. Si le fichier ne peut pas être créé, un message d'erreur est affiché
  et aucun poids n'est ajouté. L'affichage du bilan en console n'a aucun poids (SEL 4.11).
- **Logs et bilan :** les logs de suivi sont affichés pendant l'exécution; le bilan l'est une fois
  toutes les opérations terminées.
- **JSON :** les plans sont lus par un petit lecteur maison (`mss.json.JsonParser`), sans
  bibliothèque externe. Les valeurs doivent être des entiers JSON; une clé en double est refusée.
- **Session :** les composants et ordinateurs personnalisés restent disponibles jusqu'à la
  fermeture, puis sont perdus. Les matrices d'un traitement sont supprimées à la fin de celui-ci.

## Plan des itérations

| Version | Remise | Contenu |
| --- | --- | --- |
| DEV V1 | 24 oct. | Noyau |
| DEV V2 | 1er nov. | Multiplication, déterminant |
| DEV V3 | 7 nov. | Menus console, composants et ordinateurs personnalisés, registres |
| **DEV V4** | 14 nov. | Bilan complet (4.11) et enregistrement TXT / JSON, plans de test JSON (4.12), comparaison des ordinateurs (4.13) (ce dépôt) |
| DEV FINAL | — | Corrections de l'AQ |

## Structure

```text
src/main/java/mss/
├── Main.java, Mss.java   point d'entrée et superviseur
├── model/                Matrix, Block2x2, BlockPosition, MatrixSize, BlockDecomposer
├── weight/               WeightTable
├── cost/                 CostTracker, CostSection, ActionLine
├── component/            composants abstraits, implémentations, actions, ComponentFactory
├── computer/             Computer, ComputerFactory
├── operation/            HighLevelOperation et les 5 opérations de haut niveau
├── treatment/            Treatment, OperationBuilder, InputMatrix, TreatmentResult,
│                         TestPlan, TestPlanReader
├── json/                 JsonParser, JsonWriter, JsonParseException
├── report/               Report, ReportText, ReportJson, ReportService, ComputerComparison
├── registry/             NamedRegistry, Session
├── view/                 ConsoleIO, ViewManager, View, Controller, Option, Context,
│                         ComponentFormatter, ComponentWizard
├── view/menu/            les écrans (XxxView) et leurs contrôleurs (XxxController)
└── exception/            exceptions métier
donnees/matrices/         exemple_A.csv (annexe A), invalide_3x3.csv
donnees/plans/            plan_modele.json (annexe C), plan_invalide_dimensions.json
bilans/                   bilans enregistrés (créé à l'exécution, ignoré par Git)
```

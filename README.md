# STPSIV — Simulateur de test de performance (projet MSS, 8INF851)

Version : **DEV V2 — multiplication et déterminant**

## Prérequis

- Java 17 ou plus
- Maven 3.9 (ou IntelliJ, qui l'intègre)

## Compiler, tester, exécuter

```bash
mvn test                      # compile et lance les tests JUnit 5 (+ rapport JaCoCo dans target/site/jacoco)
mvn package                   # produit target/stpsiv-1.0.0-DEV2.jar
java -jar target/stpsiv-1.0.0-DEV2.jar                      # démo avec donnees/matrices/exemple_A.csv
java -jar target/stpsiv-1.0.0-DEV2.jar chemin/matrice.csv   # démo avec votre CSV
```

Dans IntelliJ : ouvrir le dossier comme projet Maven, puis lancer `mss.Main`.

## Ce que contient la V1

| Élément | Section SEL | Classes |
| --- | --- | --- |
| Matrices carrées 2x2 à 16x16, blocs 2x2, décomposition récursive | 4.4, 4.8 | `model.*` |
| 4 composants abstraits + implémentation standard | 4.1, 4.2 | `ProcessingUnit`, `Memory`, `InputManager`, `OutputManager` |
| Poids 1 à 15, poids imposés des 12 composants prédéfinis | 4.3 | `WeightTable`, `PredefinedWeights` |
| 3 ordinateurs prédéfinis | 4.1 | `ComputerFactory` |
| Les 6 opérations de bas niveau de l'UT | 4.7 | `ProcessingUnit` |
| Chargement CSV (validé), génération aléatoire (-100 à 100) | 4.4.1, 4.4.2 | `StandardInputManager` |
| Addition (2 à 4 matrices), rotation (n x 90°), effet miroir | 4.6.2 à 4.6.4 | `operation.*` |
| Multiplication de deux matrices (annexe A : 147 sur Ordinateur1) | 4.6.5, annexe A | `Multiplication` |
| Déterminant 2x2 à 16x16 (Laplace avec réutilisation des sous-déterminants, résultat 1x1) | 4.6.1 | `Determinant` |
| Log de suivi pondéré avec coût cumulé, affichage facultatif des matrices | 4.10 | `OutputManager.showLog` |
| Exécution d'une même séquence sur plusieurs ordinateurs | 4.12 | `Treatment` |

La démo charge A (CSV), génère B, puis exécute A + B, deux rotations de A et le miroir de B sur
Ordinateur1, 2 et 3. Coûts attendus avec la matrice d'exemple : **131**, **167** et **145**
(vérifiés à la main et par `TreatmentTest`).

## Règles de coût appliquées

- Acquisition d'une entrée : poids du gestionnaire de saisie (selon mode et taille), puis stockage
  de la matrice en mémoire (selon la taille).
- Chaque bloc utilisé par l'UT : chargement (mémoire) + opération (UT) + stockage du résultat
  (mémoire). Addition de n matrices : le résultat partiel est rechargé pour chaque matrice
  suivante, comme dans l'annexe A.
- Décomposition et repositionnement des blocs : aucun poids.
- Un log par opération de haut niveau (poids de la sortie), plus l'affichage de la matrice résultat
  si le contrôleur le permet.

## Plan des itérations

| Version | Remise | Contenu |
| --- | --- | --- |
| DEV V1 | 24 oct. | Noyau |
| **DEV V2** | 1er nov. | Multiplication, déterminant (ce dépôt) |
| DEV V3 | 7 nov. | Menus console (View / Controller / ViewManager), composants et ordinateurs personnalisés, registre de session (noms uniques) |
| DEV V4 | 14 nov. | Bilan complet (SEL 4.11), enregistrement TXT / JSON |
| DEV V5 | 21 nov. | Plans de test JSON, tableau comparatif des ordinateurs |
| DEV FINAL | 28 nov. | Corrections AQ, couverture, Javadoc |

## Structure

```text
src/main/java/mss/
├── Main.java, Mss.java   point d'entrée et superviseur
├── model/                Matrix, Block2x2, BlockPosition, MatrixSize, BlockDecomposer
├── weight/               WeightTable
├── cost/                 CostTracker, CostEntry
├── component/            composants abstraits, implémentations, actions, ComponentFactory
├── computer/             Computer, ComputerFactory
├── operation/            HighLevelOperation (Template Method), Addition, Rotation, Mirror
├── treatment/            Treatment, InputMatrix, TreatmentResult
└── exception/            exceptions métier
donnees/matrices/         exemple_A.csv (annexe A), invalide_3x3.csv
```

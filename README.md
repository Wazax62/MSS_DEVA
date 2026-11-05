# STPSIV — Simulateur de test de performance (projet MSS, 8INF851)

Version : **DEV V3 — menus console, composants et ordinateurs personnalisés**

## Prérequis

- Java 17 ou plus
- Maven 3.9 (ou IntelliJ, qui l'intègre)

## Compiler, tester, exécuter

```bash
mvn test                                  # tests JUnit 5 (+ rapport JaCoCo dans target/site/jacoco)
mvn package                               # produit target/stpsiv-1.0.0-DEV3.jar
java -jar target/stpsiv-1.0.0-DEV3.jar    # lance STPSIV en console
```

Dans IntelliJ : ouvrir le dossier comme projet Maven, puis lancer `mss.Main`.

## Utilisation

```text
MENU PRINCIPAL
1. Gérer les composants        afficher les composants, créer un composant personnalisé
2. Gérer les ordinateurs       afficher, créer un ordinateur personnalisé, sélectionner
3. Effectuer un traitement     choisir l'ordinateur, charger (CSV) ou générer des matrices,
   manuel                      ajouter des opérations, lancer le traitement
0. Quitter
```

Dans tous les menus, `0` revient à l'écran précédent. Pendant une saisie de nom ou de matrice,
`0` annule. Une saisie invalide est toujours redemandée.

Exemple rapide : `3` (traitement manuel), `1` (Ordinateur1), `2` puis
`donnees/matrices/exemple_A.csv`, `3` puis `2` (matrice aléatoire 4x4), `4` puis `4`, `A`, `B`
(multiplication), `5` (lancer). Le log affiche `Coût cumulé : 147`, comme l'annexe A.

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
- **Session :** les composants et ordinateurs personnalisés restent disponibles jusqu'à la
  fermeture, puis sont perdus. Les matrices d'un traitement sont supprimées à la fin de celui-ci.

## Plan des itérations

| Version | Remise | Contenu |
| --- | --- | --- |
| DEV V1 | 24 oct. | Noyau |
| DEV V2 | 1er nov. | Multiplication, déterminant |
| **DEV V3** | 7 nov. | Menus console, composants et ordinateurs personnalisés, registres (ce dépôt) |
| DEV V4 (finale) | — | Bilan complet (4.11) et enregistrement TXT / JSON, plans de test JSON (4.12), comparaison des ordinateurs (4.13), corrections AQ |

## Structure

```text
src/main/java/mss/
├── Main.java, Mss.java   point d'entrée et superviseur
├── model/                Matrix, Block2x2, BlockPosition, MatrixSize, BlockDecomposer
├── weight/               WeightTable
├── cost/                 CostTracker
├── component/            composants abstraits, implémentations, actions, ComponentFactory
├── computer/             Computer, ComputerFactory
├── operation/            HighLevelOperation et les 5 opérations de haut niveau
├── treatment/            Treatment, OperationBuilder, InputMatrix, TreatmentResult
├── registry/             NamedRegistry, Session
├── view/                 ConsoleIO, ViewManager, View, Controller, Option, Context,
│                         ComponentFormatter, ComponentWizard
├── view/menu/            les écrans (XxxView) et leurs contrôleurs (XxxController)
└── exception/            exceptions métier
donnees/matrices/         exemple_A.csv (annexe A), invalide_3x3.csv
```

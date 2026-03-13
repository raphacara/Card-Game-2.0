# Card-Game-2.0

`Card-Game-2.0` est un jeu de cartes desktop en Java Swing inspiré de la variante de patience "Réussite / Patience Grid". Le projet propose une interface rétro-moderne, dense et lisible, pensée pour garder l'attention sur la grille, les cartes et les enchaînements de jeu.

## Aperçu

Le principe est simple:

- la partie se joue sur une grille de 32 cartes organisée par couleur et par rang
- chaque carte révélée indique une position précise dans la grille
- si elle est placée au bon endroit, elle révèle la carte suivante et prolonge la chaîne
- les quatre as servent d'ancrage et ferment progressivement la manche
- à la fin, les cartes restantes sont révélées pour valider définitivement la partie

L'application inclut:

- une interface Java Swing entièrement customisée
- un mode normal et un mode difficile
- une interface multilingue (`Français`, `English`, `Čeština`)
- un moteur de jeu séparé de l'interface
- un système de fin de partie avec validation visuelle des cartes correctes et incorrectes

## Interface

L'interface actuelle met l'accent sur:

- la lisibilité des cartes et de la grille
- des surfaces compactes avec peu de padding
- des états visuels clairs pour les cartes interactives
- des effets de hover plus nets sur les boutons, piles et cartes
- une présentation responsive qui conserve un bon équilibre entre la grille et la colonne latérale

Les cartes correctement placées sont mises en valeur en vert. Les erreurs finales apparaissent en rouge uniquement à la fin de la partie.

## Structure du projet

Le code est organisé pour séparer la logique métier de l'interface:

- `Final/src/Main.java`
  point d'entrée de l'application
- `Final/src/Window.java`
  construction de l'interface, rendu des écrans et interactions utilisateur
- `Final/src/GameEngine.java`
  logique complète de la partie, phases, règles, validation et fin de manche
- `Final/src/GameEngineSelfTest.java`
  tests simples du moteur sans interface graphique
- `Final/src/Card.java`
  modèle des cartes, couleurs, rangs et libellés localisés
- `Final/src/ImageRepository.java`
  chargement et mise en cache des assets graphiques
- `Final/src/CardView.java`
  composant Swing custom pour le rendu visuel des cartes
- `Final/src/ActionButton.java`, `ToggleChip.java`, `SurfacePanel.java`, `GradientPanel.java`
  composants de style et d'habillage UI
- `Final/img/`
  images des cartes, fonds et assets visuels

## Règles de jeu

### Début de partie

La partie commence avec quatre pioches et une grille de 32 emplacements.

Chaque ligne correspond à une couleur:

- Piques
- Cœurs
- Carreaux
- Trèfles

Chaque colonne correspond à un rang:

- 7
- 8
- 9
- 10
- J
- Q
- K
- A

### Déroulement

1. Le joueur pioche depuis la pile active.
2. Si la carte révélée est un as, elle est placée automatiquement dans sa case d'ancrage et la pioche suivante devient active.
3. Sinon, la carte doit être placée dans la case exacte correspondant à sa couleur et à son rang.
4. Cette pose révèle immédiatement la carte cachée sous la case jouée.
5. La chaîne continue jusqu'à tomber sur un as ou jusqu'à la fin de la manche.

### Fin de manche

Quand les quatre as ont été révélés, les cartes restantes sont retournées.

Le moteur vérifie alors:

- quelles cartes sont déjà correctes
- quelles cartes finales sont correctement positionnées
- si la partie est gagnée ou perdue

## Lancer le projet

Depuis la racine du projet:

```bash
javac -d /tmp/card-game-build Final/src/*.java
java -cp /tmp/card-game-build Main
```

## Lancer les tests du moteur

```bash
javac -d /tmp/card-game-build Final/src/*.java
java -cp /tmp/card-game-build GameEngineSelfTest
```

## Pré-requis

- Java 17 ou version compatible avec Swing
- un environnement capable d'exécuter une application desktop Java

## Contenu du dépôt

Le dépôt contient:

- le code source complet
- les images des cartes
- la logique de jeu
- les composants d'interface
- la documentation projet

## Objectif du projet

Ce projet a été conçu comme une version modernisée d'un jeu de patience desktop:

- rapide à lancer
- simple à comprendre
- visuellement marquée
- suffisamment structurée pour évoluer facilement

Les prochaines évolutions possibles pourraient inclure:

- un écran de statistiques
- une animation plus poussée des chaînes
- une sauvegarde locale de préférences
- des variantes de thèmes visuels

## Licence

Voir le fichier `LICENSE`.

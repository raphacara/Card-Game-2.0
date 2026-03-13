public final class AppStrings {

    private static final String[] COLUMN_HEADERS = {"7", "8", "9", "10", "J", "Q", "K", "A"};

    private AppStrings() {
    }

    public static String windowTitle(AppLanguage language) {
        switch (language) {
            case FRANCAIS:
                return "Réussite";
            case CESTINA:
                return "Patience Grid";
            case ENGLISH:
            default:
                return "Patience Grid";
        }
    }

    public static String title(AppLanguage language) {
        switch (language) {
            case FRANCAIS:
                return "Réussite";
            case CESTINA:
                return "Patience Grid";
            case ENGLISH:
            default:
                return "Patience Grid";
        }
    }

    public static String subtitle(AppLanguage language) {
        switch (language) {
            case FRANCAIS:
                return "Retrouve toute la grille avant que les quatre as ne ferment la manche.";
            case CESTINA:
                return "Poskladej celou mrizku driv, nez ctyri esa uzavrou beh.";
            case ENGLISH:
            default:
                return "Rebuild the full grid before the four aces shut the run down.";
        }
    }

    public static String menuEyebrow(AppLanguage language) {
        switch (language) {
            case FRANCAIS:
                return "Solitaire de chance et de lecture";
            case CESTINA:
                return "Solitaire o stesti a cteni tahu";
            case ENGLISH:
            default:
                return "Luck-driven solitaire";
        }
    }

    public static String menuDescription(AppLanguage language) {
        switch (language) {
            case FRANCAIS:
                return "Chaque carte révélée indique une case précise. Pose-la au bon endroit pour déclencher la chaîne suivante. À la fin, retourne les cartes restantes à la main pour valider ton run.";
            case CESTINA:
                return "Kazda odhalena karta ukazuje na jedine pole. Poloz ji spravne a spust dalsi retez. Na konci otacej zbyvajici karty rucne a over si vysledek.";
            case ENGLISH:
            default:
                return "Each revealed card points to one exact slot. Place it correctly to trigger the next chain. At the end, flip the remaining hidden cards yourself to settle the run.";
        }
    }

    public static String menuStart(AppLanguage language) {
        switch (language) {
            case FRANCAIS:
                return "Lancer la partie";
            case CESTINA:
                return "Spustit hru";
            case ENGLISH:
            default:
                return "Start the run";
        }
    }

    public static String menuDeckChip(AppLanguage language) {
        switch (language) {
            case FRANCAIS:
                return "32 cartes";
            case CESTINA:
                return "32 karet";
            case ENGLISH:
            default:
                return "32 cards";
        }
    }

    public static String menuPilesChip(AppLanguage language) {
        switch (language) {
            case FRANCAIS:
                return "4 pioches";
            case CESTINA:
                return "4 balicky";
            case ENGLISH:
            default:
                return "4 draw piles";
        }
    }

    public static String menuFinalChip(AppLanguage language) {
        switch (language) {
            case FRANCAIS:
                return "Finale manuelle";
            case CESTINA:
                return "Rucni finale";
            case ENGLISH:
            default:
                return "Manual finale";
        }
    }

    public static String boardTitle(AppLanguage language) {
        switch (language) {
            case FRANCAIS:
                return "Grille";
            case CESTINA:
                return "Mrizka";
            case ENGLISH:
            default:
                return "Board";
        }
    }

    public static String currentCardTitle(AppLanguage language) {
        switch (language) {
            case FRANCAIS:
                return "Carte active";
            case CESTINA:
                return "Aktivni karta";
            case ENGLISH:
            default:
                return "Active card";
        }
    }

    public static String drawPilesTitle(AppLanguage language) {
        switch (language) {
            case FRANCAIS:
                return "Pioches";
            case CESTINA:
                return "Balicky";
            case ENGLISH:
            default:
                return "Draw piles";
        }
    }

    public static String restart(AppLanguage language) {
        switch (language) {
            case FRANCAIS:
                return "Nouvelle partie";
            case CESTINA:
                return "Nova hra";
            case ENGLISH:
            default:
                return "New game";
        }
    }

    public static String backToMenu(AppLanguage language) {
        switch (language) {
            case FRANCAIS:
                return "Menu";
            case CESTINA:
                return "Menu";
            case ENGLISH:
            default:
                return "Menu";
        }
    }

    public static String hardMode(AppLanguage language) {
        switch (language) {
            case FRANCAIS:
                return "Mode difficile";
            case CESTINA:
                return "Tezky rezim";
            case ENGLISH:
            default:
                return "Hard mode";
        }
    }

    public static String languageLabel(AppLanguage language) {
        switch (language) {
            case FRANCAIS:
                return "Langue";
            case CESTINA:
                return "Jazyk";
            case ENGLISH:
            default:
                return "Language";
        }
    }

    public static String progress(AppLanguage language, int placedCount, int unresolvedCount) {
        switch (language) {
            case FRANCAIS:
                return placedCount + "/32 cartes posées, " + unresolvedCount + " cartes encore cachées.";
            case CESTINA:
                return placedCount + "/32 karet polozeno, " + unresolvedCount + " karet jeste skrytych.";
            case ENGLISH:
            default:
                return placedCount + "/32 cards locked in, " + unresolvedCount + " cards still hidden.";
        }
    }

    public static String waitingToDraw(AppLanguage language, int pileNumber) {
        switch (language) {
            case FRANCAIS:
                return "Clique sur la pioche " + pileNumber + " pour lancer la prochaine chaîne.";
            case CESTINA:
                return "Klikni na balicek " + pileNumber + " a spust dalsi retez.";
            case ENGLISH:
            default:
                return "Click draw pile " + pileNumber + " to trigger the next chain.";
        }
    }

    public static String placeCard(AppLanguage language, Card card, String slotLabel) {
        switch (language) {
            case FRANCAIS:
                return "Pose " + card.displayName(language) + " sur " + slotLabel + ".";
            case CESTINA:
                return "Poloz " + card.displayName(language) + " na " + slotLabel + ".";
            case ENGLISH:
            default:
                return "Place " + card.displayName(language) + " on " + slotLabel + ".";
        }
    }

    public static String finalRevealStatus(AppLanguage language, int pending, int correct, int wrong) {
        switch (language) {
            case FRANCAIS:
                return "Fin de chaîne : retourne les " + pending + " cartes restantes. " + correct + " bonnes, " + wrong + " erreurs.";
            case CESTINA:
                return "Konec retezu: otoc " + pending + " zbyvajicich karet. " + correct + " spravne, " + wrong + " chyb.";
            case ENGLISH:
            default:
                return "Chain complete: flip the " + pending + " remaining cards. " + correct + " correct, " + wrong + " misses.";
        }
    }

    public static String revealHere(AppLanguage language) {
        switch (language) {
            case FRANCAIS:
                return "Retourner";
            case CESTINA:
                return "Otocit";
            case ENGLISH:
            default:
                return "Reveal";
        }
    }

    public static String correctReveal(AppLanguage language) {
        switch (language) {
            case FRANCAIS:
                return "Bien placée";
            case CESTINA:
                return "Spravne";
            case ENGLISH:
            default:
                return "Correct";
        }
    }

    public static String wrongReveal(AppLanguage language) {
        switch (language) {
            case FRANCAIS:
                return "Mauvaise case";
            case CESTINA:
                return "Spatne pole";
            case ENGLISH:
            default:
                return "Wrong slot";
        }
    }

    public static String won(AppLanguage language) {
        switch (language) {
            case FRANCAIS:
                return "Partie gagnée.";
            case CESTINA:
                return "Vyhra.";
            case ENGLISH:
            default:
                return "You won.";
        }
    }

    public static String lost(AppLanguage language) {
        switch (language) {
            case FRANCAIS:
                return "Partie terminée : au moins une carte finale est mal placée.";
            case CESTINA:
                return "Hra skoncila: aspon jedna zaverecna karta je spatne.";
            case ENGLISH:
            default:
                return "Run finished: at least one final card was in the wrong slot.";
        }
    }

    public static String finishedDetail(AppLanguage language, boolean won, int correct, int wrong) {
        switch (language) {
            case FRANCAIS:
                return won
                        ? "Toutes les cartes restantes sont sorties en vert. Run valide."
                        : correct + " cartes correctes, " + wrong + " erreurs sur la révélation finale.";
            case CESTINA:
                return won
                        ? "Vsechny zbyvajici karty vysly zelene. Beh je cisty."
                        : correct + " spravnych karet, " + wrong + " chyb v zaverecnem odkryti.";
            case ENGLISH:
            default:
                return won
                        ? "Every last hidden card flipped green. Clean run."
                        : correct + " final cards were correct and " + wrong + " missed their slot.";
        }
    }

    public static String pileLabel(AppLanguage language, int pileIndex) {
        switch (language) {
            case FRANCAIS:
                return "Pioche " + pileIndex;
            case CESTINA:
                return "Balicek " + pileIndex;
            case ENGLISH:
            default:
                return "Pile " + pileIndex;
        }
    }

    public static String pileStatus(AppLanguage language, GameEngine.PileState state) {
        switch (language) {
            case FRANCAIS:
                switch (state) {
                    case AVAILABLE:
                        return "Prêt";
                    case COMPLETE:
                        return "Finie";
                    case LOCKED:
                    default:
                        return "Bloquée";
                }
            case CESTINA:
                switch (state) {
                    case AVAILABLE:
                        return "Pripraven";
                    case COMPLETE:
                        return "Hotovo";
                    case LOCKED:
                    default:
                        return "Zamceno";
                }
            case ENGLISH:
            default:
                switch (state) {
                    case AVAILABLE:
                        return "Ready";
                    case COMPLETE:
                        return "Done";
                    case LOCKED:
                    default:
                        return "Locked";
                }
        }
    }

    public static String currentCardWaiting(AppLanguage language) {
        switch (language) {
            case FRANCAIS:
                return "En attente";
            case CESTINA:
                return "Ceka se";
            case ENGLISH:
            default:
                return "Waiting";
        }
    }

    public static String currentCardReview(AppLanguage language) {
        switch (language) {
            case FRANCAIS:
                return "Révélation finale";
            case CESTINA:
                return "Finalni odhaleni";
            case ENGLISH:
            default:
                return "Final reveal";
        }
    }

    public static String stageLabel(AppLanguage language, GameEngine.Phase phase) {
        switch (phase) {
            case READY_TO_PLACE:
                switch (language) {
                    case FRANCAIS:
                        return "Chaîne active";
                    case CESTINA:
                        return "Aktivni retez";
                    case ENGLISH:
                    default:
                        return "Chain live";
                }
            case FINAL_REVEAL:
                switch (language) {
                    case FRANCAIS:
                        return "Vérification finale";
                    case CESTINA:
                        return "Finalni kontrola";
                    case ENGLISH:
                    default:
                        return "Final check";
                }
            case FINISHED:
                switch (language) {
                    case FRANCAIS:
                        return "Run bouclé";
                    case CESTINA:
                        return "Beh uzavren";
                    case ENGLISH:
                    default:
                        return "Run closed";
                }
            case READY_TO_DRAW:
            default:
                switch (language) {
                    case FRANCAIS:
                        return "Prêt à piocher";
                    case CESTINA:
                        return "Pripraven tahat";
                    case ENGLISH:
                    default:
                        return "Ready to draw";
                }
        }
    }

    public static String scoreBadge(AppLanguage language, GameEngine engine) {
        if (engine.getPhase() == GameEngine.Phase.FINAL_REVEAL || engine.getPhase() == GameEngine.Phase.FINISHED) {
            switch (language) {
                case FRANCAIS:
                    return engine.getCorrectFinalRevealCount() + " verts / " + engine.getIncorrectFinalRevealCount() + " rouges";
                case CESTINA:
                    return engine.getCorrectFinalRevealCount() + " zelenych / " + engine.getIncorrectFinalRevealCount() + " cervenych";
                case ENGLISH:
                default:
                    return engine.getCorrectFinalRevealCount() + " green / " + engine.getIncorrectFinalRevealCount() + " red";
            }
        }

        switch (language) {
            case FRANCAIS:
                return engine.getPlacedCount() + " cartes posées";
            case CESTINA:
                return engine.getPlacedCount() + " karet polozeno";
            case ENGLISH:
            default:
                return engine.getPlacedCount() + " cards placed";
        }
    }

    public static String placeHere(AppLanguage language) {
        switch (language) {
            case FRANCAIS:
                return "Pose ici";
            case CESTINA:
                return "Poloz sem";
            case ENGLISH:
            default:
                return "Place here";
        }
    }

    public static String aceAnchor(AppLanguage language) {
        switch (language) {
            case FRANCAIS:
                return "As";
            case CESTINA:
                return "Eso";
            case ENGLISH:
            default:
                return "Ace";
        }
    }

    public static String[] columnHeaders() {
        return COLUMN_HEADERS.clone();
    }
}

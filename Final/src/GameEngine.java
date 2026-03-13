import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public final class GameEngine {

    public static final int ROWS = Card.Suit.values().length;
    public static final int COLUMNS = Card.Rank.values().length;
    public static final int SLOT_COUNT = ROWS * COLUMNS;
    public static final int PILE_COUNT = ROWS;

    public enum Phase {
        READY_TO_DRAW,
        READY_TO_PLACE,
        FINAL_REVEAL,
        FINISHED
    }

    public enum Outcome {
        IN_PROGRESS,
        WON,
        LOST
    }

    public enum PileState {
        LOCKED,
        AVAILABLE,
        COMPLETE
    }

    private final List<Card> hiddenCards;
    private final Card[] placedCards = new Card[SLOT_COUNT];
    private final boolean[] hiddenConsumed = new boolean[SLOT_COUNT];
    private final boolean[] finalRevealed = new boolean[SLOT_COUNT];

    private int activePileIndex = 0;
    private Card currentCard;
    private Phase phase = Phase.READY_TO_DRAW;
    private Outcome outcome = Outcome.IN_PROGRESS;
    private int correctFinalReveals;
    private int incorrectFinalReveals;

    public GameEngine(List<Card> shuffledLayout) {
        validateLayout(shuffledLayout);
        hiddenCards = List.copyOf(shuffledLayout);
    }

    public static GameEngine newShuffledGame() {
        return newShuffledGame(new Random());
    }

    public static GameEngine newShuffledGame(Random random) {
        List<Card> cards = new ArrayList<>(Card.orderedDeck());
        Collections.shuffle(cards, random);
        return new GameEngine(cards);
    }

    private static void validateLayout(List<Card> layout) {
        if (layout == null || layout.size() != SLOT_COUNT) {
            throw new IllegalArgumentException("A game needs exactly 32 cards.");
        }
        Set<Card> uniqueCards = new HashSet<>(layout);
        if (uniqueCards.size() != SLOT_COUNT) {
            throw new IllegalArgumentException("The layout must contain each card exactly once.");
        }
    }

    public void drawFromPile(int pileIndex) {
        validatePileIndex(pileIndex);
        if (!canDrawFromPile(pileIndex)) {
            throw new IllegalStateException("That pile is not available.");
        }

        revealCard(takeHiddenCard(sourceSlotForPile(pileIndex)));
    }

    public void placeCurrentCard(int slotIndex) {
        validateSlotIndex(slotIndex);
        if (!canPlaceAt(slotIndex)) {
            throw new IllegalStateException("That slot is not available for the active card.");
        }
        if (hiddenConsumed[slotIndex]) {
            throw new IllegalStateException("The hidden card in this slot has already been consumed.");
        }

        placedCards[slotIndex] = currentCard;
        currentCard = null;
        revealCard(takeHiddenCard(slotIndex));
    }

    public void revealFinalSlot(int slotIndex) {
        validateSlotIndex(slotIndex);
        if (!canRevealFinalSlot(slotIndex)) {
            throw new IllegalStateException("That slot is not available for the final reveal.");
        }

        finalRevealed[slotIndex] = true;
        if (hiddenCards.get(slotIndex).slotIndex() == slotIndex) {
            correctFinalReveals++;
        } else {
            incorrectFinalReveals++;
        }

        if (getPendingFinalRevealCount() == 0) {
            phase = Phase.FINISHED;
            outcome = computeOutcome();
        }
    }

    private void revealCard(Card revealedCard) {
        if (revealedCard.isAce()) {
            placedCards[revealedCard.slotIndex()] = revealedCard;
            currentCard = null;
            activePileIndex++;

            if (activePileIndex >= PILE_COUNT) {
                beginFinalReveal();
            } else {
                phase = Phase.READY_TO_DRAW;
            }
            return;
        }

        currentCard = revealedCard;
        phase = Phase.READY_TO_PLACE;
        outcome = Outcome.IN_PROGRESS;
    }

    private Card takeHiddenCard(int slotIndex) {
        if (hiddenConsumed[slotIndex]) {
            throw new IllegalStateException("Hidden card already consumed.");
        }
        hiddenConsumed[slotIndex] = true;
        return hiddenCards.get(slotIndex);
    }

    private void beginFinalReveal() {
        currentCard = null;
        if (getPendingFinalRevealCount() == 0) {
            phase = Phase.FINISHED;
            outcome = computeOutcome();
            return;
        }
        phase = Phase.FINAL_REVEAL;
        outcome = Outcome.IN_PROGRESS;
    }

    private Outcome computeOutcome() {
        for (int slotIndex = 0; slotIndex < SLOT_COUNT; slotIndex++) {
            Card visibleCard = placedCards[slotIndex];
            if (visibleCard != null && visibleCard.slotIndex() != slotIndex) {
                return Outcome.LOST;
            }

            if (visibleCard == null && !hiddenConsumed[slotIndex]) {
                Card hiddenCard = hiddenCards.get(slotIndex);
                if (hiddenCard.slotIndex() != slotIndex) {
                    return Outcome.LOST;
                }
            }
        }
        return Outcome.WON;
    }

    public boolean canDrawFromPile(int pileIndex) {
        return phase == Phase.READY_TO_DRAW && pileIndex == activePileIndex;
    }

    public boolean canPlaceAt(int slotIndex) {
        return phase == Phase.READY_TO_PLACE && currentCard != null && currentCard.slotIndex() == slotIndex;
    }

    public boolean canRevealFinalSlot(int slotIndex) {
        validateSlotIndex(slotIndex);
        return phase == Phase.FINAL_REVEAL && isPendingFinalRevealSlot(slotIndex);
    }

    public int getExpectedSlot() {
        return currentCard == null ? -1 : currentCard.slotIndex();
    }

    public Card getCurrentCard() {
        return currentCard;
    }

    public Card getPlacedCard(int slotIndex) {
        validateSlotIndex(slotIndex);
        return placedCards[slotIndex];
    }

    public Card getHiddenCard(int slotIndex) {
        validateSlotIndex(slotIndex);
        return hiddenCards.get(slotIndex);
    }

    public Card getVisibleCardAt(int slotIndex) {
        validateSlotIndex(slotIndex);
        if (placedCards[slotIndex] != null) {
            return placedCards[slotIndex];
        }
        if (finalRevealed[slotIndex]) {
            return hiddenCards.get(slotIndex);
        }
        return null;
    }

    public boolean isHiddenConsumed(int slotIndex) {
        validateSlotIndex(slotIndex);
        return hiddenConsumed[slotIndex];
    }

    public boolean isFinalRevealed(int slotIndex) {
        validateSlotIndex(slotIndex);
        return finalRevealed[slotIndex];
    }

    public boolean isAceSlot(int slotIndex) {
        validateSlotIndex(slotIndex);
        return slotIndex % COLUMNS == COLUMNS - 1;
    }

    public boolean isCardCorrectAt(int slotIndex) {
        Card visibleCard = getVisibleCardAt(slotIndex);
        return visibleCard != null && visibleCard.slotIndex() == slotIndex;
    }

    public PileState getPileState(int pileIndex) {
        validatePileIndex(pileIndex);
        if (phase == Phase.FINISHED) {
            return PileState.COMPLETE;
        }
        if (pileIndex < activePileIndex) {
            return PileState.COMPLETE;
        }
        if (pileIndex == activePileIndex) {
            return PileState.AVAILABLE;
        }
        return PileState.LOCKED;
    }

    public int getActivePileIndex() {
        return phase == Phase.FINISHED ? -1 : activePileIndex;
    }

    public int getPlacedCount() {
        int count = 0;
        for (Card placedCard : placedCards) {
            if (placedCard != null) {
                count++;
            }
        }
        return count;
    }

    public int getUnresolvedCount() {
        int count = 0;
        for (int slotIndex = 0; slotIndex < SLOT_COUNT; slotIndex++) {
            if (placedCards[slotIndex] == null && !hiddenConsumed[slotIndex]) {
                count++;
            }
        }
        return count;
    }

    public int getPendingFinalRevealCount() {
        int count = 0;
        for (int slotIndex = 0; slotIndex < SLOT_COUNT; slotIndex++) {
            if (isPendingFinalRevealSlot(slotIndex)) {
                count++;
            }
        }
        return count;
    }

    public int getCorrectFinalRevealCount() {
        return correctFinalReveals;
    }

    public int getIncorrectFinalRevealCount() {
        return incorrectFinalReveals;
    }

    public Phase getPhase() {
        return phase;
    }

    public Outcome getOutcome() {
        return outcome;
    }

    private int sourceSlotForPile(int pileIndex) {
        return ((pileIndex + 1) * COLUMNS) - 1;
    }

    private boolean isPendingFinalRevealSlot(int slotIndex) {
        return placedCards[slotIndex] == null && !hiddenConsumed[slotIndex] && !finalRevealed[slotIndex];
    }

    private static void validateSlotIndex(int slotIndex) {
        if (slotIndex < 0 || slotIndex >= SLOT_COUNT) {
            throw new IllegalArgumentException("Invalid slot index: " + slotIndex);
        }
    }

    private static void validatePileIndex(int pileIndex) {
        if (pileIndex < 0 || pileIndex >= PILE_COUNT) {
            throw new IllegalArgumentException("Invalid pile index: " + pileIndex);
        }
    }
}

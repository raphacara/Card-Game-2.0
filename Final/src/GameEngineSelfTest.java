import java.util.ArrayList;
import java.util.List;

public final class GameEngineSelfTest {

    private GameEngineSelfTest() {
    }

    public static void main(String[] args) {
        testAceFromFirstPileUnlocksSecondPile();
        testPlacementRevealsNextCard();
        testOrderedDeckNeedsFinalRevealAndWins();
        testSwappedCardsNeedFinalRevealAndLose();
        testImageRepositoryLoadsAssets();
        System.out.println("GameEngineSelfTest: OK");
    }

    private static void testAceFromFirstPileUnlocksSecondPile() {
        GameEngine engine = new GameEngine(Card.orderedDeck());

        engine.drawFromPile(0);

        assertEquals(GameEngine.Phase.READY_TO_DRAW, engine.getPhase(), "Phase should switch back to draw after an ace.");
        assertEquals(1, engine.getActivePileIndex(), "Second pile should become active.");
        assertEquals(new Card(Card.Rank.ACE, Card.Suit.SPADES), engine.getPlacedCard(7), "Ace of spades should land in its slot.");
    }

    private static void testPlacementRevealsNextCard() {
        List<Card> swapped = swap(Card.orderedDeck(), 7, 11);
        GameEngine engine = new GameEngine(swapped);

        engine.drawFromPile(0);
        assertEquals(new Card(Card.Rank.TEN, Card.Suit.HEARTS), engine.getCurrentCard(), "First pile should reveal ten of hearts.");
        assertTrue(engine.canPlaceAt(11), "Ten of hearts should target hearts/10.");

        engine.placeCurrentCard(11);

        assertEquals(GameEngine.Phase.READY_TO_DRAW, engine.getPhase(), "Revealing the ace under hearts/10 should end the chain.");
        assertEquals(new Card(Card.Rank.TEN, Card.Suit.HEARTS), engine.getPlacedCard(11), "Placed card should remain on the slot.");
        assertEquals(new Card(Card.Rank.ACE, Card.Suit.SPADES), engine.getPlacedCard(7), "Hidden ace should be routed to its ace slot.");
    }

    private static void testOrderedDeckNeedsFinalRevealAndWins() {
        GameEngine engine = new GameEngine(Card.orderedDeck());

        for (int pileIndex = 0; pileIndex < GameEngine.PILE_COUNT; pileIndex++) {
            engine.drawFromPile(pileIndex);
        }

        assertEquals(GameEngine.Phase.FINAL_REVEAL, engine.getPhase(), "The fourth ace should start the final reveal.");
        assertEquals(28, engine.getPendingFinalRevealCount(), "Ordered deck should leave 28 hidden cards to inspect.");

        revealAllFinalSlots(engine);

        assertEquals(GameEngine.Phase.FINISHED, engine.getPhase(), "The final reveal should end the run.");
        assertEquals(GameEngine.Outcome.WON, engine.getOutcome(), "Ordered deck should be a guaranteed win.");
        assertEquals(28, engine.getCorrectFinalRevealCount(), "All final reveal cards should be correct.");
    }

    private static void testSwappedCardsNeedFinalRevealAndLose() {
        List<Card> swapped = swap(Card.orderedDeck(), 0, 1);
        GameEngine engine = new GameEngine(swapped);

        for (int pileIndex = 0; pileIndex < GameEngine.PILE_COUNT; pileIndex++) {
            engine.drawFromPile(pileIndex);
        }

        assertEquals(GameEngine.Phase.FINAL_REVEAL, engine.getPhase(), "Fourth ace should move the game to final reveal.");

        revealAllFinalSlots(engine);

        assertEquals(GameEngine.Phase.FINISHED, engine.getPhase(), "All final cards revealed should finish the run.");
        assertEquals(GameEngine.Outcome.LOST, engine.getOutcome(), "A misplaced hidden pair should now resolve as a loss.");
        assertEquals(2, engine.getIncorrectFinalRevealCount(), "Two swapped cards should reveal as incorrect.");
    }

    private static void testImageRepositoryLoadsAssets() {
        ImageRepository repository = new ImageRepository();
        assertTrue(repository.cardFace(new Card(Card.Rank.ACE, Card.Suit.SPADES)) != null, "Card face image should load.");
        assertTrue(repository.cardBack(true) != null, "Red card back should load.");
        assertTrue(repository.cardBack(false) != null, "Blue card back should load.");
    }

    private static List<Card> swap(List<Card> source, int firstIndex, int secondIndex) {
        List<Card> copy = new ArrayList<>(source);
        Card first = copy.get(firstIndex);
        copy.set(firstIndex, copy.get(secondIndex));
        copy.set(secondIndex, first);
        return copy;
    }

    private static void revealAllFinalSlots(GameEngine engine) {
        for (int slotIndex = 0; slotIndex < GameEngine.SLOT_COUNT; slotIndex++) {
            if (engine.canRevealFinalSlot(slotIndex)) {
                engine.revealFinalSlot(slotIndex);
            }
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (!expected.equals(actual)) {
            throw new AssertionError(message + " Expected: " + expected + ", actual: " + actual);
        }
    }
}

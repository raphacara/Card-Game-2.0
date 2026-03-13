import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class Card {

    public enum Suit {
        SPADES("spades", "Spades", "Piques", "Piky", "Spades"),
        HEARTS("hearts", "Hearts", "Cœurs", "Srdce", "Hearts"),
        DIAMONDS("diamonds", "Diamonds", "Carreaux", "Kara", "Diamonds"),
        CLUBS("clubs", "Clubs", "Trèfles", "Krizy", "Clubs");

        private final String imageStem;
        private final String english;
        private final String french;
        private final String czech;
        private final String iconName;

        Suit(String imageStem, String english, String french, String czech, String iconName) {
            this.imageStem = imageStem;
            this.english = english;
            this.french = french;
            this.czech = czech;
            this.iconName = iconName;
        }

        public String imageStem() {
            return imageStem;
        }

        public String iconName() {
            return iconName + ".png";
        }

        public String displayName(AppLanguage language) {
            switch (language) {
                case FRANCAIS:
                    return french;
                case CESTINA:
                    return czech;
                case ENGLISH:
                default:
                    return english;
            }
        }
    }

    public enum Rank {
        SEVEN(7, 0, "7", "7", "7", "7", "7"),
        EIGHT(8, 1, "8", "8", "8", "8", "8"),
        NINE(9, 2, "9", "9", "9", "9", "9"),
        TEN(10, 3, "10", "10", "10", "10", "10"),
        JACK(11, 4, "J", "Jack", "Valet", "Spodek", "Jack"),
        QUEEN(12, 5, "Q", "Queen", "Dame", "Dama", "Queen"),
        KING(13, 6, "K", "King", "Roi", "Kral", "King"),
        ACE(14, 7, "A", "Ace", "As", "Eso", "Ace");

        private final int value;
        private final int columnIndex;
        private final String shortLabel;
        private final String english;
        private final String french;
        private final String czech;
        private final String imagePrefix;

        Rank(int value, int columnIndex, String shortLabel, String english, String french, String czech, String imagePrefix) {
            this.value = value;
            this.columnIndex = columnIndex;
            this.shortLabel = shortLabel;
            this.english = english;
            this.french = french;
            this.czech = czech;
            this.imagePrefix = imagePrefix;
        }

        public int value() {
            return value;
        }

        public int columnIndex() {
            return columnIndex;
        }

        public String shortLabel() {
            return shortLabel;
        }

        public String imagePrefix() {
            return imagePrefix;
        }

        public String displayName(AppLanguage language) {
            switch (language) {
                case FRANCAIS:
                    return french;
                case CESTINA:
                    return czech;
                case ENGLISH:
                default:
                    return english;
            }
        }
    }

    private final Rank rank;
    private final Suit suit;

    public Card(Rank rank, Suit suit) {
        this.rank = Objects.requireNonNull(rank, "rank");
        this.suit = Objects.requireNonNull(suit, "suit");
    }

    public Rank rank() {
        return rank;
    }

    public Suit suit() {
        return suit;
    }

    public boolean isAce() {
        return rank == Rank.ACE;
    }

    public int slotIndex() {
        return (suit.ordinal() * Rank.values().length) + rank.columnIndex();
    }

    public String imageName() {
        return rank.imagePrefix() + "_" + suit.imageStem() + ".png";
    }

    public String shortLabel() {
        return rank.shortLabel();
    }

    public String displayName(AppLanguage language) {
        switch (language) {
            case FRANCAIS:
                return rank.displayName(language) + " de " + suit.displayName(language);
            case CESTINA:
                return rank.displayName(language) + " " + suit.displayName(language);
            case ENGLISH:
            default:
                return rank.displayName(language) + " of " + suit.displayName(language);
        }
    }

    public static List<Card> orderedDeck() {
        List<Card> cards = new ArrayList<>(32);
        for (Suit suit : Suit.values()) {
            for (Rank rank : Rank.values()) {
                cards.add(new Card(rank, suit));
            }
        }
        return Collections.unmodifiableList(cards);
    }

    @Override
    public String toString() {
        return displayName(AppLanguage.ENGLISH);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Card)) {
            return false;
        }
        Card that = (Card) other;
        return rank == that.rank && suit == that.suit;
    }

    @Override
    public int hashCode() {
        return Objects.hash(rank, suit);
    }
}

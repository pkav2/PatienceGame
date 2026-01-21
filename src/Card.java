public class Card {
    private final Suit suit;
    private final Value value;
    private boolean faceUp;

    /*
    Card class, initialises a card with a suit and a value and whether it is face up or down
    Includes a lot of getters to access the values associated with the card class
    */

    public Card(Suit suit, Value value, boolean faceUp) {
        this.suit = suit;
        this.value = value;
        this.faceUp = faceUp;
    }

    public boolean isFaceUp() {
        return faceUp;
    }

    public Suit getSuit() {
        return suit;
    }

    public Value getValue() {
        return value;
    }

    public int getNumericalValue() {
        return value.getNumericalValue();
    }

    public void setFaceUp(boolean faceUp) {
        this.faceUp = faceUp;
    }

    //Overrides the toString method to return the card as a string
    @Override
    public String toString() {
        if (faceUp) {

            //ANSI colour codes
            String redColour = "\u001B[38;5;124m\u001B[47m";     //Red text with white background
            String blackColour = "\u001B[30m\u001B[47m";        //Black text with white background
            String resetColour = "\u001B[0m";                   //Reset colour

            String colour = suit.isRed() ? redColour : blackColour;
            String suitSymbol = suit.getSymbol();

            return colour + value.getAbbreviation() + suitSymbol + resetColour;
        } else {
            return "XX";
        }
    }

    public enum Suit {
        HEARTS("♥", "red"), DIAMONDS("♦", "red"), CLUBS("♣", "black"), SPADES("♠", "black");

        private final String symbol;
        private final String colour;


        Suit(String symbol, String colour) {
            this.symbol = symbol;
            this.colour = colour;
        }

        public String getSymbol() {
            return symbol;
        }

        public boolean isRed() {
            return "red".equals(this.colour);
        }

        public boolean isOppositeColour(Suit suit) {
            return !this.colour.equals(suit.colour);
        }

    }

    public enum Value {
        ACE("A", 1), TWO("2", 2), THREE("3", 3), FOUR("4", 4), FIVE("5", 5),
        SIX("6", 6), SEVEN("7", 7), EIGHT("8", 8), NINE("9", 9), TEN("10", 10),
        JACK("J", 11), QUEEN("Q", 12), KING("K", 13);

        private final String abbreviation;
        private final int numericalValue;

        Value(String abbreviation, int numericalValue) {
            this.abbreviation = abbreviation;
            this.numericalValue = numericalValue;
        }

        public String getAbbreviation() {
            return abbreviation;
        }

        public int getNumericalValue() {
            return numericalValue;
        }
    }
}

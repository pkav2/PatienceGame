import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Deck {
    private final List<Card> cards;

    public Deck() {
        cards = new ArrayList<>();
        initialiseDeck();
        shuffle();
    }

    /*
    Initialises the deck with 52 cards
    Loops through each suit and value combination
    All cards are initially set to face down
    */

    public void initialiseDeck() {
        for (Card.Suit suit : Card.Suit.values()) {
            for (Card.Value value : Card.Value.values()) {
                cards.add(new Card(suit, value, false));
            }
        }
    }

    public void shuffle() {
        Collections.shuffle(cards);

    }

    public List<Card> getDeck() {
        return new ArrayList<>(cards);
    }
}



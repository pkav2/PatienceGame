import java.util.ArrayList;
import java.util.List;

public class SuitPile {

    private final List<Card> pile;
    private final Card.Suit suit;

    public SuitPile(Card.Suit suit) {
        this.pile = new ArrayList<>();
        this.suit = suit;
    }

    /*
    Checks if a card can be added to the suit pile
    Can be added if:
    - the pile is empty and the card is an Ace, or
    - the pile is not empty and the card has the same suit as the top card and its value is one greater than the top card
    */

    public boolean canAdd(Card c) {
        if (pile.isEmpty()) {
            return c.getNumericalValue() == 1 && c.getSuit() == this.suit;
        } else {
            Card topCard = pile.get(pile.size() - 1);
            return c.getSuit() == topCard.getSuit() && c.getNumericalValue() == topCard.getNumericalValue() + 1;
        }
    }

    public void addCard(Card c) {
        pile.add(c);
    }

    public void removeCard(Card c) {
        pile.remove(c);
    }

    public boolean isEmpty() {
        return pile.isEmpty();
    }

    public Card getTopCard() {
        if (pile.isEmpty()) {
            return null;
        }
        return pile.get(pile.size() - 1);
    }

    @Override
    public String toString() {
        if (pile.isEmpty()) {
            return "Empty";
        }
        return pile.get(pile.size() - 1).toString();
    }

    public int size() {
        return pile.size();
    }

    public Card.Suit getSuit() {
        return suit;
    }
}

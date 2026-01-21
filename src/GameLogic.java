import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

public class GameLogic {
    private final GameDisplay gameDisplay;
    private static final int FROM_LANE_TO_LANE_POINTS = 5;
    private static final int DRAWN_CARD_TO_SUIT_PILE_POINTS = 10;
    private static final int FROM_LANE_TO_SUIT_PILE_POINTS = 20;
    private static final int NUMBER_OF_LANES = 7;
    private static final int NUMBER_OF_PILES = 4;

    private int score = 0;
    private int numberOfMoves = 0;
    private final List<Card> deck;
    private final List<List<Card>> table;
    private final List<Card> drawPile;
    private final List<Card> discardPile;
    private Card drawnCard;
    private final List<SuitPile> suitPiles;


    public GameLogic() {

        deck = new ArrayList<>();
        table = new ArrayList<>();
        drawPile = new ArrayList<>();
        discardPile = new ArrayList<>();
        gameDisplay = new GameDisplay(this);

        suitPiles = new ArrayList<>(NUMBER_OF_PILES);
        suitPiles.add(new SuitPile(Card.Suit.DIAMONDS));
        suitPiles.add(new SuitPile(Card.Suit.HEARTS));
        suitPiles.add(new SuitPile(Card.Suit.SPADES));
        suitPiles.add(new SuitPile(Card.Suit.CLUBS));

        for (int i = 0; i < NUMBER_OF_LANES; i++) {
            table.add(new ArrayList<>());
        }

        Deck d = new Deck();
        deck.addAll(d.getDeck());
        dealCards();

    }


    /*
    This method distributes the cards from the deck to the table
    Cards are dealt into 7 rows
    The number of cards dealt to each row is based off its index
    The top card of each pile is face up, and the rest are face down
    After the cards are dealt to the rows, the remaining cards are moved to the draw pile
     */

    public void dealCards() {

        for (int lane = 0; lane < NUMBER_OF_LANES; lane++) {
            for (int pile = 0; pile < NUMBER_OF_LANES; pile++) {
                if (pile >= lane) {
                    Card card = deck.remove(deck.size() - 1);
                    if (pile == lane) {
                        table.get(pile).add(new Card(card.getSuit(), card.getValue(), true));
                    } else {
                        table.get(pile).add(new Card(card.getSuit(), card.getValue(), false));
                    }
                }
            }
        }

        drawPile.addAll(deck);
        deck.clear();
    }

    /*
    This method is the main game loop
    Displays the table of cards
    Interacts with the user to move cards, or quit
    Handles all the input commands to perform game actions
    */

    public void runGame() {
        Scanner in = new Scanner(System.in);

        //Loop continues until the user quits or wins the game
        while (true) {
            gameDisplay.displayTable();

            if (checkGameCompletion()) {
                System.out.println();
                System.out.println();
                System.out.println("Congratulations!");
                break;
            }

            System.out.print("Enter command eg.'47, 5D, H5' , 'P2' to move drawn card, 'D' to draw, or 'Q' to quit: ");
            String command = in.nextLine().toUpperCase();

            if (command.isEmpty()) {
                System.out.println("No command entered. Please enter a valid command.");
                continue;
            }

            switch (command.charAt(0)) {
                case 'Q':
                    if (command.equals("Q")) {
                        System.out.println("Quitting");
                        in.close();
                        return;
                    } else {
                        System.out.println("Invalid command. Use 'Q' to quit.");
                    }
                    break;

                case 'D':
                    if (command.equals("D")) {
                        if (drawnCard != null) {
                            discardPile.add(drawnCard);
                            drawnCard = null;
                        }
                        drawCardFromDrawPile();
                    } else if (command.matches("D\\d")) {
                        int toLane = Character.getNumericValue(command.charAt(1)) - 1;
                        moveCardFromSuitPileToLane(getSuitPileIndex('D'), toLane);
                    }else {
                        System.out.println("Invalid command. Use 'D' to draw a card or, e.g 'D2' to move a card to lane 2.");
                    }
                    break;

                case 'P':
                    if (command.length() == 1) {
                        System.out.println("Invalid command. Use 'P2' to move drawn card to lane or 'PD', 'PH', etc., to move to suit pile.");
                    } else if (command.matches("P\\d")) {
                        int toPile = Character.getNumericValue(command.charAt(1)) - 1;
                        moveDrawnCardToLane(toPile);
                    } else if (command.matches("P[DHSC]")) {
                        char suitChar = command.charAt(1);
                        moveDrawnCardToSuitPile(suitChar);
                    }else{
                        System.out.println("Invalid command. Use 'P2' to move drawn card to lane or 'PD', 'PH', etc., to move to suit pile.");
                    }
                    break;

                case 'H':
                case 'S':
                case 'C':

                    if (command.matches("[DHSC]\\d")) {
                        int toLane = Character.getNumericValue(command.charAt(1)) - 1;
                        char suitChar = command.charAt(0);
                        int suitPileIndex = getSuitPileIndex(suitChar);

                        if (suitPileIndex != -1) {
                            moveCardFromSuitPileToLane(suitPileIndex, toLane);
                        } else {
                            System.out.println("Invalid suit. Please use D, H, S, or C.");
                        }
                    } else {

                        System.out.println("Invalid command. Please use format like 'S2', 'H5'.");
                    }
                    break;

                default:
                    if (command.matches("\\d\\d")) {
                        int fromPile = Character.getNumericValue(command.charAt(0)) - 1;
                        int toPile = Character.getNumericValue(command.charAt(1)) - 1;
                        if (fromPile < 0 || fromPile >= NUMBER_OF_LANES || toPile < 0 || toPile >= NUMBER_OF_LANES) {
                            System.out.println("Invalid lane numbers. Please enter lanes between 1 and " + NUMBER_OF_LANES + ".");
                            continue;
                        }

                        if (fromPile == toPile) {
                            System.out.println("You cannot move a card to the same lane.");
                        } else {
                            moveCardFromLaneToLane(fromPile, toPile);
                        }
                    } else if (command.matches("\\d[DHSC]")) {
                        int fromLane = Character.getNumericValue(command.charAt(0)) - 1;
                        char suitChar = command.charAt(1);
                        int suitPileIndex = getSuitPileIndex(suitChar);
                        if (suitPileIndex != -1) {
                            moveCardFromLaneToSuitPile(fromLane, suitPileIndex);
                        } else {
                            System.out.println("Invalid suit. Please use D, H, S, or C.");
                        }
                    } else {
                        System.out.println("Invalid command. Please enter eg.'47, 5D, H5' , 'P2' to move drawn card, 'D' to draw, or 'Q' to quit.");
                    }
                    break;
            }
        }
    }

    /*
    This method returns the index of the suit pile based on the given suit character
    */

    public int getSuitPileIndex(char suitChar) {
        return switch (suitChar) {
            case 'D' -> 0;  //Diamonds
            case 'H' -> 1;  //Hearts
            case 'S' -> 2;  //Spades
            case 'C' -> 3;  //Clubs
            default -> -1;  //Invalid suit
        };
    }

    /*
    Determines if a card can be moved to a specific lane
    If the lane is empty, only a king can be moved to it
    If it is not empty , the card can only be moved if
    its numerical value is one less than the top card in the lane
    and its suit is of the opposite colour to the top cards suit
    */

    public boolean canMoveCard(Card c, List<Card> toLane) {
        if (toLane.isEmpty()) {
            System.out.println("Checking move to empty lane: " + (c.getNumericalValue() == 13));
            return c.getNumericalValue() == 13;

        } else {
            Card topCard = toLane.get(toLane.size() - 1);
            return c.getNumericalValue() == topCard.getNumericalValue() - 1 &&
                    c.getSuit().isOppositeColour(topCard.getSuit());
        }
    }

    /*
    Moves cards from one lane to another if the move is deemed valid
    Makes sure the lane indices are in the right range
    Finds the first face up card in the source lane and checks if it can be moved to the target lane
    If the move is valid, all cards from the first face up card down are moved to the target lane
    The top card of source lane the cards were moved from is turned over
    */

    public void moveCardFromLaneToLane(int fromLaneIndex, int toLaneIndex) {
        if (fromLaneIndex < 0 || toLaneIndex < 0 || fromLaneIndex >= NUMBER_OF_LANES || toLaneIndex >= NUMBER_OF_LANES) {
            System.out.println("Invalid numbers");
            return;
        }

        List<Card> fromLane = table.get(fromLaneIndex);
        List<Card> toLane = table.get(toLaneIndex);

        if (fromLane.isEmpty()) {
            System.out.println("No cards in this pile");
            return;
        }

        for (int startIdx = 0; startIdx < fromLane.size(); startIdx++) {
            Card cardToMove = fromLane.get(startIdx);

            if (cardToMove.isFaceUp()) {

                if (canMoveCard(cardToMove, toLane)) {
                    List<Card> cardsToMove = new ArrayList<>(fromLane.subList(startIdx, fromLane.size()));
                    toLane.addAll(cardsToMove);
                    fromLane.subList(startIdx, fromLane.size()).clear();
                    if (!fromLane.isEmpty()) {
                        Card nextCard = fromLane.get(fromLane.size() - 1);
                        if (!nextCard.isFaceUp()) {
                            nextCard.setFaceUp(true);
                        }
                    }
                    updateScore(FROM_LANE_TO_LANE_POINTS);

                    return;
                } else {
                    System.out.println("Invalid move for card: " + cardToMove);
                }
            }
        }

        System.out.println("No valid moves from this pile.");
    }


     /*
    Moves the drawn card to the specified suit pile if it is a legal move
    makes sure a card has been drawn before trying to move it
    */

    public void moveDrawnCardToSuitPile(char suitChar) {
        if (drawnCard == null) {
            System.out.println("No card has been drawn to move.");
            return;
        }

        int suitPileIndex = getSuitPileIndex(suitChar);
        if (suitPileIndex == -1) {
            System.out.println("Invalid suit. Please use D for Diamonds, H for Hearts, S for Spades, or C for Clubs.");
            return;
        }

        SuitPile suitPile = suitPiles.get(suitPileIndex);

        if (suitPile.canAdd(drawnCard)) {
            suitPile.addCard(drawnCard);
            drawnCard = null;

            updateScore(DRAWN_CARD_TO_SUIT_PILE_POINTS);

            if (!discardPile.isEmpty()) {
                drawnCard = discardPile.remove(discardPile.size() - 1);
                drawnCard.setFaceUp(true);
            }
        } else {
            System.out.println("Invalid move. Cannot add the card to the " + suitChar + " pile.");
        }
    }

    /*
    Method to move the draw pile to the specified lane if the move is allowed
    makes sure the lane indexes are valid
    checks if the move is legal
    */

    public void moveDrawnCardToLane(int toLaneIndex) {
        if (toLaneIndex < 0 || toLaneIndex >= NUMBER_OF_LANES) {
            System.out.println("Invalid pile number.");
            return;
        }

        if (drawnCard == null) {
            System.out.println("No card has been drawn to move.");
            return;
        }

        List<Card> toLane = table.get(toLaneIndex);

        if (canMoveCard(drawnCard, toLane)) {
            toLane.add(drawnCard);
            drawnCard = null;
            numberOfMoves++;

            if (!discardPile.isEmpty()) {
                drawnCard = discardPile.remove(discardPile.size() - 1);
                drawnCard.setFaceUp(true);
            }
        } else {
            System.out.println("Invalid move based on game rules.");
        }
    }

    /*
    Method to move the top card from a specified lane to a specified suit pile if the move is legal
    makes sure the user input is within bounds
    makes sure the lane has cards to move
    flips the next card in the lane to face up if the move happens and there is another card in the lane
    */

    public void moveCardFromLaneToSuitPile(int fromLaneIndex, int suitPileIndex) {
        if (fromLaneIndex < 0 || fromLaneIndex >= NUMBER_OF_LANES || suitPileIndex < 0 || suitPileIndex >= NUMBER_OF_PILES) {
            System.out.println("Invalid lane number");
            return;
        }

        List<Card> fromLane = table.get(fromLaneIndex);
        SuitPile suitPile = suitPiles.get(suitPileIndex);

        if (fromLane.isEmpty()) {
            System.out.println("No cards in this lane to move.");
            return;
        }

        Card cardToMove = fromLane.get(fromLane.size() - 1);

        if (suitPile.canAdd(cardToMove)) {
            suitPile.addCard(cardToMove);
            fromLane.remove(fromLane.size() - 1);

            if (!fromLane.isEmpty()) {
                Card nextCard = fromLane.get(fromLane.size() - 1);
                if (!nextCard.isFaceUp()) {
                    nextCard.setFaceUp(true);
                }
            }
            updateScore(FROM_LANE_TO_SUIT_PILE_POINTS);
        } else {
            System.out.println("Invalid move to suit pile.");
        }
    }

    /*
    This method moves a card from the suit pile back down to the lanes
    makes sure the user input is within bounds
    makes sure the pile has  cards to move
    */

    public void moveCardFromSuitPileToLane(int suitPileIndex, int toLaneIndex) {

        if (toLaneIndex < 0 || toLaneIndex >= NUMBER_OF_LANES || suitPileIndex < 0 || suitPileIndex >= NUMBER_OF_PILES) {
            System.out.println("Invalid lane number");
            return;
        }

        List<Card> toLane = table.get(toLaneIndex);
        SuitPile suitPile = suitPiles.get(suitPileIndex);

        if (suitPile.isEmpty()) {
            System.out.println("No cards in this pile to move.");
            return;
        }

        Card cardToMove = suitPile.getTopCard();

        if(canMoveCard(cardToMove, toLane)){
            suitPile.removeCard(cardToMove);
            toLane.add(cardToMove);
            numberOfMoves++;
        }else{
            System.out.println("Invalid move");
        }

    }

    /*
    Refills the draw pile using the cards from the discard pile
    If the discard pile is empty, it is reversed to keep the order the same
    and the cards are added back to the draw pile
    The discard pile is cleared after transferring the cards
     */

    public void refillDrawPileFromDiscardPile() {

        if (!discardPile.isEmpty()) {
            Collections.reverse(discardPile);
            drawPile.addAll(discardPile);

            discardPile.clear();
        } else {
            System.out.println("No cards in the discard pile to refill the draw pile.");
        }
    }

    /*
    Method that draws a card from the draw pile
    If the draw pile is empty, it attempts to refill it from the discard pile
    After the pile is refilled, a card is drawn from the top of the pile
    and its placed face up and removed from the draw pile
    */

    public void drawCardFromDrawPile() {
        if (drawPile.isEmpty()) {
            refillDrawPileFromDiscardPile();
        }

        if (!drawPile.isEmpty()) {
            if (drawnCard != null) {
                discardPile.add(drawnCard);
            }
            numberOfMoves++;
            drawnCard = drawPile.remove(drawPile.size() - 1);
            drawnCard.setFaceUp(true);
        } else {
            System.out.println("Draw pile is empty.");
        }
    }

    /*
    Checks if all the suit piles have 13 cards in them
    The game is over if they do
    */

    public boolean checkGameCompletion() {
        for (SuitPile suitPile : suitPiles) {
            if (suitPile.size() != 13) {
                return false;
            }
        }
        return true;
    }

    //Method to update the score after a move
    private void updateScore(int points) {
        numberOfMoves++;
        score += points;
    }

    //getters for the GameDisplay class and for testing
    public List<List<Card>> getTable() {
        return table;
    }

    public List<SuitPile> getSuitPiles() {
        return suitPiles;
    }

    public Card getDrawnCard() {
        return drawnCard;
    }

    public int getNumberOfMoves() {
        return numberOfMoves;
    }

    public int getScore() {
        return score;
    }

    public List<Card> getDrawPile() {
        return drawPile;
    }
}

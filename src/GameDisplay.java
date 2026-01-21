import java.util.List;

public class GameDisplay {

    private final GameLogic game;

    public GameDisplay(GameLogic game) {
        this.game = game;
    }

    //Displays the current game table (Suit Piles, Lanes and Draw Pile)
    public void displayTable() {
        System.out.println();
        displayScoreAndMoves();

        Card drawnCard = game.getDrawnCard();
        if (drawnCard != null) {
            System.out.println("P: " + drawnCard);
        } else {
            System.out.print("P: Empty\t");
        }

        List<SuitPile> suitPiles = game.getSuitPiles();
        System.out.println();
        System.out.print("D: " + suitPiles.get(0) + "\t");
        System.out.print("H: " + suitPiles.get(1) + "\t");
        System.out.print("S: " + suitPiles.get(2) + "\t");
        System.out.println("C: " + suitPiles.get(3));
        System.out.println();

        List<List<Card>> table = game.getTable();
        int maxLaneSize = table.stream().mapToInt(List::size).max().orElse(0);

        for (int i = 0; i < table.size(); i++) {
            System.out.print(" " + (i + 1) + "\t");
        }
        System.out.println();

        for (int i = 0; i < table.size(); i++) {
            System.out.print("--" + "\t");
        }
        System.out.println();

        for (int row = 0; row < maxLaneSize; row++) {
            for (List<Card> laneList : table) {
                if (row < laneList.size()) {
                    System.out.print(laneList.get(row) + "\t");
                } else {
                    System.out.print("\t");
                }
            }
            System.out.println();
        }
        System.out.println();
    }

    public void displayScoreAndMoves() {
        System.out.print("Score: " + game.getScore());
        System.out.println("  Moves: " + game.getNumberOfMoves());
    }
}

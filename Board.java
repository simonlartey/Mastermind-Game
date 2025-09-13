import java.util.ArrayList;
import java.util.Arrays;

import static java.awt.Color.getColor;

public class Board {
    public ArrayList<String> guesses;
    public ArrayList<String> hints;

    public Board() {
        createBoard();
    }

    // Method to initialize the board to be able to use the indexes?
    public void createBoard() {
        this.guesses = new ArrayList<>(Arrays.asList(" ", " ", " ", " "));
        this.hints = new ArrayList<>(Arrays.asList(" ", " ", " ", " "));
    }

    // Method to view the board. We pass correctColors, to help display the hints correctly (Simple logic)
    public void viewBoard(int correctColors) {// change to toString

        for (String guess : this.guesses) System.out.printf("[%s]", guess);

        System.out.print(" | ");

      // for (String hint : this.hints.subList(0, correctColors)) System.out.printf("[%s]", hint); // Initial way for displaying hints

        // There is no specific order for the hints. For now Whites gets added first and Red gets added last
        for (int i = 0; i < CodeMaker.CODE_LENGTH; i++) {// We run a for loop so it give out exactly 4 boxes.
            if (i < correctColors) {
                System.out.printf("[%s]", this.hints.get(i));
            } else {
                System.out.print("[ ]");  // Print empty boxes if hints are less than 4 boxes
            }
        }
    }

    // Method to update the board. We pass the guess the player made, the correct number of colors and positions given by the CodeMaker
    public void updateBoard(ArrayList<String> guess, int correctColors, int correctPositions) {
        for (int i = 0; i < CodeMaker.CODE_LENGTH; i++) {
            guesses.set(i, Colors.getColor(guess.get(i).substring(0, 1))); // Getting the first letter of the Color and passing it to the color class to get the actual color
        }
        this.hints.clear(); // Clearing the previous hints
        if (correctColors != 0) {
            for (int i = 0; i < correctColors; i++) {
                this.hints.addFirst(Colors.getColor("W"));// Passing W to Colors class to display the white color for the correct number of colors
            }
            // Only check for the positions, if the colors are correct.
            if (correctPositions != 0) {
                for (int i = 0; i < correctPositions; i++) {
                    this.hints.addFirst(Colors.getColor("R"));// Passing R to Colors class to display the red color for the correct position of colors
                }
            }
        }
    }

    @Override // We did not use toString, since we did not create a proper logic inside to handle hints.
    public String toString() {
        StringBuilder sb = new StringBuilder();

        // Construct the guesses row
        for (String guess : this.guesses) {
            sb.append(String.format("[%s]", guess));
        }
        sb.append(" | ");

        // Construct the hints row
        for (String hint : this.hints) {
            sb.append(String.format("[%s]", hint));
        }

        return sb.toString();
    }

}

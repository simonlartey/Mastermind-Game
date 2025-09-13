import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CodeMaker {
    public static final int CODE_LENGTH = 4;
    public static final int MAX_ATTEMPTS = 9;
    public int correctPositions, correctColors;
    public ArrayList<String> codeToGuess = new ArrayList<>();
    public Board board;

    public void setCodeToGuess(ArrayList<String> codeToGuess) {
        this.codeToGuess = codeToGuess;
    }

    public int getCorrectPositions() {
        return correctPositions;
    }

    public int getCorrectColors() {
        return correctColors;
    }

    public ArrayList<String> getCodeToGuess() {
        return codeToGuess;
    }

    public CodeMaker() {
        codeToGuess = new ArrayList<>(generateCode()); // Generate the code and assign it directly to the ArrayList
        board = new Board();
    }

    public List<String> generateCode() {
        List<String> shuffledColors = new ArrayList<>(Colors.COLORS); // Create a copy of the color list and shuffle it
        Collections.shuffle(shuffledColors);
        return shuffledColors.subList(0, CODE_LENGTH); // Pick the first CODE_LENGTH colors as the code
    }

    public void validateGuess(ArrayList<String> input) {
        correctPositions = 0;  // Check for correct positions and colors
        correctColors = 0;
        for (int i = 0; i < CodeMaker.CODE_LENGTH; i++) {
            if (input.contains(codeToGuess.get(i))) {
                //board.hints.add(Colors.getColor("W")); if you want to make it easy to guess
                correctColors++;
                if (codeToGuess.get(i).equals(input.get(i))) {
                    //board.hints.set(i,Colors.getColor("R")); if you want to make it easy to guess
                    correctPositions++;
                }
            }
        }
        board.updateBoard(input, correctColors, correctPositions);
    }
}
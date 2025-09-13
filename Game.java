/*
 * * How to run: 
 * 1. Compile all Java files with:
 *      javac -cp ".:lib/postgresql-42.7.7.jar" *.java
 * 2. Run the main class with:
 *      java -cp ".:lib/postgresql-42.7.7.jar" Main
 */
 



import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

public class Game {
    Scanner scanner = new Scanner(System.in);

    private int attempts, finalScore;
    private boolean running, exit, save, result;
    private Player player;
    private LocalDateTime startTime, endTime;
    private CodeMaker codeMaker;
    private ArrayList<String> input;

    public CodeMaker getCodeMaker() {
        return codeMaker;
    }

    public boolean isResult() {
        return result;
    }

    public boolean isRunning() {
        return running;
    }

    public boolean isSave() {
        return save;
    }

    // Constructor for a new game
    public Game() {
        this.player = new Player();
        this.attempts = 0;
        this.running = true;
        this.codeMaker = new CodeMaker();
        this.startTime = LocalDateTime.now();
        this.result = false;
        this.save = false;
        this.exit = false;
        Database.createDatabaseAndStartGame();
        Database.storeGameSession(this.codeMaker.codeToGuess, this.startTime);
    }

    // Constructor for a load game
    public Game(int attempts, LocalDateTime startTime, ArrayList<String> codeToGuess) {
        this.player = new Player();
        this.attempts = attempts;
        this.running = true;
        this.codeMaker = new CodeMaker();
        codeMaker.setCodeToGuess(codeToGuess);
        this.startTime = startTime;
        this.result = false;
        this.save = false;
        this.exit = false;
    }

    public void playTurn() {
        //System.out.println(codeMaker.codeToGuess); //HACKS!!!!
        System.out.print("\u001b[1m\tYour Guess: \u001b[0m");
        this.input = new ArrayList<>(Arrays.asList(scanner.nextLine().strip().split(" "))); // Read input from the user and reassign everytime it to an ArrayList


        //Pause menu
        if (this.input.getLast().isEmpty()) { // Check if input is empty
            View.pauseMenu();
            System.out.print("\nYour choice: ");
            int choice = scanner.nextInt(); // Read the user's choice once
            scanner.nextLine(); // Consume the Buffer space line
            this.running = pauseOptions(choice);
            return;
        }
        // If what the user entered is invalid or smaller than the required code length
        if (this.input.size() != CodeMaker.CODE_LENGTH) {
            System.out.println("Invalid input. Please enter exactly 4 letters WITH SPACES.");
            return;
        }

        // Check for duplicate letters in the guess
        Set<String> guessSet = new HashSet<>(this.input); // No need for Arrays.asList, input is already a List
        if (guessSet.size() < CodeMaker.CODE_LENGTH) {// if duplicates exits, length of guessSet will be lower than the required guess
            System.out.println("Invalid guess: duplicate letters are not allowed.");
            return;
        }

        //Place the guessed colors on the board
        this.codeMaker.board.updateBoard(this.input, codeMaker.getCorrectColors(), codeMaker.correctPositions);

        //Convert guess to full words
        for (int i = 0; i < CodeMaker.CODE_LENGTH; i++) {
            this.input.set(i, Colors.setInitial(this.input.get(i)));
        }


        //Validate the guess and display it
        this.codeMaker.validateGuess(this.input);
        System.out.printf("Attempt %d/%d: ", this.attempts + 1, CodeMaker.MAX_ATTEMPTS);
        this.codeMaker.board.viewBoard(codeMaker.getCorrectColors());
        //System.out.printf("\nCorrect positions: %d, Correct colors: %d%n", codeMaker.getCorrectPositions(), codeMaker.getCorrectColors());

        //Update number of attempts
        this.attempts++;

        //Save the current state of the game
        for (int i = 0; i < CodeMaker.CODE_LENGTH; i++) {
            Database.saveCurrentState(this.input.get(i), this.codeMaker.correctColors, this.codeMaker.correctPositions);
        }

        //Check player won or ran out of moves after the guess
        this.result(codeMaker.getCorrectPositions());
    }

    private void result(int correctPositions) {
        if (correctPositions == CodeMaker.CODE_LENGTH) {// if player guessed the correct colors with the correct positions.
            System.out.println("\nCongratulations! You've cracked the code!");
            this.endTime = LocalDateTime.now();  // End time
            Duration elapsedTime = Duration.between(this.startTime, this.endTime);
            this.finalScore = calculateScore(this.attempts, elapsedTime);
            System.out.println("Elapsed Time: " + formatElapsedTime(elapsedTime));
            this.result = true;
            this.running = false;
        } else if (this.attempts >= CodeMaker.MAX_ATTEMPTS) {// if player has finished all his attempts.
            System.out.println("\nGame over! You've used all your attempts. The correct code was: " + this.codeMaker.codeToGuess);
            this.endTime = LocalDateTime.now(); // End time
            Duration elapsedTime = Duration.between(this.startTime, this.endTime);
            System.out.println("Elapsed Time: " + formatElapsedTime(elapsedTime));
            this.result = false;
            this.running = false;
        }
    }


    public void manageGameSessionState() {
        if (!this.isSave() && !this.exit) {// Finished game
            player.addPlayer();
            Database.clearTable("game_states");
            Database.updateGameSession(player.getUsername(),player.getEmail() , this.isResult(), this.getCodeMaker().getCodeToGuess(), this.attempts, this.finalScore, this.startTime, this.endTime);
            Database.clearTable("game_states");
            System.out.println("Your stats has been saved.");
            System.out.println("Press [Enter] to continue");
            scanner.nextLine();
        } else if (this.exit) {// Exit request
            Database.deleteLastSession();
            System.out.println("Your progress has not been saved.");
            System.out.println("Press [Enter] to continue");
            scanner.nextLine();
        } else { //  Save request
            System.out.println("Your progress has been saved.");
            System.out.println("Press [Enter] to continue");
            scanner.nextLine();//clear the buffer
        }
    }


    //  To check if the player want to resume the game or save the game or exit the game.
    private boolean pauseOptions(int choice) {

        switch (choice) {

            case 1 :// Resume

                System.out.printf("Attempt %d/%d: ", this.attempts, CodeMaker.MAX_ATTEMPTS);
                codeMaker.board.viewBoard(codeMaker.getCorrectColors());
                return true; // isRunning will be true

            case 2 :// Save and Leave

                this.save = true;
                return false; // Exits the game as isRunning will be false

            case 3 :// How to play?

                View.howToPlay();
                System.out.println("\nPress [Enter] to exit.");

                scanner.nextLine();
                System.out.printf("Attempt %d/%d: ", this.attempts, CodeMaker.MAX_ATTEMPTS);

                codeMaker.board.viewBoard(codeMaker.getCorrectColors());
                return true;

            case 4 :// Exit

                this.exit = true;
                return false;

            default :

                System.out.println("Invalid choice. Returning to the game...");
                return true;
        }
    }
    // Method to calculate the score
    private int calculateScore(int attempts, Duration elapsedTime) {
        return this.finalScore = 1000 -(int) elapsedTime.getSeconds();
    }

    //  To display elapsed time in a better way
    private String formatElapsedTime(Duration elapsedTime) {
        long hours = elapsedTime.toHours();
        long minutes = (elapsedTime.toMinutes() % 60);
        long seconds = (elapsedTime.getSeconds() % 60);
        return String.format("%d hr %d min %d sec", hours, minutes, seconds); // Format as hr min sec
    }
}
public class View {

    public static void startMenu() {
        System.out.println("""
                
                
                                ┳┳┓        ┳┳┓•   ┓
                                ┃┃┃┏┓┏╋┏┓┏┓┃┃┃┓┏┓┏┫
                                ┛ ┗┗┻┛┗┗ ┛ ┛ ┗┗┛┗┗┻
                
                                1. Start Game
                                2. View Leaderboard
                                3. How to play?
                                4. Reset all data!
                                5. Exit Game
                """);
    }

    public static void pauseMenu() {
        System.out.println("""
                
                
                
                            ┏┓┏┓┳┳┏┓┏┓  ┳┳┓┏┓┳┓┳┳
                            ┃┃┣┫┃┃┗┓┣   ┃┃┃┣ ┃┃┃┃
                            ┣┛┛┗┗┛┗┛┗┛  ┛ ┗┗┛┛┗┗┛

                
                                1. Resume
                                2. Save & Leave
                                3. How to play
                                4. Leave
                """);
    }

    public static int startGame() {
        java.util.Scanner scanner = new java.util.Scanner(System.in);
        if (Database.doesLoadExist()) {
            System.out.println("""
                    
                    
                        \u001b[1mA previous saved game exists!\u001b[0m
                        \u001b[1mDo you want to load from it?\u001b[0m
                    
                                1. New Game
                                2. Load Game
                    """);
            System.out.print("\nYour choice: ");
            while (!scanner.hasNextInt()) { // Validate input is an integer
                System.out.print("Invalid input. Please enter 1 or 2: ");
                scanner.next(); // Clear invalid input
            }
            return scanner.nextInt(); // Return user's choice as an integer
        } else {
            howToPlay();
//            System.out.println("Press [Enter] to start a game now.");
//            scanner.nextLine(); // Wait for Enter key
            return 1; // Default to starting a new game
        }

    }

    public static void howToPlay() {
        System.out.printf("""
                        
                        
                        
                                       ┓┏       ┏┳┓    ┏┓┓    ┏┓
                                       ┣┫┏┓┓┏┏   ┃ ┏┓  ┃┃┃┏┓┓┏┏┛
                                       ┛┗┗┛┗┻┛   ┻ ┗┛  ┣┛┗┗┻┗┫•
                                                             ┛
                        
                        Try to guess the code before you run out of moves!
                        
                        %s - Correct color, Correct position
                        %s - Correct color, Wrong position
                        
                        Enter your guesses using first letter of the color
                        (e.g., R G B Y for %s Red, %s Green, %s Blue, %s Yellow)
                        """,
                Colors.getColor("r"),
                Colors.getColor("w"),
                Colors.getColor("r"), Colors.getColor("g"), Colors.getColor("b"), Colors.getColor("y"));

        int breaker = 0;
        System.out.println("\n\t\t\t\t\u001b[1m Available Colors:\u001b[0m\n"); // Bold Text
        for (int i = 0; i < Colors.COLORS.size(); i++) {
            System.out.printf("\t\t%s - %s %-8s\t", Colors.COLORS.get(i).charAt(0),Colors.getColor(String.valueOf(Colors.COLORS.get(i).charAt(0))), Colors.COLORS.get(i));
            breaker++;
            if (breaker % 2 == 0){
                System.out.println();
            }
        }

        System.out.println("\n\t\t\t\t\t\t\t\t\t\t\t[Enter] to Pause\n\n"); //scanner.nextLine();
    }

}

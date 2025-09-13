import java.util.Arrays;
import java.util.List;

public class Colors {
    public static final List<String> COLORS = Arrays.asList("RED", "GREEN", "BLUE", "YELLOW", "ORANGE", "PURPLE");
    private static final String RED = "\u001b[31m◉\u001b[0m";
    private static final String BLUE = "\u001b[34m◉\u001b[0m";
    private static final String YELLOW = "\u001b[33m◉\u001b[0m";
    private static final String GREEN = "\u001b[32m◉\u001b[0m";
    private static final String ORANGE = "\u001b[38;2;255;165;0m◉\u001b[0m";
    private static final String PURPLE = "\u001b[35m◉\u001b[0m";
    private static final String WHITE = "\u001b[37m◉\u001b[0m";

    // Method to get the actual color
    public static String getColor(String c) {
        return switch (c) {
            case "R", "r", "RED" -> RED;
            case "B", "b", "BLUE" -> BLUE;
            case "Y", "y", "YELLOW" -> YELLOW;
            case "G", "g", "GREEN" -> GREEN;
            case "O", "o", "ORANGE" -> ORANGE;
            case "P", "p", "PURPLE" -> PURPLE;
            case "W", "w", "WHITE" -> WHITE;
            default -> "Color not found";
        };
    }

    // Method to convert single letter to full words
    public static String setInitial(String c) {
        return switch (c) {
            case "R", "r" -> "RED";
            case "B", "b" -> "BLUE";
            case "Y", "y" -> "YELLOW";
            case "G", "g" -> "GREEN";
            case "O", "o" -> "ORANGE";
            case "P", "p" -> "PURPLE";
            case "W", "w" -> "WHITE";
            default -> "Color not found";
        };
    }

}
package chess.main;

import chess.controller.GameController;
import chess.controller.GUIController;
import chess.persistence.FilePersistence;
import chess.persistence.IPersistence;
import chess.player.HumanPlayer;
import chess.player.IPlayer;
import chess.view.CUIDisplay;
import chess.view.GUIDisplay;

import javax.swing.SwingUtilities;
import java.util.Scanner;

/**
 * Entry point for the Chess application.
 * Launches the Swing GUI by default.
 * Run with '--cui' as an argument to launch the CUI fallback mode.
 */
public class ChessMain {

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("--cui")) {
            runCUI();
        } else {
            // Start the new Swing GUI
            SwingUtilities.invokeLater(() -> {
                GUIDisplay view = new GUIDisplay();
                new GUIController(view);
                view.setVisible(true);
            });
        }
    }

    private static void runCUI() {
        Scanner      scanner     = new Scanner(System.in);
        CUIDisplay   display     = new CUIDisplay();
        IPersistence persistence = new FilePersistence();

        display.printWelcome();

        System.out.print("  Enter name for White player: ");
        String name1 = scanner.nextLine().trim();
        if (name1.isEmpty()) name1 = "White";

        System.out.print("  Enter name for Black player: ");
        String name2 = scanner.nextLine().trim();
        if (name2.isEmpty()) name2 = "Black";

        IPlayer[] players = {
            new HumanPlayer(name1, chess.model.Color.WHITE, scanner),
            new HumanPlayer(name2, chess.model.Color.BLACK, scanner)
        };

        GameController controller = new GameController(players, persistence, display, scanner);
        controller.startGame();

        System.out.println("  Thanks for playing! Goodbye.");
        scanner.close();
    }
}

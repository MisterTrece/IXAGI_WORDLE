package eus.ehu.adsi.wordle;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

public class WordleApp {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Dictionary dictionary = new Dictionary();
            openWelcome(dictionary);
        });
    }

    private static void openWelcome(Dictionary dictionary) {
        WelcomeFrame welcome = new WelcomeFrame(
                () -> openRegister(dictionary),
                () -> openLogin(dictionary)
        );
        welcome.setVisible(true);
    }

    private static void openRegister(Dictionary dictionary) {
        RegisterFrame register = new RegisterFrame(
                () -> openWelcome(dictionary),
                () -> openMainMenu(dictionary)
        );
        register.setVisible(true);
    }

    private static void openLogin(Dictionary dictionary) {
        LoginFrame login = new LoginFrame(
                () -> openWelcome(dictionary),
                () -> openMainMenu(dictionary),
                () -> JOptionPane.showMessageDialog(
                        null,
                        "Pasahitza berreskuratzeko pantaila geroago gehituko da.",
                        "Wordle",
                        JOptionPane.INFORMATION_MESSAGE
                )
        );
        login.setVisible(true);
    }

    private static void openMainMenu(Dictionary dictionary) {
        MainMenuFrame menu = new MainMenuFrame(
                () -> launchMode(dictionary, 1), // EGUNEKO HITZA
                () -> launchMode(dictionary, 2), // LASTERKETA MODUA
                () -> launchMode(dictionary, 3), // PRAKTIKA MODUA
                () -> JOptionPane.showMessageDialog(
                        null,
                        "Erronkak ikusi pantaila geroago gehituko da.",
                        "Wordle",
                        JOptionPane.INFORMATION_MESSAGE
                ),
                () -> JOptionPane.showMessageDialog(
                        null,
                        "Erronka sortu pantaila geroago gehituko da.",
                        "Wordle",
                        JOptionPane.INFORMATION_MESSAGE
                ),
                () -> JOptionPane.showMessageDialog(
                        null,
                        "Estatistika globalak pantaila geroago gehituko da.",
                        "Wordle",
                        JOptionPane.INFORMATION_MESSAGE
                ),
                () -> JOptionPane.showMessageDialog(
                        null,
                        "Perfila pantaila geroago gehituko da.",
                        "Wordle",
                        JOptionPane.INFORMATION_MESSAGE
                )
        );
        menu.setVisible(true);
    }

    private static void launchMode(Dictionary dictionary, int idModua) {
        JokuModu modua = Sistema.getInstance().lortuJokuModua(idModua);
        Game game = createGameForMode(dictionary, modua);
        WordleFrame frame = new WordleFrame(game, modua, () -> openMainMenu(dictionary));
        frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        frame.setVisible(true);
    }

    private static Game createGameForMode(Dictionary dictionary, JokuModu modua) {
        int maxAttempts = (modua != null && modua.getSaiakera() > 0)
                ? modua.getSaiakera()
                : Game.MAX_ATTEMPTS;
        		
        return new Game(dictionary, maxAttempts, modua.getIdModua());
    }
}
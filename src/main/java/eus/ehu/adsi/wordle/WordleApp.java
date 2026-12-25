package eus.ehu.adsi.wordle;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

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
        Runnable launchGame = () -> {
            Game game = new Game(dictionary);
            WordleFrame frame = new WordleFrame(game);
            frame.setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
            frame.setVisible(true);
        };

        MainMenuFrame menu = new MainMenuFrame(
                launchGame, // EGUNEKO HITZA
                launchGame, // MODU 2
                launchGame, // MODU 3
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
}

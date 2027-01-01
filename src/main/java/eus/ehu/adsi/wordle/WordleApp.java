package eus.ehu.adsi.wordle;

import java.util.HashMap;
import java.util.Map;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

public class WordleApp {
	
    // Partida bakoitzaren egoera gordetzen da.
    private static final Map<Integer, PartidaEgoera> partidak = new HashMap<>();
    // Eguneko hitzaren partida gordetzen du.
    private static Game egunekoPartida = null;

    // Lasterketa modua amaitu den gordetzen du.
    private static boolean lasterketaAmaituta = false;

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
                () -> openChallengesView(dictionary),   // ERRONKAK IKUSI
                () -> openCreateChallenge(dictionary),  // ERRONKA SORTU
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
    
    /*Aukeratutako joko modua irekitzen du. Aurretik hasitako partida badago, haren egoera berreskuratzen du.*/
    private static void launchMode(Dictionary dictionary, int idModua) {

    	// Lasterketa moduan berriro jokatzea eragozten du.
    	if (idModua == 2) {

    	    String emaila = Sistema.getInstance().getUnekoEmaila();
    	    if (emaila == null || emaila.isBlank()) {
    	        JOptionPane.showMessageDialog(null, "Erabiltzailea identifikatu behar da.", "Wordle", JOptionPane.WARNING_MESSAGE);
    	        return;
    	    }

    	    PartidaEgoera aurrekoEgoera = partidak.get(2);

    	    // Memorian edo datu-basean partida amaituta dagoen egiaztatzen du.
    	    if (lasterketaAmaituta || (aurrekoEgoera != null && aurrekoEgoera.amaitutaDago()) || Sistema.getInstance().lasterketaJokatutaDago(emaila)) {
    	        lasterketaAmaituta = true;
    	        JOptionPane.showMessageDialog(null, "Lasterketa moduan dagoeneko jokatu duzu.", "Wordle", JOptionPane.INFORMATION_MESSAGE);
    	        return;
    	    }
    	}

        JokuModu modua = Sistema.getInstance().lortuJokuModua(idModua);

        if (idModua == 1) {

            // Eguneko partida lehen aldiz sortzen du.
            if (egunekoPartida == null) {
                egunekoPartida = createGameForMode(dictionary, modua);
            }

            // Aurreko partida berreskuratzen du.
            WordleFrame frame = new WordleFrame(egunekoPartida, modua, () -> openMainMenu(dictionary));

            frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
            frame.setVisible(true);
            return;
        }

        PartidaEgoera egoera = partidak.get(idModua);

        if (egoera == null) {
            Game partida = createGameForMode(dictionary, modua);

            egoera = new PartidaEgoera(partida, Math.round(modua.getDenbora()));

            partidak.put(idModua, egoera);
        }

        PartidaEgoera egoeraFinala = egoera;

        WordleFrame frame = new WordleFrame(egoeraFinala.getPartida(), modua, egoeraFinala, null, () -> {
                    if (idModua == 2 && egoeraFinala.amaitutaDago()) {
                        lasterketaAmaituta = true;
                    }

                    openMainMenu(dictionary);
                }
        );

        frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        frame.setVisible(true);
    }


    /* Aukeratutako joko moduaren arabera Game objektua sortzen du.*/
    private static Game createGameForMode(Dictionary dictionary, JokuModu modua) {

        int saiakeraKop = modua.getSaiakera() > 0
                ? modua.getSaiakera()
                : Game.MAX_ATTEMPTS;

        return new Game(dictionary, saiakeraKop, modua.getIdModua());
    }

    private static void openCreateChallenge(Dictionary dictionary) {
        ErronkaSortuFrame frame = new ErronkaSortuFrame(() -> openMainMenu(dictionary));
        frame.setVisible(true);
    }

    private static void openChallengesView(Dictionary dictionary) {
        ErronkakIkusiFrame frame = new ErronkakIkusiFrame(
                () -> openMainMenu(dictionary),
                erronka -> launchChallenge(dictionary, erronka)
        );
        frame.setVisible(true);
    }

    private static void launchChallenge(Dictionary dictionary, ErronkaInfo erronka) {
        Game challengeGame = new Game(erronka.getHitza(), erronka.getSaiakeraKopurua());
        WordleFrame frame = new WordleFrame(challengeGame, erronka, () -> openChallengesView(dictionary));
        frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        frame.setVisible(true);
    }
}
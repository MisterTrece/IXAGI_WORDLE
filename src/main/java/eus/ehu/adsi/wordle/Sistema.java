package eus.ehu.adsi.wordle;

import java.util.Date;

public class Sistema {

    private static Sistema instance;

    private Sistema() {
        // TODO: inicializar ErabiltzaileKud, JokuModuKud, PartidaKud, ErronkaKud
    }

    public static Sistema getInstance() {
        if (instance == null) {
            instance = new Sistema();
        }
        return instance;
    }

    // --- Jolas moduak / Partida ---

    public String aukeratuModua(int idModua) {
        // Diagrama: JSON1
        return "{}";
    }

    public void gordeDatuak(String json3, String email, int idModua, Date data) {
        // TODO: delegar en PartidaKud
    }

    // --- Erronkak ---

    public void erronkaSortu(
            String emailSortzaile,
            String emailHartzaile,
            String hitza,
            int saiakeraKop,
            Date epemuga
    ) {
        // TODO: delegar en ErronkaKud
    }

    public void erronkaOnartu(int idErronka) {
        // TODO: delegar en ErronkaKud
    }

    public Object[] zainDaudenErronkakKontsultatu(String emailHartzaile, Date unekoDataOrdua) {
        // Diagrama: Erronkalnfo[] (cambia Object[] por ErronkaInfo[] cuando crees la clase)
        return new Object[0];
    }

    public Object[] zainDaudenErronkakLortu(String emailHartzaile, Date unekoDataOrdua) {
        // Diagrama: Erronkalnfo[]
        return new Object[0];
    }

    // --- Erabiltzaileak ---

    public void erabiltzaileSortu(
            String emaila,
            String izena,
            String abizena,
            Date kontuarenSorrera,
            boolean admin,
            String pasahitza,
            String galdera,
            String erantzuna
    ) {
        // TODO: delegar en ErabiltzaileKud
    }

    public void identifikatu(String emaila, String pasahitza) {
        // TODO: delegar en ErabiltzaileKud
    }

    public void berreskuratuPasahitza(String emaila, String erantzuna) {
        // TODO: delegar en ErabiltzaileKud
    }

    public void desgaituErabiltzaile(String emaila) {
        // TODO: delegar en ErabiltzaileKud
    }

    public void aldatuPasahitza(String emaila, String pasahitzaOld, String pasahitzaNew) {
        // TODO: delegar en ErabiltzaileKud
    }

    public String erabiltzaileDatuak(String emaila) {
        // Diagrama: JSON6
        return "{}";
    }

    // --- Estatistikak ---

    public String EHDatuakLortu(String email, int idModua) {
        // Diagrama: JSON4
        return "{}";
    }

    public String estatistikakLortu(String email, int idModua) {
        // Diagrama: JSON4
        return "{}";
    }

    public String estatistikaGlobalakLortu(int idModua) {
        // Diagrama: JSON5
        return "{}";
    }
}
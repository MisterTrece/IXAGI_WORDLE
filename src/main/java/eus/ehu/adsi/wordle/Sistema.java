package eus.ehu.adsi.wordle;

import java.util.Date;

public class Sistema {

    private static Sistema instance;

    private final ErabiltzaileKud erabiltzaileKud;
    private final JokuModuKud jokuModuKud;
    private final PartidaKud partidaKud;
    private final ErronkaKud erronkaKud;

    private Sistema() {
        this.erabiltzaileKud = new ErabiltzaileKud();
        this.jokuModuKud = new JokuModuKud();
        this.partidaKud = new PartidaKud();
        this.erronkaKud = ErronkaKud.getNireErronkaKud();
    }

    public static Sistema getInstance() {
        if (instance == null) {
            instance = new Sistema();
        }
        return instance;
    }

    // --- Jolas moduak / Partida ---

    public JokuModu lortuJokuModua(int idModua) {
        return jokuModuKud.lortuJokuModua(idModua);
    }

    public String aukeratuModua(int idModua) {
        return jokuModuKud.aukeratuModua(idModua);
    }

    public void gordeDatuak(String json3, String email, int idModua, Date data) {
        partidaKud.gordeDatuak(json3, email, idModua, data);
    }

    // --- Erronkak ---

    public void erronkaSortu(
            String emailSortzaile,
            String emailHartzaile,
            String hitza,
            int saiakeraKop,
            Date epemuga
    ) {
        erronkaKud.erronkaSortu(emailSortzaile, emailHartzaile, hitza, saiakeraKop, epemuga);
    }

    public void erronkaOnartu(int idErronka) {
        erronkaKud.erronkaOnartu(idErronka);
    }

    public ErronkaInfo[] zainDaudenErronkakKontsultatu(String emailHartzaile, Date unekoDataOrdua) {
        return new ErronkaInfo[0];
    }

    public ErronkaInfo[] zainDaudenErronkakLortu(String emailHartzaile, Date unekoDataOrdua) {
        return new ErronkaInfo[0];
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
        erabiltzaileKud.erabiltzaileSortu(
                emaila, izena, abizena, kontuarenSorrera, admin, pasahitza, galdera, erantzuna
        );
    }

    public void identifikatu(String emaila, String pasahitza) {
        erabiltzaileKud.konprobatuPasahitza(emaila, pasahitza);
    }

    public void berreskuratuPasahitza(String emaila, String erantzuna) {
        erabiltzaileKud.lortuPasahitza(emaila, erantzuna);
    }

    public void desgaituErabiltzaile(String emaila) {
        erabiltzaileKud.desgaituErabiltzaile(emaila);
    }

    public void aldatuPasahitza(String emaila, String pasahitzaOld, String pasahitzaNew) {
        erabiltzaileKud.aldatuPasahitza(emaila, pasahitzaNew);
    }

    public String erabiltzaileDatuak(String emaila) {
        String datuak = erabiltzaileKud.lortuDatuak(emaila);
        return datuak != null ? datuak : "{}";
    }

    // --- Estatistikak ---

    public String EHDatuakLortu(String email, int idModua) {
        String datuak = partidaKud.EHDatuakLortu(email, idModua);
        return datuak != null ? datuak : "{}";
    }

    public String estatistikakLortu(String email, int idModua) {
        String datuak = erabiltzaileKud.estatistikakLortu(email, idModua);
        return datuak != null ? datuak : "{}";
    }

    public String estatistikaGlobalakLortu(int idModua) {
        String datuak = erabiltzaileKud.estatistikaGlobalJokalariakLortu(idModua);
        return datuak != null ? datuak : "{}";
    }
}
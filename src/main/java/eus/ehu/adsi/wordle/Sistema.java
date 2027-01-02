package eus.ehu.adsi.wordle;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Sistema {

    private static Sistema instance;

    private final ErabiltzaileKud erabiltzaileKud;
    private final JokuModuKud jokuModuKud;
    private final PartidaKud partidaKud;
    private final ErronkaKud erronkaKud;

    private String unekoEmaila;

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

    public String getUnekoEmaila() {
        return unekoEmaila;
    }

    public void setUnekoEmaila(String unekoEmaila) {
        this.unekoEmaila = unekoEmaila != null ? unekoEmaila.trim() : null;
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

    public void erronkaSortu(
            String emailSortzaile,
            List<String> hartzaileak,
            String hitza,
            Integer saiakeraKop,
            Date epemuga
    ) {
        erronkaKud.erronkaSortu(emailSortzaile, hartzaileak, hitza, saiakeraKop, epemuga);
    }

    public ErronkaInfo erronkaOnartu(int idErronka) {
        return erronkaKud.erronkaOnartu(idErronka);
    }

    public void erronkaErrefusatu(int idErronka) {
        erronkaKud.erronkaErrefusatu(idErronka);
    }

    public ErronkaInfo[] zainDaudenErronkakKontsultatu(String emailHartzaile, Date unekoDataOrdua) {
        return zainDaudenErronkakLortu(emailHartzaile, unekoDataOrdua);
    }

    public ErronkaInfo[] zainDaudenErronkakLortu(String emailHartzaile, Date unekoDataOrdua) {
        ArrayList<ErronkaInfo> zerrenda = erronkaKud.zainDaudenErronkakLortu(emailHartzaile, unekoDataOrdua);
        return zerrenda.toArray(new ErronkaInfo[0]);
    }

    public void amaituErronkaPartida(int idErronka, boolean irabazi, int egindakoSaiakerak) {
        erronkaKud.gordeEmaitza(idErronka, irabazi, egindakoSaiakerak);
    }

    public ArrayList<ErronkaInfo> lortuErabiltzailearenErronkak(String email) {
        return erronkaKud.lortuErabiltzailearenErronkak(email);
    }

    public String erronkaEmaitzaLortu(String email, int idErronka) {
        return erronkaKud.emaitzaLortu(email, idErronka);
    }

    // --- Erabiltzaileak ---

    public int erabiltzaileSortu(
            String emaila,
            String izena,
            String abizena,
            Date kontuarenSorrera,
            boolean admin,
            String pasahitza,
            String galdera,
            String erantzuna
    ) {
    	// konprobatu ez dagoela daturik hutsik
        if (emaila.isBlank() || izena.isBlank() ||
            pasahitza.isBlank() || galdera.isBlank() ||
            erantzuna.isBlank()) {
            return 1; // 1 = datu hutsak
        }
        // konprobatu emaila existitzen den jada
    	if (erabiltzaileKud.konprobatuErabiltzaile(emaila)) {
            return 2; // 2 = emaila existitzen da
        }
    	
    	// Izenatik atera Izena eta Abizena
    	izena = izena.trim();
    	if (izena.contains(" ")) {
    	    int pos = izena.indexOf(" ");
    	    abizena = izena.substring(pos + 1).trim();
    	    izena = izena.substring(0, pos);
    	}
    	
    	// sortu erabiltzailea
    	
    	erabiltzaileKud.erabiltzaileSortu(
                emaila, izena, abizena, kontuarenSorrera,
                admin, pasahitza, galdera, erantzuna
        );
    	return 0; // 0 = errorerik gabe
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
    
    /*Erabiltzaileak Lasterketa moduan jokatu duen egiaztatzen du.*/
    public boolean lasterketaJokatutaDago(String email) {
        return partidaKud.lasterketaJokatutaDago(email);
    }
}
package eus.ehu.adsi.wordle;

import java.util.Date;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PartidaKud {

    /**
     * Partidaren emaitza datu-basean gordetzen du,
     * dagokion joko-moduaren arabera.
     */
    public void gordeDatuak(String json3, String email, int idModua, Date data) {

        switch (idModua) {

            case 1:
                // TODO: Eguneko Hitza moduaren emaitzak gorde.
                break;

            case 2:
                // Lasterketa moduaren emaitzak gorde.
                lasterketaGorde(json3, email, data);
                break;

            case 3:
                // TODO: Praktika moduaren emaitzak gorde.
                break;

            default:
                throw new IllegalArgumentException("Joko modu ezezaguna: " + idModua);
        }
    }
    
    /*Erabiltzaileak Lasterketa moduan dagoeneko jokatu duen egiaztatzen du.*/
    public boolean lasterketaJokatutaDago(String email) {
        String sql = """
            SELECT 1 FROM JokatuInfo WHERE Emaila = ? AND idModu = 2 AND DataEguna = CURDATE()
            """;

        return DBKS.getInstance().exists(sql, email);
    }

    /*Lasterketa partidaren emaitza JokatuInfo taulan gordetzen du.*/
    private void lasterketaGorde(String json3, String email, Date data) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Erabiltzailearen emaila beharrezkoa da.");
        }

        boolean irabazi = jsonBooleanLortu(json3, "irabazi");
        int saiakerak = jsonZenbakiaLortu(json3, "egindakoSaiakeraKopuru");
        int asmatutakoak = jsonZenbakiaLortu(json3, "asmatutakoHitzKopuru");
        int denbora = jsonZenbakiaLortu(json3, "denboraSeg");
        String sql = """
                INSERT INTO JokatuInfo (idModu, Emaila, Data, Irabazi, EgindakoSaiakeraKopuru, AsmatutakoHitzKopuru, DenboraSeg) 
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        DBKS.getInstance().execSQL(sql, 2, email, data, irabazi, saiakerak, asmatutakoak,denbora);
    }

    /*JSON kate batetik boolean motako balioa ateratzen du.*/
    private boolean jsonBooleanLortu(String json, String gakoa) {

        String patroia = "\"" + gakoa + "\"\\s*:\\s*(true|false)";
        Matcher matcher = Pattern.compile(patroia).matcher(json);

        if (!matcher.find()) {
            throw new IllegalArgumentException("JSON3 dokumentuan ez dago " + gakoa + " eremua.");
        }

        return Boolean.parseBoolean(matcher.group(1));
    }

    /*JSON kate batetik zenbakizko balioa ateratzen du.*/
    private int jsonZenbakiaLortu(String json, String gakoa) {

        String patroia = "\"" + gakoa + "\"\\s*:\\s*(\\d+)";
        Matcher matcher = Pattern.compile(patroia).matcher(json);

        if (!matcher.find()) {
            throw new IllegalArgumentException("JSON3 dokumentuan ez dago " + gakoa + " eremua.");
        }

        return Integer.parseInt(matcher.group(1));
    }

    /*Partida bat jokatzeko beharrezko eragiketak egiten ditu.*/
    public String jolastu() {
        // TODO: Partida hasteko logika inplementatu.
        return null;
    }

    /**
     * Erabiltzaile batek dagokion joko-moduan jokatutako azken data lortzen du.
     */
    public Date getData(int idModua) {
        // TODO: Datu-basean azken partidaren data kontsultatu.
        return null;
    }

    /**
     * Eguneko Hitza moduaren datuak lortzen ditu.
     */
    public String EHDatuakLortu(String email, int idModua) {
        // TODO: Eguneko Hitza moduaren datuak berreskuratu.
        return null;
    }
    
}
package eus.ehu.adsi.wordle;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ErronkaKud {
    private static ErronkaKud nireErronkaKud;
    private List<ErronkaInfo> zerrenda;

    private ErronkaKud() {
        zerrenda = new ArrayList<ErronkaInfo>();
    }

    public static ErronkaKud getNireErronkaKud() {
        if (nireErronkaKud == null) nireErronkaKud = new ErronkaKud();
        return nireErronkaKud;
    }

    public void erronkaSortu(
            String emailSortzaile,
            String emailHartzaile,
            String hitza,
            int saiakeraKop,
            Date epemuga
    ) {
        List<String> hartzaileak = (emailHartzaile == null || emailHartzaile.trim().isEmpty())
                ? List.of()
                : List.of(emailHartzaile.trim());
        erronkaSortu(emailSortzaile, hartzaileak, hitza, saiakeraKop, epemuga);
    }

    public void erronkaSortu(
            String emailSortzaile,
            List<String> hartzaileak,
            String hitza,
            Integer saiakeraKop,
            Date epemuga
    ) {
        List<String> falta = new ArrayList<>();
        if (hitza == null || hitza.trim().isEmpty()) {
            falta.add("asmatu beharreko hitza");
        }
        if (saiakeraKop == null || saiakeraKop <= 0) {
            falta.add("saiakera kopurua");
        }
        if (epemuga == null) {
            falta.add("epemuga");
        }
        if (hartzaileak == null || hartzaileak.isEmpty()) {
            falta.add("erronkaren hartzailea(k)");
        }

        if (!falta.isEmpty()) {
            if (falta.size() == 4) {
                throw new IllegalArgumentException("Erronkaren datu guztiak adieraztea falta da.");
            }
            throw new IllegalArgumentException("Falta diren datuak: " + String.join(", ", falta) + ".");
        }

        String normalizedHitza = hitza.trim().toUpperCase(Locale.ROOT);
        if (!normalizedHitza.matches("[A-ZÑ]+")) {
            throw new IllegalArgumentException("Ezin dira karaktere bereziak edota zenbakiak sartu hitzean.");
        }

        if (!epemuga.after(new Date())) {
            throw new IllegalArgumentException("Epemuga hori ezin da jarri pasata dagoelako.");
        }

        // Validar TODOS los destinatarios antes de insertar ninguno (Prueba 4.1i)
        DBKS db = DBKS.getInstance();
        List<String> emailZuzenak = new ArrayList<>();
        List<String> okerrak = new ArrayList<>();

        for (String h : hartzaileak) {
            String garbia = h == null ? "" : h.trim();
            String aurkitutakoEmaila = db.queryString(
                    "SELECT Emaila FROM Erabiltzaile WHERE (LOWER(Emaila) = LOWER(?) OR LOWER(Izena) = LOWER(?)) AND Aktibo = 1",
                    garbia, garbia
            );
            if (aurkitutakoEmaila == null || aurkitutakoEmaila.equalsIgnoreCase(emailSortzaile)) {
                okerrak.add(garbia);
            } else {
                emailZuzenak.add(aurkitutakoEmaila);
            }
        }

        if (!okerrak.isEmpty()) {
            throw new IllegalArgumentException(
                    "Sartutako hartzailea(k) okerrak dira: " + String.join(", ", okerrak)
            );
        }

        // Insertar en DBKS y actualizar caché local
        for (String emailH : emailZuzenak) {
            int id = db.execInsertAndGetId(
                    "INSERT INTO ErronkaInfo (SortuEmaila, HartzaileEmaila, data, Hitza, Onartu, SaiakeraKopurua, Egoera) VALUES (?, ?, ?, ?, 0, ?, 'ZAIN')",
                    emailSortzaile, emailH, epemuga, normalizedHitza, saiakeraKop
            );
            zerrenda.add(new ErronkaInfo(id, emailSortzaile, emailH, normalizedHitza, saiakeraKop, epemuga));
        }
    }

    public ErronkaInfo erronkaOnartu(int idErronka) {
        ErronkaInfo erronka = bilatuErronka(idErronka);
        if (erronka == null) {
            throw new IllegalArgumentException("Erronka ez da existitzen.");
        }
        if (erronka.dagoJokatuta()) {
            throw new IllegalStateException("Erronka hori jadanik jokatuta dago.");
        }
        if (!erronka.egoeraEgiaztatu(new Date())) {
            DBKS.getInstance().execSQL(
                    "UPDATE ErronkaInfo SET Egoera = 'IRAUNGITA' WHERE id = ?",
                    idErronka
            );
            throw new IllegalStateException("Erronka iraungita dago eta listatik kendu da.");
        }

        erronka.setOnartu(true);
        DBKS.getInstance().execSQL(
                "UPDATE ErronkaInfo SET Onartu = 1 WHERE id = ?",
                idErronka
        );
        return erronka;
    }

    public ArrayList<ErronkaInfo> zainDaudenErronkakLortu(String emailHartzaile, Date unekoDataOrdua) {
        Date orain = unekoDataOrdua != null ? unekoDataOrdua : new Date();
        DBKS db = DBKS.getInstance();

        db.execSQL(
                "UPDATE ErronkaInfo SET Egoera = 'IRAUNGITA' WHERE LOWER(HartzaileEmaila) = LOWER(?) AND Egoera = 'ZAIN' AND data < ?",
                emailHartzaile, orain
        );

        return db.selectList(
                "SELECT * FROM ErronkaInfo WHERE LOWER(HartzaileEmaila) = LOWER(?) AND Egoera = 'ZAIN' ORDER BY data ASC",
                this::mapRow,
                emailHartzaile
        );
    }

    public void erronkaErrefusatu(int idErronka) {
        DBKS.getInstance().execSQL(
                "UPDATE ErronkaInfo SET Egoera = 'ERREFUSATUTA' WHERE id = ? AND Egoera != 'JOKATUTA'",
                idErronka
        );
        zerrenda.removeIf(e -> e.getId() == idErronka);
    }

    public void gordeEmaitza(int idErronka, boolean irabazi, int egindakoSaiakerak) {
        DBKS.getInstance().execSQL(
                "UPDATE ErronkaInfo SET Onartu = 1, Egoera = 'JOKATUTA', Irabazi = ?, EgindakoSaiakerak = ? WHERE id = ?",
                irabazi, egindakoSaiakerak, idErronka
        );
    }

    public String emaitzaLortu(Erabiltzaile erabiltzaile, int idErronka) {
        if (erabiltzaile == null || erabiltzaile.getEmail() == null) {
            throw new IllegalArgumentException("Erabiltzailea beharrezkoa da.");
        }
        return emaitzaLortu(erabiltzaile.getEmail(), idErronka);
    }

    public String emaitzaLortu(String emailErabiltzaile, int idErronka) {
        ErronkaInfo e = bilatuErronka(idErronka);
        if (e == null) {
            return "Erronka ez da aurkitu.";
        }
        boolean baimendua = emailErabiltzaile.equalsIgnoreCase(e.getEmailSortzaile())
                || emailErabiltzaile.equalsIgnoreCase(e.getEmailHartzaile());
        if (!baimendua) {
            throw new SecurityException("Ez duzu baimenik erronka honen emaitza ikusteko.");
        }

        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        return switch (e.getEgoera()) {
            case ZAIN -> "Zain dago (epemuga: " + fmt.format(e.getData()) + ").";
            case IRAUNGITA -> "Iraungita geratu da (ez zen epemuga baino lehen jokatu).";
            case ERREFUSATUTA -> "Hartzaileak erronka errefusatu du.";
            case JOKATUTA -> String.format(
                    "Sortzailea: %s | Hartzailea: %s | Emaitza: %s | Saiakerak: %d/%d",
                    e.getEmailSortzaile(),
                    e.getEmailHartzaile(),
                    e.isIrabazi() ? "IRABAZI" : "GALDU",
                    e.getEgindakoSaiakerak(),
                    e.getSaiakeraKopurua()
            );
        };
    }

    public ArrayList<ErronkaInfo> lortuErabiltzailearenErronkak(String email) {
        Date orain = new Date();
        DBKS db = DBKS.getInstance();
        db.execSQL(
                "UPDATE ErronkaInfo SET Egoera = 'IRAUNGITA' WHERE (LOWER(SortuEmaila) = LOWER(?) OR LOWER(HartzaileEmaila) = LOWER(?)) AND Egoera = 'ZAIN' AND data < ?",
                email, email, orain
        );
        return db.selectList(
                "SELECT * FROM ErronkaInfo WHERE LOWER(SortuEmaila) = LOWER(?) OR LOWER(HartzaileEmaila) = LOWER(?) ORDER BY id DESC",
                this::mapRow,
                email, email
        );
    }

    public ErronkaInfo bilatuErronka(int idErronka) {
        return DBKS.getInstance().selectOne(
                "SELECT * FROM ErronkaInfo WHERE id = ?",
                this::mapRow,
                idErronka
        );
    }

    private ErronkaInfo mapRow(ResultSet rs) throws SQLException {
        return new ErronkaInfo(
                rs.getInt("id"),
                rs.getString("SortuEmaila"),
                rs.getString("HartzaileEmaila"),
                rs.getString("Hitza"),
                rs.getInt("SaiakeraKopurua"),
                new Date(rs.getLong("data"))
        );
    }
}

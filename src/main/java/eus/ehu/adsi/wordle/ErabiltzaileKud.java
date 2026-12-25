package eus.ehu.adsi.wordle;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ErabiltzaileKud {

    private final List<Erabiltzaile> erabiltzaileZerr = new ArrayList<>();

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
        // TODO: implementar con DBKS
    }

    public boolean konprobatuErabiltzaile(String email) {
        // TODO: implementar con DBKS
        return false;
    }

    public Erabiltzaile bilatuErabiltzaile(String email) {
        // TODO: implementar con DBKS
        return null;
    }

    public boolean konprobatuPasahitza(String emaila, String pasahitza) {
        // TODO: implementar con DBKS
        return false;
    }

    public void desgaituErabiltzaile(String emaila) {
        // TODO: implementar con DBKS
    }

    public String lortuGaldera(String emaila) {
        // TODO: BD
        return null;
    }

    public String lortuPasahitza(String emaila, String erantzuna) {
        // TODO: BD
        return null;
    }

    public void aldatuPasahitza(String emaila, String pasahitza) {
        // TODO: implementar con DBKS
    }

    public String lortuDatuak(String emaila) {
        // TODO: BD
        return null;
    }

    public String estatistikakLortu(String email, int idModua) {
        // TODO: BD
        return null;
    }

    public String estatistikaGlobalJokalariakLortu(int idModua) {
        // TODO: BD
        return null;
    }
}

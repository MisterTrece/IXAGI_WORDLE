package eus.ehu.adsi.wordle;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ErronkaKud {
    private static ErronkaKud nireErronkaKud;
    private List<ErronkaKud> zerrenda;

    private ErronkaKud() {
        zerrenda = new ArrayList<ErronkaKud>();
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
        // TODO: implementar con DBKS
    }

    public void erronkaOnartu(int idErronka) {
        // TODO: implementar con DBKS
    }

    public List<ErronkaInfo> zainDaudenErronkakLortu(String emailHartzaile, Date unekoDataOrdua) {
        // 1. Actualizar a IRAUNGITA los retos ZAIN cuya epemuga < unekoDataOrdua en DBKS
        // 2. SELECT de los retos ZAIN del hartzaile (4.2a, 4.2b)
        return new ArrayList<>();
    }

    public void erronkaErrefusatu(int idErronka) {
        // DELETE o UPDATE estado = 'ERREFUSATUTA' en DBKS (4.3c, 4.3d)
    }

    public void gordeEmaitza(int idErronka, boolean irabazi, int egindakoSaiakerak) {
        // UPDATE en DBKS guardando irabazi, egindakoSaiakerak y estado = 'JOKATUTA'
    }

    public String emaitzaLortu(Erabiltzaile erabiltzaile, int idErronka) {
        // TODO: BD
        return null;
    }

    public ErronkaInfo bilatuErronka(int idErronka) {
        // TODO: implementar con DBKS
        return null;
    }
}

package eus.ehu.adsi.wordle;

import java.util.Date;
import java.util.Objects;

public class ErronkaInfo {

    public enum Egoera {
        ZAIN,
        JOKATUTA,
        ERREFUSATUTA,
        IRAUNGITA
    }

    private final int id;
    private final String emailSortzaile;
    private final String emailHartzaile;
    private final String hitza;
    private final int saiakeraKopurua;
    private final Date data;
    private boolean onartu;

    private Egoera egoera;
    private boolean irabazi;
    private int egindakoSaiakerak;

    public ErronkaInfo(int anInt, String hitza, String hartzaileEmaila, String string, int saiakeraKopurua, Date data, String emailSortzaile, String emailHartzaile) {
        this(id, emailHartzaile, emailSortzaile, hitza, saiakeraKopurua, new Date(), false);
    }

    public ErronkaInfo(int id, String emailSortzaile, String emailHartzaile, String hitza, int saiakeraKopurua, Date data, boolean onartu) {
        this.id = id;
        this.emailSortzaile = emailSortzaile;
        this.emailHartzaile = emailHartzaile;
        this.hitza = hitza;
        this.saiakeraKopurua = saiakeraKopurua;
        this.data = data != null ? new Date(data.getTime()) : new Date();
        this.onartu = onartu;
    }

    public int getId() {
        return id;
    }

    public String getEmailSortzaile() { return emailSortzaile; }

    public String getEmailHartzaile() { return emailHartzaile; }

    public String getHitza() {
        return hitza;
    }

    public int getSaiakeraKopurua() {
        return saiakeraKopurua;
    }

    public Date getData() {
        return data != null ? new Date(data.getTime()) : null;
    }

    public boolean isOnartu() {
        return onartu;
    }

    public void setOnartu(boolean onartuta) {
        this.onartu = onartuta;
    }

    public Egoera getEgoera() { return egoera; }

    public void setEgoera(Egoera egoera) { this.egoera = egoera; }

    public boolean isIrabazi() { return irabazi; }

    public int getEgindakoSaiakerak() { return egindakoSaiakerak; }

    public boolean dagoJokatuta() {
        return egoera == Egoera.JOKATUTA;
    }

    public void erregistratuEmaitza(boolean irabazi, int egindakoSaiakerak) {
        this.onartu = true;
        this.irabazi = irabazi;
        this.egindakoSaiakerak = egindakoSaiakerak;
        this.egoera = Egoera.JOKATUTA;
    }

    /**
     * Diagrama: egoeraEgiaztatu(unekoDataOrdu): boolean.
     * Comprueba si el reto sigue vigente respecto a la fecha/hora actual.
     */
    public boolean egoeraEgiaztatu(Date unekoDataOrdu) {
        if (unekoDataOrdu == null || data == null) {
            return false;
        }
        if (egoera == Egoera.ZAIN && unekoDataOrdu.after(data)) {
            egoera = Egoera.IRAUNGITA;
            return false;
        }
        return egoera == Egoera.ZAIN && !unekoDataOrdu.after(data);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ErronkaInfo that)) return false;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
package eus.ehu.adsi.wordle;

import java.util.Date;
import java.util.Objects;

public class ErronkaInfo {

    private final int id;
    private final String hitza;
    private final int saiakeraKopurua;
    private final Date data;
    private boolean onartu;

    public ErronkaInfo(String hitza, int saiakeraKopurua, int id) {
        this(id, hitza, saiakeraKopurua, new Date(), false);
    }

    public ErronkaInfo(int id, String hitza, int saiakeraKopurua, Date data, boolean onartu) {
        this.id = id;
        this.hitza = hitza;
        this.saiakeraKopurua = saiakeraKopurua;
        this.data = data != null ? new Date(data.getTime()) : new Date();
        this.onartu = onartu;
    }

    public int getId() {
        return id;
    }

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

    /**
     * Diagrama: egoeraEgiaztatu(unekoDataOrdu): boolean.
     * Comprueba si el reto sigue vigente respecto a la fecha/hora actual.
     */
    public boolean egoeraEgiaztatu(Date unekoDataOrdu) {
        if (unekoDataOrdu == null || data == null) {
            return false;
        }
        return !unekoDataOrdu.after(data);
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
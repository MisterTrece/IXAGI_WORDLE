package eus.ehu.adsi.wordle;

import java.util.Date;
import java.util.Objects;

public class JokatuInfo {

    private final String erabiltzaileMail;
    private final boolean irabazi;
    private final int egindakoSaiakeraKopuru;
    private final int asmatutakoHitzKopurua;
    private final Date data;

    public JokatuInfo(
            String erabiltzaileMail,
            boolean irabazi,
            int egindakoSaiakeraKopuru,
            int asmatutakoHitzKopurua,
            Date data
    ) {
        this.erabiltzaileMail = erabiltzaileMail;
        this.irabazi = irabazi;
        this.egindakoSaiakeraKopuru = egindakoSaiakeraKopuru;
        this.asmatutakoHitzKopurua = asmatutakoHitzKopurua;
        this.data = data != null ? new Date(data.getTime()) : new Date();
    }

    public String getErabiltzaileMail() {
        return erabiltzaileMail;
    }

    public boolean isIrabazi() {
        return irabazi;
    }

    public int getEgindakoSaiakeraKopuru() {
        return egindakoSaiakeraKopuru;
    }

    public int getAsmatutakoHitzKopurua() {
        return asmatutakoHitzKopurua;
    }

    public Date getData() {
        return data != null ? new Date(data.getTime()) : null;
    }

    /**
     * Diagrama: getDatuak(): JSON3.
     * Devuelve un JSON sencillo hasta que defináis una clase DTO/JSON propia.
     */
    public String getDatuak() {
        String safeMail = erabiltzaileMail == null ? "" : erabiltzaileMail.replace("\"", "\\\"");
        long timestamp = data != null ? data.getTime() : 0L;
        return String.format(
                "{\"erabiltzaileMail\":\"%s\",\"irabazi\":%b,\"egindakoSaiakeraKopuru\":%d,\"asmatutakoHitzKopurua\":%d,\"data\":%d}",
                safeMail,
                irabazi,
                egindakoSaiakeraKopuru,
                asmatutakoHitzKopurua,
                timestamp
        );
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof JokatuInfo that)) return false;
        return irabazi == that.irabazi
                && egindakoSaiakeraKopuru == that.egindakoSaiakeraKopuru
                && asmatutakoHitzKopurua == that.asmatutakoHitzKopurua
                && Objects.equals(erabiltzaileMail, that.erabiltzaileMail)
                && Objects.equals(data, that.data);
    }

    @Override
    public int hashCode() {
        return Objects.hash(erabiltzaileMail, irabazi, egindakoSaiakeraKopuru, asmatutakoHitzKopurua, data);
    }
}

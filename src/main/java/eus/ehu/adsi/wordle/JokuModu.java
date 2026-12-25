package eus.ehu.adsi.wordle;

import java.util.Objects;

public abstract class JokuModu {

    private final int idModua;
    private final int saiakeraKopuruMaximoa;
    private final float denbora;

    public JokuModu(int idModua, int saiakeraKopuruMaximoa, float denbora) {
        this.idModua = idModua;
        this.saiakeraKopuruMaximoa = saiakeraKopuruMaximoa;
        this.denbora = denbora;
    }

    public int getIdModua() {
        return idModua;
    }

    public int getSaiakera() {
        return saiakeraKopuruMaximoa;
    }

    public float getDenbora() {
        return denbora;
    }

    public boolean jokoModuBerdina(int idModua) {
        return this.idModua == idModua;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof JokuModu that)) return false;
        return idModua == that.idModua;
    }

    @Override
    public int hashCode() {
        return Objects.hash(idModua);
    }
}

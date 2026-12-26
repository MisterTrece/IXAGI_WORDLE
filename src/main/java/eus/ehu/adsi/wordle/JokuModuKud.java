package eus.ehu.adsi.wordle;

import java.util.List;

public class JokuModuKud {

    private final List<JokuModu> jokuModuZerr = List.of(
            new EgunekoHitza(),
            new Lasterketa(),
            new Praktika()
    );

    public JokuModu lortuJokuModua(int idModua) {
        for (JokuModu modua : jokuModuZerr) {
            if (modua.jokoModuBerdina(idModua)) {
                return modua;
            }
        }
        throw new IllegalArgumentException("Modu ezezaguna: " + idModua);
    }

    public String aukeratuModua(int idModua) {
        JokuModu modua = lortuJokuModua(idModua);
        return String.format(
                "{\"idModua\":%d,\"saiakeraKopuruMaximoa\":%d,\"denbora\":%s}",
                modua.getIdModua(),
                modua.getSaiakera(),
                modua.getDenbora()
        );
    }
}
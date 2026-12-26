package eus.ehu.adsi.wordle;

/*Partida baten egoera gordetzen du, jokalaria menura ateratzen denean partida berriro hasteko beharrik ez izateko.*/
public class PartidaEgoera {

    private final Game partida;
    private int geratzenDenbora;
    private boolean amaituta = false;

    public PartidaEgoera(Game partida, int denboraHasierakoa) {
        this.partida = partida;
        this.geratzenDenbora = denboraHasierakoa;
    }

    public Game getPartida() {
        return partida;
    }

    public int getGeratzenDenbora() {
        return geratzenDenbora;
    }

    /*Geratzen den denbora eguneratzen du.*/
    public void setGeratzenDenbora(int denbora) {
        this.geratzenDenbora = Math.max(0, denbora);
    }


    /*Partida amaituta dagoen adierazten du.*/
    public boolean amaitutaDago() {
        return amaituta;
    }

    /*Partidaren amaiera-egoera gordetzen du.*/
    public void setAmaituta(boolean amaituta) {
        this.amaituta = amaituta;
    }
}
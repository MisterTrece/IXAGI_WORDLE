package eus.ehu.adsi.wordle;

import java.util.Date;
import java.util.Objects;

public class Erabiltzaile {

    private String izena;
    private String abizena;
    private String email;
    private Date kontuarenSorrera;
    private boolean admin;

    // Campos de soporte para los métodos de ErabiltzaileKud (identificación, recuperación y baja lógica)
    private String pasahitza;
    private String galdera;
    private String erantzuna;
    private boolean aktibo;

    public Erabiltzaile(
            String email,
            String izena,
            String abizena,
            Date kontuarenSorrera,
            boolean admin,
            String pasahitza,
            String galdera,
            String erantzuna
    ) {
        this.email = email;
        this.izena = izena;
        this.abizena = abizena;
        this.kontuarenSorrera = kontuarenSorrera != null ? new Date(kontuarenSorrera.getTime()) : new Date();
        this.admin = admin;
        this.pasahitza = pasahitza;
        this.galdera = galdera;
        this.erantzuna = erantzuna;
        this.aktibo = true;
    }

    public String getIzena() {
        return izena;
    }

    public void setIzena(String izena) {
        this.izena = izena;
    }

    public String getAbizena() {
        return abizena;
    }

    public void setAbizena(String abizena) {
        this.abizena = abizena;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Date getKontuarenSorrera() {
        return kontuarenSorrera != null ? new Date(kontuarenSorrera.getTime()) : null;
    }

    public void setKontuarenSorrera(Date kontuarenSorrera) {
        this.kontuarenSorrera = kontuarenSorrera != null ? new Date(kontuarenSorrera.getTime()) : null;
    }

    public boolean isAdmin() {
        return admin;
    }

    public void setAdmin(boolean admin) {
        this.admin = admin;
    }

    public String getPasahitza() {
        return pasahitza;
    }

    public void setPasahitza(String pasahitza) {
        this.pasahitza = pasahitza;
    }

    public String getGaldera() {
        return galdera;
    }

    public void setGaldera(String galdera) {
        this.galdera = galdera;
    }

    public String getErantzuna() {
        return erantzuna;
    }

    public void setErantzuna(String erantzuna) {
        this.erantzuna = erantzuna;
    }

    public boolean isAktibo() {
        return aktibo;
    }

    public void setAktibo(boolean aktibo) {
        this.aktibo = aktibo;
    }

    public boolean emailEgiaztatu(String email) {
        if (email == null || this.email == null) {
            return false;
        }
        return this.email.equalsIgnoreCase(email.trim());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Erabiltzaile that)) return false;
        return Objects.equals(email, that.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(email);
    }
}

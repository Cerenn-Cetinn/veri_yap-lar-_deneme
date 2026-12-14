package model;

public class Proje {
    private final int projeNo;
    private String projeAdi;
    private String grupAdi;
    private ProjeDurumu projeDurumu;

    public Proje(int projeNo, String projeAdi, String grupAdi) {
        this.projeNo = projeNo;
        this.projeAdi = projeAdi;
        this.grupAdi = (grupAdi != null && !grupAdi.trim().isEmpty()) ? grupAdi.trim() : "Grup A";
        this.projeDurumu = ProjeDurumu.YAPILACAK;
    }

    public Proje(int projeNo, String projeAdi) {
        this(projeNo, projeAdi, "Grup A");
    }

    public int getProjeNo() {
        return projeNo;
    }

    public String getProjeAdi() {
        return projeAdi;
    }

    public void setProjeAdi(String projeAdi) {
        this.projeAdi = projeAdi;
    }

    public String getGrupAdi() {
        return grupAdi;
    }

    public void setGrupAdi(String grupAdi) {
        this.grupAdi = (grupAdi != null && !grupAdi.trim().isEmpty()) ? grupAdi.trim() : "Grup A";
    }

    public ProjeDurumu getProjeDurumu() {
        return projeDurumu;
    }

    public void setProjeDurumu(ProjeDurumu projeDurumu) {
        this.projeDurumu = projeDurumu;
    }

    @Override
    public String toString() {
        return "P#" + projeNo + " - " + projeAdi;
    }
}

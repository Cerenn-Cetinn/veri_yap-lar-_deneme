package model;

public class Proje {
    private final int projeNo;
    private String projeAdi;
    private ProjeDurumu projeDurumu;

    public Proje(int projeNo, String projeAdi) {
        this.projeNo = projeNo;
        this.projeAdi = projeAdi;
        this.projeDurumu = ProjeDurumu.YAPILACAK;
    }

    public int getProjeNo() { return projeNo; }
    public String getProjeAdi() { return projeAdi; }
    public void setProjeAdi(String projeAdi) { this.projeAdi = projeAdi; }
    public ProjeDurumu getProjeDurumu() { return projeDurumu; }
    public void setProjeDurumu(ProjeDurumu projeDurumu) { this.projeDurumu = projeDurumu; }

    @Override
    public String toString() {
        return projeAdi + " (P#" + projeNo + " - " + projeDurumu + ")";
    }
}

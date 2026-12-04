package model;

public class Proje {
    private int projeNo;
    private String projeAdi;
    private ProjeDurumu projeDurumu;
    private Grup grup;

    public Proje(int projeNo, String projeAdi, ProjeDurumu projeDurumu, Grup grup) {
        this.projeNo = projeNo;
        this.projeAdi = projeAdi;
        this.projeDurumu = projeDurumu;
        this.grup = grup;
    }

    public int getProjeNo() { return projeNo; }
    public String getProjeAdi() { return projeAdi; }
    public ProjeDurumu getProjeDurumu() { return projeDurumu; }
    public void setProjeDurumu(ProjeDurumu projeDurumu) { this.projeDurumu = projeDurumu; }
    public Grup getGrup() { return grup; }
}

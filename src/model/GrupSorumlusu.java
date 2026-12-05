package model;

public class GrupSorumlusu {
    public int sorumluNo;
    public String sorumluAdi;

    public GrupSorumlusu(int sorumluNo, String sorumluAdi) {
        this.sorumluNo = sorumluNo;
        this.sorumluAdi = sorumluAdi;
    }

    public int getSorumluNo() {
        return sorumluNo;
    }

    public String getSorumluAdi() {
        return sorumluAdi;
    }

    @Override
    public String toString() {
        return sorumluAdi + " (S#" + sorumluNo + ")";
    }
}

package model;

public class GrupUyesi {
    public int uyeNo;
    public String uyeAdi;

    public GrupUyesi(int uyeNo, String uyeAdi) {
        this.uyeNo = uyeNo;
        this.uyeAdi = uyeAdi;
    }

    public int getUyeNo() {
        return uyeNo;
    }

    public String getUyeAdi() {
        return uyeAdi;
    }

    @Override
    public String toString() {
        return uyeAdi + " (#" + uyeNo + ")";
    }
}

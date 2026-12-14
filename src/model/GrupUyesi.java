package model;

public class GrupUyesi {
    public int uyeNo;
    public String uyeAdi;
    public String grupAdi;

    public GrupUyesi(int uyeNo, String uyeAdi, String grupAdi) {
        this.uyeNo = uyeNo;
        this.uyeAdi = uyeAdi;
        this.grupAdi = (grupAdi != null && !grupAdi.trim().isEmpty()) ? grupAdi.trim() : "Grup A";
    }

    public GrupUyesi(int uyeNo, String uyeAdi) {
        this(uyeNo, uyeAdi, "Grup A");
    }

    public int getUyeNo() {
        return uyeNo;
    }

    public String getUyeAdi() {
        return uyeAdi;
    }

    public void setUyeAdi(String uyeAdi) {
        this.uyeAdi = uyeAdi;
    }

    public String getGrupAdi() {
        return grupAdi;
    }

    public void setGrupAdi(String grupAdi) {
        this.grupAdi = (grupAdi != null && !grupAdi.trim().isEmpty()) ? grupAdi.trim() : "Grup A";
    }

    @Override
    public String toString() {
        return uyeAdi;
    }
}

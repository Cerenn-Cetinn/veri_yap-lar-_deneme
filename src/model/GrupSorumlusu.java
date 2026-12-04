package model;

public class GrupSorumlusu extends GrupUyesi {
    private String unvan;

    public GrupSorumlusu(int uyeNo, String uyeAdi, String unvan) {
        super(uyeNo, uyeAdi);
        this.unvan = unvan;
    }

    public String getUnvan() {
        return unvan;
    }

    @Override
    public String toString() {
        return uyeAdi + " (" + unvan + ")";
    }
}

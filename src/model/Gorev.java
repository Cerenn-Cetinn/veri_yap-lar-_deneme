package model;

import java.time.LocalDate;

public class Gorev {
    public int gorevNo;
    public String gorevAdi;
    public LocalDate teslimTarihi;
    public GorevDurumu gorevDurumu;
    public int oncelik; // 1 = Yüksek (Acil), 2 = Orta, 3 = Düşük
    public GrupUyesi sorumlu;

    public Gorev(int gorevNo, String gorevAdi, LocalDate teslimTarihi,
                 GorevDurumu gorevDurumu, int oncelik, GrupUyesi sorumlu) {
        this.gorevNo = gorevNo;
        this.gorevAdi = gorevAdi;
        this.teslimTarihi = teslimTarihi;
        this.gorevDurumu = (gorevDurumu != null) ? gorevDurumu : GorevDurumu.BASLAMADI;
        this.oncelik = oncelik;
        this.sorumlu = sorumlu;
    }

    public void gorevGuncelle(GorevDurumu yeniGorevDurumu) {
        this.gorevDurumu = yeniGorevDurumu;
    }

    public int getGorevNo() { return gorevNo; }
    public String getGorevAdi() { return gorevAdi; }
    public LocalDate getTeslimTarihi() { return teslimTarihi; }
    public GorevDurumu getGorevDurumu() { return gorevDurumu; }
    public int getOncelik() { return oncelik; }
    public GrupUyesi getSorumlu() { return sorumlu; }

    public String getOncelikMetni() {
        switch (oncelik) {
            case 1: return "1 - Yüksek (Acil)";
            case 2: return "2 - Orta";
            case 3: return "3 - Düşük";
            default: return String.valueOf(oncelik);
        }
    }

    @Override
    public String toString() {
        String sorumluAdi = (sorumlu != null) ? sorumlu.getUyeAdi() : "Atanmadı";
        return String.format("#%d | %s | Sorumlu: %s | Öncelik: %s | Teslim: %s | Durum: %s",
                gorevNo, gorevAdi, sorumluAdi, getOncelikMetni(), teslimTarihi, gorevDurumu);
    }
}

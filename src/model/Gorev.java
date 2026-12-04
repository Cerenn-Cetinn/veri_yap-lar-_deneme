package model;

import java.time.LocalDate;

public class Gorev {
    public int gorevNo;
    public Proje proje;
    public String gorevAdi;
    public String aciklama;
    public LocalDate teslimTarihi;
    public GorevDurumu gorevDurumu;
    public int oncelik; // 1 = Yüksek, 2 = Orta, 3 = Düşük
    public GrupUyesi sorumlu;

    public Gorev(int gorevNo, Proje proje, String gorevAdi, String aciklama,
                 LocalDate teslimTarihi, GorevDurumu gorevDurumu,
                 int oncelik, GrupUyesi sorumlu) {
        this.gorevNo = gorevNo;
        this.proje = proje;
        this.gorevAdi = gorevAdi;
        this.aciklama = (aciklama != null) ? aciklama : "";
        this.teslimTarihi = teslimTarihi;
        this.gorevDurumu = (gorevDurumu != null) ? gorevDurumu : GorevDurumu.YAPILACAK;
        this.oncelik = oncelik;
        this.sorumlu = sorumlu;
    }

    public void gorevGuncelle(GorevDurumu yeniGorevDurumu) {
        this.gorevDurumu = yeniGorevDurumu;
    }

    public boolean gecikmisMi() {
        return gorevDurumu != GorevDurumu.TAMAMLANDI
                && teslimTarihi != null
                && teslimTarihi.isBefore(LocalDate.now());
    }

    public int getGorevNo() { return gorevNo; }
    public Proje getProje() { return proje; }
    public void setProje(Proje proje) { this.proje = proje; }
    public String getGorevAdi() { return gorevAdi; }
    public void setGorevAdi(String gorevAdi) { this.gorevAdi = gorevAdi; }
    public String getAciklama() { return aciklama; }
    public void setAciklama(String aciklama) { this.aciklama = aciklama; }
    public LocalDate getTeslimTarihi() { return teslimTarihi; }
    public void setTeslimTarihi(LocalDate teslimTarihi) { this.teslimTarihi = teslimTarihi; }
    public GorevDurumu getGorevDurumu() { return gorevDurumu; }
    public int getOncelik() { return oncelik; }
    public void setOncelik(int oncelik) { this.oncelik = oncelik; }
    public GrupUyesi getSorumlu() { return sorumlu; }
    public void setSorumlu(GrupUyesi sorumlu) { this.sorumlu = sorumlu; }

    public String getOncelikMetni() {
        switch (oncelik) {
            case 1: return "1 - Yüksek";
            case 2: return "2 - Orta";
            case 3: return "3 - Düşük";
            default: return String.valueOf(oncelik);
        }
    }

    @Override
    public String toString() {
        String projeAdi = (proje != null) ? proje.getProjeAdi() : "-";
        String sorumluAdi = (sorumlu != null) ? sorumlu.getUyeAdi() : "Atanmadı";
        String gecikme = gecikmisMi() ? " [GECİKTİ]" : "";
        return String.format("#%d | Proje: %s | %s (%s) | Sorumlu: %s | Öncelik: %s | Teslim: %s | Durum: %s%s",
                gorevNo, projeAdi, gorevAdi, aciklama, sorumluAdi, getOncelikMetni(), teslimTarihi, gorevDurumu, gecikme);
    }
}

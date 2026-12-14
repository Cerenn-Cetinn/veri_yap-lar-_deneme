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
    public GrupUyesi ekipUyesi;
    public GrupSorumlusu sorumlu;

    public Gorev(int gorevNo, Proje proje, String gorevAdi, String aciklama,
                 LocalDate teslimTarihi, GorevDurumu gorevDurumu,
                 int oncelik, GrupUyesi ekipUyesi, GrupSorumlusu sorumlu) {
        this.gorevNo = gorevNo;
        this.proje = proje;
        this.gorevAdi = gorevAdi;
        this.aciklama = (aciklama != null) ? aciklama : "";
        this.teslimTarihi = teslimTarihi;
        this.gorevDurumu = (gorevDurumu != null) ? gorevDurumu : GorevDurumu.YAPILACAK;
        this.oncelik = oncelik;
        this.ekipUyesi = ekipUyesi;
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

    // Tarihi geçmiş ve tamamlanmamış görevde Yapılacak/Devam Ediyor yerine Gecikti yazar
    public String getGosterimDurumu() {
        if (gecikmisMi()) {
            return "Gecikti";
        }
        return gorevDurumu.getEtiket();
    }

    public int getGorevNo() { return gorevNo; }
    public Proje getProje() { return proje; }
    public String getGorevAdi() { return gorevAdi; }
    public void setGorevAdi(String gorevAdi) { this.gorevAdi = gorevAdi; }
    public String getAciklama() { return aciklama; }
    public void setAciklama(String aciklama) { this.aciklama = aciklama; }
    public LocalDate getTeslimTarihi() { return teslimTarihi; }
    public void setTeslimTarihi(LocalDate teslimTarihi) { this.teslimTarihi = teslimTarihi; }
    public GorevDurumu getGorevDurumu() { return gorevDurumu; }
    public int getOncelik() { return oncelik; }
    public void setOncelik(int oncelik) { this.oncelik = oncelik; }
    public GrupUyesi getEkipUyesi() { return ekipUyesi; }
    public void setEkipUyesi(GrupUyesi ekipUyesi) { this.ekipUyesi = ekipUyesi; }
    public GrupSorumlusu getSorumlu() { return sorumlu; }
    public void setSorumlu(GrupSorumlusu sorumlu) { this.sorumlu = sorumlu; }

    public String getOncelikMetni() {
        if (oncelik == 1) return "1 - Yüksek";
        if (oncelik == 2) return "2 - Orta";
        return "3 - Düşük";
    }
}

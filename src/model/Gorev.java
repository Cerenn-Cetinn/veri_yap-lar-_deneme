package model;

import java.time.LocalDate;

public class Gorev {
    public int gorevNo;
    public Proje proje;
    public String gorevAdi;
    public String aciklama;
    public GrupUyesi sorumlu;
    public String grupAdi;
    public int oncelik;
    public LocalDate teslimTarihi;
    public GorevDurumu gorevDurumu;
    private boolean secili;

    public Gorev(int gorevNo, Proje proje, String gorevAdi, String aciklama,
                 GrupUyesi sorumlu, String grupAdi, int oncelik,
                 LocalDate teslimTarihi, GorevDurumu gorevDurumu) {
        this.gorevNo = gorevNo;
        this.proje = proje;
        this.gorevAdi = gorevAdi;
        this.aciklama = (aciklama != null) ? aciklama : "";
        this.sorumlu = sorumlu;
        this.grupAdi = (grupAdi != null && !grupAdi.trim().isEmpty())
                ? grupAdi.trim()
                : (proje != null ? proje.getGrupAdi() : "Grup A");
        this.oncelik = Math.max(1, Math.min(4, oncelik));
        this.teslimTarihi = teslimTarihi;
        this.gorevDurumu = (gorevDurumu != null) ? gorevDurumu : GorevDurumu.YAPILACAK;
        this.secili = false;
    }

    public void gorevGuncelle(GorevDurumu yeniGorevDurumu) {
        this.gorevDurumu = yeniGorevDurumu;
    }

    public boolean gecikmisMi() {
        return gorevDurumu != GorevDurumu.TAMAMLANDI
                && teslimTarihi != null
                && teslimTarihi.isBefore(LocalDate.now());
    }

    public String getGosterimDurumu() {
        if (gecikmisMi()) {
            return "Geciken";
        }
        return gorevDurumu.getEtiket();
    }

    public String getOncelikEtiketi() {
        switch (oncelik) {
            case 1: return "Kritik";
            case 2: return "Yüksek";
            case 3: return "Normal";
            default: return "Düşük";
        }
    }

    public String getFormatliKod() {
        return "G-" + (100 + gorevNo);
    }

    public int getGorevNo() { return gorevNo; }
    public Proje getProje() { return proje; }
    public void setProje(Proje proje) { this.proje = proje; }
    public String getGorevAdi() { return gorevAdi; }
    public void setGorevAdi(String gorevAdi) { this.gorevAdi = gorevAdi; }
    public String getAciklama() { return aciklama; }
    public void setAciklama(String aciklama) { this.aciklama = aciklama != null ? aciklama : ""; }
    public GrupUyesi getSorumlu() { return sorumlu; }
    public void setSorumlu(GrupUyesi sorumlu) { this.sorumlu = sorumlu; }
    public String getGrupAdi() { return grupAdi; }
    public void setGrupAdi(String grupAdi) { this.grupAdi = (grupAdi != null && !grupAdi.trim().isEmpty()) ? grupAdi.trim() : "Grup A"; }
    public int getOncelik() { return oncelik; }
    public void setOncelik(int oncelik) { this.oncelik = Math.max(1, Math.min(4, oncelik)); }
    public LocalDate getTeslimTarihi() { return teslimTarihi; }
    public void setTeslimTarihi(LocalDate teslimTarihi) { this.teslimTarihi = teslimTarihi; }
    public GorevDurumu getGorevDurumu() { return gorevDurumu; }
    public boolean isSecili() { return secili; }
    public void setSecili(boolean secili) { this.secili = secili; }
}

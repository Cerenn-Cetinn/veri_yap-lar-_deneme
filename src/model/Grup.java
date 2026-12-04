package model;

import datastructures.GorevHashTablosu;
import datastructures.GorevLinkedList;
import datastructures.TaskPriorityQueue;
import datastructures.TaskPriorityQueue.SiralamaKriteri;
import datastructures.UndoStack;
import datastructures.UndoStack.IslemKaydi;
import storage.VeriDeposu;

import java.time.LocalDate;

public class Grup {
    private final String grupAdi;
    private int projeNoSayac = 0;
    private int gorevNoSayac = 0;
    private int uyeNoSayac = 0;

    // 4 temel veri yapısı (hazır koleksiyon kütüphanesi kullanılmadan)
    private final GorevLinkedList gorevListesi = new GorevLinkedList();
    private final GorevHashTablosu gorevHashTablosu = new GorevHashTablosu();
    private final TaskPriorityQueue oncelikKuyrugu = new TaskPriorityQueue();
    private final UndoStack undoStack = new UndoStack();

    // Projeler ve üyeler için kendi dinamik dizilerimiz
    private Proje[] projeler = new Proje[10];
    private int projeSayisi = 0;

    private GrupUyesi[] uyeler = new GrupUyesi[10];
    private int uyeSayisi = 0;

    // Kalıcı dosya depolama
    private VeriDeposu veriDeposu;
    private boolean yuklemeModu = false;

    public Grup(String grupAdi) {
        this.grupAdi = grupAdi;
    }

    public void veriDeposuBagla(VeriDeposu depo) {
        this.veriDeposu = depo;
        if (this.veriDeposu != null) {
            this.veriDeposu.yukle(this);
        }
    }

    public void verileriKaydet() {
        otomatikKaydet();
    }

    public String getKayitDosyaYolu() {
        return (veriDeposu != null) ? veriDeposu.getDosyaYolu() : "Bağlı değil";
    }

    private void otomatikKaydet() {
        if (!yuklemeModu && veriDeposu != null) {
            veriDeposu.kaydet(this);
        }
    }

    public void setYuklemeModu(boolean yuklemeModu) {
        this.yuklemeModu = yuklemeModu;
    }

    public int getProjeNoSayac() { return projeNoSayac; }
    public int getUyeNoSayac() { return uyeNoSayac; }
    public int getGorevNoSayac() { return gorevNoSayac; }

    public void sayaclariAyarla(int projeSayac, int uyeSayac, int gorevSayac) {
        this.projeNoSayac = projeSayac;
        this.uyeNoSayac = uyeSayac;
        this.gorevNoSayac = gorevSayac;
    }

    public IslemKaydi[] getUndoKayitlariAlttanUste() {
        return undoStack.tumKayitlarAlttanUste();
    }

    public String getGrupAdi() {
        return grupAdi;
    }

    // --- DOSYADAN YÜKLEME METOTLARI ---
    public void projeYukle(int projeNo, String projeAdi, ProjeDurumu durum) {
        if (projeSayisi >= projeler.length) {
            Proje[] yeniDizi = new Proje[projeler.length * 2];
            for (int i = 0; i < projeSayisi; i++) {
                yeniDizi[i] = projeler[i];
            }
            projeler = yeniDizi;
        }
        Proje p = new Proje(projeNo, projeAdi);
        p.setProjeDurumu(durum);
        projeler[projeSayisi++] = p;
        if (projeNo > projeNoSayac) projeNoSayac = projeNo;
    }

    public void uyeYukle(int uyeNo, String uyeAdi) {
        if (uyeSayisi >= uyeler.length) {
            GrupUyesi[] yeniDizi = new GrupUyesi[uyeler.length * 2];
            for (int i = 0; i < uyeSayisi; i++) {
                yeniDizi[i] = uyeler[i];
            }
            uyeler = yeniDizi;
        }
        uyeler[uyeSayisi++] = new GrupUyesi(uyeNo, uyeAdi);
        if (uyeNo > uyeNoSayac) uyeNoSayac = uyeNo;
    }

    public void gorevYukle(int gorevNo, int projeNo, String gorevAdi, String aciklama,
                           LocalDate teslimTarihi, GorevDurumu durum, int oncelik, int sorumluNo) {
        Proje p = projeBul(projeNo);
        GrupUyesi u = uyeBul(sorumluNo);
        Gorev g = new Gorev(gorevNo, p, gorevAdi, aciklama, teslimTarihi, durum, oncelik, u);
        gorevListesi.ekle(g);
        gorevHashTablosu.ekle(g);
        if (g.getGorevDurumu() != GorevDurumu.TAMAMLANDI) {
            oncelikKuyrugu.insert(g);
        }
        if (gorevNo > gorevNoSayac) gorevNoSayac = gorevNo;
        projeOzetiniGuncelle(p);
    }

    public void undoYukle(int gorevNo, String gorevAdi, GorevDurumu eskiDurum, GorevDurumu yeniDurum) {
        undoStack.push(new IslemKaydi(gorevNo, gorevAdi, eskiDurum, yeniDurum));
    }

    private Proje projeBul(int projeNo) {
        for (int i = 0; i < projeSayisi; i++) {
            if (projeler[i].getProjeNo() == projeNo) return projeler[i];
        }
        return null;
    }

    private GrupUyesi uyeBul(int uyeNo) {
        for (int i = 0; i < uyeSayisi; i++) {
            if (uyeler[i].getUyeNo() == uyeNo) return uyeler[i];
        }
        return null;
    }

    // --- PROJE İŞLEMLERİ ---
    public Proje projeEkle(String projeAdi) {
        if (projeSayisi >= projeler.length) {
            Proje[] yeniDizi = new Proje[projeler.length * 2];
            for (int i = 0; i < projeSayisi; i++) {
                yeniDizi[i] = projeler[i];
            }
            projeler = yeniDizi;
        }
        projeNoSayac++;
        Proje yeni = new Proje(projeNoSayac, projeAdi);
        projeler[projeSayisi++] = yeni;
        otomatikKaydet();
        return yeni;
    }

    public Proje[] getProjeler() {
        Proje[] kopya = new Proje[projeSayisi];
        for (int i = 0; i < projeSayisi; i++) {
            kopya[i] = projeler[i];
        }
        return kopya;
    }

    public void projeOzetiniGuncelle(Proje proje) {
        if (proje == null) return;
        Gorev[] projeGorevleri = gorevHashTablosu.projeyeGoreAra(proje.getProjeNo());
        if (projeGorevleri.length == 0) {
            proje.setProjeDurumu(ProjeDurumu.YAPILACAK);
            return;
        }

        int tamamlanan = 0;
        int devamEden = 0;
        for (int i = 0; i < projeGorevleri.length; i++) {
            GorevDurumu d = projeGorevleri[i].getGorevDurumu();
            if (d == GorevDurumu.TAMAMLANDI) tamamlanan++;
            else if (d == GorevDurumu.DEVAM_EDIYOR) devamEden++;
        }

        if (tamamlanan == projeGorevleri.length) {
            proje.setProjeDurumu(ProjeDurumu.TAMAMLANDI);
        } else if (tamamlanan > 0 || devamEden > 0) {
            proje.setProjeDurumu(ProjeDurumu.DEVAM_EDIYOR);
        } else {
            proje.setProjeDurumu(ProjeDurumu.YAPILACAK);
        }
    }

    public String projeOzetiMetni(Proje proje) {
        if (proje == null) return "Seçili proje yok.";
        projeOzetiniGuncelle(proje);
        Gorev[] liste = gorevHashTablosu.projeyeGoreAra(proje.getProjeNo());
        int yapilacak = 0, devam = 0, tamam = 0, geciken = 0;
        for (int i = 0; i < liste.length; i++) {
            Gorev g = liste[i];
            if (g.getGorevDurumu() == GorevDurumu.YAPILACAK) yapilacak++;
            else if (g.getGorevDurumu() == GorevDurumu.DEVAM_EDIYOR) devam++;
            else if (g.getGorevDurumu() == GorevDurumu.TAMAMLANDI) tamam++;
            if (g.gecikmisMi()) geciken++;
        }
        return String.format("%s [%s] | Toplam: %d | Yapılacak: %d | Devam Ediyor: %d | Tamamlandı: %d | Geciken: %d",
                proje.getProjeAdi(), proje.getProjeDurumu(), liste.length, yapilacak, devam, tamam, geciken);
    }

    // --- ÜYE İŞLEMLERİ ---
    public GrupUyesi uyeEkle(String uyeAdi) {
        if (uyeSayisi >= uyeler.length) {
            GrupUyesi[] yeniDizi = new GrupUyesi[uyeler.length * 2];
            for (int i = 0; i < uyeSayisi; i++) {
                yeniDizi[i] = uyeler[i];
            }
            uyeler = yeniDizi;
        }
        uyeNoSayac++;
        GrupUyesi yeniUye = new GrupUyesi(uyeNoSayac, uyeAdi);
        uyeler[uyeSayisi++] = yeniUye;
        otomatikKaydet();
        return yeniUye;
    }

    // Kural: Yalnızca görevi bulunmayan üye kaldırılabilir
    public boolean uyeSil(int uyeNo) {
        if (gorevHashTablosu.uyeyeGoreAra(uyeNo).length > 0) {
            return false;
        }
        for (int i = 0; i < uyeSayisi; i++) {
            if (uyeler[i].getUyeNo() == uyeNo) {
                for (int j = i; j < uyeSayisi - 1; j++) {
                    uyeler[j] = uyeler[j + 1];
                }
                uyeler[uyeSayisi - 1] = null;
                uyeSayisi--;
                otomatikKaydet();
                return true;
            }
        }
        return false;
    }

    public GrupUyesi[] getUyeler() {
        GrupUyesi[] kopya = new GrupUyesi[uyeSayisi];
        for (int i = 0; i < uyeSayisi; i++) {
            kopya[i] = uyeler[i];
        }
        return kopya;
    }

    // --- GÖREV KAYDETME ---
    public Gorev gorevEkle(Proje proje, String gorevAdi, String aciklama,
                           LocalDate teslimTarihi, GorevDurumu durum,
                           int oncelik, GrupUyesi sorumlu) {
        if (proje == null || sorumlu == null) {
            return null;
        }
        gorevNoSayac++;
        Gorev yeni = new Gorev(gorevNoSayac, proje, gorevAdi, aciklama, teslimTarihi, durum, oncelik, sorumlu);

        gorevListesi.ekle(yeni);
        gorevHashTablosu.ekle(yeni);
        if (yeni.getGorevDurumu() != GorevDurumu.TAMAMLANDI) {
            oncelikKuyrugu.insert(yeni);
        }
        projeOzetiniGuncelle(proje);
        otomatikKaydet();
        return yeni;
    }

    // --- GÖREV VE GEÇERSİZ İŞLEM GEÇMİŞİNİ SİLME ---
    public Gorev gorevSil(int gorevNo) {
        Gorev silinen = gorevListesi.sil(gorevNo);
        if (silinen != null) {
            gorevHashTablosu.sil(gorevNo);
            oncelikKuyrugu.removeByGorevNo(gorevNo);
            undoStack.gorevGecmisiniTemizle(gorevNo);
            projeOzetiniGuncelle(silinen.getProje());
            otomatikKaydet();
        }
        return silinen;
    }

    // --- GÖREV GÜNCELLEME (Açıklama, Sorumlu, Öncelik, Teslim Tarihi, Durum) ---
    public boolean gorevBilgileriniGuncelle(int gorevNo, String yeniAciklama,
                                             GrupUyesi yeniSorumlu, int yeniOncelik,
                                             LocalDate yeniTeslimTarihi, GorevDurumu yeniDurum) {
        Gorev gorev = gorevHashTablosu.ara(gorevNo);
        if (gorev == null || yeniSorumlu == null) return false;

        GorevDurumu eskiDurum = gorev.getGorevDurumu();

        gorev.setAciklama(yeniAciklama);
        gorev.setSorumlu(yeniSorumlu);
        gorev.setOncelik(yeniOncelik);
        gorev.setTeslimTarihi(yeniTeslimTarihi);
        gorev.gorevGuncelle(yeniDurum);

        oncelikKuyrugu.removeByGorevNo(gorevNo);
        if (yeniDurum != GorevDurumu.TAMAMLANDI) {
            oncelikKuyrugu.insert(gorev);
        }

        if (eskiDurum != yeniDurum) {
            undoStack.push(new IslemKaydi(gorevNo, gorev.getGorevAdi(), eskiDurum, yeniDurum));
        }

        projeOzetiniGuncelle(gorev.getProje());
        otomatikKaydet();
        return true;
    }

    public boolean gorevDurumuGuncelle(int gorevNo, GorevDurumu yeniDurum) {
        Gorev gorev = gorevHashTablosu.ara(gorevNo);
        if (gorev == null) return false;
        return gorevBilgileriniGuncelle(
                gorevNo,
                gorev.getAciklama(),
                gorev.getSorumlu(),
                gorev.getOncelik(),
                gorev.getTeslimTarihi(),
                yeniDurum
        );
    }

    // --- GERİ ALMA (STACK) ---
    public String geriAl() {
        while (!undoStack.isEmpty()) {
            IslemKaydi kayit = undoStack.pop();
            Gorev gorev = gorevHashTablosu.ara(kayit.gorevNo);
            if (gorev == null) {
                continue;
            }

            gorev.gorevGuncelle(kayit.eskiDurum);
            oncelikKuyrugu.removeByGorevNo(gorev.getGorevNo());
            if (kayit.eskiDurum != GorevDurumu.TAMAMLANDI) {
                oncelikKuyrugu.insert(gorev);
            }
            projeOzetiniGuncelle(gorev.getProje());
            otomatikKaydet();

            return String.format("Geri alındı: #%d %s (%s -> %s) — Proje özeti güncellendi.",
                    gorev.getGorevNo(), gorev.getGorevAdi(), kayit.yeniDurum, kayit.eskiDurum);
        }
        return null;
    }

    // --- SORGULAMA ---
    public Gorev gorevAra(int gorevNo) {
        return gorevHashTablosu.ara(gorevNo);
    }

    public Gorev[] projeyeGoreGorevler(int projeNo) {
        return gorevHashTablosu.projeyeGoreAra(projeNo);
    }

    public Gorev[] uyeyeGoreGorevler(int uyeNo) {
        return gorevHashTablosu.uyeyeGoreAra(uyeNo);
    }

    public Gorev[] durumaGoreGorevler(GorevDurumu durum) {
        return gorevHashTablosu.durumaGoreAra(durum);
    }

    public Gorev[] gecikenGorevler() {
        return gorevHashTablosu.gecikenGorevleriAra();
    }

    // --- SIRALAMA ---
    public Gorev[] onceligeGoreSirala() {
        return TaskPriorityQueue.sirala(gorevListesi.tumGorevler(), SiralamaKriteri.ONCELIK);
    }

    public Gorev[] teslimTarihineGoreSirala() {
        return TaskPriorityQueue.sirala(gorevListesi.tumGorevler(), SiralamaKriteri.TESLIM_TARIHI);
    }

    public Gorev enAcilGorev() {
        return oncelikKuyrugu.peek();
    }

    public Gorev[] getTumGorevler() {
        return gorevListesi.tumGorevler();
    }

    public int gorevSayisi() {
        return gorevListesi.getBoyut();
    }

    public int undoSayisi() {
        return undoStack.getSize();
    }
}

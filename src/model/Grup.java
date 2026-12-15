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
    private int projeNoSayac = 0;
    private int uyeNoSayac = 0;
    private int gorevNoSayac = 0;

    private final GorevLinkedList gorevListesi = new GorevLinkedList();
    private final GorevHashTablosu gorevHashTablosu = new GorevHashTablosu();
    private final TaskPriorityQueue oncelikKuyrugu = new TaskPriorityQueue();
    private final UndoStack undoStack = new UndoStack();

    private Proje[] projeler = new Proje[10];
    private int projeSayisi = 0;

    private GrupUyesi[] uyeler = new GrupUyesi[10];
    private int uyeSayisi = 0;

    private Kullanici[] kullanicilar = new Kullanici[8];
    private int kullaniciSayisi = 0;
    private Kullanici aktifKullanici = null;
    private String hatirlananEposta = "";
    private boolean beniHatirla = false;

    private VeriDeposu veriDeposu;
    private boolean yuklemeModu = false;
    private boolean bekleyenDegisiklik = false;

    public void veriDeposuBagla(VeriDeposu depo) {
        this.veriDeposu = depo;
        if (depo != null) {
            depo.yukle(this);
        }
        this.bekleyenDegisiklik = false;
    }

    public void verileriKaydet() {
        if (!yuklemeModu && veriDeposu != null) {
            boolean ok = veriDeposu.kaydet(this);
            this.bekleyenDegisiklik = !ok;
        }
    }

    public void degisiklikVarsaKaydet() {
        if (bekleyenDegisiklik) {
            verileriKaydet();
        }
    }

    public void setYuklemeModu(boolean yuklemeModu) {
        this.yuklemeModu = yuklemeModu;
    }

    public int getProjeNoSayac() { return projeNoSayac; }
    public int getUyeNoSayac() { return uyeNoSayac; }
    public int getGorevNoSayac() { return gorevNoSayac; }

    public void sayaclariAyarla(int p, int u, int g) {
        this.projeNoSayac = p;
        this.uyeNoSayac = u;
        this.gorevNoSayac = g;
    }

    public void kullaniciYukle(String adSoyad, String eposta, String sifre, String rol) {
        if (eposta == null || eposta.trim().isEmpty()) return;
        if (kullaniciBulEposta(eposta) != null) return;
        kullaniciKapasiteKontrol();
        kullanicilar[kullaniciSayisi++] = new Kullanici(adSoyad, eposta, sifre, rol);
    }

    public Kullanici kullaniciKaydet(String adSoyad, String eposta, String sifre) {
        if (adSoyad == null || adSoyad.trim().isEmpty()) return null;
        if (eposta == null || eposta.trim().isEmpty()) return null;
        if (sifre == null || sifre.isEmpty()) return null;
        if (kullaniciBulEposta(eposta) != null) return null;

        kullaniciKapasiteKontrol();
        Kullanici yeni = new Kullanici(adSoyad, eposta, sifre, "Admin");
        kullanicilar[kullaniciSayisi++] = yeni;
        this.aktifKullanici = yeni;
        this.hatirlananEposta = yeni.getEposta();
        this.beniHatirla = true;
        verileriKaydet();
        return yeni;
    }

    public Kullanici girisYap(String eposta, String sifre, boolean hatirla) {
        if (eposta == null || sifre == null) return null;
        Kullanici k = kullaniciBulEposta(eposta);
        if (k != null && k.getSifre().equals(sifre)) {
            this.aktifKullanici = k;
            this.beniHatirla = hatirla;
            this.hatirlananEposta = hatirla ? k.getEposta() : "";
            verileriKaydet();
            return k;
        }
        return null;
    }

    public Kullanici firebaseOturumuKaydet(String adSoyad, String eposta, String idToken, boolean hatirla) {
        Kullanici k = kullaniciBulEposta(eposta);
        if (k == null) {
            kullaniciKapasiteKontrol();
            k = new Kullanici(adSoyad, eposta, "", "Admin");
            kullanicilar[kullaniciSayisi++] = k;
        } else if (adSoyad != null && !adSoyad.trim().isEmpty()) {
            k.setAdSoyad(adSoyad);
        }
        k.setIdToken(idToken);
        this.aktifKullanici = k;
        this.beniHatirla = hatirla;
        this.hatirlananEposta = hatirla ? k.getEposta() : "";
        verileriKaydet();
        return k;
    }

    public boolean sifreGuncelle(String eposta, String yeniSifre) {
        if (eposta == null || yeniSifre == null || yeniSifre.trim().isEmpty()) return false;
        Kullanici k = kullaniciBulEposta(eposta);
        if (k == null) return false;
        k.setSifre(yeniSifre.trim());
        verileriKaydet();
        return true;
    }

    public Kullanici kullaniciBulEposta(String eposta) {
        if (eposta == null) return null;
        String aranan = eposta.trim();
        for (int i = 0; i < kullaniciSayisi; i++) {
            if (kullanicilar[i].getEposta().equalsIgnoreCase(aranan)) {
                return kullanicilar[i];
            }
        }
        return null;
    }

    public Kullanici[] getKullanicilar() {
        Kullanici[] sonuc = new Kullanici[kullaniciSayisi];
        for (int i = 0; i < kullaniciSayisi; i++) sonuc[i] = kullanicilar[i];
        return sonuc;
    }

    public Kullanici getAktifKullanici() { return aktifKullanici; }
    public void setAktifKullanici(Kullanici aktifKullanici) { this.aktifKullanici = aktifKullanici; }

    public void cikisYap() {
        this.aktifKullanici = null;
    }

    public void oturumAyarla(String eposta, boolean hatirla) {
        this.hatirlananEposta = (eposta != null) ? eposta.trim() : "";
        this.beniHatirla = hatirla;
    }

    public String getHatirlananEposta() { return hatirlananEposta; }
    public boolean isBeniHatirla() { return beniHatirla; }

    private void kullaniciKapasiteKontrol() {
        if (kullaniciSayisi >= kullanicilar.length) {
            Kullanici[] yeni = new Kullanici[kullanicilar.length * 2];
            for (int i = 0; i < kullaniciSayisi; i++) yeni[i] = kullanicilar[i];
            kullanicilar = yeni;
        }
    }

    public void projeYukle(int no, String ad, String grupAdi, ProjeDurumu durum) {
        projeKapasiteKontrol();
        Proje p = new Proje(no, ad, grupAdi);
        p.setProjeDurumu(durum);
        projeler[projeSayisi++] = p;
        if (no > projeNoSayac) projeNoSayac = no;
    }

    public void uyeYukle(int no, String ad, String grupAdi) {
        uyeKapasiteKontrol();
        uyeler[uyeSayisi++] = new GrupUyesi(no, ad, grupAdi);
        if (no > uyeNoSayac) uyeNoSayac = no;
    }

    public void gorevYukle(int gorevNo, int projeNo, String ad, String aciklama,
                           LocalDate tarih, GorevDurumu durum, int oncelik, int uyeNo, String grupAdi) {
        Proje p = projeBul(projeNo);
        GrupUyesi u = uyeBul(uyeNo);
        Gorev g = new Gorev(gorevNo, p, ad, aciklama, u, grupAdi, oncelik, tarih, durum);
        gorevListesi.ekle(g);
        gorevHashTablosu.ekle(g);
        if (durum != GorevDurumu.TAMAMLANDI) {
            oncelikKuyrugu.insert(g);
        }
        if (gorevNo > gorevNoSayac) gorevNoSayac = gorevNo;
        projeOzetiniGuncelle(p);
    }

    public void undoYukle(int gorevNo, String gorevAdi, GorevDurumu eskiDurum, GorevDurumu yeniDurum) {
        undoStack.push(new IslemKaydi(gorevNo, gorevAdi, eskiDurum, yeniDurum));
    }

    public IslemKaydi[] getUndoKayitlariAlttanUste() {
        return undoStack.tumKayitlarAlttanUste();
    }

    public int undoSayisi() {
        return undoStack.getSize();
    }

    private void projeKapasiteKontrol() {
        if (projeSayisi >= projeler.length) {
            Proje[] yeni = new Proje[projeler.length * 2];
            for (int i = 0; i < projeSayisi; i++) yeni[i] = projeler[i];
            projeler = yeni;
        }
    }

    private void uyeKapasiteKontrol() {
        if (uyeSayisi >= uyeler.length) {
            GrupUyesi[] yeni = new GrupUyesi[uyeler.length * 2];
            for (int i = 0; i < uyeSayisi; i++) yeni[i] = uyeler[i];
            uyeler = yeni;
        }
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

    private int uygunProjeNoBul() {
        return ++projeNoSayac;
    }

    private int uygunUyeNoBul() {
        return ++uyeNoSayac;
    }

    private int uygunGorevNoBul() {
        return ++gorevNoSayac;
    }

    public Proje projeEkle(String projeAdi, String grupAdi) {
        projeKapasiteKontrol();
        int yeniNo = uygunProjeNoBul();
        Proje yeni = new Proje(yeniNo, projeAdi, grupAdi);
        projeler[projeSayisi++] = yeni;
        verileriKaydet();
        return yeni;
    }

    public Proje projeEkle(String projeAdi) {
        return projeEkle(projeAdi, "Grup A");
    }

    public boolean projeSil(int projeNo) {
        int hedefIndeks = -1;
        for (int i = 0; i < projeSayisi; i++) {
            if (projeler[i].getProjeNo() == projeNo) {
                hedefIndeks = i;
                break;
            }
        }
        if (hedefIndeks == -1) return false;

        Gorev[] bagliGorevler = gorevHashTablosu.projeyeGoreAra(projeNo);
        for (int i = 0; i < bagliGorevler.length; i++) {
            int gNo = bagliGorevler[i].getGorevNo();
            gorevListesi.sil(gNo);
            gorevHashTablosu.sil(gNo);
            oncelikKuyrugu.removeByGorevNo(gNo);
            undoStack.gorevGecmisiniTemizle(gNo);
        }

        for (int i = hedefIndeks; i < projeSayisi - 1; i++) {
            projeler[i] = projeler[i + 1];
        }
        projeler[--projeSayisi] = null;
        verileriKaydet();
        return true;
    }

    public Proje[] getProjeler() {
        Proje[] sonuc = new Proje[projeSayisi];
        for (int i = 0; i < projeSayisi; i++) sonuc[i] = projeler[i];
        return sonuc;
    }

    public void projeOzetiniGuncelle(Proje proje) {
        if (proje == null) return;
        Gorev[] liste = gorevHashTablosu.projeyeGoreAra(proje.getProjeNo());
        if (liste.length == 0) {
            proje.setProjeDurumu(ProjeDurumu.YAPILACAK);
            return;
        }
        int tamamlanan = 0;
        int devamEden = 0;
        for (int i = 0; i < liste.length; i++) {
            if (liste[i].getGorevDurumu() == GorevDurumu.TAMAMLANDI) tamamlanan++;
            else if (liste[i].getGorevDurumu() == GorevDurumu.DEVAM_EDIYOR) devamEden++;
        }
        if (tamamlanan == liste.length) proje.setProjeDurumu(ProjeDurumu.TAMAMLANDI);
        else if (tamamlanan > 0 || devamEden > 0) proje.setProjeDurumu(ProjeDurumu.DEVAM_EDIYOR);
        else proje.setProjeDurumu(ProjeDurumu.YAPILACAK);
    }

    public GrupUyesi uyeEkle(String uyeAdi, String grupAdi) {
        uyeKapasiteKontrol();
        int yeniNo = uygunUyeNoBul();
        GrupUyesi yeni = new GrupUyesi(yeniNo, uyeAdi, grupAdi);
        uyeler[uyeSayisi++] = yeni;
        verileriKaydet();
        return yeni;
    }

    public GrupUyesi uyeEkle(String uyeAdi) {
        return uyeEkle(uyeAdi, "Grup A");
    }

    public boolean uyeSil(int uyeNo) {
        if (gorevHashTablosu.sorumluyaGoreAra(uyeNo).length > 0) {
            return false;
        }
        for (int i = 0; i < uyeSayisi; i++) {
            if (uyeler[i].getUyeNo() == uyeNo) {
                for (int j = i; j < uyeSayisi - 1; j++) uyeler[j] = uyeler[j + 1];
                uyeler[--uyeSayisi] = null;
                verileriKaydet();
                return true;
            }
        }
        return false;
    }

    public GrupUyesi[] getUyeler() {
        GrupUyesi[] sonuc = new GrupUyesi[uyeSayisi];
        for (int i = 0; i < uyeSayisi; i++) sonuc[i] = uyeler[i];
        return sonuc;
    }

    public GrupUyesi[] grubaGoreUyeler(String grupAdi) {
        if (grupAdi == null || grupAdi.trim().isEmpty()) {
            return getUyeler();
        }
        int sayac = 0;
        for (int i = 0; i < uyeSayisi; i++) {
            if (uyeler[i].getGrupAdi().equalsIgnoreCase(grupAdi.trim())) sayac++;
        }
        GrupUyesi[] sonuc = new GrupUyesi[sayac];
        int k = 0;
        for (int i = 0; i < uyeSayisi; i++) {
            if (uyeler[i].getGrupAdi().equalsIgnoreCase(grupAdi.trim())) sonuc[k++] = uyeler[i];
        }
        return sonuc;
    }

    public String[] grupAdlari() {
        String[] gecici = new String[projeSayisi + uyeSayisi + 8];
        int adet = 0;
        String[] varsayilanlar = {"Grup A", "Grup B", "Grup C", "Grup D", "Grup E", "Grup F"};
        for (int i = 0; i < varsayilanlar.length; i++) {
            adet = benzersizEkle(gecici, adet, varsayilanlar[i]);
        }
        for (int i = 0; i < projeSayisi; i++) {
            adet = benzersizEkle(gecici, adet, projeler[i].getGrupAdi());
        }
        for (int i = 0; i < uyeSayisi; i++) {
            adet = benzersizEkle(gecici, adet, uyeler[i].getGrupAdi());
        }
        String[] sonuc = new String[adet];
        for (int i = 0; i < adet; i++) sonuc[i] = gecici[i];
        return sonuc;
    }

    private int benzersizEkle(String[] dizi, int adet, String deger) {
        if (deger == null || deger.trim().isEmpty()) return adet;
        String temiz = deger.trim();
        for (int i = 0; i < adet; i++) {
            if (dizi[i].equalsIgnoreCase(temiz)) return adet;
        }
        dizi[adet] = temiz;
        return adet + 1;
    }

    public Gorev gorevEkle(Proje proje, String ad, String aciklama,
                           GrupUyesi sorumlu, String grupAdi, int oncelik,
                           LocalDate tarih, GorevDurumu durum) {
        if (proje == null || sorumlu == null) return null;
        int yeniNo = uygunGorevNoBul();
        Gorev yeni = new Gorev(yeniNo, proje, ad, aciklama, sorumlu, grupAdi, oncelik, tarih, durum);
        gorevListesi.ekle(yeni);
        gorevHashTablosu.ekle(yeni);
        if (yeni.getGorevDurumu() != GorevDurumu.TAMAMLANDI) {
            oncelikKuyrugu.insert(yeni);
        }
        projeOzetiniGuncelle(proje);
        verileriKaydet();
        return yeni;
    }

    public Gorev gorevSil(int gorevNo) {
        Gorev silinen = gorevListesi.sil(gorevNo);
        if (silinen != null) {
            gorevHashTablosu.sil(gorevNo);
            oncelikKuyrugu.removeByGorevNo(gorevNo);
            undoStack.gorevGecmisiniTemizle(gorevNo);
            projeOzetiniGuncelle(silinen.getProje());
            verileriKaydet();
        }
        return silinen;
    }

    public boolean gorevBilgileriniGuncelle(int gorevNo, String yeniAd, String aciklama,
                                             GrupUyesi sorumlu, String grupAdi,
                                             int oncelik, LocalDate tarih, GorevDurumu yeniDurum) {
        Gorev g = gorevHashTablosu.ara(gorevNo);
        if (g == null || sorumlu == null) return false;

        GorevDurumu eskiDurum = g.getGorevDurumu();
        if (yeniAd != null && !yeniAd.trim().isEmpty()) {
            g.setGorevAdi(yeniAd.trim());
        }
        g.setAciklama(aciklama);
        g.setSorumlu(sorumlu);
        g.setGrupAdi(grupAdi);
        g.setOncelik(oncelik);
        g.setTeslimTarihi(tarih);
        g.gorevGuncelle(yeniDurum);

        oncelikKuyrugu.removeByGorevNo(gorevNo);
        if (yeniDurum != GorevDurumu.TAMAMLANDI) {
            oncelikKuyrugu.insert(g);
        }

        if (eskiDurum != yeniDurum) {
            undoStack.push(new IslemKaydi(gorevNo, g.getGorevAdi(), eskiDurum, yeniDurum));
        }

        projeOzetiniGuncelle(g.getProje());
        verileriKaydet();
        return true;
    }

    public String geriAl() {
        while (!undoStack.isEmpty()) {
            IslemKaydi kayit = undoStack.pop();
            Gorev g = gorevHashTablosu.ara(kayit.gorevNo);
            if (g == null) continue;

            g.gorevGuncelle(kayit.eskiDurum);
            oncelikKuyrugu.removeByGorevNo(g.getGorevNo());
            if (kayit.eskiDurum != GorevDurumu.TAMAMLANDI) {
                oncelikKuyrugu.insert(g);
            }
            projeOzetiniGuncelle(g.getProje());
            verileriKaydet();
            return "Geri alındı: " + g.getFormatliKod() + " (" + kayit.yeniDurum + " -> " + kayit.eskiDurum + ")";
        }
        return null;
    }

    public Gorev gorevAra(int gorevNo) { return gorevHashTablosu.ara(gorevNo); }
    public Gorev[] projeyeGoreGorevler(int projeNo) { return gorevHashTablosu.projeyeGoreAra(projeNo); }
    public Gorev[] sorumluyaGoreGorevler(int uyeNo) { return gorevHashTablosu.sorumluyaGoreAra(uyeNo); }
    public Gorev[] durumaGoreGorevler(GorevDurumu durum) { return gorevHashTablosu.durumaGoreAra(durum); }
    public Gorev[] gecikenGorevler() { return gorevHashTablosu.gecikenGorevleriAra(); }
    public Gorev[] onceligeGoreSirala() { return TaskPriorityQueue.sirala(gorevListesi.tumGorevler(), SiralamaKriteri.ONCELIK); }
    public Gorev[] teslimTarihineGoreSirala() { return TaskPriorityQueue.sirala(gorevListesi.tumGorevler(), SiralamaKriteri.TESLIM_TARIHI); }
    public Gorev[] getTumGorevler() { return gorevListesi.tumGorevler(); }
    public int gorevSayisi() { return gorevListesi.getBoyut(); }
}

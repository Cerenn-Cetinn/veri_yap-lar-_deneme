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
    private int sorumluNoSayac = 0;
    private int gorevNoSayac = 0;

    private final GorevLinkedList gorevListesi = new GorevLinkedList();
    private final GorevHashTablosu gorevHashTablosu = new GorevHashTablosu();
    private final TaskPriorityQueue oncelikKuyrugu = new TaskPriorityQueue();
    private final UndoStack undoStack = new UndoStack();

    private Proje[] projeler = new Proje[10];
    private int projeSayisi = 0;

    private GrupUyesi[] uyeler = new GrupUyesi[10];
    private int uyeSayisi = 0;

    private GrupSorumlusu[] sorumlular = new GrupSorumlusu[10];
    private int sorumluSayisi = 0;

    private VeriDeposu veriDeposu;
    private boolean yuklemeModu = false;

    public void veriDeposuBagla(VeriDeposu depo) {
        this.veriDeposu = depo;
        if (depo != null) {
            depo.yukle(this);
        }
    }

    public void verileriKaydet() {
        if (!yuklemeModu && veriDeposu != null) {
            veriDeposu.kaydet(this);
        }
    }

    public void setYuklemeModu(boolean yuklemeModu) {
        this.yuklemeModu = yuklemeModu;
    }

    public int getProjeNoSayac() { return projeNoSayac; }
    public int getUyeNoSayac() { return uyeNoSayac; }
    public int getSorumluNoSayac() { return sorumluNoSayac; }
    public int getGorevNoSayac() { return gorevNoSayac; }

    public void sayaclariAyarla(int p, int u, int s, int g) {
        this.projeNoSayac = p;
        this.uyeNoSayac = u;
        this.sorumluNoSayac = s;
        this.gorevNoSayac = g;
    }

    public void projeYukle(int no, String ad, ProjeDurumu durum) {
        projeKapasiteKontrol();
        Proje p = new Proje(no, ad);
        p.setProjeDurumu(durum);
        projeler[projeSayisi++] = p;
        if (no > projeNoSayac) projeNoSayac = no;
    }

    public void uyeYukle(int no, String ad) {
        uyeKapasiteKontrol();
        uyeler[uyeSayisi++] = new GrupUyesi(no, ad);
        if (no > uyeNoSayac) uyeNoSayac = no;
    }

    public void sorumluYukle(int no, String ad) {
        sorumluKapasiteKontrol();
        sorumlular[sorumluSayisi++] = new GrupSorumlusu(no, ad);
        if (no > sorumluNoSayac) sorumluNoSayac = no;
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

    public void gorevYukle(int gorevNo, int projeNo, String ad, String aciklama,
                           LocalDate tarih, GorevDurumu durum, int oncelik, int uyeNo, int sorumluNo) {
        Proje p = projeBul(projeNo);
        GrupUyesi u = uyeBul(uyeNo);
        GrupSorumlusu s = sorumluBul(sorumluNo);
        Gorev g = new Gorev(gorevNo, p, ad, aciklama, tarih, durum, oncelik, u, s);
        gorevListesi.ekle(g);
        gorevHashTablosu.ekle(g);
        if (durum != GorevDurumu.TAMAMLANDI) {
            oncelikKuyrugu.insert(g);
        }
        if (gorevNo > gorevNoSayac) gorevNoSayac = gorevNo;
        projeOzetiniGuncelle(p);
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

    private void sorumluKapasiteKontrol() {
        if (sorumluSayisi >= sorumlular.length) {
            GrupSorumlusu[] yeni = new GrupSorumlusu[sorumlular.length * 2];
            for (int i = 0; i < sorumluSayisi; i++) yeni[i] = sorumlular[i];
            sorumlular = yeni;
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

    private GrupSorumlusu sorumluBul(int sorumluNo) {
        for (int i = 0; i < sorumluSayisi; i++) {
            if (sorumlular[i].getSorumluNo() == sorumluNo) return sorumlular[i];
        }
        return null;
    }

    public Proje projeEkle(String projeAdi) {
        projeKapasiteKontrol();
        projeNoSayac++;
        Proje yeni = new Proje(projeNoSayac, projeAdi);
        projeler[projeSayisi++] = yeni;
        verileriKaydet();
        return yeni;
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

    public String projeOzetiMetni(Proje proje) {
        if (proje == null) return "Seçili proje yok";
        projeOzetiniGuncelle(proje);
        Gorev[] liste = gorevHashTablosu.projeyeGoreAra(proje.getProjeNo());
        int yapilacak = 0, devam = 0, tamam = 0, geciken = 0;
        for (int i = 0; i < liste.length; i++) {
            Gorev g = liste[i];
            if (g.getGorevDurumu() == GorevDurumu.TAMAMLANDI) {
                tamam++;
            } else if (g.gecikmisMi()) {
                geciken++;
            } else if (g.getGorevDurumu() == GorevDurumu.YAPILACAK) {
                yapilacak++;
            } else {
                devam++;
            }
        }
        return proje.getProjeAdi() + " (" + proje.getProjeDurumu() + ") | Toplam: " + liste.length
                + " | Yapılacak: " + yapilacak + " | Devam Ediyor: " + devam
                + " | Tamamlandı: " + tamam + " | Geciken: " + geciken;
    }

    private int uygunUyeNoBul() {
        int no = 1;
        while (uyeBul(no) != null) {
            no++;
        }
        if (no > uyeNoSayac) {
            uyeNoSayac = no;
        }
        return no;
    }

    public GrupUyesi uyeEkle(String uyeAdi) {
        uyeKapasiteKontrol();
        int yeniNo = uygunUyeNoBul();
        GrupUyesi yeni = new GrupUyesi(yeniNo, uyeAdi);
        uyeler[uyeSayisi++] = yeni;
        verileriKaydet();
        return yeni;
    }

    public boolean uyeSil(int uyeNo) {
        if (gorevHashTablosu.uyeyeGoreAra(uyeNo).length > 0) {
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

    private int uygunSorumluNoBul() {
        int no = 1;
        while (sorumluBul(no) != null) {
            no++;
        }
        if (no > sorumluNoSayac) {
            sorumluNoSayac = no;
        }
        return no;
    }

    public GrupSorumlusu sorumluEkle(String sorumluAdi) {
        sorumluKapasiteKontrol();
        int yeniNo = uygunSorumluNoBul();
        GrupSorumlusu yeni = new GrupSorumlusu(yeniNo, sorumluAdi);
        sorumlular[sorumluSayisi++] = yeni;
        verileriKaydet();
        return yeni;
    }

    public boolean sorumluSil(int sorumluNo) {
        if (gorevHashTablosu.sorumluyaGoreAra(sorumluNo).length > 0) {
            return false;
        }
        for (int i = 0; i < sorumluSayisi; i++) {
            if (sorumlular[i].getSorumluNo() == sorumluNo) {
                for (int j = i; j < sorumluSayisi - 1; j++) sorumlular[j] = sorumlular[j + 1];
                sorumlular[--sorumluSayisi] = null;
                verileriKaydet();
                return true;
            }
        }
        return false;
    }

    public GrupSorumlusu[] getSorumlular() {
        GrupSorumlusu[] sonuc = new GrupSorumlusu[sorumluSayisi];
        for (int i = 0; i < sorumluSayisi; i++) sonuc[i] = sorumlular[i];
        return sonuc;
    }

    private int uygunGorevNoBul() {
        int no = 1;
        while (gorevHashTablosu.ara(no) != null) {
            no++;
        }
        if (no > gorevNoSayac) {
            gorevNoSayac = no;
        }
        return no;
    }

    public Gorev gorevEkle(Proje proje, String ad, String aciklama, LocalDate tarih,
                           GorevDurumu durum, int oncelik, GrupUyesi ekipUyesi, GrupSorumlusu sorumlu) {
        if (proje == null || ekipUyesi == null || sorumlu == null) return null;
        int yeniNo = uygunGorevNoBul();
        Gorev yeni = new Gorev(yeniNo, proje, ad, aciklama, tarih, durum, oncelik, ekipUyesi, sorumlu);
        gorevListesi.ekle(yeni);
        gorevHashTablosu.ekle(yeni);
        if (durum != GorevDurumu.TAMAMLANDI) {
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

    public boolean gorevBilgileriniGuncelle(int gorevNo, String aciklama, GrupUyesi ekipUyesi,
                                             GrupSorumlusu sorumlu, int oncelik,
                                             LocalDate tarih, GorevDurumu yeniDurum) {
        Gorev g = gorevHashTablosu.ara(gorevNo);
        if (g == null || ekipUyesi == null || sorumlu == null) return false;

        GorevDurumu eskiDurum = g.getGorevDurumu();
        g.setAciklama(aciklama);
        g.setEkipUyesi(ekipUyesi);
        g.setSorumlu(sorumlu);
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
            return "Geri alındı: #" + g.getGorevNo() + " (" + kayit.yeniDurum + " -> " + kayit.eskiDurum + ")";
        }
        return null;
    }

    public Gorev gorevAra(int gorevNo) { return gorevHashTablosu.ara(gorevNo); }
    public Gorev[] projeyeGoreGorevler(int projeNo) { return gorevHashTablosu.projeyeGoreAra(projeNo); }
    public Gorev[] uyeyeGoreGorevler(int uyeNo) { return gorevHashTablosu.uyeyeGoreAra(uyeNo); }
    public Gorev[] sorumluyaGoreGorevler(int sorumluNo) { return gorevHashTablosu.sorumluyaGoreAra(sorumluNo); }
    public Gorev[] durumaGoreGorevler(GorevDurumu durum) { return gorevHashTablosu.durumaGoreAra(durum); }
    public Gorev[] gecikenGorevler() { return gorevHashTablosu.gecikenGorevleriAra(); }
    public Gorev[] onceligeGoreSirala() { return TaskPriorityQueue.sirala(gorevListesi.tumGorevler(), SiralamaKriteri.ONCELIK); }
    public Gorev[] teslimTarihineGoreSirala() { return TaskPriorityQueue.sirala(gorevListesi.tumGorevler(), SiralamaKriteri.TESLIM_TARIHI); }
    public Gorev[] getTumGorevler() { return gorevListesi.tumGorevler(); }
    public int gorevSayisi() { return gorevListesi.getBoyut(); }
}

package model;

import datastructures.GorevHashTablosu;
import datastructures.GorevLinkedList;
import datastructures.TaskPriorityQueue;
import datastructures.UndoStack;
import datastructures.UndoStack.IslemKaydi;
import datastructures.UndoStack.IslemTipi;

import java.time.LocalDate;

public class Grup {
    private final String grupAdi;
    private int gorevNoSayac = 0;
    private int uyeNoSayac = 0;

    // 4 ekip üyesinin sıfırdan yazdığı veri yapıları
    private final GorevLinkedList gorevListesi = new GorevLinkedList();
    private final GorevHashTablosu gorevHashTablosu = new GorevHashTablosu();
    private final TaskPriorityQueue oncelikKuyrugu = new TaskPriorityQueue();
    private final UndoStack undoStack = new UndoStack();

    // Üyeler için kendi dinamik dizimiz (ArrayList kullanılmadı)
    private GrupUyesi[] uyeler = new GrupUyesi[10];
    private int uyeSayisi = 0;

    public Grup(String grupAdi) {
        this.grupAdi = grupAdi;
    }

    public String getGrupAdi() {
        return grupAdi;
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
        return yeniUye;
    }

    public boolean uyeSil(int uyeNo) {
        for (int i = 0; i < uyeSayisi; i++) {
            if (uyeler[i].getUyeNo() == uyeNo) {
                for (int j = i; j < uyeSayisi - 1; j++) {
                    uyeler[j] = uyeler[j + 1];
                }
                uyeler[uyeSayisi - 1] = null;
                uyeSayisi--;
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

    // --- GÖREV CRUD İŞLEMLERİ ---
    public Gorev gorevEkle(String gorevAdi, LocalDate teslimTarihi,
                           GorevDurumu durum, int oncelik, GrupUyesi sorumlu) {
        gorevNoSayac++;
        Gorev yeni = new Gorev(gorevNoSayac, gorevAdi, teslimTarihi, durum, oncelik, sorumlu);

        gorevListesi.ekle(yeni);
        gorevHashTablosu.ekle(yeni);
        if (yeni.getGorevDurumu() != GorevDurumu.BITTI) {
            oncelikKuyrugu.insert(yeni);
        }

        undoStack.push(new IslemKaydi(
                IslemTipi.EKLE, yeni, null,
                "Görev eklendi: #" + yeni.getGorevNo() + " - " + yeni.getGorevAdi()
        ));
        return yeni;
    }

    public Gorev gorevSil(int gorevNo) {
        Gorev silinen = gorevListesi.sil(gorevNo);
        if (silinen != null) {
            gorevHashTablosu.sil(gorevNo);
            oncelikKuyrugu.removeByGorevNo(gorevNo);
            undoStack.push(new IslemKaydi(
                    IslemTipi.SIL, silinen, silinen.getGorevDurumu(),
                    "Görev silindi: #" + silinen.getGorevNo() + " - " + silinen.getGorevAdi()
            ));
        }
        return silinen;
    }

    public boolean gorevDurumuGuncelle(int gorevNo, GorevDurumu yeniDurum) {
        Gorev gorev = gorevHashTablosu.ara(gorevNo); // O(1) Hash Table erişimi
        if (gorev == null) return false;

        GorevDurumu eskiDurum = gorev.getGorevDurumu();
        if (eskiDurum == yeniDurum) return true;

        gorev.gorevGuncelle(yeniDurum);

        if (yeniDurum == GorevDurumu.BITTI) {
            oncelikKuyrugu.removeByGorevNo(gorevNo);
        } else if (eskiDurum == GorevDurumu.BITTI) {
            oncelikKuyrugu.insert(gorev);
        }

        undoStack.push(new IslemKaydi(
                IslemTipi.DURUM_GUNCELLE, gorev, eskiDurum,
                "Durum güncellendi: #" + gorevNo + " (" + eskiDurum + " -> " + yeniDurum + ")"
        ));
        return true;
    }

    // --- GERİ ALMA (STACK) ---
    public String geriAl() {
        IslemKaydi sonIslem = undoStack.pop();
        if (sonIslem == null) {
            return null;
        }

        Gorev g = sonIslem.gorev;
        switch (sonIslem.tip) {
            case EKLE:
                gorevListesi.sil(g.getGorevNo());
                gorevHashTablosu.sil(g.getGorevNo());
                oncelikKuyrugu.removeByGorevNo(g.getGorevNo());
                return "Geri alındı (Ekleme iptal): #" + g.getGorevNo() + " " + g.getGorevAdi();

            case SIL:
                gorevListesi.ekle(g);
                gorevHashTablosu.ekle(g);
                if (g.getGorevDurumu() != GorevDurumu.BITTI) {
                    oncelikKuyrugu.insert(g);
                }
                return "Geri alındı (Silinen görev geri yüklendi): #" + g.getGorevNo() + " " + g.getGorevAdi();

            case DURUM_GUNCELLE:
                GorevDurumu mevcut = g.getGorevDurumu();
                g.gorevGuncelle(sonIslem.eskiDurum);
                if (sonIslem.eskiDurum == GorevDurumu.BITTI) {
                    oncelikKuyrugu.removeByGorevNo(g.getGorevNo());
                } else if (mevcut == GorevDurumu.BITTI) {
                    oncelikKuyrugu.insert(g);
                }
                return "Geri alındı (Durum eski haline döndü): #" + g.getGorevNo() + " -> " + sonIslem.eskiDurum;

            default:
                return null;
        }
    }

    // --- SORGULAMA VE SIRALAMA ---
    public Gorev gorevAra(int gorevNo) {
        return gorevHashTablosu.ara(gorevNo); // O(1) Hash Table
    }

    public Gorev[] gorevAra(String gorevAdi) {
        return gorevListesi.ara(gorevAdi); // Doubly Linked List
    }

    public Gorev[] uyeyeGoreGorevler(int uyeNo) {
        return gorevHashTablosu.uyeyeGoreAra(uyeNo); // Hash Table
    }

    public Gorev enAcilGorev() {
        return oncelikKuyrugu.peek(); // O(1) Min-Heap
    }

    public Gorev[] oncelikSiraliGorevler() {
        return oncelikKuyrugu.siraliListe(); // Min-Heap
    }

    public Gorev[] getTumGorevler() {
        return gorevListesi.tumGorevler(); // Doubly Linked List
    }

    public int gorevSayisi() {
        return gorevListesi.getBoyut();
    }

    public int undoSayisi() {
        return undoStack.getSize();
    }
}

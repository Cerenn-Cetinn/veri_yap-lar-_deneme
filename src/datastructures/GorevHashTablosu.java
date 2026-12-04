package datastructures;

import model.Gorev;

public class GorevHashTablosu {
    private static class Dugum {
        int gorevNo;
        Gorev gorev;
        Dugum sonraki;

        Dugum(int gorevNo, Gorev gorev) {
            this.gorevNo = gorevNo;
            this.gorev = gorev;
            this.sonraki = null;
        }
    }

    private final Dugum[] tablo;

    public GorevHashTablosu() {
        this(16);
    }

    public GorevHashTablosu(int kapasite) {
        this.tablo = new Dugum[kapasite];
    }

    private int hashHesapla(int anahtar) {
        int mod = anahtar % tablo.length;
        return (mod < 0) ? -mod : mod;
    }

    public void ekle(Gorev gorev) {
        int indeks = hashHesapla(gorev.getGorevNo());
        Dugum gecici = tablo[indeks];

        while (gecici != null) {
            if (gecici.gorevNo == gorev.getGorevNo()) {
                gecici.gorev = gorev;
                return;
            }
            gecici = gecici.sonraki;
        }

        Dugum yeni = new Dugum(gorev.getGorevNo(), gorev);
        yeni.sonraki = tablo[indeks];
        tablo[indeks] = yeni;
    }

    // Ortalama O(1) görev sorgulama
    public Gorev ara(int gorevNo) {
        int indeks = hashHesapla(gorevNo);
        Dugum gecici = tablo[indeks];

        while (gecici != null) {
            if (gecici.gorevNo == gorevNo) {
                return gecici.gorev;
            }
            gecici = gecici.sonraki;
        }
        return null;
    }

    public boolean sil(int gorevNo) {
        int indeks = hashHesapla(gorevNo);
        Dugum gecici = tablo[indeks];
        Dugum onceki = null;

        while (gecici != null) {
            if (gecici.gorevNo == gorevNo) {
                if (onceki == null) {
                    tablo[indeks] = gecici.sonraki;
                } else {
                    onceki.sonraki = gecici.sonraki;
                }
                return true;
            }
            onceki = gecici;
            gecici = gecici.sonraki;
        }
        return false;
    }

    // Üye numarasına göre görev sorgulama (hazır koleksiyon kullanmadan)
    public Gorev[] uyeyeGoreAra(int uyeNo) {
        int sayac = 0;
        for (int i = 0; i < tablo.length; i++) {
            Dugum gecici = tablo[i];
            while (gecici != null) {
                if (gecici.gorev.getSorumlu() != null &&
                        gecici.gorev.getSorumlu().getUyeNo() == uyeNo) {
                    sayac++;
                }
                gecici = gecici.sonraki;
            }
        }

        Gorev[] sonuclar = new Gorev[sayac];
        int indeks = 0;
        for (int i = 0; i < tablo.length; i++) {
            Dugum gecici = tablo[i];
            while (gecici != null) {
                if (gecici.gorev.getSorumlu() != null &&
                        gecici.gorev.getSorumlu().getUyeNo() == uyeNo) {
                    sonuclar[indeks++] = gecici.gorev;
                }
                gecici = gecici.sonraki;
            }
        }
        return sonuclar;
    }
}

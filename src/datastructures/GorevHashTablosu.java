package datastructures;

import model.Gorev;
import model.GorevDurumu;

public class GorevHashTablosu {
    private static class Dugum {
        int gorevNo;
        Gorev gorev;
        Dugum sonraki;

        Dugum(int gorevNo, Gorev gorev) {
            this.gorevNo = gorevNo;
            this.gorev = gorev;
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

    public Gorev ara(int gorevNo) {
        int indeks = hashHesapla(gorevNo);
        Dugum gecici = tablo[indeks];
        while (gecici != null) {
            if (gecici.gorevNo == gorevNo) return gecici.gorev;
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
                if (onceki == null) tablo[indeks] = gecici.sonraki;
                else onceki.sonraki = gecici.sonraki;
                return true;
            }
            onceki = gecici;
            gecici = gecici.sonraki;
        }
        return false;
    }

    public Gorev[] projeyeGoreAra(int projeNo) {
        int sayac = 0;
        for (int i = 0; i < tablo.length; i++) {
            for (Dugum d = tablo[i]; d != null; d = d.sonraki) {
                if (d.gorev.getProje() != null && d.gorev.getProje().getProjeNo() == projeNo) sayac++;
            }
        }
        Gorev[] sonuclar = new Gorev[sayac];
        int k = 0;
        for (int i = 0; i < tablo.length; i++) {
            for (Dugum d = tablo[i]; d != null; d = d.sonraki) {
                if (d.gorev.getProje() != null && d.gorev.getProje().getProjeNo() == projeNo) sonuclar[k++] = d.gorev;
            }
        }
        return sonuclar;
    }

    public Gorev[] uyeyeGoreAra(int uyeNo) {
        int sayac = 0;
        for (int i = 0; i < tablo.length; i++) {
            for (Dugum d = tablo[i]; d != null; d = d.sonraki) {
                if (d.gorev.getEkipUyesi() != null && d.gorev.getEkipUyesi().getUyeNo() == uyeNo) sayac++;
            }
        }
        Gorev[] sonuclar = new Gorev[sayac];
        int k = 0;
        for (int i = 0; i < tablo.length; i++) {
            for (Dugum d = tablo[i]; d != null; d = d.sonraki) {
                if (d.gorev.getEkipUyesi() != null && d.gorev.getEkipUyesi().getUyeNo() == uyeNo) sonuclar[k++] = d.gorev;
            }
        }
        return sonuclar;
    }

    public Gorev[] sorumluyaGoreAra(int sorumluNo) {
        int sayac = 0;
        for (int i = 0; i < tablo.length; i++) {
            for (Dugum d = tablo[i]; d != null; d = d.sonraki) {
                if (d.gorev.getSorumlu() != null && d.gorev.getSorumlu().getSorumluNo() == sorumluNo) sayac++;
            }
        }
        Gorev[] sonuclar = new Gorev[sayac];
        int k = 0;
        for (int i = 0; i < tablo.length; i++) {
            for (Dugum d = tablo[i]; d != null; d = d.sonraki) {
                if (d.gorev.getSorumlu() != null && d.gorev.getSorumlu().getSorumluNo() == sorumluNo) sonuclar[k++] = d.gorev;
            }
        }
        return sonuclar;
    }

    public Gorev[] durumaGoreAra(GorevDurumu durum) {
        int sayac = 0;
        for (int i = 0; i < tablo.length; i++) {
            for (Dugum d = tablo[i]; d != null; d = d.sonraki) {
                if (!d.gorev.gecikmisMi() && d.gorev.getGorevDurumu() == durum) sayac++;
            }
        }
        Gorev[] sonuclar = new Gorev[sayac];
        int k = 0;
        for (int i = 0; i < tablo.length; i++) {
            for (Dugum d = tablo[i]; d != null; d = d.sonraki) {
                if (!d.gorev.gecikmisMi() && d.gorev.getGorevDurumu() == durum) sonuclar[k++] = d.gorev;
            }
        }
        return sonuclar;
    }

    public Gorev[] gecikenGorevleriAra() {
        int sayac = 0;
        for (int i = 0; i < tablo.length; i++) {
            for (Dugum d = tablo[i]; d != null; d = d.sonraki) {
                if (d.gorev.gecikmisMi()) sayac++;
            }
        }
        Gorev[] sonuclar = new Gorev[sayac];
        int k = 0;
        for (int i = 0; i < tablo.length; i++) {
            for (Dugum d = tablo[i]; d != null; d = d.sonraki) {
                if (d.gorev.gecikmisMi()) sonuclar[k++] = d.gorev;
            }
        }
        return sonuclar;
    }
}

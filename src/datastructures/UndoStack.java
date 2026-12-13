package datastructures;

import model.GorevDurumu;

public class UndoStack {

    public static class IslemKaydi {
        public int gorevNo;
        public String gorevAdi;
        public GorevDurumu eskiDurum;
        public GorevDurumu yeniDurum;

        public IslemKaydi(int gorevNo, String gorevAdi, GorevDurumu eskiDurum, GorevDurumu yeniDurum) {
            this.gorevNo = gorevNo;
            this.gorevAdi = gorevAdi;
            this.eskiDurum = eskiDurum;
            this.yeniDurum = yeniDurum;
        }
    }

    private static class Node {
        IslemKaydi kayit;
        Node next;

        Node(IslemKaydi kayit) {
            this.kayit = kayit;
        }
    }

    private Node top;
    private int size = 0;

    public void push(IslemKaydi kayit) {
        Node yeni = new Node(kayit);
        yeni.next = top;
        top = yeni;
        size++;
    }

    public IslemKaydi pop() {
        if (isEmpty()) return null;
        IslemKaydi data = top.kayit;
        top = top.next;
        size--;
        return data;
    }

    // Silinen goreve ait eski kayitlari yigindan temizler
    public void gorevGecmisiniTemizle(int gorevNo) {
        while (top != null && top.kayit.gorevNo == gorevNo) {
            top = top.next;
            size--;
        }
        Node gecici = top;
        while (gecici != null && gecici.next != null) {
            if (gecici.next.kayit.gorevNo == gorevNo) {
                gecici.next = gecici.next.next;
                size--;
            } else {
                gecici = gecici.next;
            }
        }
    }

    public IslemKaydi[] tumKayitlarAlttanUste() {
        IslemKaydi[] dizi = new IslemKaydi[size];
        int indeks = size - 1;
        Node gecici = top;
        while (gecici != null && indeks >= 0) {
            dizi[indeks--] = gecici.kayit;
            gecici = gecici.next;
        }
        return dizi;
    }

    public boolean isEmpty() {
        return top == null;
    }

    public int getSize() {
        return size;
    }
}

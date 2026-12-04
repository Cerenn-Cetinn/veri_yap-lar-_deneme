package datastructures;

import model.GorevDurumu;

public class UndoStack {

    public static class IslemKaydi {
        public final int gorevNo;
        public final String gorevAdi;
        public final GorevDurumu eskiDurum;
        public final GorevDurumu yeniDurum;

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
        Node newNode = new Node(kayit);
        newNode.next = top;
        top = newNode;
        size++;
    }

    public IslemKaydi pop() {
        if (isEmpty()) return null;
        IslemKaydi data = top.kayit;
        top = top.next;
        size--;
        return data;
    }

    public IslemKaydi peek() {
        return isEmpty() ? null : top.kayit;
    }

    // Silinen bir göreve ait tüm geçersiz işlem geçmişini yığından temizler
    public int gorevGecmisiniTemizle(int gorevNo) {
        int silinenSayisi = 0;
        while (top != null && top.kayit.gorevNo == gorevNo) {
            top = top.next;
            size--;
            silinenSayisi++;
        }

        Node gecici = top;
        while (gecici != null && gecici.next != null) {
            if (gecici.next.kayit.gorevNo == gorevNo) {
                gecici.next = gecici.next.next;
                size--;
                silinenSayisi++;
            } else {
                gecici = gecici.next;
            }
        }
        return silinenSayisi;
    }

    // Kalıcı kayıt için yığını alttan üste doğru dizi olarak döndürür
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

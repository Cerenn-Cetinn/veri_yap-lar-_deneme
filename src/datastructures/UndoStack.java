package datastructures;

import model.Gorev;
import model.GorevDurumu;

public class UndoStack {

    public enum IslemTipi {
        EKLE,
        SIL,
        DURUM_GUNCELLE
    }

    public static class IslemKaydi {
        public final IslemTipi tip;
        public final Gorev gorev;
        public final GorevDurumu eskiDurum;
        public final String aciklama;

        public IslemKaydi(IslemTipi tip, Gorev gorev, GorevDurumu eskiDurum, String aciklama) {
            this.tip = tip;
            this.gorev = gorev;
            this.eskiDurum = eskiDurum;
            this.aciklama = aciklama;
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

    public boolean isEmpty() {
        return top == null;
    }

    public int getSize() {
        return size;
    }
}

package datastructures;

import model.Gorev;

public class GorevLinkedList {
    private static class Node {
        Gorev veri;
        Node onceki;
        Node sonraki;

        Node(Gorev veri) {
            this.veri = veri;
        }
    }

    private Node head;
    private Node tail;
    private int boyut = 0;

    // Sona O(1) ekleme
    public void ekle(Gorev gorev) {
        Node yeni = new Node(gorev);
        if (head == null) {
            head = tail = yeni;
        } else {
            tail.sonraki = yeni;
            yeni.onceki = tail;
            tail = yeni;
        }
        boyut++;
    }

    // Görev numarasına göre silme ve silinen görevi döndürme
    public Gorev sil(int gorevNo) {
        Node gecici = head;
        while (gecici != null) {
            if (gecici.veri.getGorevNo() == gorevNo) {
                if (gecici.onceki != null) {
                    gecici.onceki.sonraki = gecici.sonraki;
                } else {
                    head = gecici.sonraki;
                }

                if (gecici.sonraki != null) {
                    gecici.sonraki.onceki = gecici.onceki;
                } else {
                    tail = gecici.onceki;
                }

                boyut--;
                return gecici.veri;
            }
            gecici = gecici.sonraki;
        }
        return null;
    }

    public Gorev ara(int gorevNo) {
        Node gecici = head;
        while (gecici != null) {
            if (gecici.veri.getGorevNo() == gorevNo) {
                return gecici.veri;
            }
            gecici = gecici.sonraki;
        }
        return null;
    }

    public Gorev[] ara(String gorevAdi) {
        int eslesenSayisi = 0;
        String aranan = gorevAdi.toLowerCase();
        Node gecici = head;
        while (gecici != null) {
            if (gecici.veri.getGorevAdi().toLowerCase().contains(aranan)) {
                eslesenSayisi++;
            }
            gecici = gecici.sonraki;
        }

        Gorev[] sonuclar = new Gorev[eslesenSayisi];
        int indeks = 0;
        gecici = head;
        while (gecici != null) {
            if (gecici.veri.getGorevAdi().toLowerCase().contains(aranan)) {
                sonuclar[indeks++] = gecici.veri;
            }
            gecici = gecici.sonraki;
        }
        return sonuclar;
    }

    public Gorev[] tumGorevler() {
        Gorev[] dizi = new Gorev[boyut];
        int indeks = 0;
        Node gecici = head;
        while (gecici != null) {
            dizi[indeks++] = gecici.veri;
            gecici = gecici.sonraki;
        }
        return dizi;
    }

    public int getBoyut() {
        return boyut;
    }
}

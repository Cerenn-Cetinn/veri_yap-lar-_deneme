import model.GorevDurumu;
import model.Grup;
import model.GrupUyesi;
import ui.GorevTakipArayuzu;

import javax.swing.*;
import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        Grup grup = new Grup("VY-006 Proje Ekibi");

        // Ekip üyeleri
        GrupUyesi ceren = grup.uyeEkle("Ceren Çetin");
        GrupUyesi ebrar = grup.uyeEkle("Ebrar Gökçe Bahşi");
        GrupUyesi gul = grup.uyeEkle("Gül Çevik");
        GrupUyesi ibrahim = grup.uyeEkle("İbrahim Halil Yıldırım");

        // Örnek başlangıç görevleri
        grup.gorevEkle("Hash Table Görev ve Üye Sorgulama", LocalDate.of(2026, 12, 12), GorevDurumu.YAPILIYOR, 1, ceren);
        grup.gorevEkle("Priority Queue Min-Heap Sıralaması", LocalDate.of(2026, 12, 14), GorevDurumu.YAPILIYOR, 1, ebrar);
        grup.gorevEkle("Undo Stack Geri Alma Mekanizması", LocalDate.of(2026, 12, 16), GorevDurumu.BASLAMADI, 2, gul);
        grup.gorevEkle("Doubly Linked List CRUD İşlemleri", LocalDate.of(2026, 12, 18), GorevDurumu.BASLAMADI, 3, ibrahim);

        SwingUtilities.invokeLater(() -> {
            GorevTakipArayuzu arayuz = new GorevTakipArayuzu(grup);
            arayuz.setVisible(true);
        });
    }
}

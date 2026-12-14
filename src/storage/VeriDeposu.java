package storage;

import datastructures.UndoStack.IslemKaydi;
import model.Gorev;
import model.GorevDurumu;
import model.Grup;
import model.GrupUyesi;
import model.Kullanici;
import model.Proje;
import model.ProjeDurumu;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Scanner;

public class VeriDeposu {
    private final File dosya;

    public VeriDeposu(String dosyaAdi) {
        this.dosya = new File(dosyaAdi);
    }

    private String temizle(String s) {
        if (s == null) return "";
        return s.replace(";", ",").replace("\n", " ").replace("\r", "");
    }

    public void kaydet(Grup grup) {
        try (FileWriter fw = new FileWriter(dosya, StandardCharsets.UTF_8)) {
            fw.write("SAYAC;" + grup.getProjeNoSayac() + ";" + grup.getUyeNoSayac() + ";" + grup.getGorevNoSayac() + "\n");
            fw.write("OTURUM;" + temizle(grup.getHatirlananEposta()) + ";" + grup.isBeniHatirla() + "\n");

            for (Kullanici k : grup.getKullanicilar()) {
                fw.write("HESAP;" + temizle(k.getAdSoyad()) + ";" + temizle(k.getEposta()) + ";"
                        + temizle(k.getSifre()) + ";" + temizle(k.getRol()) + "\n");
            }

            for (Proje p : grup.getProjeler()) {
                fw.write("PROJE;" + p.getProjeNo() + ";" + temizle(p.getProjeAdi()) + ";"
                        + temizle(p.getGrupAdi()) + ";" + p.getProjeDurumu().name() + "\n");
            }

            for (GrupUyesi u : grup.getUyeler()) {
                fw.write("UYE;" + u.getUyeNo() + ";" + temizle(u.getUyeAdi()) + ";" + temizle(u.getGrupAdi()) + "\n");
            }

            for (Gorev g : grup.getTumGorevler()) {
                int pNo = (g.getProje() != null) ? g.getProje().getProjeNo() : -1;
                int uNo = (g.getSorumlu() != null) ? g.getSorumlu().getUyeNo() : -1;
                fw.write("GOREV;" + g.getGorevNo() + ";" + pNo + ";"
                        + temizle(g.getGorevAdi()) + ";" + temizle(g.getAciklama()) + ";"
                        + g.getTeslimTarihi() + ";" + g.getGorevDurumu().name() + ";"
                        + g.getOncelik() + ";" + uNo + ";" + temizle(g.getGrupAdi()) + "\n");
            }

            for (IslemKaydi k : grup.getUndoKayitlariAlttanUste()) {
                fw.write("UNDO;" + k.gorevNo + ";" + temizle(k.gorevAdi) + ";"
                        + k.eskiDurum.name() + ";" + k.yeniDurum.name() + "\n");
            }
        } catch (IOException e) {
            System.out.println("Kaydetme hatasi: " + e.getMessage());
        }
    }

    public void yukle(Grup grup) {
        if (!dosya.exists()) {
            ornekVeriOlustur(grup);
            kaydet(grup);
            return;
        }

        grup.setYuklemeModu(true);
        try (Scanner sc = new Scanner(dosya, StandardCharsets.UTF_8)) {
            while (sc.hasNextLine()) {
                String satir = sc.nextLine();
                if (satir.isEmpty()) continue;

                String[] p = satir.split(";", -1);
                if (p[0].equals("SAYAC") && p.length >= 4) {
                    grup.sayaclariAyarla(
                            Integer.parseInt(p[1]),
                            Integer.parseInt(p[2]),
                            Integer.parseInt(p[3])
                    );
                } else if (p[0].equals("OTURUM") && p.length >= 3) {
                    grup.oturumAyarla(p[1], Boolean.parseBoolean(p[2]));
                } else if (p[0].equals("HESAP") && p.length >= 5) {
                    grup.kullaniciYukle(p[1], p[2], p[3], p[4]);
                } else if (p[0].equals("PROJE") && p.length >= 5) {
                    grup.projeYukle(Integer.parseInt(p[1]), p[2], p[3], ProjeDurumu.valueOf(p[4]));
                } else if (p[0].equals("UYE") && p.length >= 4) {
                    grup.uyeYukle(Integer.parseInt(p[1]), p[2], p[3]);
                } else if (p[0].equals("GOREV") && p.length >= 10) {
                    grup.gorevYukle(
                            Integer.parseInt(p[1]),
                            Integer.parseInt(p[2]),
                            p[3],
                            p[4],
                            LocalDate.parse(p[5]),
                            GorevDurumu.valueOf(p[6]),
                            Integer.parseInt(p[7]),
                            Integer.parseInt(p[8]),
                            p[9]
                    );
                } else if (p[0].equals("UNDO") && p.length >= 5) {
                    grup.undoYukle(
                            Integer.parseInt(p[1]),
                            p[2],
                            GorevDurumu.valueOf(p[3]),
                            GorevDurumu.valueOf(p[4])
                    );
                }
            }
        } catch (Exception e) {
            System.out.println("Yukleme hatasi: " + e.getMessage());
        } finally {
            grup.setYuklemeModu(false);
        }

        if (grup.getKullanicilar().length == 0) {
            grup.setYuklemeModu(true);
            grup.kullaniciYukle("Dr. Ahmet Yılmaz", "admin@proje.edu.tr", "1234", "Admin");
            grup.oturumAyarla("admin@proje.edu.tr", true);
            grup.setYuklemeModu(false);
            kaydet(grup);
        }
    }

    private void ornekVeriOlustur(Grup grup) {
        grup.setYuklemeModu(true);
        try {
            grup.kullaniciYukle("Dr. Ahmet Yılmaz", "admin@proje.edu.tr", "1234", "Admin");
            grup.oturumAyarla("admin@proje.edu.tr", true);

            Proje p1 = grup.projeEkle("AVL Ağacı Görselleştirme", "Grup A");
            Proje p2 = grup.projeEkle("B-Tree İndeksleme", "Grup B");
            Proje p3 = grup.projeEkle("Graph En Kısa Yol Analizi", "Grup C");
            Proje p4 = grup.projeEkle("Huffman Ağacı Sıkıştırma", "Grup D");
            Proje p5 = grup.projeEkle("Hash Tablosu Simülasyonu", "Grup E");
            Proje p6 = grup.projeEkle("Trie Akıllı Metin Tamamlama", "Grup F");

            GrupUyesi u1 = grup.uyeEkle("Elif Kaya", "Grup A");
            GrupUyesi u2 = grup.uyeEkle("Can Demir", "Grup A");
            GrupUyesi u3 = grup.uyeEkle("Murat Soylu", "Grup B");
            GrupUyesi u4 = grup.uyeEkle("Selin Öztürk", "Grup C");
            GrupUyesi u5 = grup.uyeEkle("Ahmet Ak", "Grup E");
            GrupUyesi u6 = grup.uyeEkle("Zeynep Yılmaz", "Grup F");

            LocalDate bugun = LocalDate.now();
            grup.gorevEkle(p1, "AVL Dengeleme Algoritması", "Sol-sağ rotasyon adımlarının yazılması",
                    u1, "Grup A", 2, bugun.plusDays(4), GorevDurumu.DEVAM_EDIYOR);
            grup.gorevEkle(p1, "Düğüm Ekleme Animasyonu", "JavaFX canvas üzerinde geçişler",
                    u2, "Grup A", 3, bugun.plusDays(6), GorevDurumu.YAPILACAK);
            grup.gorevEkle(p1, "Ağaç Test Senaryoları", "Birim testlerin hazırlanması",
                    u1, "Grup A", 4, bugun.minusDays(1), GorevDurumu.TAMAMLANDI);
            grup.gorevEkle(p1, "Rapor ve Karmaşıklık Özeti", "O(log n) analiz tablosu",
                    u2, "Grup A", 3, bugun.plusDays(2), GorevDurumu.TAMAMLANDI);

            grup.gorevEkle(p2, "B-Tree Arama ve Ekleme", "Derece 3 düğüm bölme mantığı",
                    u3, "Grup B", 3, bugun.plusDays(5), GorevDurumu.DEVAM_EDIYOR);
            grup.gorevEkle(p2, "Veri Yapıları Raporu", "Karmaşıklık analizi bölümü",
                    u3, "Grup B", 4, bugun.minusDays(2), GorevDurumu.TAMAMLANDI);

            grup.gorevEkle(p3, "Dijkstra En Kısa Yol Testi", "Öncelik kuyruğu ile yol hesaplama",
                    u4, "Grup C", 1, bugun.minusDays(2), GorevDurumu.DEVAM_EDIYOR);
            grup.gorevEkle(p3, "Komşuluk Matrisi Okuyucu", "Dosyadan graf verisi yükleme",
                    u4, "Grup C", 2, bugun.plusDays(3), GorevDurumu.YAPILACAK);

            grup.gorevEkle(p4, "Frekans Tablosu Oluşturma", "Karakter sayımı ve Min-Heap kurulumu",
                    u2, "Grup D", 2, bugun.minusDays(1), GorevDurumu.TAMAMLANDI);
            grup.gorevEkle(p4, "Sıkıştırma Çıktı Modülü", "Bit bazlı kodlama testi",
                    u2, "Grup D", 3, bugun.minusDays(1), GorevDurumu.TAMAMLANDI);

            grup.gorevEkle(p5, "Çakışma Zinciri Testleri", "Separate chaining performans ölçümü",
                    u5, "Grup E", 2, bugun.plusDays(4), GorevDurumu.DEVAM_EDIYOR);
            grup.gorevEkle(p5, "Hash Fonksiyonu Raporu", "Modüler dağılım analizi",
                    u5, "Grup E", 3, bugun.minusDays(1), GorevDurumu.TAMAMLANDI);

            grup.gorevEkle(p6, "Trie Önek Ağacı", "Kelime ekleme ve önek arama",
                    u6, "Grup F", 2, bugun.plusDays(7), GorevDurumu.YAPILACAK);
        } finally {
            grup.setYuklemeModu(false);
        }
    }
}

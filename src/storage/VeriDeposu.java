package storage;

import datastructures.UndoStack.IslemKaydi;
import model.Gorev;
import model.GorevDurumu;
import model.Grup;
import model.GrupUyesi;
import model.Kullanici;
import model.Proje;
import model.ProjeDurumu;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.Scanner;

public class VeriDeposu {
    private final File dosya;

    public VeriDeposu(String dosyaAdi) {
        this.dosya = new File(dosyaAdi).getAbsoluteFile();
    }

    public static String varsayilanDosyaYolu() {
        File projeKoku = projeKokKlasorunuBul();
        File projeDosyasi = new File(projeKoku, "gorev_takip.ogt");

        if (klasorYazilabilirMi(projeKoku)) {
            return projeDosyasi.getAbsolutePath();
        }

        File kullaniciKlasoru = guvenliVeriKlasoruBul();
        if (!kullaniciKlasoru.exists()) {
            kullaniciKlasoru.mkdirs();
        }
        File kullaniciDosyasi = new File(kullaniciKlasoru, "gorev_takip.ogt");
        if (!kullaniciDosyasi.exists() && projeDosyasi.exists()) {
            try {
                Files.copy(projeDosyasi.toPath(), kullaniciDosyasi.toPath(), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ignored) {
            }
        }
        return kullaniciDosyasi.getAbsolutePath();
    }

    private static File projeKokKlasorunuBul() {
        try {
            File kodYeri = new File(VeriDeposu.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            File taban = kodYeri.isFile() ? kodYeri.getParentFile() : kodYeri;
            if (taban != null && ("out".equalsIgnoreCase(taban.getName()) || "bin".equalsIgnoreCase(taban.getName()))) {
                File ust = taban.getParentFile();
                if (ust != null && ust.isDirectory()) {
                    return ust;
                }
            }
            if (taban != null && taban.isDirectory()) {
                return taban;
            }
        } catch (URISyntaxException | SecurityException ignored) {
        }
        return new File(".").getAbsoluteFile();
    }

    private static File guvenliVeriKlasoruBul() {
        String localApp = System.getenv("LOCALAPPDATA");
        if (localApp != null && !localApp.trim().isEmpty()) {
            return new File(localApp.trim(), "OgrenciGorevTakip");
        }
        return new File(System.getProperty("user.home"), ".ogrenci_gorev_takip");
    }

    private static boolean klasorYazilabilirMi(File klasor) {
        if (klasor == null) return false;
        if (!klasor.exists() && !klasor.mkdirs()) return false;
        File test = new File(klasor, ".ogt_yazma_testi.tmp");
        try (FileOutputStream fos = new FileOutputStream(test, false)) {
            fos.write('1');
            fos.flush();
        } catch (IOException e) {
            return false;
        }
        test.delete();
        return true;
    }

    public File getDosya() {
        return dosya;
    }

    private String temizle(String s) {
        if (s == null) return "";
        return s.replace(";", ",").replace("\n", " ").replace("\r", "");
    }

    public synchronized boolean kaydet(Grup grup) {
        File ustKlasor = dosya.getParentFile();
        if (ustKlasor != null && !ustKlasor.exists()) {
            ustKlasor.mkdirs();
        }
        File gecici = new File(dosya.getParentFile(), dosya.getName() + ".tmp");

        try (BufferedWriter fw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(gecici, false), StandardCharsets.UTF_8))) {
            fw.write("SAYAC;" + grup.getProjeNoSayac() + ";" + grup.getUyeNoSayac() + ";" + grup.getGorevNoSayac());
            fw.newLine();
            fw.write("OTURUM;" + temizle(grup.getHatirlananEposta()) + ";" + grup.isBeniHatirla());
            fw.newLine();

            for (Kullanici k : grup.getKullanicilar()) {
                fw.write("HESAP;" + temizle(k.getAdSoyad()) + ";" + temizle(k.getEposta()) + ";"
                        + temizle(k.getSifre()) + ";" + temizle(k.getRol()));
                fw.newLine();
            }

            for (Proje p : grup.getProjeler()) {
                fw.write("PROJE;" + p.getProjeNo() + ";" + temizle(p.getProjeAdi()) + ";"
                        + temizle(p.getGrupAdi()) + ";" + p.getProjeDurumu().name());
                fw.newLine();
            }

            for (GrupUyesi u : grup.getUyeler()) {
                fw.write("UYE;" + u.getUyeNo() + ";" + temizle(u.getUyeAdi()) + ";" + temizle(u.getGrupAdi()));
                fw.newLine();
            }

            for (Gorev g : grup.getTumGorevler()) {
                int pNo = (g.getProje() != null) ? g.getProje().getProjeNo() : -1;
                int uNo = (g.getSorumlu() != null) ? g.getSorumlu().getUyeNo() : -1;
                String tarihStr = (g.getTeslimTarihi() != null) ? g.getTeslimTarihi().toString() : LocalDate.now().toString();
                fw.write("GOREV;" + g.getGorevNo() + ";" + pNo + ";"
                        + temizle(g.getGorevAdi()) + ";" + temizle(g.getAciklama()) + ";"
                        + tarihStr + ";" + g.getGorevDurumu().name() + ";"
                        + g.getOncelik() + ";" + uNo + ";" + temizle(g.getGrupAdi()));
                fw.newLine();
            }

            for (IslemKaydi k : grup.getUndoKayitlariAlttanUste()) {
                fw.write("UNDO;" + k.gorevNo + ";" + temizle(k.gorevAdi) + ";"
                        + k.eskiDurum.name() + ";" + k.yeniDurum.name());
                fw.newLine();
            }
            fw.flush();
        } catch (IOException e) {
            System.out.println("Kaydetme hatasi: " + e.getMessage());
            return false;
        }

        try {
            Files.move(gecici.toPath(), dosya.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException e) {
            try {
                Files.copy(gecici.toPath(), dosya.toPath(), StandardCopyOption.REPLACE_EXISTING);
                gecici.delete();
                return true;
            } catch (IOException ex) {
                System.out.println("Dosya guncelleme hatasi: " + ex.getMessage());
                return false;
            }
        }
    }

    public synchronized void yukle(Grup grup) {
        if (!dosya.exists()) {
            ornekVeriOlustur(grup);
            kaydet(grup);
            return;
        }

        grup.setYuklemeModu(true);
        try (Scanner sc = new Scanner(dosya, StandardCharsets.UTF_8)) {
            boolean ilkSatir = true;
            while (sc.hasNextLine()) {
                String satir = sc.nextLine();
                if (ilkSatir) {
                    ilkSatir = false;
                    if (satir.startsWith("\uFEFF")) {
                        satir = satir.substring(1);
                    }
                }
                if (satir.trim().isEmpty()) continue;

                String[] p = satir.split(";", -1);
                try {
                    if (p[0].equals("SAYAC") && p.length >= 4) {
                        grup.sayaclariAyarla(
                                Integer.parseInt(p[1].trim()),
                                Integer.parseInt(p[2].trim()),
                                Integer.parseInt(p[3].trim())
                        );
                    } else if (p[0].equals("OTURUM") && p.length >= 3) {
                        grup.oturumAyarla(p[1], Boolean.parseBoolean(p[2].trim()));
                    } else if (p[0].equals("HESAP") && p.length >= 5) {
                        grup.kullaniciYukle(p[1], p[2], p[3], p[4]);
                    } else if (p[0].equals("PROJE") && p.length >= 5) {
                        grup.projeYukle(Integer.parseInt(p[1].trim()), p[2], p[3], ProjeDurumu.valueOf(p[4].trim()));
                    } else if (p[0].equals("UYE") && p.length >= 4) {
                        grup.uyeYukle(Integer.parseInt(p[1].trim()), p[2], p[3]);
                    } else if (p[0].equals("GOREV") && p.length >= 10) {
                        LocalDate tarih = (p[5] == null || p[5].trim().isEmpty() || "null".equals(p[5].trim()))
                                ? LocalDate.now()
                                : LocalDate.parse(p[5].trim());
                        grup.gorevYukle(
                                Integer.parseInt(p[1].trim()),
                                Integer.parseInt(p[2].trim()),
                                p[3],
                                p[4],
                                tarih,
                                GorevDurumu.valueOf(p[6].trim()),
                                Integer.parseInt(p[7].trim()),
                                Integer.parseInt(p[8].trim()),
                                p[9]
                        );
                    } else if (p[0].equals("UNDO") && p.length >= 5) {
                        grup.undoYukle(
                                Integer.parseInt(p[1].trim()),
                                p[2],
                                GorevDurumu.valueOf(p[3].trim()),
                                GorevDurumu.valueOf(p[4].trim())
                        );
                    }
                } catch (Exception satirHatasi) {
                    System.out.println("Satir okunamadi: " + satirHatasi.getMessage());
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

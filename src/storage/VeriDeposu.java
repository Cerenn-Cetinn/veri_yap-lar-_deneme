package storage;

import datastructures.UndoStack.IslemKaydi;
import model.Gorev;
import model.GorevDurumu;
import model.Grup;
import model.GrupUyesi;
import model.Proje;
import model.ProjeDurumu;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

public class VeriDeposu {
    private final File dosya;

    public VeriDeposu(String dosyaAdi) {
        String kullaniciKlasoru = System.getProperty("user.home");
        this.dosya = new File(kullaniciKlasoru, dosyaAdi);
    }

    public String getDosyaYolu() {
        return dosya.getAbsolutePath();
    }

    public void kaydet(Grup grup) {
        try (BufferedWriter yazici = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(dosya), StandardCharsets.UTF_8))) {

            // 1) Sayaçlar (ID çakışmasını önlemek için)
            yazici.write("SAYAC|" + grup.getProjeNoSayac() + "|" + grup.getUyeNoSayac() + "|" + grup.getGorevNoSayac());
            yazici.newLine();

            // 2) Projeler
            Proje[] projeler = grup.getProjeler();
            for (int i = 0; i < projeler.length; i++) {
                Proje p = projeler[i];
                yazici.write("PROJE|" + p.getProjeNo() + "|" + kacis(p.getProjeAdi()) + "|" + p.getProjeDurumu().name());
                yazici.newLine();
            }

            // 3) Ekip Üyeleri
            GrupUyesi[] uyeler = grup.getUyeler();
            for (int i = 0; i < uyeler.length; i++) {
                GrupUyesi u = uyeler[i];
                yazici.write("UYE|" + u.getUyeNo() + "|" + kacis(u.getUyeAdi()));
                yazici.newLine();
            }

            // 4) Görevler
            Gorev[] gorevler = grup.getTumGorevler();
            for (int i = 0; i < gorevler.length; i++) {
                Gorev g = gorevler[i];
                int projeNo = (g.getProje() != null) ? g.getProje().getProjeNo() : -1;
                int sorumluNo = (g.getSorumlu() != null) ? g.getSorumlu().getUyeNo() : -1;
                String tarih = (g.getTeslimTarihi() != null) ? g.getTeslimTarihi().toString() : "";

                yazici.write("GOREV|" + g.getGorevNo()
                        + "|" + projeNo
                        + "|" + kacis(g.getGorevAdi())
                        + "|" + kacis(g.getAciklama())
                        + "|" + tarih
                        + "|" + g.getGorevDurumu().name()
                        + "|" + g.getOncelik()
                        + "|" + sorumluNo);
                yazici.newLine();
            }

            // 5) Geri Alma Yığını (Alttan üste)
            IslemKaydi[] gecmis = grup.getUndoKayitlariAlttanUste();
            for (int i = 0; i < gecmis.length; i++) {
                IslemKaydi k = gecmis[i];
                yazici.write("UNDO|" + k.gorevNo
                        + "|" + kacis(k.gorevAdi)
                        + "|" + k.eskiDurum.name()
                        + "|" + k.yeniDurum.name());
                yazici.newLine();
            }

        } catch (IOException ex) {
            System.err.println("Veriler kaydedilirken hata oluştu: " + ex.getMessage());
        }
    }

    public void yukle(Grup grup) {
        if (!dosya.exists()) {
            return;
        }

        grup.setYuklemeModu(true);
        try (BufferedReader okuyucu = new BufferedReader(
                new InputStreamReader(new FileInputStream(dosya), StandardCharsets.UTF_8))) {

            String satir;
            while ((satir = okuyucu.readLine()) != null) {
                if (satir.trim().isEmpty()) continue;
                String[] p = parcala(satir);
                if (p.length == 0) continue;

                String tip = p[0];
                if ("SAYAC".equals(tip) && p.length >= 4) {
                    grup.sayaclariAyarla(
                            Integer.parseInt(p[1]),
                            Integer.parseInt(p[2]),
                            Integer.parseInt(p[3])
                    );
                } else if ("PROJE".equals(tip) && p.length >= 4) {
                    int no = Integer.parseInt(p[1]);
                    String ad = p[2];
                    ProjeDurumu durum = ProjeDurumu.valueOf(p[3]);
                    grup.projeYukle(no, ad, durum);
                } else if ("UYE".equals(tip) && p.length >= 3) {
                    int no = Integer.parseInt(p[1]);
                    String ad = p[2];
                    grup.uyeYukle(no, ad);
                } else if ("GOREV".equals(tip) && p.length >= 9) {
                    int gorevNo = Integer.parseInt(p[1]);
                    int projeNo = Integer.parseInt(p[2]);
                    String gorevAdi = p[3];
                    String aciklama = p[4];
                    LocalDate teslim = p[5].isEmpty() ? LocalDate.now() : LocalDate.parse(p[5]);
                    GorevDurumu durum = GorevDurumu.valueOf(p[6]);
                    int oncelik = Integer.parseInt(p[7]);
                    int sorumluNo = Integer.parseInt(p[8]);
                    grup.gorevYukle(gorevNo, projeNo, gorevAdi, aciklama, teslim, durum, oncelik, sorumluNo);
                } else if ("UNDO".equals(tip) && p.length >= 5) {
                    int gorevNo = Integer.parseInt(p[1]);
                    String gorevAdi = p[2];
                    GorevDurumu eskiDurum = GorevDurumu.valueOf(p[3]);
                    GorevDurumu yeniDurum = GorevDurumu.valueOf(p[4]);
                    grup.undoYukle(gorevNo, gorevAdi, eskiDurum, yeniDurum);
                }
            }
        } catch (Exception ex) {
            System.err.println("Veriler yüklenirken hata oluştu: " + ex.getMessage());
        } finally {
            grup.setYuklemeModu(false);
        }
    }

    private String kacis(String metin) {
        if (metin == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < metin.length(); i++) {
            char c = metin.charAt(i);
            if (c == '\\') sb.append("\\\\");
            else if (c == '|') sb.append("\\|");
            else if (c == '\n') sb.append("\\n");
            else if (c != '\r') sb.append(c);
        }
        return sb.toString();
    }

    // Hazır koleksiyon kullanmadan kaçış karakterli satırı parçalama
    private String[] parcala(String satir) {
        int parcaSayisi = 1;
        boolean kacista = false;
        for (int i = 0; i < satir.length(); i++) {
            char c = satir.charAt(i);
            if (kacista) {
                kacista = false;
            } else if (c == '\\') {
                kacista = true;
            } else if (c == '|') {
                parcaSayisi++;
            }
        }

        String[] sonuc = new String[parcaSayisi];
        StringBuilder mevcut = new StringBuilder();
        int indeks = 0;
        kacista = false;

        for (int i = 0; i < satir.length(); i++) {
            char c = satir.charAt(i);
            if (kacista) {
                if (c == 'n') mevcut.append('\n');
                else mevcut.append(c);
                kacista = false;
            } else if (c == '\\') {
                kacista = true;
            } else if (c == '|') {
                sonuc[indeks++] = mevcut.toString();
                mevcut.setLength(0);
            } else {
                mevcut.append(c);
            }
        }
        sonuc[indeks] = mevcut.toString();
        return sonuc;
    }
}

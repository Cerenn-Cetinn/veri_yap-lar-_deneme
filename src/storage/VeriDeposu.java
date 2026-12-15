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
        File projeKoku = projeKlasorunuBul();
        File projeDosyasi = new File(projeKoku, "gorev_takip.ogt");

        if (yazilabilirMi(projeKoku)) {
            return projeDosyasi.getAbsolutePath();
        }

        File yedekKlasor = yedekKlasoruBul();
        if (!yedekKlasor.exists()) {
            yedekKlasor.mkdirs();
        }
        File yedekDosya = new File(yedekKlasor, "gorev_takip.ogt");
        if (!yedekDosya.exists() && projeDosyasi.exists()) {
            try {
                Files.copy(projeDosyasi.toPath(), yedekDosya.toPath(), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ignored) {
            }
        }
        return yedekDosya.getAbsolutePath();
    }

    private static File projeKlasorunuBul() {
        try {
            File kodYeri = new File(VeriDeposu.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            File klasor = kodYeri.isFile() ? kodYeri.getParentFile() : kodYeri;
            if (klasor != null && ("out".equalsIgnoreCase(klasor.getName()) || "bin".equalsIgnoreCase(klasor.getName()))) {
                File ust = klasor.getParentFile();
                if (ust != null && ust.isDirectory()) {
                    return ust;
                }
            }
            if (klasor != null && klasor.isDirectory()) {
                return klasor;
            }
        } catch (Exception ignored) {
        }
        return new File(".").getAbsoluteFile();
    }

    private static File yedekKlasoruBul() {
        String localApp = System.getenv("LOCALAPPDATA");
        if (localApp != null && !localApp.trim().isEmpty()) {
            return new File(localApp.trim(), "OgrenciGorevTakip");
        }
        return new File(System.getProperty("user.home"), ".ogrenci_gorev_takip");
    }

    private static boolean yazilabilirMi(File klasor) {
        if (klasor == null) {
            return false;
        }
        if (!klasor.exists() && !klasor.mkdirs()) {
            return false;
        }
        File test = new File(klasor, ".yazma_testi.tmp");
        try (FileOutputStream fos = new FileOutputStream(test, false)) {
            fos.write('1');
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
        if (s == null) {
            return "";
        }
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

        return geciciyiDegistir(gecici);
    }

    private boolean geciciyiDegistir(File gecici) {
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
                if (satir.trim().isEmpty()) {
                    continue;
                }
                satirOku(grup, satir.split(";", -1));
            }
        } catch (Exception e) {
            System.out.println("Yukleme hatasi: " + e.getMessage());
        } finally {
            grup.setYuklemeModu(false);
        }
    }

    private void satirOku(Grup grup, String[] p) {
        try {
            String tur = p[0];
            if (tur.equals("SAYAC") && p.length >= 4) {
                grup.sayaclariAyarla(
                        Integer.parseInt(p[1].trim()),
                        Integer.parseInt(p[2].trim()),
                        Integer.parseInt(p[3].trim())
                );
            } else if (tur.equals("OTURUM") && p.length >= 3) {
                grup.oturumAyarla(p[1], Boolean.parseBoolean(p[2].trim()));
            } else if (tur.equals("HESAP") && p.length >= 5) {
                grup.kullaniciYukle(p[1], p[2], p[3], p[4]);
            } else if (tur.equals("PROJE") && p.length >= 5) {
                grup.projeYukle(Integer.parseInt(p[1].trim()), p[2], p[3], ProjeDurumu.valueOf(p[4].trim()));
            } else if (tur.equals("UYE") && p.length >= 4) {
                grup.uyeYukle(Integer.parseInt(p[1].trim()), p[2], p[3]);
            } else if (tur.equals("GOREV") && p.length >= 10) {
                String t = (p[5] != null) ? p[5].trim() : "";
                LocalDate tarih = (t.isEmpty() || "null".equals(t)) ? LocalDate.now() : LocalDate.parse(t);
                grup.gorevYukle(
                        Integer.parseInt(p[1].trim()),
                        Integer.parseInt(p[2].trim()),
                        p[3], p[4], tarih,
                        GorevDurumu.valueOf(p[6].trim()),
                        Integer.parseInt(p[7].trim()),
                        Integer.parseInt(p[8].trim()),
                        p[9]
                );
            } else if (tur.equals("UNDO") && p.length >= 5) {
                grup.undoYukle(
                        Integer.parseInt(p[1].trim()),
                        p[2],
                        GorevDurumu.valueOf(p[3].trim()),
                        GorevDurumu.valueOf(p[4].trim())
                );
            }
        } catch (Exception e) {
            System.out.println("Satir okunamadi: " + e.getMessage());
        }
    }
}

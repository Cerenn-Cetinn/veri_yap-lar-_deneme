package storage;

import model.Gorev;
import model.GorevDurumu;
import model.Grup;
import model.GrupUyesi;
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
        this.dosya = new File(System.getProperty("user.home"), dosyaAdi);
    }

    public String getDosyaYolu() {
        return dosya.getAbsolutePath();
    }

    private String temizle(String s) {
        if (s == null) return "";
        return s.replace(";", ",").replace("\n", " ").replace("\r", "");
    }

    public void kaydet(Grup grup) {
        try (FileWriter fw = new FileWriter(dosya, StandardCharsets.UTF_8)) {
            fw.write("SAYAC;" + grup.getProjeNoSayac() + ";" + grup.getUyeNoSayac() + ";" + grup.getGorevNoSayac() + "\n");

            for (Proje p : grup.getProjeler()) {
                fw.write("PROJE;" + p.getProjeNo() + ";" + temizle(p.getProjeAdi()) + ";" + p.getProjeDurumu().name() + "\n");
            }

            for (GrupUyesi u : grup.getUyeler()) {
                fw.write("UYE;" + u.getUyeNo() + ";" + temizle(u.getUyeAdi()) + "\n");
            }

            for (Gorev g : grup.getTumGorevler()) {
                int pNo = (g.getProje() != null) ? g.getProje().getProjeNo() : -1;
                int uNo = (g.getSorumlu() != null) ? g.getSorumlu().getUyeNo() : -1;
                fw.write("GOREV;" + g.getGorevNo() + ";" + pNo + ";"
                        + temizle(g.getGorevAdi()) + ";" + temizle(g.getAciklama()) + ";"
                        + g.getTeslimTarihi() + ";" + g.getGorevDurumu().name() + ";"
                        + g.getOncelik() + ";" + uNo + "\n");
            }
        } catch (IOException e) {
            System.out.println("Kaydetme hatasi: " + e.getMessage());
        }
    }

    public void yukle(Grup grup) {
        if (!dosya.exists()) return;

        grup.setYuklemeModu(true);
        try (Scanner sc = new Scanner(dosya, StandardCharsets.UTF_8)) {
            while (sc.hasNextLine()) {
                String satir = sc.nextLine();
                if (satir.isEmpty()) continue;

                String[] p = satir.split(";", -1);
                if (p[0].equals("SAYAC")) {
                    grup.sayaclariAyarla(Integer.parseInt(p[1]), Integer.parseInt(p[2]), Integer.parseInt(p[3]));
                } else if (p[0].equals("PROJE")) {
                    grup.projeYukle(Integer.parseInt(p[1]), p[2], ProjeDurumu.valueOf(p[3]));
                } else if (p[0].equals("UYE")) {
                    grup.uyeYukle(Integer.parseInt(p[1]), p[2]);
                } else if (p[0].equals("GOREV")) {
                    grup.gorevYukle(
                            Integer.parseInt(p[1]),
                            Integer.parseInt(p[2]),
                            p[3],
                            p[4],
                            LocalDate.parse(p[5]),
                            GorevDurumu.valueOf(p[6]),
                            Integer.parseInt(p[7]),
                            Integer.parseInt(p[8])
                    );
                }
            }
        } catch (Exception e) {
            System.out.println("Yukleme hatasi: " + e.getMessage());
        } finally {
            grup.setYuklemeModu(false);
        }
    }
}

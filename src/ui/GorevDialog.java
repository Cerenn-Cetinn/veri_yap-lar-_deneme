package ui;

import model.Gorev;
import model.GorevDurumu;
import model.Grup;
import model.GrupSorumlusu;
import model.GrupUyesi;
import model.Proje;
import ui.ModernBilesenler.ModernButon;
import ui.ModernBilesenler.ModernTextField;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;

import static ui.ModernBilesenler.*;

public class GorevDialog {

    // Tek satırlık modern giriş penceresi (Proje / Üye / Sorumlu ekleme)
    public static String metinSor(JFrame sahip, String baslik, String etiket, String ipucu) {
        final String[] sonuc = {null};
        JDialog dlg = new JDialog(sahip, baslik, true);
        dlg.setSize(390, 205);
        dlg.setLocationRelativeTo(sahip);
        dlg.setResizable(false);

        JPanel kok = new JPanel(new BorderLayout(0, 14));
        kok.setBackground(Color.WHITE);
        kok.setBorder(new EmptyBorder(20, 22, 18, 22));

        JLabel lblBaslik = new JLabel(baslik);
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblBaslik.setForeground(METIN_KOYU);

        JPanel orta = new JPanel(new BorderLayout(0, 6));
        orta.setOpaque(false);
        JLabel lblEtiket = new JLabel(etiket);
        lblEtiket.setFont(FONT_KUCUK_KALIN);
        lblEtiket.setForeground(METIN_ORTA);
        ModernTextField tf = new ModernTextField(20, ipucu);
        orta.add(lblEtiket, BorderLayout.NORTH);
        orta.add(tf, BorderLayout.CENTER);

        JPanel butonlar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        butonlar.setOpaque(false);
        ModernButon btnIptal = ikincilButon("İptal");
        ModernButon btnKaydet = birincilButon("Kaydet");
        btnIptal.addActionListener(e -> dlg.dispose());
        btnKaydet.addActionListener(e -> {
            String v = tf.getText().trim();
            if (!v.isEmpty()) {
                sonuc[0] = v;
                dlg.dispose();
            }
        });
        tf.addActionListener(e -> btnKaydet.doClick());
        butonlar.add(btnIptal);
        butonlar.add(btnKaydet);

        kok.add(lblBaslik, BorderLayout.NORTH);
        kok.add(orta, BorderLayout.CENTER);
        kok.add(butonlar, BorderLayout.SOUTH);

        dlg.setContentPane(kok);
        dlg.setVisible(true);
        return sonuc[0];
    }

    // Modern uyarı penceresi
    public static void uyariGoster(JFrame sahip, String baslik, String mesaj) {
        JDialog dlg = new JDialog(sahip, baslik, true);
        dlg.setSize(400, 180);
        dlg.setLocationRelativeTo(sahip);
        dlg.setResizable(false);

        JPanel kok = new JPanel(new BorderLayout(0, 12));
        kok.setBackground(Color.WHITE);
        kok.setBorder(new EmptyBorder(20, 22, 16, 22));

        JLabel lblB = new JLabel(baslik);
        lblB.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblB.setForeground(METIN_KOYU);

        JLabel lblM = new JLabel("<html><body style='width:320px'>" + mesaj + "</body></html>");
        lblM.setFont(FONT_NORMAL);
        lblM.setForeground(METIN_ORTA);

        JPanel alt = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        alt.setOpaque(false);
        ModernButon btnTamam = birincilButon("Tamam");
        btnTamam.addActionListener(e -> dlg.dispose());
        alt.add(btnTamam);

        kok.add(lblB, BorderLayout.NORTH);
        kok.add(lblM, BorderLayout.CENTER);
        kok.add(alt, BorderLayout.SOUTH);

        dlg.setContentPane(kok);
        dlg.setVisible(true);
    }

    // Yeni görev ekleme penceresi
    public static boolean yeniGorevAc(JFrame sahip, Grup grup, Proje varsayilanProje,
                                      GrupUyesi varsayilanUye, GrupSorumlusu varsayilanSorumlu) {
        final boolean[] kaydedildi = {false};
        JDialog dlg = new JDialog(sahip, "Yeni Görev Oluştur", true);
        dlg.setSize(470, 500);
        dlg.setLocationRelativeTo(sahip);
        dlg.setResizable(false);

        JPanel kok = new JPanel(new BorderLayout(0, 14));
        kok.setBackground(Color.WHITE);
        kok.setBorder(new EmptyBorder(22, 24, 18, 24));

        JLabel lblBaslik = new JLabel("Yeni Görev Oluştur");
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblBaslik.setForeground(METIN_KOYU);

        JComboBox<Proje> cbProje = new JComboBox<>(grup.getProjeler());
        modernCombo(cbProje, false);
        if (varsayilanProje != null) cbProje.setSelectedItem(varsayilanProje);

        ModernTextField tfAd = new ModernTextField(20, "Örn: Veritabanı şeması tasarımı");
        ModernTextField tfAciklama = new ModernTextField(20, "Kısa görev açıklaması");

        JComboBox<GrupUyesi> cbUye = new JComboBox<>(grup.getUyeler());
        modernCombo(cbUye, false);
        if (varsayilanUye != null) cbUye.setSelectedItem(varsayilanUye);

        JComboBox<GrupSorumlusu> cbSorumlu = new JComboBox<>(grup.getSorumlular());
        modernCombo(cbSorumlu, false);
        if (varsayilanSorumlu != null) cbSorumlu.setSelectedItem(varsayilanSorumlu);

        JComboBox<String> cbOncelik = new JComboBox<>(new String[]{"1 - Yüksek", "2 - Orta", "3 - Düşük"});
        modernCombo(cbOncelik, false);

        ModernTextField tfTarih = new ModernTextField(12, "YYYY-AA-GG");
        tfTarih.setText(LocalDate.now().plusDays(7).toString());

        JPanel form = new JPanel(new GridLayout(7, 2, 10, 10));
        form.setOpaque(false);
        form.add(alanEtiketi("Proje")); form.add(cbProje);
        form.add(alanEtiketi("Görev Adı")); form.add(tfAd);
        form.add(alanEtiketi("Açıklama")); form.add(tfAciklama);
        form.add(alanEtiketi("Ekip Üyesi")); form.add(cbUye);
        form.add(alanEtiketi("Sorumlu")); form.add(cbSorumlu);
        form.add(alanEtiketi("Öncelik")); form.add(cbOncelik);
        form.add(alanEtiketi("Teslim Tarihi (YYYY-AA-GG)")); form.add(tfTarih);

        JLabel lblHata = new JLabel(" ");
        lblHata.setFont(FONT_KUCUK);
        lblHata.setForeground(KIRMIZI);

        JPanel alt = new JPanel(new BorderLayout());
        alt.setOpaque(false);
        alt.add(lblHata, BorderLayout.WEST);

        JPanel butonlar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        butonlar.setOpaque(false);
        ModernButon btnIptal = ikincilButon("İptal");
        ModernButon btnKaydet = birincilButon("Görevi Kaydet");
        btnIptal.addActionListener(e -> dlg.dispose());
        btnKaydet.addActionListener(e -> {
            String ad = tfAd.getText().trim();
            if (ad.isEmpty()) {
                lblHata.setText("Görev adı boş bırakılamaz.");
                return;
            }
            try {
                LocalDate tarih = LocalDate.parse(tfTarih.getText().trim());
                grup.gorevEkle(
                        (Proje) cbProje.getSelectedItem(),
                        ad,
                        tfAciklama.getText().trim(),
                        tarih,
                        GorevDurumu.YAPILACAK,
                        cbOncelik.getSelectedIndex() + 1,
                        (GrupUyesi) cbUye.getSelectedItem(),
                        (GrupSorumlusu) cbSorumlu.getSelectedItem()
                );
                kaydedildi[0] = true;
                dlg.dispose();
            } catch (Exception ex) {
                lblHata.setText("Tarih YYYY-AA-GG formatında olmalı.");
            }
        });
        butonlar.add(btnIptal);
        butonlar.add(btnKaydet);
        alt.add(butonlar, BorderLayout.EAST);

        kok.add(lblBaslik, BorderLayout.NORTH);
        kok.add(form, BorderLayout.CENTER);
        kok.add(alt, BorderLayout.SOUTH);

        dlg.setContentPane(kok);
        dlg.setVisible(true);
        return kaydedildi[0];
    }

    // Görev düzenleme penceresi
    public static boolean gorevDuzenleAc(JFrame sahip, Grup grup, Gorev g) {
        final boolean[] guncellendi = {false};
        JDialog dlg = new JDialog(sahip, "Görev Düzenle — #" + g.getGorevNo(), true);
        dlg.setSize(470, 470);
        dlg.setLocationRelativeTo(sahip);
        dlg.setResizable(false);

        JPanel kok = new JPanel(new BorderLayout(0, 14));
        kok.setBackground(Color.WHITE);
        kok.setBorder(new EmptyBorder(22, 24, 18, 24));

        JLabel lblBaslik = new JLabel("#" + g.getGorevNo() + "  " + g.getGorevAdi());
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblBaslik.setForeground(METIN_KOYU);

        ModernTextField tfAciklama = new ModernTextField(20, "Açıklama");
        tfAciklama.setText(g.getAciklama());

        JComboBox<GrupUyesi> cbUye = new JComboBox<>(grup.getUyeler());
        modernCombo(cbUye, false);
        cbUye.setSelectedItem(g.getEkipUyesi());

        JComboBox<GrupSorumlusu> cbSorumlu = new JComboBox<>(grup.getSorumlular());
        modernCombo(cbSorumlu, false);
        cbSorumlu.setSelectedItem(g.getSorumlu());

        JComboBox<String> cbOncelik = new JComboBox<>(new String[]{"1 - Yüksek", "2 - Orta", "3 - Düşük"});
        modernCombo(cbOncelik, false);
        cbOncelik.setSelectedIndex(g.getOncelik() - 1);

        ModernTextField tfTarih = new ModernTextField(12, "YYYY-AA-GG");
        tfTarih.setText(g.getTeslimTarihi().toString());

        JComboBox<GorevDurumu> cbDurum = new JComboBox<>(GorevDurumu.values());
        modernCombo(cbDurum, false);
        cbDurum.setSelectedItem(g.getGorevDurumu());

        JPanel form = new JPanel(new GridLayout(6, 2, 10, 10));
        form.setOpaque(false);
        form.add(alanEtiketi("Açıklama")); form.add(tfAciklama);
        form.add(alanEtiketi("Ekip Üyesi")); form.add(cbUye);
        form.add(alanEtiketi("Sorumlu")); form.add(cbSorumlu);
        form.add(alanEtiketi("Öncelik")); form.add(cbOncelik);
        form.add(alanEtiketi("Teslim Tarihi")); form.add(tfTarih);
        form.add(alanEtiketi("Durum")); form.add(cbDurum);

        JLabel lblHata = new JLabel(" ");
        lblHata.setFont(FONT_KUCUK);
        lblHata.setForeground(KIRMIZI);

        JPanel alt = new JPanel(new BorderLayout());
        alt.setOpaque(false);
        alt.add(lblHata, BorderLayout.WEST);

        JPanel butonlar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        butonlar.setOpaque(false);
        ModernButon btnIptal = ikincilButon("İptal");
        ModernButon btnKaydet = birincilButon("Değişiklikleri Kaydet");
        btnIptal.addActionListener(e -> dlg.dispose());
        btnKaydet.addActionListener(e -> {
            try {
                grup.gorevBilgileriniGuncelle(
                        g.getGorevNo(),
                        tfAciklama.getText().trim(),
                        (GrupUyesi) cbUye.getSelectedItem(),
                        (GrupSorumlusu) cbSorumlu.getSelectedItem(),
                        cbOncelik.getSelectedIndex() + 1,
                        LocalDate.parse(tfTarih.getText().trim()),
                        (GorevDurumu) cbDurum.getSelectedItem()
                );
                guncellendi[0] = true;
                dlg.dispose();
            } catch (Exception ex) {
                lblHata.setText("Tarih YYYY-AA-GG formatında olmalı.");
            }
        });
        butonlar.add(btnIptal);
        butonlar.add(btnKaydet);
        alt.add(butonlar, BorderLayout.EAST);

        kok.add(lblBaslik, BorderLayout.NORTH);
        kok.add(form, BorderLayout.CENTER);
        kok.add(alt, BorderLayout.SOUTH);

        dlg.setContentPane(kok);
        dlg.setVisible(true);
        return guncellendi[0];
    }

    private static JLabel alanEtiketi(String metin) {
        JLabel l = new JLabel(metin);
        l.setFont(FONT_KUCUK_KALIN);
        l.setForeground(METIN_ORTA);
        return l;
    }
}

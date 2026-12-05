package ui;

import model.Gorev;
import model.GorevDurumu;
import model.Grup;
import model.GrupSorumlusu;
import model.GrupUyesi;
import model.Proje;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;

public class GorevTakipArayuzu extends JFrame {
    private final Grup grup;
    private final DefaultTableModel tabloModeli;
    private final JTable tablo;

    private final JComboBox<Proje> cmbProje = new JComboBox<>();
    private final JComboBox<GrupUyesi> cmbUye = new JComboBox<>();
    private final JComboBox<GrupSorumlusu> cmbSorumlu = new JComboBox<>();
    private final JTextField txtGorevAdi = new JTextField(12);
    private final JTextField txtAciklama = new JTextField(14);
    private final JTextField txtTarih = new JTextField(LocalDate.now().plusDays(7).toString(), 9);
    private final JComboBox<String> cmbOncelik = new JComboBox<>(new String[]{"1 - Yüksek", "2 - Orta", "3 - Düşük"});
    private final JComboBox<GorevDurumu> cmbDurum = new JComboBox<>(GorevDurumu.values());

    private final JLabel lblOzet = new JLabel("Proje Özeti: Seçili proje yok");
    private final JLabel lblBilgi = new JLabel("Hazır.");

    public GorevTakipArayuzu(Grup grup) {
        this.grup = grup;

        setTitle("Öğrenci Proje ve Görev Takip Sistemi");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 660);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(6, 6));

        // Sade üst başlık çubuğu
        JPanel baslikPanel = new JPanel(new BorderLayout(4, 4));
        baslikPanel.setBackground(new Color(230, 236, 242));
        baslikPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(195, 205, 215)),
                BorderFactory.createEmptyBorder(10, 12, 8, 12)
        ));

        JLabel lblBaslik = new JLabel("Öğrenci Proje ve Görev Takip Sistemi");
        lblBaslik.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblBaslik.setForeground(new Color(35, 45, 60));

        lblOzet.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblOzet.setForeground(new Color(60, 70, 85));

        baslikPanel.add(lblBaslik, BorderLayout.NORTH);
        baslikPanel.add(lblOzet, BorderLayout.SOUTH);

        // Kayıt formu (Proje, Ekip Üyesi, Sorumlu ayrı ayrı)
        JPanel formPanel = new JPanel(new GridLayout(3, 1, 4, 4));
        formPanel.setBorder(BorderFactory.createEmptyBorder(6, 10, 4, 10));

        JPanel satir1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        satir1.add(new JLabel("Proje:"));
        cmbProje.addActionListener(e -> ozetGuncelle());
        satir1.add(cmbProje);
        JButton btnProjeEkle = new JButton("Proje Ekle");
        btnProjeEkle.addActionListener(e -> projeEkle());
        satir1.add(btnProjeEkle);

        satir1.add(new JLabel("   Ekip Üyesi:"));
        satir1.add(cmbUye);
        JButton btnUyeEkle = new JButton("Üye Ekle");
        btnUyeEkle.addActionListener(e -> uyeEkle());
        satir1.add(btnUyeEkle);
        JButton btnUyeSil = new JButton("Üye Sil");
        btnUyeSil.addActionListener(e -> uyeSil());
        satir1.add(btnUyeSil);

        JPanel satir2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        satir2.add(new JLabel("Sorumlu:"));
        satir2.add(cmbSorumlu);
        JButton btnSorumluEkle = new JButton("Sorumlu Ekle");
        btnSorumluEkle.addActionListener(e -> sorumluEkle());
        satir2.add(btnSorumluEkle);
        JButton btnSorumluSil = new JButton("Sorumlu Sil");
        btnSorumluSil.addActionListener(e -> sorumluSil());
        satir2.add(btnSorumluSil);

        JPanel satir3 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        satir3.add(new JLabel("Görev Adı:"));
        satir3.add(txtGorevAdi);
        satir3.add(new JLabel("Açıklama:"));
        satir3.add(txtAciklama);
        satir3.add(new JLabel("Öncelik:"));
        satir3.add(cmbOncelik);
        satir3.add(new JLabel("Teslim (YYYY-AA-GG):"));
        satir3.add(txtTarih);
        JButton btnGorevEkle = new JButton("Görev Kaydet");
        btnGorevEkle.addActionListener(e -> gorevEkle());
        satir3.add(btnGorevEkle);

        formPanel.add(satir1);
        formPanel.add(satir2);
        formPanel.add(satir3);

        JPanel ustKapsayici = new JPanel(new BorderLayout());
        ustKapsayici.add(baslikPanel, BorderLayout.NORTH);
        ustKapsayici.add(formPanel, BorderLayout.SOUTH);
        add(ustKapsayici, BorderLayout.NORTH);

        // Görev tablosu
        String[] kolonlar = {"No", "Proje", "Görev Adı", "Açıklama", "Ekip Üyesi", "Sorumlu", "Öncelik", "Teslim Tarihi", "Durum"};
        tabloModeli = new DefaultTableModel(kolonlar, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tablo = new JTable(tabloModeli);
        tablo.setRowHeight(24);
        add(new JScrollPane(tablo), BorderLayout.CENTER);

        // Alt işlem ve sorgulama butonları
        JPanel altKapsayici = new JPanel(new GridLayout(3, 1, 4, 4));
        altKapsayici.setBorder(BorderFactory.createEmptyBorder(4, 10, 8, 10));

        JPanel islemSatiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        JButton btnGuncelle = new JButton("Güncelle");
        btnGuncelle.addActionListener(e -> gorevGuncelle());
        JButton btnSil = new JButton("Görevi Sil");
        btnSil.addActionListener(e -> gorevSil());
        JButton btnUndo = new JButton("Geri Al");
        btnUndo.addActionListener(e -> geriAl());
        JButton btnOncelik = new JButton("Önceliğe Göre Sırala");
        btnOncelik.addActionListener(e -> {
            tabloyuYenile(grup.onceligeGoreSirala());
            lblBilgi.setText("Önceliğe göre sıralandı.");
        });
        JButton btnTarih = new JButton("Tarihe Göre Sırala");
        btnTarih.addActionListener(e -> {
            tabloyuYenile(grup.teslimTarihineGoreSirala());
            lblBilgi.setText("Teslim tarihine göre sıralandı.");
        });
        islemSatiri.add(btnGuncelle);
        islemSatiri.add(btnSil);
        islemSatiri.add(btnUndo);
        islemSatiri.add(btnOncelik);
        islemSatiri.add(btnTarih);

        JPanel sorguSatiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        JButton btnProjeAra = new JButton("Projeye Göre");
        btnProjeAra.addActionListener(e -> projeyeGore());
        JButton btnNoAra = new JButton("No ile Ara");
        btnNoAra.addActionListener(e -> noIleAra());
        JButton btnUyeAra = new JButton("Üyeye Göre");
        btnUyeAra.addActionListener(e -> uyeyeGore());
        JButton btnSorumluAra = new JButton("Sorumluya Göre");
        btnSorumluAra.addActionListener(e -> sorumluyaGore());
        JButton btnDurumAra = new JButton("Duruma Göre");
        btnDurumAra.addActionListener(e -> durumaGore());
        JButton btnGeciken = new JButton("Gecikenler");
        btnGeciken.addActionListener(e -> {
            tabloyuYenile(grup.gecikenGorevler());
            lblBilgi.setText("Geciken görevler listelendi.");
        });
        JButton btnTumu = new JButton("Tümü");
        btnTumu.addActionListener(e -> {
            tabloyuYenile(grup.getTumGorevler());
            lblBilgi.setText("Tüm görevler listelendi.");
        });
        sorguSatiri.add(btnProjeAra);
        sorguSatiri.add(btnNoAra);
        sorguSatiri.add(btnUyeAra);
        sorguSatiri.add(btnSorumluAra);
        sorguSatiri.add(cmbDurum);
        sorguSatiri.add(btnDurumAra);
        sorguSatiri.add(btnGeciken);
        sorguSatiri.add(btnTumu);

        JPanel bilgiSatiri = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bilgiSatiri.add(lblBilgi);

        altKapsayici.add(islemSatiri);
        altKapsayici.add(sorguSatiri);
        altKapsayici.add(bilgiSatiri);
        add(altKapsayici, BorderLayout.SOUTH);

        addWindowListener(new WindowAdapter() {
            public void windowClosing(WindowEvent e) {
                grup.verileriKaydet();
            }
        });

        comboYenile();
        tabloyuYenile(grup.getTumGorevler());
        lblBilgi.setText("Yüklenen görev sayısı: " + grup.gorevSayisi());
    }

    private void comboYenile() {
        Proje seciliP = (Proje) cmbProje.getSelectedItem();
        cmbProje.removeAllItems();
        for (Proje p : grup.getProjeler()) cmbProje.addItem(p);
        if (seciliP != null) cmbProje.setSelectedItem(seciliP);

        GrupUyesi seciliU = (GrupUyesi) cmbUye.getSelectedItem();
        cmbUye.removeAllItems();
        for (GrupUyesi u : grup.getUyeler()) cmbUye.addItem(u);
        if (seciliU != null) cmbUye.setSelectedItem(seciliU);

        GrupSorumlusu seciliS = (GrupSorumlusu) cmbSorumlu.getSelectedItem();
        cmbSorumlu.removeAllItems();
        for (GrupSorumlusu s : grup.getSorumlular()) cmbSorumlu.addItem(s);
        if (seciliS != null) cmbSorumlu.setSelectedItem(seciliS);
    }

    private void tabloyuYenile(Gorev[] liste) {
        tabloModeli.setRowCount(0);
        for (Gorev g : liste) {
            tabloModeli.addRow(new Object[]{
                    g.getGorevNo(),
                    g.getProje() != null ? g.getProje().getProjeAdi() : "-",
                    g.getGorevAdi(),
                    g.getAciklama(),
                    g.getEkipUyesi() != null ? g.getEkipUyesi().getUyeAdi() : "-",
                    g.getSorumlu() != null ? g.getSorumlu().getSorumluAdi() : "-",
                    g.getOncelikMetni(),
                    g.getTeslimTarihi(),
                    g.getGosterimDurumu()
            });
        }
        comboYenile();
        ozetGuncelle();
    }

    private void ozetGuncelle() {
        Proje p = (Proje) cmbProje.getSelectedItem();
        lblOzet.setText("Proje Özeti: " + grup.projeOzetiMetni(p));
    }

    private void projeEkle() {
        String ad = JOptionPane.showInputDialog(this, "Proje adı:");
        if (ad != null && !ad.trim().isEmpty()) {
            Proje yeni = grup.projeEkle(ad.trim());
            comboYenile();
            cmbProje.setSelectedItem(yeni);
            ozetGuncelle();
            lblBilgi.setText("Proje eklendi: " + yeni.getProjeAdi());
        }
    }

    private void uyeEkle() {
        String ad = JOptionPane.showInputDialog(this, "Ekip üyesi adı:");
        if (ad != null && !ad.trim().isEmpty()) {
            GrupUyesi yeni = grup.uyeEkle(ad.trim());
            comboYenile();
            cmbUye.setSelectedItem(yeni);
            lblBilgi.setText("Ekip üyesi eklendi: " + yeni.getUyeAdi());
        }
    }

    private void uyeSil() {
        GrupUyesi u = (GrupUyesi) cmbUye.getSelectedItem();
        if (u == null) return;
        if (!grup.uyeSil(u.getUyeNo())) {
            JOptionPane.showMessageDialog(this, "Üzerinde görev bulunan ekip üyesi silinemez.");
        } else {
            comboYenile();
            lblBilgi.setText("Ekip üyesi silindi: " + u.getUyeAdi());
        }
    }

    private void sorumluEkle() {
        String ad = JOptionPane.showInputDialog(this, "Sorumlu adı:");
        if (ad != null && !ad.trim().isEmpty()) {
            GrupSorumlusu yeni = grup.sorumluEkle(ad.trim());
            comboYenile();
            cmbSorumlu.setSelectedItem(yeni);
            lblBilgi.setText("Sorumlu eklendi: " + yeni.getSorumluAdi());
        }
    }

    private void sorumluSil() {
        GrupSorumlusu s = (GrupSorumlusu) cmbSorumlu.getSelectedItem();
        if (s == null) return;
        if (!grup.sorumluSil(s.getSorumluNo())) {
            JOptionPane.showMessageDialog(this, "Üzerinde görev bulunan sorumlu silinemez.");
        } else {
            comboYenile();
            lblBilgi.setText("Sorumlu silindi: " + s.getSorumluAdi());
        }
    }

    private void gorevEkle() {
        Proje p = (Proje) cmbProje.getSelectedItem();
        GrupUyesi u = (GrupUyesi) cmbUye.getSelectedItem();
        GrupSorumlusu s = (GrupSorumlusu) cmbSorumlu.getSelectedItem();
        String ad = txtGorevAdi.getText().trim();
        if (p == null || u == null || s == null || ad.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Proje, ekip üyesi, sorumlu ve görev adı boş bırakılamaz.");
            return;
        }
        try {
            LocalDate tarih = LocalDate.parse(txtTarih.getText().trim());
            int oncelik = cmbOncelik.getSelectedIndex() + 1;
            grup.gorevEkle(p, ad, txtAciklama.getText().trim(), tarih, GorevDurumu.YAPILACAK, oncelik, u, s);
            txtGorevAdi.setText("");
            txtAciklama.setText("");
            tabloyuYenile(grup.getTumGorevler());
            lblBilgi.setText("Görev kaydedildi.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Tarih formatı YYYY-AA-GG olmalı.");
        }
    }

    private void gorevGuncelle() {
        int satir = tablo.getSelectedRow();
        if (satir == -1) {
            JOptionPane.showMessageDialog(this, "Tablodan bir görev seçin.");
            return;
        }
        int no = (int) tabloModeli.getValueAt(satir, 0);
        Gorev g = grup.gorevAra(no);
        if (g == null) return;

        JTextField tfAciklama = new JTextField(g.getAciklama());
        JComboBox<GrupUyesi> cbUye = new JComboBox<>(grup.getUyeler());
        cbUye.setSelectedItem(g.getEkipUyesi());
        JComboBox<GrupSorumlusu> cbSorumlu = new JComboBox<>(grup.getSorumlular());
        cbSorumlu.setSelectedItem(g.getSorumlu());
        JComboBox<String> cbOncelik = new JComboBox<>(new String[]{"1 - Yüksek", "2 - Orta", "3 - Düşük"});
        cbOncelik.setSelectedIndex(g.getOncelik() - 1);
        JTextField tfTarih = new JTextField(g.getTeslimTarihi().toString());
        JComboBox<GorevDurumu> cbDurum = new JComboBox<>(GorevDurumu.values());
        cbDurum.setSelectedItem(g.getGorevDurumu());

        JPanel panel = new JPanel(new GridLayout(6, 2, 5, 5));
        panel.add(new JLabel("Açıklama:")); panel.add(tfAciklama);
        panel.add(new JLabel("Ekip Üyesi:")); panel.add(cbUye);
        panel.add(new JLabel("Sorumlu:")); panel.add(cbSorumlu);
        panel.add(new JLabel("Öncelik:")); panel.add(cbOncelik);
        panel.add(new JLabel("Teslim Tarihi:")); panel.add(tfTarih);
        panel.add(new JLabel("Durum:")); panel.add(cbDurum);

        if (JOptionPane.showConfirmDialog(this, panel, "Görev #" + no + " Güncelle", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                grup.gorevBilgileriniGuncelle(
                        no,
                        tfAciklama.getText().trim(),
                        (GrupUyesi) cbUye.getSelectedItem(),
                        (GrupSorumlusu) cbSorumlu.getSelectedItem(),
                        cbOncelik.getSelectedIndex() + 1,
                        LocalDate.parse(tfTarih.getText().trim()),
                        (GorevDurumu) cbDurum.getSelectedItem()
                );
                tabloyuYenile(grup.getTumGorevler());
                lblBilgi.setText("Görev güncellendi.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Tarih formatı hatalı.");
            }
        }
    }

    private void gorevSil() {
        int satir = tablo.getSelectedRow();
        if (satir == -1) return;
        int no = (int) tabloModeli.getValueAt(satir, 0);
        if (grup.gorevSil(no) != null) {
            tabloyuYenile(grup.getTumGorevler());
            lblBilgi.setText("Görev ve eski kayıtları silindi.");
        }
    }

    private void geriAl() {
        String sonuc = grup.geriAl();
        if (sonuc == null) {
            JOptionPane.showMessageDialog(this, "Geri alınacak işlem yok.");
            return;
        }
        tabloyuYenile(grup.getTumGorevler());
        lblBilgi.setText(sonuc);
    }

    private void projeyeGore() {
        Proje p = (Proje) cmbProje.getSelectedItem();
        if (p == null) return;
        tabloyuYenile(grup.projeyeGoreGorevler(p.getProjeNo()));
        lblBilgi.setText(p.getProjeAdi() + " görevleri listelendi.");
    }

    private void noIleAra() {
        String s = JOptionPane.showInputDialog(this, "Görev numarası:");
        if (s == null || s.trim().isEmpty()) return;
        try {
            Gorev g = grup.gorevAra(Integer.parseInt(s.trim()));
            if (g != null) {
                tabloyuYenile(new Gorev[]{g});
                lblBilgi.setText("Görev bulundu.");
            } else {
                JOptionPane.showMessageDialog(this, "Görev bulunamadı.");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Sayı giriniz.");
        }
    }

    private void uyeyeGore() {
        GrupUyesi u = (GrupUyesi) cmbUye.getSelectedItem();
        if (u == null) return;
        tabloyuYenile(grup.uyeyeGoreGorevler(u.getUyeNo()));
        lblBilgi.setText(u.getUyeAdi() + " görevleri listelendi.");
    }

    private void sorumluyaGore() {
        GrupSorumlusu s = (GrupSorumlusu) cmbSorumlu.getSelectedItem();
        if (s == null) return;
        tabloyuYenile(grup.sorumluyaGoreGorevler(s.getSorumluNo()));
        lblBilgi.setText(s.getSorumluAdi() + " görevleri listelendi.");
    }

    private void durumaGore() {
        GorevDurumu d = (GorevDurumu) cmbDurum.getSelectedItem();
        if (d == null) return;
        tabloyuYenile(grup.durumaGoreGorevler(d));
        lblBilgi.setText(d + " görevleri listelendi.");
    }
}

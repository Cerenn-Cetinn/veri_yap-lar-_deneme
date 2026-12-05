package ui;

import model.Gorev;
import model.GorevDurumu;
import model.Grup;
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
    private final JComboBox<GrupUyesi> cmbSorumlu = new JComboBox<>();
    private final JTextField txtGorevAdi = new JTextField(12);
    private final JTextField txtAciklama = new JTextField(14);
    private final JTextField txtTarih = new JTextField(LocalDate.now().plusDays(7).toString(), 9);
    private final JComboBox<String> cmbOncelik = new JComboBox<>(new String[]{"1 - Yüksek", "2 - Orta", "3 - Düşük"});
    private final JComboBox<GorevDurumu> cmbDurum = new JComboBox<>(GorevDurumu.values());

    private final JLabel lblOzet = new JLabel("Proje Özeti: -");
    private final JLabel lblBilgi = new JLabel("Hazır.");

    public GorevTakipArayuzu(Grup grup) {
        this.grup = grup;

        setTitle("Öğrenci Proje ve Görev Takip Sistemi");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 640);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        // Üst panel: Proje özeti + Proje/Üye/Görev ekleme
        JPanel ustPanel = new JPanel(new GridLayout(3, 1, 4, 4));
        ustPanel.setBorder(BorderFactory.createEmptyBorder(8, 10, 4, 10));

        JPanel ozetPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        lblOzet.setFont(new Font("SansSerif", Font.BOLD, 13));
        ozetPanel.add(lblOzet);

        JPanel satir1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        satir1.add(new JLabel("Proje:"));
        cmbProje.addActionListener(e -> ozetGuncelle());
        satir1.add(cmbProje);
        JButton btnProjeEkle = new JButton("Proje Ekle");
        btnProjeEkle.addActionListener(e -> projeEkle());
        satir1.add(btnProjeEkle);

        satir1.add(new JLabel("Üye:"));
        satir1.add(cmbSorumlu);
        JButton btnUyeEkle = new JButton("Üye Ekle");
        btnUyeEkle.addActionListener(e -> uyeEkle());
        satir1.add(btnUyeEkle);
        JButton btnUyeSil = new JButton("Üye Sil");
        btnUyeSil.addActionListener(e -> uyeSil());
        satir1.add(btnUyeSil);

        JPanel satir2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        satir2.add(new JLabel("Görev:"));
        satir2.add(txtGorevAdi);
        satir2.add(new JLabel("Açıklama:"));
        satir2.add(txtAciklama);
        satir2.add(new JLabel("Öncelik:"));
        satir2.add(cmbOncelik);
        satir2.add(new JLabel("Teslim (YYYY-AA-GG):"));
        satir2.add(txtTarih);
        JButton btnGorevEkle = new JButton("Görev Kaydet");
        btnGorevEkle.addActionListener(e -> gorevEkle());
        satir2.add(btnGorevEkle);

        ustPanel.add(ozetPanel);
        ustPanel.add(satir1);
        ustPanel.add(satir2);
        add(ustPanel, BorderLayout.NORTH);

        // Orta panel: Tablo
        String[] kolonlar = {"No", "Proje", "Görev Adı", "Açıklama", "Sorumlu", "Öncelik", "Teslim", "Durum", "Gecikme"};
        tabloModeli = new DefaultTableModel(kolonlar, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tablo = new JTable(tabloModeli);
        tablo.setRowHeight(24);
        add(new JScrollPane(tablo), BorderLayout.CENTER);

        // Alt panel: Güncelleme, Silme, Sıralama, Sorgulama ve Geri Alma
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
        JButton btnUyeAra = new JButton("Sorumluya Göre");
        btnUyeAra.addActionListener(e -> sorumluyaGore());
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

        GrupUyesi seciliU = (GrupUyesi) cmbSorumlu.getSelectedItem();
        cmbSorumlu.removeAllItems();
        for (GrupUyesi u : grup.getUyeler()) cmbSorumlu.addItem(u);
        if (seciliU != null) cmbSorumlu.setSelectedItem(seciliU);
    }

    private void tabloyuYenile(Gorev[] liste) {
        tabloModeli.setRowCount(0);
        for (Gorev g : liste) {
            tabloModeli.addRow(new Object[]{
                    g.getGorevNo(),
                    g.getProje() != null ? g.getProje().getProjeAdi() : "-",
                    g.getGorevAdi(),
                    g.getAciklama(),
                    g.getSorumlu() != null ? g.getSorumlu().getUyeAdi() : "-",
                    g.getOncelikMetni(),
                    g.getTeslimTarihi(),
                    g.getGorevDurumu(),
                    g.gecikmisMi() ? "Gecikti" : "-"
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
        String ad = JOptionPane.showInputDialog(this, "Üye adı:");
        if (ad != null && !ad.trim().isEmpty()) {
            GrupUyesi yeni = grup.uyeEkle(ad.trim());
            comboYenile();
            cmbSorumlu.setSelectedItem(yeni);
            lblBilgi.setText("Üye eklendi: " + yeni.getUyeAdi());
        }
    }

    private void uyeSil() {
        GrupUyesi u = (GrupUyesi) cmbSorumlu.getSelectedItem();
        if (u == null) return;
        if (!grup.uyeSil(u.getUyeNo())) {
            JOptionPane.showMessageDialog(this, "Üzerinde görev bulunan üye silinemez.");
        } else {
            comboYenile();
            lblBilgi.setText("Üye silindi: " + u.getUyeAdi());
        }
    }

    private void gorevEkle() {
        Proje p = (Proje) cmbProje.getSelectedItem();
        GrupUyesi u = (GrupUyesi) cmbSorumlu.getSelectedItem();
        String ad = txtGorevAdi.getText().trim();
        if (p == null || u == null || ad.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Proje, üye ve görev adı boş bırakılamaz.");
            return;
        }
        try {
            LocalDate tarih = LocalDate.parse(txtTarih.getText().trim());
            int oncelik = cmbOncelik.getSelectedIndex() + 1;
            grup.gorevEkle(p, ad, txtAciklama.getText().trim(), tarih, GorevDurumu.YAPILACAK, oncelik, u);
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
        cbUye.setSelectedItem(g.getSorumlu());
        JComboBox<String> cbOncelik = new JComboBox<>(new String[]{"1 - Yüksek", "2 - Orta", "3 - Düşük"});
        cbOncelik.setSelectedIndex(g.getOncelik() - 1);
        JTextField tfTarih = new JTextField(g.getTeslimTarihi().toString());
        JComboBox<GorevDurumu> cbDurum = new JComboBox<>(GorevDurumu.values());
        cbDurum.setSelectedItem(g.getGorevDurumu());

        JPanel panel = new JPanel(new GridLayout(5, 2, 5, 5));
        panel.add(new JLabel("Açıklama:")); panel.add(tfAciklama);
        panel.add(new JLabel("Sorumlu:")); panel.add(cbUye);
        panel.add(new JLabel("Öncelik:")); panel.add(cbOncelik);
        panel.add(new JLabel("Teslim Tarihi:")); panel.add(tfTarih);
        panel.add(new JLabel("Durum:")); panel.add(cbDurum);

        if (JOptionPane.showConfirmDialog(this, panel, "Görev #" + no + " Güncelle", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                grup.gorevBilgileriniGuncelle(
                        no,
                        tfAciklama.getText().trim(),
                        (GrupUyesi) cbUye.getSelectedItem(),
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

    private void sorumluyaGore() {
        GrupUyesi u = (GrupUyesi) cmbSorumlu.getSelectedItem();
        if (u == null) return;
        tabloyuYenile(grup.uyeyeGoreGorevler(u.getUyeNo()));
        lblBilgi.setText(u.getUyeAdi() + " görevleri listelendi.");
    }

    private void durumaGore() {
        GorevDurumu d = (GorevDurumu) cmbDurum.getSelectedItem();
        if (d == null) return;
        tabloyuYenile(grup.durumaGoreGorevler(d));
        lblBilgi.setText(d + " görevleri listelendi.");
    }
}

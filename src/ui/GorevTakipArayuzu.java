package ui;

import model.Gorev;
import model.GorevDurumu;
import model.Grup;
import model.GrupUyesi;
import model.Proje;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class GorevTakipArayuzu extends JFrame {
    private final Grup grup;

    private final DefaultTableModel tabloModeli;
    private final JTable gorevTablosu;

    // Kaydetme ve seçim bileşenleri
    private final JComboBox<Proje> cmbProje = new JComboBox<>();
    private final JComboBox<GrupUyesi> cmbSorumlu = new JComboBox<>();
    private final JTextField txtGorevAdi = new JTextField(14);
    private final JTextField txtAciklama = new JTextField(16);
    private final JTextField txtTeslimTarihi = new JTextField(LocalDate.now().plusDays(7).toString(), 9);
    private final JComboBox<String> cmbOncelik = new JComboBox<>(new String[]{
            "1 - Yüksek", "2 - Orta", "3 - Düşük"
    });
    private final JComboBox<GorevDurumu> cmbDurumFiltre = new JComboBox<>(GorevDurumu.values());

    // Üst özet etiketleri
    private final JLabel lblProjeOzeti = new JLabel();
    private final JLabel lblGenelOzet = new JLabel();
    private final JLabel lblDurumCubugu = new JLabel("Başlamak için önce bir Proje ve Ekip Üyesi ekleyin, ardından Görev oluşturun.");

    public GorevTakipArayuzu(Grup grup) {
        this.grup = grup;

        setTitle("VY-006 | Öğrenci Proje ve Görev Takip Sistemi");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1160, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        // --- ÜST BAŞLIK VE PROJE ÖZETİ PANELİ ---
        JPanel ustPanel = new JPanel(new BorderLayout(8, 6));
        ustPanel.setBorder(new EmptyBorder(12, 14, 10, 14));
        ustPanel.setBackground(new Color(45, 42, 68));

        JLabel lblBaslik = new JLabel("VY-006 | Öğrenci Proje ve Görev Takip Sistemi");
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblBaslik.setForeground(Color.WHITE);

        JPanel ozetSatirlari = new JPanel(new GridLayout(2, 1, 2, 2));
        ozetSatirlari.setOpaque(false);
        lblProjeOzeti.setForeground(new Color(255, 220, 160));
        lblProjeOzeti.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblGenelOzet.setForeground(new Color(215, 210, 245));
        lblGenelOzet.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        ozetSatirlari.add(lblProjeOzeti);
        ozetSatirlari.add(lblGenelOzet);

        ustPanel.add(lblBaslik, BorderLayout.NORTH);
        ustPanel.add(ozetSatirlari, BorderLayout.SOUTH);
        add(ustPanel, BorderLayout.NORTH);

        // --- ORTA PANEL ---
        JPanel ortaPanel = new JPanel(new BorderLayout(8, 8));
        ortaPanel.setBorder(new EmptyBorder(4, 12, 4, 12));

        // 1) KAYDETME PANELİ (Proje, Üye, Görev)
        JPanel kaydetmeKapsayici = new JPanel(new GridLayout(2, 1, 4, 4));
        kaydetmeKapsayici.setBorder(BorderFactory.createTitledBorder("Kaydetme (Proje, Ekip Üyesi ve Sorumlusu Belirlenmiş Görev)"));

        JPanel satir1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        satir1.add(new JLabel("Proje:"));
        cmbProje.setPreferredSize(new Dimension(210, 26));
        cmbProje.addActionListener(e -> ozetleriGuncelle());
        satir1.add(cmbProje);

        JButton btnProjeEkle = new JButton("+ Proje Ekle");
        btnProjeEkle.addActionListener(e -> projeEkleAksiyon());
        satir1.add(btnProjeEkle);

        satir1.add(new JLabel("   Ekip Üyesi (Sorumlu):"));
        cmbSorumlu.setPreferredSize(new Dimension(180, 26));
        satir1.add(cmbSorumlu);

        JButton btnUyeEkle = new JButton("+ Üye Ekle");
        btnUyeEkle.addActionListener(e -> uyeEkleAksiyon());
        satir1.add(btnUyeEkle);

        JButton btnUyeSil = new JButton("Üye Kaldır");
        btnUyeSil.addActionListener(e -> uyeSilAksiyon());
        satir1.add(btnUyeSil);

        JPanel satir2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        satir2.add(new JLabel("Görev Adı:"));
        satir2.add(txtGorevAdi);
        satir2.add(new JLabel("Açıklama:"));
        satir2.add(txtAciklama);
        satir2.add(new JLabel("Öncelik:"));
        satir2.add(cmbOncelik);
        satir2.add(new JLabel("Teslim (YYYY-AA-GG):"));
        satir2.add(txtTeslimTarihi);

        JButton btnGorevEkle = new JButton("Görev Kaydet");
        btnGorevEkle.addActionListener(e -> gorevEkleAksiyon());
        satir2.add(btnGorevEkle);

        kaydetmeKapsayici.add(satir1);
        kaydetmeKapsayici.add(satir2);
        ortaPanel.add(kaydetmeKapsayici, BorderLayout.NORTH);

        // 2) GÖREV TABLOSU
        String[] kolonlar = {"No", "Proje", "Görev Adı", "Açıklama", "Sorumlu", "Öncelik", "Teslim Tarihi", "Durum", "Gecikme"};
        tabloModeli = new DefaultTableModel(kolonlar, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        gorevTablosu = new JTable(tabloModeli);
        gorevTablosu.setRowHeight(26);
        gorevTablosu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ortaPanel.add(new JScrollPane(gorevTablosu), BorderLayout.CENTER);

        // 3) GÜNCELLEME, SİLME, SIRALAMA, SORGULAMA VE GERİ ALMA ÇUBUĞU
        JPanel altIslemKapsayici = new JPanel(new GridLayout(2, 1, 4, 4));

        JPanel yonetimSatiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        yonetimSatiri.setBorder(BorderFactory.createTitledBorder("Güncelleme, Silme, Sıralama ve Geri Alma"));

        JButton btnGuncelle = new JButton("Seçili Görevi Güncelle");
        btnGuncelle.addActionListener(e -> gorevGuncelleAksiyon());
        yonetimSatiri.add(btnGuncelle);

        JButton btnSil = new JButton("Seçili Görevi Sil");
        btnSil.addActionListener(e -> gorevSilAksiyon());
        yonetimSatiri.add(btnSil);

        JButton btnUndo = new JButton("Son Durumu Geri Al (Undo Stack)");
        btnUndo.addActionListener(e -> geriAlAksiyon());
        yonetimSatiri.add(btnUndo);

        JButton btnOncelikSirala = new JButton("Önceliğe Göre Sırala");
        btnOncelikSirala.addActionListener(e -> {
            tabloyuGuncelle(grup.onceligeGoreSirala());
            lblDurumCubugu.setText("Görevler Min-Heap (TaskPriorityQueue) ile önceliğe göre sıralandı.");
        });
        yonetimSatiri.add(btnOncelikSirala);

        JButton btnTarihSirala = new JButton("Teslim Tarihine Göre Sırala");
        btnTarihSirala.addActionListener(e -> {
            tabloyuGuncelle(grup.teslimTarihineGoreSirala());
            lblDurumCubugu.setText("Görevler Min-Heap (TaskPriorityQueue) ile teslim tarihine göre sıralandı.");
        });
        yonetimSatiri.add(btnTarihSirala);

        JPanel sorguSatiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        sorguSatiri.setBorder(BorderFactory.createTitledBorder("Sorgulama (Proje, Görev No, Sorumlu, Durum, Geciken)"));

        JButton btnProjeAra = new JButton("Seçili Projeye Göre");
        btnProjeAra.addActionListener(e -> projeyeGoreAraAksiyon());
        sorguSatiri.add(btnProjeAra);

        JButton btnNoAra = new JButton("Görev No ile Ara");
        btnNoAra.addActionListener(e -> noIleAraAksiyon());
        sorguSatiri.add(btnNoAra);

        JButton btnSorumluAra = new JButton("Seçili Sorumluya Göre");
        btnSorumluAra.addActionListener(e -> sorumluyaGoreAraAksiyon());
        sorguSatiri.add(btnSorumluAra);

        sorguSatiri.add(cmbDurumFiltre);
        JButton btnDurumAra = new JButton("Duruma Göre");
        btnDurumAra.addActionListener(e -> durumaGoreAraAksiyon());
        sorguSatiri.add(btnDurumAra);

        JButton btnGecikenAra = new JButton("Geciken Görevler");
        btnGecikenAra.addActionListener(e -> {
            Gorev[] liste = grup.gecikenGorevler();
            tabloyuGuncelle(liste);
            lblDurumCubugu.setText("Geciken görevler listelendi (" + liste.length + " adet).");
        });
        sorguSatiri.add(btnGecikenAra);

        JButton btnTumu = new JButton("Tüm Görevler");
        btnTumu.addActionListener(e -> {
            tabloyuGuncelle(grup.getTumGorevler());
            lblDurumCubugu.setText("Tüm görevler listelendi.");
        });
        sorguSatiri.add(btnTumu);

        altIslemKapsayici.add(yonetimSatiri);
        altIslemKapsayici.add(sorguSatiri);
        ortaPanel.add(altIslemKapsayici, BorderLayout.SOUTH);

        add(ortaPanel, BorderLayout.CENTER);

        // --- ALT DURUM ÇUBUĞU ---
        JPanel altPanel = new JPanel(new BorderLayout());
        altPanel.setBorder(new EmptyBorder(4, 14, 8, 14));
        altPanel.add(lblDurumCubugu, BorderLayout.WEST);
        add(altPanel, BorderLayout.SOUTH);

        projeleriYenile();
        uyeleriYenile();
        tabloyuGuncelle(grup.getTumGorevler());

        // Pencere kapanırken de verileri garanti olarak kaydet
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                grup.verileriKaydet();
            }
        });

        lblDurumCubugu.setText("Kayıt dosyası: " + grup.getKayitDosyaYolu()
                + " (" + grup.gorevSayisi() + " görev yüklendi)");
    }

    private void projeleriYenile() {
        Proje secili = (Proje) cmbProje.getSelectedItem();
        cmbProje.removeAllItems();
        Proje[] liste = grup.getProjeler();
        for (int i = 0; i < liste.length; i++) {
            cmbProje.addItem(liste[i]);
        }
        if (secili != null) {
            cmbProje.setSelectedItem(secili);
        }
    }

    private void uyeleriYenile() {
        GrupUyesi secili = (GrupUyesi) cmbSorumlu.getSelectedItem();
        cmbSorumlu.removeAllItems();
        GrupUyesi[] liste = grup.getUyeler();
        for (int i = 0; i < liste.length; i++) {
            cmbSorumlu.addItem(liste[i]);
        }
        if (secili != null) {
            cmbSorumlu.setSelectedItem(secili);
        }
    }

    private void tabloyuGuncelle(Gorev[] liste) {
        tabloModeli.setRowCount(0);
        for (int i = 0; i < liste.length; i++) {
            Gorev g = liste[i];
            tabloModeli.addRow(new Object[]{
                    g.getGorevNo(),
                    g.getProje() != null ? g.getProje().getProjeAdi() : "-",
                    g.getGorevAdi(),
                    g.getAciklama(),
                    g.getSorumlu() != null ? g.getSorumlu().getUyeAdi() : "-",
                    g.getOncelikMetni(),
                    g.getTeslimTarihi(),
                    g.getGorevDurumu().getEtiket(),
                    g.gecikmisMi() ? "GECİKTİ" : "-"
            });
        }
        projeleriYenile();
        ozetleriGuncelle();
    }

    private void ozetleriGuncelle() {
        Proje seciliProje = (Proje) cmbProje.getSelectedItem();
        lblProjeOzeti.setText("Proje Özeti: " + grup.projeOzetiMetni(seciliProje));

        Gorev acil = grup.enAcilGorev();
        String acilMetin = (acil != null)
                ? "#" + acil.getGorevNo() + " " + acil.getGorevAdi() + " (Öncelik " + acil.getOncelik() + ", Teslim: " + acil.getTeslimTarihi() + ")"
                : "Yok";
        lblGenelOzet.setText("Toplam Görev: " + grup.gorevSayisi()
                + "   |   En Acil Görev: " + acilMetin
                + "   |   Geri Alınabilir Durum Değişikliği: " + grup.undoSayisi());
    }

    private void projeEkleAksiyon() {
        String ad = JOptionPane.showInputDialog(this, "Yeni proje adı:");
        if (ad != null && !ad.trim().isEmpty()) {
            Proje yeni = grup.projeEkle(ad.trim());
            projeleriYenile();
            cmbProje.setSelectedItem(yeni);
            ozetleriGuncelle();
            lblDurumCubugu.setText("Yeni proje oluşturuldu: " + yeni.getProjeAdi());
        }
    }

    private void uyeEkleAksiyon() {
        String ad = JOptionPane.showInputDialog(this, "Yeni ekip üyesi adı soyadı:");
        if (ad != null && !ad.trim().isEmpty()) {
            GrupUyesi yeni = grup.uyeEkle(ad.trim());
            uyeleriYenile();
            cmbSorumlu.setSelectedItem(yeni);
            lblDurumCubugu.setText("Yeni ekip üyesi eklendi: " + yeni);
        }
    }

    private void uyeSilAksiyon() {
        GrupUyesi secili = (GrupUyesi) cmbSorumlu.getSelectedItem();
        if (secili == null) {
            JOptionPane.showMessageDialog(this, "Kaldırılacak ekip üyesi bulunmuyor.");
            return;
        }
        boolean silindi = grup.uyeSil(secili.getUyeNo());
        if (!silindi) {
            JOptionPane.showMessageDialog(this,
                    "Bu üyenin atanmış görevi bulunduğu için kaldırılamaz.\nÖnce görevlerini başka üyeye aktarın veya silin.",
                    "Üye Kaldırılamadı", JOptionPane.WARNING_MESSAGE);
            lblDurumCubugu.setText("Kural gereği görevi bulunan üye silinemedi: " + secili.getUyeAdi());
        } else {
            uyeleriYenile();
            lblDurumCubugu.setText("Görevi bulunmayan üye kaldırıldı: " + secili.getUyeAdi());
        }
    }

    private void gorevEkleAksiyon() {
        Proje proje = (Proje) cmbProje.getSelectedItem();
        GrupUyesi sorumlu = (GrupUyesi) cmbSorumlu.getSelectedItem();
        if (proje == null) {
            JOptionPane.showMessageDialog(this, "Önce bir proje ekleyin ve seçin.", "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (sorumlu == null) {
            JOptionPane.showMessageDialog(this, "Önce bir ekip üyesi (sorumlu) ekleyin ve seçin.", "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String ad = txtGorevAdi.getText().trim();
        if (ad.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Lütfen görev adını girin.", "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }
        LocalDate tarih;
        try {
            tarih = LocalDate.parse(txtTeslimTarihi.getText().trim());
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Teslim tarihi YYYY-AA-GG formatında olmalıdır (Örn: 2026-12-20).", "Hata", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int oncelik = cmbOncelik.getSelectedIndex() + 1;
        String aciklama = txtAciklama.getText().trim();

        Gorev eklenen = grup.gorevEkle(proje, ad, aciklama, tarih, GorevDurumu.YAPILACAK, oncelik, sorumlu);
        txtGorevAdi.setText("");
        txtAciklama.setText("");
        tabloyuGuncelle(grup.getTumGorevler());
        lblDurumCubugu.setText("Görev kaydedildi: #" + eklenen.getGorevNo() + " (" + proje.getProjeAdi() + ")");
    }

    private void gorevGuncelleAksiyon() {
        int seciliSatir = gorevTablosu.getSelectedRow();
        if (seciliSatir == -1) {
            JOptionPane.showMessageDialog(this, "Lütfen güncellemek için tablodan bir görev seçin.");
            return;
        }
        int gorevNo = (int) tabloModeli.getValueAt(seciliSatir, 0);
        Gorev gorev = grup.gorevAra(gorevNo);
        if (gorev == null) return;

        JTextField tfAciklama = new JTextField(gorev.getAciklama(), 20);
        JComboBox<GrupUyesi> cbSorumlu = new JComboBox<>(grup.getUyeler());
        cbSorumlu.setSelectedItem(gorev.getSorumlu());
        JComboBox<String> cbOncelik = new JComboBox<>(new String[]{"1 - Yüksek", "2 - Orta", "3 - Düşük"});
        cbOncelik.setSelectedIndex(Math.max(0, Math.min(2, gorev.getOncelik() - 1)));
        JTextField tfTarih = new JTextField(gorev.getTeslimTarihi().toString(), 12);
        JComboBox<GorevDurumu> cbDurum = new JComboBox<>(GorevDurumu.values());
        cbDurum.setSelectedItem(gorev.getGorevDurumu());

        JPanel panel = new JPanel(new GridLayout(5, 2, 6, 6));
        panel.add(new JLabel("Görev Açıklaması:"));
        panel.add(tfAciklama);
        panel.add(new JLabel("Sorumlu Üye:"));
        panel.add(cbSorumlu);
        panel.add(new JLabel("Öncelik:"));
        panel.add(cbOncelik);
        panel.add(new JLabel("Teslim Tarihi (YYYY-AA-GG):"));
        panel.add(tfTarih);
        panel.add(new JLabel("Durum:"));
        panel.add(cbDurum);

        int sonuc = JOptionPane.showConfirmDialog(this, panel,
                "Görev #" + gorevNo + " Güncelle — " + gorev.getGorevAdi(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (sonuc == JOptionPane.OK_OPTION) {
            try {
                LocalDate yeniTarih = LocalDate.parse(tfTarih.getText().trim());
                GrupUyesi yeniSorumlu = (GrupUyesi) cbSorumlu.getSelectedItem();
                int yeniOncelik = cbOncelik.getSelectedIndex() + 1;
                GorevDurumu yeniDurum = (GorevDurumu) cbDurum.getSelectedItem();

                grup.gorevBilgileriniGuncelle(gorevNo, tfAciklama.getText().trim(), yeniSorumlu, yeniOncelik, yeniTarih, yeniDurum);
                tabloyuGuncelle(grup.getTumGorevler());
                lblDurumCubugu.setText("Görev #" + gorevNo + " güncellendi ve proje özeti yenilendi.");
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Geçersiz tarih formatı! YYYY-AA-GG kullanın.", "Hata", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void gorevSilAksiyon() {
        int seciliSatir = gorevTablosu.getSelectedRow();
        if (seciliSatir == -1) {
            JOptionPane.showMessageDialog(this, "Lütfen silmek için tablodan bir görev seçin.");
            return;
        }
        int gorevNo = (int) tabloModeli.getValueAt(seciliSatir, 0);
        Gorev silinen = grup.gorevSil(gorevNo);
        if (silinen != null) {
            tabloyuGuncelle(grup.getTumGorevler());
            lblDurumCubugu.setText("Görev #" + silinen.getGorevNo() + " ve ona ait geçersiz işlem geçmişi silindi.");
        }
    }

    private void geriAlAksiyon() {
        String mesaj = grup.geriAl();
        if (mesaj == null) {
            JOptionPane.showMessageDialog(this, "Geri alınacak geçerli bir durum değişikliği bulunmuyor.");
            return;
        }
        tabloyuGuncelle(grup.getTumGorevler());
        lblDurumCubugu.setText(mesaj);
    }

    private void projeyeGoreAraAksiyon() {
        Proje secili = (Proje) cmbProje.getSelectedItem();
        if (secili == null) return;
        Gorev[] liste = grup.projeyeGoreGorevler(secili.getProjeNo());
        tabloyuGuncelle(liste);
        lblDurumCubugu.setText("'" + secili.getProjeAdi() + "' projesindeki görevler listelendi (" + liste.length + " adet).");
    }

    private void noIleAraAksiyon() {
        String girdi = JOptionPane.showInputDialog(this, "Aranacak Görev Numarası:");
        if (girdi == null || girdi.trim().isEmpty()) return;
        try {
            int no = Integer.parseInt(girdi.trim());
            Gorev bulunan = grup.gorevAra(no);
            if (bulunan != null) {
                tabloyuGuncelle(new Gorev[]{bulunan});
                lblDurumCubugu.setText("HashTable O(1) ile görev bulundu: #" + no);
            } else {
                JOptionPane.showMessageDialog(this, "Görev bulunamadı (#" + no + ").");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Lütfen geçerli bir sayı girin.");
        }
    }

    private void sorumluyaGoreAraAksiyon() {
        GrupUyesi secili = (GrupUyesi) cmbSorumlu.getSelectedItem();
        if (secili == null) return;
        Gorev[] liste = grup.uyeyeGoreGorevler(secili.getUyeNo());
        tabloyuGuncelle(liste);
        lblDurumCubugu.setText("'" + secili.getUyeAdi() + "' adlı sorumluya ait görevler listelendi (" + liste.length + " adet).");
    }

    private void durumaGoreAraAksiyon() {
        GorevDurumu secili = (GorevDurumu) cmbDurumFiltre.getSelectedItem();
        if (secili == null) return;
        Gorev[] liste = grup.durumaGoreGorevler(secili);
        tabloyuGuncelle(liste);
        lblDurumCubugu.setText("'" + secili + "' durumundaki görevler listelendi (" + liste.length + " adet).");
    }
}

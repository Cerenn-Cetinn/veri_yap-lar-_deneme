package ui;

import model.Gorev;
import model.GorevDurumu;
import model.Grup;
import model.GrupUyesi;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class GorevTakipArayuzu extends JFrame {
    private final Grup grup;

    private final DefaultTableModel tabloModeli;
    private final JTable gorevTablosu;

    private final JTextField txtGorevAdi = new JTextField(16);
    private final JTextField txtTeslimTarihi = new JTextField(LocalDate.now().plusDays(7).toString(), 10);
    private final JComboBox<GrupUyesi> cmbSorumlu = new JComboBox<>();
    private final JComboBox<String> cmbOncelik = new JComboBox<>(new String[]{
            "1 - Yüksek (Acil)", "2 - Orta", "3 - Düşük"
    });
    private final JComboBox<GorevDurumu> cmbDurumGuncelle = new JComboBox<>(GorevDurumu.values());

    private final JLabel lblToplam = new JLabel();
    private final JLabel lblEnAcil = new JLabel();
    private final JLabel lblUndo = new JLabel();
    private final JLabel lblDurumCubugu = new JLabel("Sistem hazır.");

    public GorevTakipArayuzu(Grup grup) {
        this.grup = grup;

        setTitle("VY-006 | Öğrenci Proje ve Görev Takip Sistemi");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1020, 640);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // --- ÜST BAŞLIK VE ÖZET PANELİ ---
        JPanel ustPanel = new JPanel(new BorderLayout(10, 8));
        ustPanel.setBorder(new EmptyBorder(12, 14, 6, 14));
        ustPanel.setBackground(new Color(45, 42, 68));

        JLabel lblBaslik = new JLabel("Öğrenci Proje ve Görev Takip Sistemi — " + grup.getGrupAdi());
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblBaslik.setForeground(Color.WHITE);

        JPanel ozetPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 2));
        ozetPanel.setOpaque(false);
        lblToplam.setForeground(new Color(220, 215, 255));
        lblEnAcil.setForeground(new Color(255, 200, 140));
        lblUndo.setForeground(new Color(175, 235, 200));
        ozetPanel.add(lblToplam);
        ozetPanel.add(lblEnAcil);
        ozetPanel.add(lblUndo);

        ustPanel.add(lblBaslik, BorderLayout.NORTH);
        ustPanel.add(ozetPanel, BorderLayout.SOUTH);
        add(ustPanel, BorderLayout.NORTH);

        // --- ORTA PANEL (FORM + TABLO + İŞLEMLER) ---
        JPanel ortaPanel = new JPanel(new BorderLayout(10, 10));
        ortaPanel.setBorder(new EmptyBorder(6, 14, 6, 14));

        // Görev Ekleme Formu
        JPanel formPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        formPanel.setBorder(BorderFactory.createTitledBorder("Yeni Görev Ekle (LinkedList + HashTable + PriorityQueue + Stack)"));
        formPanel.add(new JLabel("Görev Adı:"));
        formPanel.add(txtGorevAdi);
        formPanel.add(new JLabel("Sorumlu:"));
        formPanel.add(cmbSorumlu);
        formPanel.add(new JLabel("Öncelik:"));
        formPanel.add(cmbOncelik);
        formPanel.add(new JLabel("Teslim (YYYY-AA-GG):"));
        formPanel.add(txtTeslimTarihi);

        JButton btnEkle = new JButton("Görev Ekle");
        btnEkle.addActionListener(e -> gorevEkleAksiyon());
        formPanel.add(btnEkle);

        JButton btnUyeEkle = new JButton("+ Üye Ekle");
        btnUyeEkle.addActionListener(e -> uyeEkleAksiyon());
        formPanel.add(btnUyeEkle);

        ortaPanel.add(formPanel, BorderLayout.NORTH);

        // Görev Tablosu
        String[] kolonlar = {"Görev No", "Görev Adı", "Sorumlu", "Öncelik", "Teslim Tarihi", "Durum"};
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

        // İşlem Butonları Çubuğu
        JPanel islemPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        islemPanel.setBorder(BorderFactory.createTitledBorder("Veri Yapısı İşlemleri"));

        islemPanel.add(new JLabel("Yeni Durum:"));
        islemPanel.add(cmbDurumGuncelle);

        JButton btnGuncelle = new JButton("Durum Güncelle");
        btnGuncelle.addActionListener(e -> durumGuncelleAksiyon());
        islemPanel.add(btnGuncelle);

        JButton btnSil = new JButton("Seçili Görevi Sil");
        btnSil.addActionListener(e -> gorevSilAksiyon());
        islemPanel.add(btnSil);

        JButton btnUndo = new JButton("Geri Al (Undo Stack)");
        btnUndo.addActionListener(e -> geriAlAksiyon());
        islemPanel.add(btnUndo);

        JButton btnAraNo = new JButton("No ile Ara (HashTable)");
        btnAraNo.addActionListener(e -> noIleAraAksiyon());
        islemPanel.add(btnAraNo);

        JButton btnUyeFiltre = new JButton("Üyeye Göre Filtrele (HashTable)");
        btnUyeFiltre.addActionListener(e -> uyeyeGoreFiltreleAksiyon());
        islemPanel.add(btnUyeFiltre);

        JButton btnOncelikSirala = new JButton("Önceliğe Göre Sırala (Min-Heap)");
        btnOncelikSirala.addActionListener(e -> onceligeGoreListeleAksiyon());
        islemPanel.add(btnOncelikSirala);

        JButton btnTumu = new JButton("Tümünü Göster (LinkedList)");
        btnTumu.addActionListener(e -> {
            tabloyuGuncelle(grup.getTumGorevler());
            lblDurumCubugu.setText("Doubly Linked List üzerinden tüm görevler listelendi.");
        });
        islemPanel.add(btnTumu);

        ortaPanel.add(islemPanel, BorderLayout.SOUTH);
        add(ortaPanel, BorderLayout.CENTER);

        // --- ALT DURUM ÇUBUĞU ---
        JPanel altPanel = new JPanel(new BorderLayout());
        altPanel.setBorder(new EmptyBorder(4, 14, 8, 14));
        altPanel.add(lblDurumCubugu, BorderLayout.WEST);
        add(altPanel, BorderLayout.SOUTH);

        uyeleriYenile();
        tabloyuGuncelle(grup.getTumGorevler());
    }

    private void uyeleriYenile() {
        cmbSorumlu.removeAllItems();
        GrupUyesi[] liste = grup.getUyeler();
        for (int i = 0; i < liste.length; i++) {
            cmbSorumlu.addItem(liste[i]);
        }
    }

    private void tabloyuGuncelle(Gorev[] liste) {
        tabloModeli.setRowCount(0);
        for (int i = 0; i < liste.length; i++) {
            Gorev g = liste[i];
            tabloModeli.addRow(new Object[]{
                    g.getGorevNo(),
                    g.getGorevAdi(),
                    g.getSorumlu() != null ? g.getSorumlu().getUyeAdi() : "Atanmadı",
                    g.getOncelikMetni(),
                    g.getTeslimTarihi(),
                    g.getGorevDurumu().getEtiket()
            });
        }
        ozetleriGuncelle();
    }

    private void ozetleriGuncelle() {
        lblToplam.setText("Toplam Görev: " + grup.gorevSayisi());
        Gorev acil = grup.enAcilGorev();
        lblEnAcil.setText("En Acil Görev (Min-Heap): " +
                (acil != null ? "#" + acil.getGorevNo() + " " + acil.getGorevAdi() + " (Öncelik " + acil.getOncelik() + ")" : "Yok"));
        lblUndo.setText("Geri Alınabilir İşlem (Stack): " + grup.undoSayisi());
    }

    private void gorevEkleAksiyon() {
        String ad = txtGorevAdi.getText().trim();
        if (ad.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Lütfen görev adını girin.", "Uyarı", JOptionPane.WARNING_MESSAGE);
            return;
        }
        LocalDate tarih;
        try {
            tarih = LocalDate.parse(txtTeslimTarihi.getText().trim());
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Tarih formatı YYYY-AA-GG olmalıdır (Örn: 2026-12-20).", "Hata", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int oncelik = cmbOncelik.getSelectedIndex() + 1;
        GrupUyesi sorumlu = (GrupUyesi) cmbSorumlu.getSelectedItem();

        Gorev eklenen = grup.gorevEkle(ad, tarih, GorevDurumu.BASLAMADI, oncelik, sorumlu);
        txtGorevAdi.setText("");
        tabloyuGuncelle(grup.getTumGorevler());
        lblDurumCubugu.setText("Eklendi: #" + eklenen.getGorevNo() + " (LinkedList + HashTable + Min-Heap + UndoStack güncellendi)");
    }

    private void uyeEkleAksiyon() {
        String ad = JOptionPane.showInputDialog(this, "Yeni üye adı soyadı:");
        if (ad != null && !ad.trim().isEmpty()) {
            GrupUyesi yeni = grup.uyeEkle(ad.trim());
            uyeleriYenile();
            cmbSorumlu.setSelectedItem(yeni);
            lblDurumCubugu.setText("Yeni üye eklendi: " + yeni);
        }
    }

    private void durumGuncelleAksiyon() {
        int seciliSatir = gorevTablosu.getSelectedRow();
        if (seciliSatir == -1) {
            JOptionPane.showMessageDialog(this, "Lütfen tablodan bir görev seçin.");
            return;
        }
        int gorevNo = (int) tabloModeli.getValueAt(seciliSatir, 0);
        GorevDurumu yeniDurum = (GorevDurumu) cmbDurumGuncelle.getSelectedItem();

        grup.gorevDurumuGuncelle(gorevNo, yeniDurum);
        tabloyuGuncelle(grup.getTumGorevler());
        lblDurumCubugu.setText("HashTable O(1) ile #" + gorevNo + " bulundu ve durumu '" + yeniDurum + "' yapıldı.");
    }

    private void gorevSilAksiyon() {
        int seciliSatir = gorevTablosu.getSelectedRow();
        if (seciliSatir == -1) {
            JOptionPane.showMessageDialog(this, "Lütfen silmek için bir görev seçin.");
            return;
        }
        int gorevNo = (int) tabloModeli.getValueAt(seciliSatir, 0);
        Gorev silinen = grup.gorevSil(gorevNo);
        if (silinen != null) {
            tabloyuGuncelle(grup.getTumGorevler());
            lblDurumCubugu.setText("Silindi: #" + silinen.getGorevNo() + " (Geri almak için 'Geri Al' butonunu kullanabilirsiniz)");
        }
    }

    private void geriAlAksiyon() {
        String mesaj = grup.geriAl();
        if (mesaj == null) {
            JOptionPane.showMessageDialog(this, "Geri alınacak işlem bulunmuyor.");
            return;
        }
        tabloyuGuncelle(grup.getTumGorevler());
        lblDurumCubugu.setText("UndoStack: " + mesaj);
    }

    private void noIleAraAksiyon() {
        String girdi = JOptionPane.showInputDialog(this, "Aranacak Görev No:");
        if (girdi == null || girdi.trim().isEmpty()) return;
        try {
            int no = Integer.parseInt(girdi.trim());
            Gorev bulunan = grup.gorevAra(no);
            if (bulunan != null) {
                JOptionPane.showMessageDialog(this, bulunan.toString(), "HashTable O(1) Sonucu", JOptionPane.INFORMATION_MESSAGE);
                lblDurumCubugu.setText("HashTable O(1) araması başarılı: #" + no);
            } else {
                JOptionPane.showMessageDialog(this, "Görev bulunamadı (#" + no + ").");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Geçerli bir sayı girin.");
        }
    }

    private void uyeyeGoreFiltreleAksiyon() {
        GrupUyesi secili = (GrupUyesi) cmbSorumlu.getSelectedItem();
        if (secili == null) return;
        Gorev[] liste = grup.uyeyeGoreGorevler(secili.getUyeNo());
        tabloyuGuncelle(liste);
        lblDurumCubugu.setText("HashTable ile '" + secili.getUyeAdi() + "' adlı üyenin görevleri filtrelendi (" + liste.length + " adet).");
    }

    private void onceligeGoreListeleAksiyon() {
        Gorev[] sirali = grup.oncelikSiraliGorevler();
        tabloyuGuncelle(sirali);
        lblDurumCubugu.setText("TaskPriorityQueue (Min-Heap) ile tamamlanmamış görevler öncelik ve tarihe göre sıralandı.");
    }
}

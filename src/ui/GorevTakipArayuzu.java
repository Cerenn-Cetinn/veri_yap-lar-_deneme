package ui;

import model.Gorev;
import model.GorevDurumu;
import model.Grup;
import model.GrupSorumlusu;
import model.GrupUyesi;
import model.Proje;
import ui.ModernBilesenler.KartPanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;

import static ui.ModernBilesenler.*;

public class GorevTakipArayuzu extends JFrame {
    private final Grup grup;
    private final DefaultTableModel tabloModeli;
    private final JTable tablo;

    private final JComboBox<Proje> cmbProje = new JComboBox<>();
    private final JComboBox<GrupUyesi> cmbUye = new JComboBox<>();
    private final JComboBox<GrupSorumlusu> cmbSorumlu = new JComboBox<>();
    private final JComboBox<GorevDurumu> cmbDurum = new JComboBox<>(GorevDurumu.values());
    private final JTextField txtAramaNo = modernTextField(6);

    private final JLabel lblAktifProje = new JLabel("Tüm Projeler");
    private final JLabel lblToplamSayi = new JLabel("0");
    private final JLabel lblDevamSayi = new JLabel("0");
    private final JLabel lblTamamSayi = new JLabel("0");
    private final JLabel lblGecikenSayi = new JLabel("0");
    private final JLabel lblBilgi = new JLabel("Hazır.");

    public GorevTakipArayuzu(Grup grup) {
        this.grup = grup;

        setTitle("Öğrenci Proje ve Görev Takip Sistemi");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1240, 740);
        setMinimumSize(new Dimension(1020, 620));
        setLocationRelativeTo(null);
        getContentPane().setBackground(ARKA_PLAN);
        setLayout(new BorderLayout());

        comboStille(cmbProje);
        comboStille(cmbUye);
        comboStille(cmbSorumlu);
        comboStille(cmbDurum);

        add(solMenuOlustur(), BorderLayout.WEST);

        // Ana sağ içerik alanı
        JPanel anaAlan = new JPanel(new BorderLayout(0, 14));
        anaAlan.setBackground(ARKA_PLAN);
        anaAlan.setBorder(new EmptyBorder(18, 20, 14, 20));

        // Üst kısım: Başlık + 4 özet kartı + işlem çubuğu
        JPanel ustBlok = new JPanel();
        ustBlok.setLayout(new BoxLayout(ustBlok, BoxLayout.Y_AXIS));
        ustBlok.setOpaque(false);

        JPanel baslikSatiri = new JPanel(new BorderLayout());
        baslikSatiri.setOpaque(false);
        JLabel lblSayfaBaslik = new JLabel("Görev Yönetimi");
        lblSayfaBaslik.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblSayfaBaslik.setForeground(METIN_KOYU);
        lblAktifProje.setFont(FONT_NORMAL);
        lblAktifProje.setForeground(METIN_GRIMSI);
        baslikSatiri.add(lblSayfaBaslik, BorderLayout.WEST);
        baslikSatiri.add(lblAktifProje, BorderLayout.EAST);
        baslikSatiri.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

        JPanel kartlarSatiri = new JPanel(new GridLayout(1, 4, 12, 0));
        kartlarSatiri.setOpaque(false);
        kartlarSatiri.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));
        kartlarSatiri.add(ozetKartiOlustur("Toplam Görev", lblToplamSayi, METIN_KOYU, GRIMSI_BG));
        kartlarSatiri.add(ozetKartiOlustur("Devam Ediyor", lblDevamSayi, MAVI, MAVI_ACIK));
        kartlarSatiri.add(ozetKartiOlustur("Tamamlandı", lblTamamSayi, YESIL, YESIL_ACIK));
        kartlarSatiri.add(ozetKartiOlustur("Geciken", lblGecikenSayi, KIRMIZI, KIRMIZI_ACIK));

        ustBlok.add(baslikSatiri);
        ustBlok.add(Box.createVerticalStrut(12));
        ustBlok.add(kartlarSatiri);
        ustBlok.add(Box.createVerticalStrut(14));
        ustBlok.add(aracCubuguOlustur());

        anaAlan.add(ustBlok, BorderLayout.NORTH);

        // Tablo kartı
        String[] kolonlar = {"No", "Proje", "Görev Adı", "Açıklama", "Ekip Üyesi", "Sorumlu", "Öncelik", "Teslim Tarihi", "Durum"};
        tabloModeli = new DefaultTableModel(kolonlar, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tablo = new JTable(tabloModeli);
        tabloStille();

        // Çift tıklama ile hızlı güncelleme
        tablo.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tablo.getSelectedRow() != -1) {
                    gorevGuncelle();
                }
            }
        });

        KartPanel tabloKarti = new KartPanel(new BorderLayout());
        tabloKarti.setBorder(new EmptyBorder(6, 6, 6, 6));
        JScrollPane scroll = new JScrollPane(tablo);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        tabloKarti.add(scroll, BorderLayout.CENTER);

        anaAlan.add(tabloKarti, BorderLayout.CENTER);

        // Alt bilgi satırı
        JPanel altBar = new JPanel(new BorderLayout());
        altBar.setOpaque(false);
        lblBilgi.setFont(FONT_KUCUK);
        lblBilgi.setForeground(METIN_GRIMSI);
        altBar.add(lblBilgi, BorderLayout.WEST);
        anaAlan.add(altBar, BorderLayout.SOUTH);

        add(anaAlan, BorderLayout.CENTER);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                grup.verileriKaydet();
            }
        });

        comboYenile();
        tabloyuYenile(grup.getTumGorevler());
        lblBilgi.setText("Yüklenen görev sayısı: " + grup.gorevSayisi() + "  (Düzenlemek için satıra çift tıklayabilirsiniz)");
    }

    private JPanel solMenuOlustur() {
        JPanel sol = new JPanel();
        sol.setLayout(new BoxLayout(sol, BoxLayout.Y_AXIS));
        sol.setBackground(Color.WHITE);
        sol.setPreferredSize(new Dimension(265, 0));
        sol.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, KENARLIK),
                new EmptyBorder(18, 16, 16, 16)
        ));

        JLabel lblUygulama = new JLabel("Öğrenci Proje & Görev");
        lblUygulama.setFont(FONT_BASLIK);
        lblUygulama.setForeground(METIN_KOYU);
        lblUygulama.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblAlt = new JLabel("Takip Sistemi");
        lblAlt.setFont(FONT_KUCUK);
        lblAlt.setForeground(METIN_GRIMSI);
        lblAlt.setAlignmentX(Component.LEFT_ALIGNMENT);

        sol.add(lblUygulama);
        sol.add(lblAlt);
        sol.add(Box.createVerticalStrut(18));

        // Proje yönetimi
        sol.add(bolumEtiketi("PROJE"));
        sol.add(Box.createVerticalStrut(5));
        cmbProje.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        cmbProje.setAlignmentX(Component.LEFT_ALIGNMENT);
        cmbProje.addActionListener(e -> ozetGuncelle());
        sol.add(cmbProje);
        sol.add(Box.createVerticalStrut(6));

        JButton btnProjeEkle = ikincilButon("+ Yeni Proje");
        btnProjeEkle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        btnProjeEkle.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnProjeEkle.addActionListener(e -> projeEkle());
        sol.add(btnProjeEkle);
        sol.add(Box.createVerticalStrut(16));

        // Ekip üyesi yönetimi
        sol.add(bolumEtiketi("EKİP ÜYESİ"));
        sol.add(Box.createVerticalStrut(5));
        cmbUye.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        cmbUye.setAlignmentX(Component.LEFT_ALIGNMENT);
        sol.add(cmbUye);
        sol.add(Box.createVerticalStrut(6));

        JPanel uyeButonlar = new JPanel(new GridLayout(1, 2, 6, 0));
        uyeButonlar.setOpaque(false);
        uyeButonlar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        uyeButonlar.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton btnUyeEkle = ikincilButon("+ Ekle");
        btnUyeEkle.addActionListener(e -> uyeEkle());
        JButton btnUyeSil = tehlikeButon("Sil");
        btnUyeSil.addActionListener(e -> uyeSil());
        uyeButonlar.add(btnUyeEkle);
        uyeButonlar.add(btnUyeSil);
        sol.add(uyeButonlar);
        sol.add(Box.createVerticalStrut(16));

        // Sorumlu yönetimi
        sol.add(bolumEtiketi("SORUMLU"));
        sol.add(Box.createVerticalStrut(5));
        cmbSorumlu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        cmbSorumlu.setAlignmentX(Component.LEFT_ALIGNMENT);
        sol.add(cmbSorumlu);
        sol.add(Box.createVerticalStrut(6));

        JPanel sorumluButonlar = new JPanel(new GridLayout(1, 2, 6, 0));
        sorumluButonlar.setOpaque(false);
        sorumluButonlar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        sorumluButonlar.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton btnSorumluEkle = ikincilButon("+ Ekle");
        btnSorumluEkle.addActionListener(e -> sorumluEkle());
        JButton btnSorumluSil = tehlikeButon("Sil");
        btnSorumluSil.addActionListener(e -> sorumluSil());
        sorumluButonlar.add(btnSorumluEkle);
        sorumluButonlar.add(btnSorumluSil);
        sol.add(sorumluButonlar);
        sol.add(Box.createVerticalStrut(20));

        // Filtreler
        sol.add(bolumEtiketi("FİLTRELEME"));
        sol.add(Box.createVerticalStrut(6));

        sol.add(filtreButonu("Tüm Görevler", e -> {
            tabloyuYenile(grup.getTumGorevler());
            lblBilgi.setText("Tüm görevler listelendi.");
        }));
        sol.add(Box.createVerticalStrut(5));
        sol.add(filtreButonu("Seçili Proje", e -> projeyeGore()));
        sol.add(Box.createVerticalStrut(5));
        sol.add(filtreButonu("Seçili Ekip Üyesi", e -> uyeyeGore()));
        sol.add(Box.createVerticalStrut(5));
        sol.add(filtreButonu("Seçili Sorumlu", e -> sorumluyaGore()));
        sol.add(Box.createVerticalStrut(5));
        sol.add(filtreButonu("Geciken Görevler", e -> {
            tabloyuYenile(grup.gecikenGorevler());
            lblBilgi.setText("Geciken görevler listelendi.");
        }));
        sol.add(Box.createVerticalStrut(10));

        cmbDurum.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        cmbDurum.setAlignmentX(Component.LEFT_ALIGNMENT);
        sol.add(cmbDurum);
        sol.add(Box.createVerticalStrut(5));
        sol.add(filtreButonu("Duruma Göre Filtrele", e -> durumaGore()));

        sol.add(Box.createVerticalGlue());
        return sol;
    }

    private JLabel bolumEtiketi(String metin) {
        JLabel lbl = new JLabel(metin);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lbl.setForeground(METIN_GRIMSI);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JButton filtreButonu(String metin, java.awt.event.ActionListener aksiyon) {
        JButton btn = ikincilButon(metin);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.addActionListener(aksiyon);
        return btn;
    }

    private JPanel ozetKartiOlustur(String baslik, JLabel sayiEtiketi, Color vurgu, Color rozetBg) {
        KartPanel kart = new KartPanel(new BorderLayout(8, 4));
        kart.setBorder(new EmptyBorder(12, 16, 12, 16));

        JLabel lblBaslik = new JLabel(baslik);
        lblBaslik.setFont(FONT_KUCUK);
        lblBaslik.setForeground(METIN_GRIMSI);

        sayiEtiketi.setFont(FONT_SAYI);
        sayiEtiketi.setForeground(vurgu);

        JPanel cubuk = new JPanel();
        cubuk.setPreferredSize(new Dimension(4, 36));
        cubuk.setBackground(vurgu);

        JPanel metinPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        metinPanel.setOpaque(false);
        metinPanel.add(lblBaslik);
        metinPanel.add(sayiEtiketi);

        kart.add(cubuk, BorderLayout.WEST);
        kart.add(metinPanel, BorderLayout.CENTER);
        return kart;
    }

    private JPanel aracCubuguOlustur() {
        KartPanel bar = new KartPanel(new BorderLayout(10, 0));
        bar.setBorder(new EmptyBorder(10, 12, 10, 12));
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));

        JPanel sol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        sol.setOpaque(false);

        JButton btnYeniGorev = birincilButon("+ Yeni Görev");
        btnYeniGorev.addActionListener(e -> yeniGorevDialogAc());
        sol.add(btnYeniGorev);

        sol.add(Box.createHorizontalStrut(6));
        txtAramaNo.setToolTipText("Görev No ile ara");
        sol.add(new JLabel("No:"));
        sol.add(txtAramaNo);
        JButton btnAra = ikincilButon("Ara");
        btnAra.addActionListener(e -> noIleAra());
        sol.add(btnAra);

        JButton btnOncelik = ikincilButon("Önceliğe Göre");
        btnOncelik.addActionListener(e -> {
            tabloyuYenile(grup.onceligeGoreSirala());
            lblBilgi.setText("Görevler önceliğe göre sıralandı.");
        });
        sol.add(btnOncelik);

        JButton btnTarih = ikincilButon("Tarihe Göre");
        btnTarih.addActionListener(e -> {
            tabloyuYenile(grup.teslimTarihineGoreSirala());
            lblBilgi.setText("Görevler teslim tarihine göre sıralandı.");
        });
        sol.add(btnTarih);

        JPanel sag = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        sag.setOpaque(false);

        JButton btnGuncelle = ikincilButon("Düzenle");
        btnGuncelle.addActionListener(e -> gorevGuncelle());
        JButton btnUndo = ikincilButon("Geri Al");
        btnUndo.addActionListener(e -> geriAl());
        JButton btnSil = tehlikeButon("Sil");
        btnSil.addActionListener(e -> gorevSil());

        sag.add(btnGuncelle);
        sag.add(btnUndo);
        sag.add(btnSil);

        bar.add(sol, BorderLayout.WEST);
        bar.add(sag, BorderLayout.EAST);
        return bar;
    }

    private void tabloStille() {
        tablo.setFont(FONT_NORMAL);
        tablo.setForeground(METIN_KOYU);
        tablo.setRowHeight(36);
        tablo.setShowVerticalLines(false);
        tablo.setShowHorizontalLines(true);
        tablo.setGridColor(new Color(238, 242, 247));
        tablo.setIntercellSpacing(new Dimension(0, 1));
        tablo.setSelectionBackground(new Color(224, 236, 255));
        tablo.setSelectionForeground(METIN_KOYU);
        tablo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader header = tablo.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setForeground(METIN_GRIMSI);
        header.setBackground(new Color(248, 250, 252));
        header.setPreferredSize(new Dimension(0, 36));
        header.setReorderingAllowed(false);

        int[] genislikler = {45, 115, 145, 175, 115, 115, 95, 100, 105};
        for (int i = 0; i < genislikler.length; i++) {
            tablo.getColumnModel().getColumn(i).setPreferredWidth(genislikler[i]);
        }

        // Genel hücre dolgusu
        DefaultTableCellRenderer genelRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                if (!sel) {
                    setBackground(r % 2 == 0 ? Color.WHITE : new Color(250, 251, 253));
                }
                setForeground(METIN_KOYU);
                return this;
            }
        };
        for (int i = 0; i < tablo.getColumnCount(); i++) {
            tablo.getColumnModel().getColumn(i).setCellRenderer(genelRenderer);
        }

        // Öncelik sütunu renklendirme
        tablo.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                if (!sel) setBackground(r % 2 == 0 ? Color.WHITE : new Color(250, 251, 253));
                String s = v != null ? v.toString() : "";
                if (s.startsWith("1")) {
                    setForeground(KIRMIZI);
                    setFont(new Font("Segoe UI", Font.BOLD, 12));
                } else if (s.startsWith("2")) {
                    setForeground(TURUNCU);
                    setFont(new Font("Segoe UI", Font.BOLD, 12));
                } else {
                    setForeground(METIN_GRIMSI);
                    setFont(FONT_KUCUK);
                }
                return this;
            }
        });

        // Durum sütunu rozet görünümü
        tablo.getColumnModel().getColumn(8).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                String durum = v != null ? v.toString() : "";
                if ("Tamamlandı".equals(durum)) {
                    lbl.setBackground(YESIL_ACIK);
                    lbl.setForeground(YESIL);
                } else if ("Devam Ediyor".equals(durum)) {
                    lbl.setBackground(MAVI_ACIK);
                    lbl.setForeground(MAVI);
                } else if ("Gecikti".equals(durum)) {
                    lbl.setBackground(KIRMIZI_ACIK);
                    lbl.setForeground(KIRMIZI);
                } else {
                    lbl.setBackground(GRIMSI_BG);
                    lbl.setForeground(METIN_GRIMSI);
                }
                lbl.setOpaque(true);
                return lbl;
            }
        });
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
        Proje secili = (Proje) cmbProje.getSelectedItem();
        Gorev[] kaynak = (secili != null) ? grup.projeyeGoreGorevler(secili.getProjeNo()) : grup.getTumGorevler();

        if (secili != null) {
            grup.projeOzetiniGuncelle(secili);
            lblAktifProje.setText("Seçili Proje: " + secili.getProjeAdi() + " (" + secili.getProjeDurumu() + ")");
        } else {
            lblAktifProje.setText("Henüz proje seçilmedi");
        }

        int devam = 0, tamam = 0, geciken = 0;
        for (Gorev g : kaynak) {
            if (g.getGorevDurumu() == GorevDurumu.TAMAMLANDI) tamam++;
            else if (g.gecikmisMi()) geciken++;
            else if (g.getGorevDurumu() == GorevDurumu.DEVAM_EDIYOR) devam++;
        }

        lblToplamSayi.setText(String.valueOf(kaynak.length));
        lblDevamSayi.setText(String.valueOf(devam));
        lblTamamSayi.setText(String.valueOf(tamam));
        lblGecikenSayi.setText(String.valueOf(geciken));
    }

    private void projeEkle() {
        String ad = JOptionPane.showInputDialog(this, "Yeni proje adı:");
        if (ad != null && !ad.trim().isEmpty()) {
            Proje yeni = grup.projeEkle(ad.trim());
            comboYenile();
            cmbProje.setSelectedItem(yeni);
            ozetGuncelle();
            lblBilgi.setText("Proje eklendi: " + yeni.getProjeAdi());
        }
    }

    private void uyeEkle() {
        String ad = JOptionPane.showInputDialog(this, "Yeni ekip üyesi adı:");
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
        String ad = JOptionPane.showInputDialog(this, "Yeni sorumlu adı:");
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

    private void yeniGorevDialogAc() {
        if (grup.getProjeler().length == 0 || grup.getUyeler().length == 0 || grup.getSorumlular().length == 0) {
            JOptionPane.showMessageDialog(this, "Görev eklemek için sol menüden en az 1 Proje, 1 Ekip Üyesi ve 1 Sorumlu ekleyin.");
            return;
        }

        JComboBox<Proje> cbProje = new JComboBox<>(grup.getProjeler());
        cbProje.setSelectedItem(cmbProje.getSelectedItem());
        JTextField tfAd = modernTextField(18);
        JTextField tfAciklama = modernTextField(18);
        JComboBox<GrupUyesi> cbUye = new JComboBox<>(grup.getUyeler());
        cbUye.setSelectedItem(cmbUye.getSelectedItem());
        JComboBox<GrupSorumlusu> cbSorumlu = new JComboBox<>(grup.getSorumlular());
        cbSorumlu.setSelectedItem(cmbSorumlu.getSelectedItem());
        JComboBox<String> cbOncelik = new JComboBox<>(new String[]{"1 - Yüksek", "2 - Orta", "3 - Düşük"});
        JTextField tfTarih = modernTextField(12);
        tfTarih.setText(LocalDate.now().plusDays(7).toString());

        JPanel panel = new JPanel(new GridLayout(7, 2, 8, 8));
        panel.setBorder(new EmptyBorder(6, 4, 6, 4));
        panel.add(new JLabel("Proje:")); panel.add(cbProje);
        panel.add(new JLabel("Görev Adı:")); panel.add(tfAd);
        panel.add(new JLabel("Açıklama:")); panel.add(tfAciklama);
        panel.add(new JLabel("Ekip Üyesi:")); panel.add(cbUye);
        panel.add(new JLabel("Sorumlu:")); panel.add(cbSorumlu);
        panel.add(new JLabel("Öncelik:")); panel.add(cbOncelik);
        panel.add(new JLabel("Teslim Tarihi (YYYY-AA-GG):")); panel.add(tfTarih);

        if (JOptionPane.showConfirmDialog(this, panel, "Yeni Görev Oluştur", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            String ad = tfAd.getText().trim();
            if (ad.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Görev adı boş bırakılamaz.");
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
                tabloyuYenile(grup.getTumGorevler());
                lblBilgi.setText("Yeni görev kaydedildi: " + ad);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Tarih formatı YYYY-AA-GG olmalıdır.");
            }
        }
    }

    private void gorevGuncelle() {
        int satir = tablo.getSelectedRow();
        if (satir == -1) {
            JOptionPane.showMessageDialog(this, "Düzenlemek için tablodan bir görev seçin.");
            return;
        }
        int no = (int) tabloModeli.getValueAt(satir, 0);
        Gorev g = grup.gorevAra(no);
        if (g == null) return;

        JTextField tfAciklama = modernTextField(18);
        tfAciklama.setText(g.getAciklama());
        JComboBox<GrupUyesi> cbUye = new JComboBox<>(grup.getUyeler());
        cbUye.setSelectedItem(g.getEkipUyesi());
        JComboBox<GrupSorumlusu> cbSorumlu = new JComboBox<>(grup.getSorumlular());
        cbSorumlu.setSelectedItem(g.getSorumlu());
        JComboBox<String> cbOncelik = new JComboBox<>(new String[]{"1 - Yüksek", "2 - Orta", "3 - Düşük"});
        cbOncelik.setSelectedIndex(g.getOncelik() - 1);
        JTextField tfTarih = modernTextField(12);
        tfTarih.setText(g.getTeslimTarihi().toString());
        JComboBox<GorevDurumu> cbDurum = new JComboBox<>(GorevDurumu.values());
        cbDurum.setSelectedItem(g.getGorevDurumu());

        JPanel panel = new JPanel(new GridLayout(6, 2, 8, 8));
        panel.setBorder(new EmptyBorder(6, 4, 6, 4));
        panel.add(new JLabel("Açıklama:")); panel.add(tfAciklama);
        panel.add(new JLabel("Ekip Üyesi:")); panel.add(cbUye);
        panel.add(new JLabel("Sorumlu:")); panel.add(cbSorumlu);
        panel.add(new JLabel("Öncelik:")); panel.add(cbOncelik);
        panel.add(new JLabel("Teslim Tarihi (YYYY-AA-GG):")); panel.add(tfTarih);
        panel.add(new JLabel("Durum:")); panel.add(cbDurum);

        if (JOptionPane.showConfirmDialog(this, panel, "Görev #" + no + " Düzenle", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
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
                lblBilgi.setText("Görev #" + no + " güncellendi.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Tarih formatı hatalı.");
            }
        }
    }

    private void gorevSil() {
        int satir = tablo.getSelectedRow();
        if (satir == -1) {
            JOptionPane.showMessageDialog(this, "Silmek için tablodan bir görev seçin.");
            return;
        }
        int no = (int) tabloModeli.getValueAt(satir, 0);
        if (grup.gorevSil(no) != null) {
            tabloyuYenile(grup.getTumGorevler());
            lblBilgi.setText("Görev #" + no + " ve eski işlem kayıtları silindi.");
        }
    }

    private void geriAl() {
        String sonuc = grup.geriAl();
        if (sonuc == null) {
            JOptionPane.showMessageDialog(this, "Geri alınacak durum değişikliği yok.");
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
        String s = txtAramaNo.getText().trim();
        if (s.isEmpty()) {
            s = JOptionPane.showInputDialog(this, "Görev numarası:");
        }
        if (s == null || s.trim().isEmpty()) return;
        try {
            Gorev g = grup.gorevAra(Integer.parseInt(s.trim()));
            if (g != null) {
                tabloyuYenile(new Gorev[]{g});
                lblBilgi.setText("Görev #" + g.getGorevNo() + " bulundu.");
            } else {
                JOptionPane.showMessageDialog(this, "Görev bulunamadı.");
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Geçerli bir sayı girin.");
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

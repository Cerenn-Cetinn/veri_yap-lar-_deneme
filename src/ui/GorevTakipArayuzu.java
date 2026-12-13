package ui;

import model.Gorev;
import model.GorevDurumu;
import model.Grup;
import model.GrupSorumlusu;
import model.GrupUyesi;
import model.Proje;
import ui.ModernBilesenler.IlerlemeCubugu;
import ui.ModernBilesenler.KartPanel;
import ui.ModernBilesenler.ModernButon;
import ui.ModernBilesenler.ModernTextField;
import ui.ModernBilesenler.RozetEtiketi;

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

import static ui.ModernBilesenler.*;

public class GorevTakipArayuzu extends JFrame {
    private final Grup grup;
    private Gorev[] aktifListe = new Gorev[0];

    private final DefaultTableModel tabloModeli;
    private final JTable tablo;
    private final CardLayout gorunumLayout = new CardLayout();
    private final JPanel gorunumKapsayici = new JPanel(gorunumLayout);
    private final JPanel kanbanPanel = new JPanel(new GridLayout(1, 4, 14, 0));

    private final JComboBox<Proje> cmbProje = new JComboBox<>();
    private final JComboBox<GrupUyesi> cmbUye = new JComboBox<>();
    private final JComboBox<GrupSorumlusu> cmbSorumlu = new JComboBox<>();
    private final JComboBox<GorevDurumu> cmbDurum = new JComboBox<>(GorevDurumu.values());
    private final ModernTextField txtAramaNo = new ModernTextField(8, "Görev No...");

    private final JLabel lblSayfaBaslik = new JLabel("Tüm Görevler");
    private final JLabel lblAktifProje = new JLabel("Proje seçilmedi");
    private final JLabel lblIlerlemeYuzde = new JLabel("%0");
    private final IlerlemeCubugu ilerlemeCubugu = new IlerlemeCubugu();

    private final JLabel lblToplamSayi = new JLabel("0");
    private final JLabel lblDevamSayi = new JLabel("0");
    private final JLabel lblTamamSayi = new JLabel("0");
    private final JLabel lblGecikenSayi = new JLabel("0");
    private final JLabel lblBilgi = new JLabel("Hazır.");

    private ModernButon btnTabloGorunum;
    private ModernButon btnKanbanGorunum;
    private boolean kanbanAktif = false;

    public GorevTakipArayuzu(Grup grup) {
        this.grup = grup;

        setTitle("Öğrenci Proje ve Görev Takip Sistemi");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1300, 780);
        setMinimumSize(new Dimension(1080, 660));
        setLocationRelativeTo(null);
        getContentPane().setBackground(ARKA_PLAN);
        setLayout(new BorderLayout());

        modernCombo(cmbProje, true);
        modernCombo(cmbUye, true);
        modernCombo(cmbSorumlu, true);
        modernCombo(cmbDurum, true);

        add(solMenuOlustur(), BorderLayout.WEST);

        // Sağ ana çalışma alanı
        JPanel anaAlan = new JPanel(new BorderLayout(0, 14));
        anaAlan.setBackground(ARKA_PLAN);
        anaAlan.setBorder(new EmptyBorder(20, 24, 14, 24));

        // Üst blok: Başlık + görünüm seçici + 4 kart + araç çubuğu
        JPanel ustBlok = new JPanel();
        ustBlok.setLayout(new BoxLayout(ustBlok, BoxLayout.Y_AXIS));
        ustBlok.setOpaque(false);

        ustBlok.add(ustBaslikOlustur());
        ustBlok.add(Box.createVerticalStrut(14));
        ustBlok.add(kartlarSatiriOlustur());
        ustBlok.add(Box.createVerticalStrut(14));
        ustBlok.add(aracCubuguOlustur());

        anaAlan.add(ustBlok, BorderLayout.NORTH);

        // Görünüm 1: Modern Tablo
        String[] kolonlar = {"No", "Proje", "Görev Adı", "Açıklama", "Ekip Üyesi", "Sorumlu", "Öncelik", "Teslim", "Durum"};
        tabloModeli = new DefaultTableModel(kolonlar, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tablo = new JTable(tabloModeli);
        tabloStille();
        tablo.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tablo.getSelectedRow() != -1) {
                    gorevGuncelle();
                }
            }
        });

        KartPanel tabloKarti = new KartPanel(new BorderLayout());
        tabloKarti.setBorder(new EmptyBorder(8, 8, 8, 8));
        JScrollPane tabloScroll = new JScrollPane(tablo);
        tabloScroll.getViewport().setBackground(Color.WHITE);
        inceScrollStille(tabloScroll);
        tabloKarti.add(tabloScroll, BorderLayout.CENTER);

        // Görünüm 2: Modern 4 Sütunlu Kanban Panosu
        kanbanPanel.setOpaque(false);
        JScrollPane kanbanScroll = new JScrollPane(kanbanPanel);
        kanbanScroll.getViewport().setBackground(ARKA_PLAN);
        inceScrollStille(kanbanScroll);

        gorunumKapsayici.setOpaque(false);
        gorunumKapsayici.add(tabloKarti, "TABLO");
        gorunumKapsayici.add(kanbanScroll, "KANBAN");

        anaAlan.add(gorunumKapsayici, BorderLayout.CENTER);

        // Alt durum çubuğu
        JPanel altBar = new JPanel(new BorderLayout());
        altBar.setOpaque(false);
        lblBilgi.setFont(FONT_KUCUK);
        lblBilgi.setForeground(METIN_ORTA);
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
        listeyiGoster(grup.getTumGorevler(), "Tüm Görevler");
        lblBilgi.setText("Yüklenen görev sayısı: " + grup.gorevSayisi() + "  •  Düzenlemek için göreve çift tıklayın");
    }

    private JPanel ustBaslikOlustur() {
        JPanel bar = new JPanel(new BorderLayout(12, 0));
        bar.setOpaque(false);
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        JPanel sol = new JPanel();
        sol.setLayout(new BoxLayout(sol, BoxLayout.Y_AXIS));
        sol.setOpaque(false);

        lblSayfaBaslik.setFont(FONT_BASLIK);
        lblSayfaBaslik.setForeground(METIN_KOYU);

        JPanel altSatir = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        altSatir.setOpaque(false);
        lblAktifProje.setFont(FONT_KUCUK);
        lblAktifProje.setForeground(METIN_ORTA);
        lblIlerlemeYuzde.setFont(FONT_KUCUK_KALIN);
        lblIlerlemeYuzde.setForeground(MAVI);
        altSatir.add(lblAktifProje);
        altSatir.add(ilerlemeCubugu);
        altSatir.add(lblIlerlemeYuzde);

        sol.add(lblSayfaBaslik);
        sol.add(Box.createVerticalStrut(2));
        sol.add(altSatir);

        JPanel sag = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        sag.setOpaque(false);

        btnTabloGorunum = new ModernButon("Tablo", MAVI, MAVI_HOVER, Color.WHITE, null, 9);
        btnKanbanGorunum = ikincilButon("Kanban Panosu");
        btnTabloGorunum.addActionListener(e -> gorunumDegistir(false));
        btnKanbanGorunum.addActionListener(e -> gorunumDegistir(true));

        ModernButon btnYeni = birincilButon("+ Yeni Görev");
        btnYeni.addActionListener(e -> yeniGorevAc());

        sag.add(btnTabloGorunum);
        sag.add(btnKanbanGorunum);
        sag.add(Box.createHorizontalStrut(6));
        sag.add(btnYeni);

        bar.add(sol, BorderLayout.WEST);
        bar.add(sag, BorderLayout.EAST);
        return bar;
    }

    private void gorunumDegistir(boolean kanban) {
        kanbanAktif = kanban;
        gorunumLayout.show(gorunumKapsayici, kanban ? "KANBAN" : "TABLO");
        if (kanban) {
            btnKanbanGorunum.renkGuncelle(MAVI, MAVI_HOVER, Color.WHITE, null);
            btnTabloGorunum.renkGuncelle(Color.WHITE, GRIMSI_BG, METIN_KOYU, KENARLIK);
            kanbanYenile();
        } else {
            btnTabloGorunum.renkGuncelle(MAVI, MAVI_HOVER, Color.WHITE, null);
            btnKanbanGorunum.renkGuncelle(Color.WHITE, GRIMSI_BG, METIN_KOYU, KENARLIK);
        }
    }

    private JPanel kartlarSatiriOlustur() {
        JPanel satir = new JPanel(new GridLayout(1, 4, 14, 0));
        satir.setOpaque(false);
        satir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        satir.add(kpiKarti("Toplam Görev", lblToplamSayi, METIN_KOYU, GRIMSI_BG));
        satir.add(kpiKarti("Devam Ediyor", lblDevamSayi, MAVI, MAVI_ACIK));
        satir.add(kpiKarti("Tamamlandı", lblTamamSayi, YESIL, YESIL_ACIK));
        satir.add(kpiKarti("Geciken", lblGecikenSayi, KIRMIZI, KIRMIZI_ACIK));
        return satir;
    }

    private JPanel kpiKarti(String baslik, JLabel sayi, Color vurgu, Color noktaBg) {
        KartPanel kart = new KartPanel(new BorderLayout(10, 4));
        kart.setBorder(new EmptyBorder(14, 18, 14, 18));

        JLabel lblB = new JLabel(baslik);
        lblB.setFont(FONT_KUCUK_KALIN);
        lblB.setForeground(METIN_ORTA);

        sayi.setFont(FONT_SAYI);
        sayi.setForeground(vurgu);

        JComponent nokta = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(noktaBg);
                g2.fillOval(0, 4, 34, 34);
                g2.setColor(vurgu);
                g2.fillOval(11, 15, 12, 12);
                g2.dispose();
            }
        };
        nokta.setPreferredSize(new Dimension(38, 42));

        JPanel metin = new JPanel(new GridLayout(2, 1, 0, 2));
        metin.setOpaque(false);
        metin.add(lblB);
        metin.add(sayi);

        kart.add(metin, BorderLayout.CENTER);
        kart.add(nokta, BorderLayout.EAST);
        return kart;
    }

    private JPanel aracCubuguOlustur() {
        KartPanel bar = new KartPanel(new BorderLayout(10, 0));
        bar.setBorder(new EmptyBorder(10, 14, 10, 14));
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));

        JPanel sol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        sol.setOpaque(false);

        txtAramaNo.addActionListener(e -> noIleAra());
        sol.add(txtAramaNo);
        ModernButon btnAra = ikincilButon("Ara");
        btnAra.addActionListener(e -> noIleAra());
        sol.add(btnAra);

        sol.add(Box.createHorizontalStrut(6));
        ModernButon btnOncelik = ikincilButon("Önceliğe Göre");
        btnOncelik.addActionListener(e -> {
            listeyiGoster(grup.onceligeGoreSirala(), "Önceliğe Göre Sıralı");
            lblBilgi.setText("Görevler önceliğe göre sıralandı.");
        });
        ModernButon btnTarih = ikincilButon("Tarihe Göre");
        btnTarih.addActionListener(e -> {
            listeyiGoster(grup.teslimTarihineGoreSirala(), "Teslim Tarihine Göre Sıralı");
            lblBilgi.setText("Görevler teslim tarihine göre sıralandı.");
        });
        sol.add(btnOncelik);
        sol.add(btnTarih);

        JPanel sag = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        sag.setOpaque(false);
        ModernButon btnDuzenle = ikincilButon("Düzenle");
        btnDuzenle.addActionListener(e -> gorevGuncelle());
        ModernButon btnUndo = ikincilButon("Geri Al");
        btnUndo.addActionListener(e -> geriAl());
        ModernButon btnSil = tehlikeButon("Sil");
        btnSil.addActionListener(e -> gorevSil());
        sag.add(btnDuzenle);
        sag.add(btnUndo);
        sag.add(btnSil);

        bar.add(sol, BorderLayout.WEST);
        bar.add(sag, BorderLayout.EAST);
        return bar;
    }

    private JPanel solMenuOlustur() {
        JPanel sol = new JPanel();
        sol.setLayout(new BoxLayout(sol, BoxLayout.Y_AXIS));
        sol.setBackground(MENU_BG);
        sol.setPreferredSize(new Dimension(270, 0));
        sol.setBorder(new EmptyBorder(20, 16, 16, 16));

        // Logo ve uygulama başlığı
        JPanel logoSatiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        logoSatiri.setOpaque(false);
        logoSatiri.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoSatiri.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        JComponent logoIkon = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(MAVI);
                g2.fillRoundRect(0, 0, 34, 34, 10, 10);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(10, 17, 15, 22);
                g2.drawLine(15, 22, 24, 12);
                g2.dispose();
            }
        };
        logoIkon.setPreferredSize(new Dimension(34, 34));

        JPanel baslikMetin = new JPanel(new GridLayout(2, 1));
        baslikMetin.setOpaque(false);
        JLabel l1 = new JLabel("Proje & Görev");
        l1.setFont(new Font("Segoe UI", Font.BOLD, 15));
        l1.setForeground(MENU_METIN);
        JLabel l2 = new JLabel("Takip Sistemi");
        l2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        l2.setForeground(MENU_ALT_METIN);
        baslikMetin.add(l1);
        baslikMetin.add(l2);

        logoSatiri.add(logoIkon);
        logoSatiri.add(baslikMetin);
        sol.add(logoSatiri);
        sol.add(Box.createVerticalStrut(20));

        // Hızlı görünümler
        sol.add(menuEtiketi("GÖRÜNÜMLER"));
        sol.add(Box.createVerticalStrut(6));
        sol.add(menuFiltreButonu("Tüm Görevler", e -> listeyiGoster(grup.getTumGorevler(), "Tüm Görevler")));
        sol.add(Box.createVerticalStrut(4));
        sol.add(menuFiltreButonu("Seçili Proje", e -> projeyeGore()));
        sol.add(Box.createVerticalStrut(4));
        sol.add(menuFiltreButonu("Seçili Ekip Üyesi", e -> uyeyeGore()));
        sol.add(Box.createVerticalStrut(4));
        sol.add(menuFiltreButonu("Seçili Sorumlu", e -> sorumluyaGore()));
        sol.add(Box.createVerticalStrut(4));
        sol.add(menuFiltreButonu("Geciken Görevler", e -> listeyiGoster(grup.gecikenGorevler(), "Geciken Görevler")));
        sol.add(Box.createVerticalStrut(16));

        // Proje yönetimi
        sol.add(menuEtiketi("PROJE"));
        sol.add(Box.createVerticalStrut(5));
        cmbProje.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        cmbProje.setAlignmentX(Component.LEFT_ALIGNMENT);
        cmbProje.addActionListener(e -> ozetGuncelle());
        sol.add(cmbProje);
        sol.add(Box.createVerticalStrut(6));
        ModernButon btnProjeEkle = koyuButon("+ Yeni Proje");
        btnProjeEkle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        btnProjeEkle.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnProjeEkle.addActionListener(e -> projeEkle());
        sol.add(btnProjeEkle);
        sol.add(Box.createVerticalStrut(14));

        // Ekip üyesi yönetimi
        sol.add(menuEtiketi("EKİP ÜYESİ"));
        sol.add(Box.createVerticalStrut(5));
        cmbUye.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        cmbUye.setAlignmentX(Component.LEFT_ALIGNMENT);
        sol.add(cmbUye);
        sol.add(Box.createVerticalStrut(6));
        JPanel uyeSatir = new JPanel(new GridLayout(1, 2, 6, 0));
        uyeSatir.setOpaque(false);
        uyeSatir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        uyeSatir.setAlignmentX(Component.LEFT_ALIGNMENT);
        ModernButon btnUyeEkle = koyuButon("+ Ekle");
        btnUyeEkle.addActionListener(e -> uyeEkle());
        ModernButon btnUyeSil = koyuButon("Sil");
        btnUyeSil.addActionListener(e -> uyeSil());
        uyeSatir.add(btnUyeEkle);
        uyeSatir.add(btnUyeSil);
        sol.add(uyeSatir);
        sol.add(Box.createVerticalStrut(14));

        // Sorumlu yönetimi
        sol.add(menuEtiketi("SORUMLU"));
        sol.add(Box.createVerticalStrut(5));
        cmbSorumlu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        cmbSorumlu.setAlignmentX(Component.LEFT_ALIGNMENT);
        sol.add(cmbSorumlu);
        sol.add(Box.createVerticalStrut(6));
        JPanel sorumluSatir = new JPanel(new GridLayout(1, 2, 6, 0));
        sorumluSatir.setOpaque(false);
        sorumluSatir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        sorumluSatir.setAlignmentX(Component.LEFT_ALIGNMENT);
        ModernButon btnSorumluEkle = koyuButon("+ Ekle");
        btnSorumluEkle.addActionListener(e -> sorumluEkle());
        ModernButon btnSorumluSil = koyuButon("Sil");
        btnSorumluSil.addActionListener(e -> sorumluSil());
        sorumluSatir.add(btnSorumluEkle);
        sorumluSatir.add(btnSorumluSil);
        sol.add(sorumluSatir);
        sol.add(Box.createVerticalStrut(14));

        // Duruma göre filtre
        sol.add(menuEtiketi("DURUMA GÖRE FİLTRE"));
        sol.add(Box.createVerticalStrut(5));
        cmbDurum.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        cmbDurum.setAlignmentX(Component.LEFT_ALIGNMENT);
        sol.add(cmbDurum);
        sol.add(Box.createVerticalStrut(6));
        ModernButon btnDurumFiltre = koyuButon("Filtrele");
        btnDurumFiltre.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        btnDurumFiltre.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnDurumFiltre.addActionListener(e -> durumaGore());
        sol.add(btnDurumFiltre);

        sol.add(Box.createVerticalGlue());
        return sol;
    }

    private JLabel menuEtiketi(String metin) {
        JLabel l = new JLabel(metin);
        l.setFont(new Font("Segoe UI", Font.BOLD, 10));
        l.setForeground(MENU_ALT_METIN);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private ModernButon menuFiltreButonu(String metin, java.awt.event.ActionListener aksiyon) {
        ModernButon b = new ModernButon(metin, MENU_BG, MENU_KART, MENU_METIN, null, 8);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setFont(FONT_KUCUK);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.addActionListener(aksiyon);
        return b;
    }

    private void tabloStille() {
        tablo.setFont(FONT_NORMAL);
        tablo.setForeground(METIN_KOYU);
        tablo.setRowHeight(44);
        tablo.setShowVerticalLines(false);
        tablo.setShowHorizontalLines(true);
        tablo.setGridColor(new Color(241, 245, 249));
        tablo.setIntercellSpacing(new Dimension(0, 1));
        tablo.setSelectionBackground(new Color(239, 246, 255));
        tablo.setSelectionForeground(METIN_KOYU);
        tablo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader header = tablo.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 11));
        header.setForeground(METIN_ORTA);
        header.setBackground(new Color(248, 250, 252));
        header.setPreferredSize(new Dimension(0, 38));
        header.setReorderingAllowed(false);

        int[] genislikler = {48, 115, 150, 180, 115, 115, 98, 96, 116};
        for (int i = 0; i < genislikler.length; i++) {
            tablo.getColumnModel().getColumn(i).setPreferredWidth(genislikler[i]);
        }

        DefaultTableCellRenderer genel = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                setBackground(sel ? new Color(239, 246, 255) : Color.WHITE);
                setForeground(c == 0 ? METIN_ORTA : METIN_KOYU);
                setFont(c == 2 ? FONT_KALIN : FONT_NORMAL);
                return this;
            }
        };
        for (int i = 0; i < tablo.getColumnCount(); i++) {
            tablo.getColumnModel().getColumn(i).setCellRenderer(genel);
        }

        // Öncelik sütunu renkli nokta
        tablo.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, foc, r, c);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                setBackground(sel ? new Color(239, 246, 255) : Color.WHITE);
                String s = v != null ? v.toString() : "";
                if (s.startsWith("1")) {
                    setText("● Yüksek");
                    setForeground(KIRMIZI);
                    setFont(FONT_KUCUK_KALIN);
                } else if (s.startsWith("2")) {
                    setText("● Orta");
                    setForeground(TURUNCU);
                    setFont(FONT_KUCUK_KALIN);
                } else {
                    setText("● Düşük");
                    setForeground(METIN_ORTA);
                    setFont(FONT_KUCUK);
                }
                return this;
            }
        });

        // Durum sütunu gerçek yuvarlak hap rozet
        tablo.getColumnModel().getColumn(8).setCellRenderer((t, v, sel, foc, r, c) -> {
            JPanel hucre = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 8));
            hucre.setBackground(sel ? new Color(239, 246, 255) : Color.WHITE);
            String durum = v != null ? v.toString() : "";
            hucre.add(durumRozeti(durum));
            return hucre;
        });
    }

    private RozetEtiketi durumRozeti(String durum) {
        if ("Tamamlandı".equals(durum)) return new RozetEtiketi(durum, YESIL_ACIK, YESIL);
        if ("Devam Ediyor".equals(durum)) return new RozetEtiketi(durum, MAVI_ACIK, MAVI);
        if ("Gecikti".equals(durum)) return new RozetEtiketi(durum, KIRMIZI_ACIK, KIRMIZI);
        return new RozetEtiketi(durum, GRIMSI_BG, METIN_ORTA);
    }

    private void kanbanYenile() {
        kanbanPanel.removeAll();
        kanbanPanel.add(kanbanSutunu("Yapılacak", METIN_ORTA, "Yapılacak"));
        kanbanPanel.add(kanbanSutunu("Devam Ediyor", MAVI, "Devam Ediyor"));
        kanbanPanel.add(kanbanSutunu("Tamamlandı", YESIL, "Tamamlandı"));
        kanbanPanel.add(kanbanSutunu("Gecikti", KIRMIZI, "Gecikti"));
        kanbanPanel.revalidate();
        kanbanPanel.repaint();
    }

    private JPanel kanbanSutunu(String baslik, Color renk, String hedefDurum) {
        JPanel sutun = new JPanel(new BorderLayout(0, 10));
        sutun.setBackground(new Color(241, 245, 249));
        sutun.setBorder(new EmptyBorder(12, 10, 12, 10));

        int adet = 0;
        for (Gorev g : aktifListe) {
            if (hedefDurum.equals(g.getGosterimDurumu())) adet++;
        }

        JPanel ust = new JPanel(new BorderLayout());
        ust.setOpaque(false);
        JLabel lblB = new JLabel(baslik);
        lblB.setFont(FONT_KALIN);
        lblB.setForeground(renk);
        RozetEtiketi sayac = new RozetEtiketi(String.valueOf(adet), Color.WHITE, renk);
        ust.add(lblB, BorderLayout.WEST);
        ust.add(sayac, BorderLayout.EAST);

        JPanel kartlar = new JPanel();
        kartlar.setLayout(new BoxLayout(kartlar, BoxLayout.Y_AXIS));
        kartlar.setOpaque(false);

        for (Gorev g : aktifListe) {
            if (hedefDurum.equals(g.getGosterimDurumu())) {
                kartlar.add(kanbanGorevKarti(g));
                kartlar.add(Box.createVerticalStrut(8));
            }
        }
        kartlar.add(Box.createVerticalGlue());

        JScrollPane sp = new JScrollPane(kartlar);
        sp.getViewport().setBackground(new Color(241, 245, 249));
        inceScrollStille(sp);

        sutun.add(ust, BorderLayout.NORTH);
        sutun.add(sp, BorderLayout.CENTER);
        return sutun;
    }

    private JPanel kanbanGorevKarti(Gorev g) {
        KartPanel kart = new KartPanel(new BorderLayout(0, 6), 12, Color.WHITE, KENARLIK, true);
        kart.setBorder(new EmptyBorder(10, 12, 10, 12));
        kart.setMaximumSize(new Dimension(Integer.MAX_VALUE, 125));
        kart.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel ust = new JPanel(new BorderLayout());
        ust.setOpaque(false);
        JLabel lblNo = new JLabel("#" + g.getGorevNo() + "  •  " + (g.getProje() != null ? g.getProje().getProjeAdi() : "-"));
        lblNo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblNo.setForeground(METIN_ORTA);

        Color oncBg = g.getOncelik() == 1 ? KIRMIZI_ACIK : (g.getOncelik() == 2 ? TURUNCU_ACIK : GRIMSI_BG);
        Color oncFg = g.getOncelik() == 1 ? KIRMIZI : (g.getOncelik() == 2 ? TURUNCU : METIN_ORTA);
        String oncAd = g.getOncelik() == 1 ? "Yüksek" : (g.getOncelik() == 2 ? "Orta" : "Düşük");
        ust.add(lblNo, BorderLayout.WEST);
        ust.add(new RozetEtiketi(oncAd, oncBg, oncFg), BorderLayout.EAST);

        JLabel lblAd = new JLabel(g.getGorevAdi());
        lblAd.setFont(FONT_KALIN);
        lblAd.setForeground(METIN_KOYU);

        String uye = g.getEkipUyesi() != null ? g.getEkipUyesi().getUyeAdi() : "-";
        String sorumlu = g.getSorumlu() != null ? g.getSorumlu().getSorumluAdi() : "-";
        JLabel lblAlt = new JLabel("<html><font color='#64748B'>Üye: " + uye + " | Sorumlu: " + sorumlu + "<br>Teslim: " + g.getTeslimTarihi() + "</font></html>");
        lblAlt.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        kart.add(ust, BorderLayout.NORTH);
        kart.add(lblAd, BorderLayout.CENTER);
        kart.add(lblAlt, BorderLayout.SOUTH);

        kart.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (GorevDialog.gorevDuzenleAc(GorevTakipArayuzu.this, grup, g)) {
                    listeyiGoster(grup.getTumGorevler(), lblSayfaBaslik.getText());
                    lblBilgi.setText("Görev #" + g.getGorevNo() + " güncellendi.");
                }
            }
        });
        return kart;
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

    private void listeyiGoster(Gorev[] liste, String baslik) {
        this.aktifListe = liste;
        lblSayfaBaslik.setText(baslik);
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
        if (kanbanAktif) kanbanYenile();
    }

    private void ozetGuncelle() {
        Proje secili = (Proje) cmbProje.getSelectedItem();
        Gorev[] kaynak = (secili != null) ? grup.projeyeGoreGorevler(secili.getProjeNo()) : grup.getTumGorevler();

        if (secili != null) {
            grup.projeOzetiniGuncelle(secili);
            lblAktifProje.setText("Seçili Proje: " + secili.getProjeAdi() + " (" + secili.getProjeDurumu() + ")");
        } else {
            lblAktifProje.setText("Genel Özet (Proje eklenmedi)");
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

        int yuzde = (kaynak.length == 0) ? 0 : (tamam * 100 / kaynak.length);
        ilerlemeCubugu.setYuzde(yuzde);
        lblIlerlemeYuzde.setText("%" + yuzde);
    }

    private void projeEkle() {
        String ad = GorevDialog.metinSor(this, "Yeni Proje", "Proje Adı", "Örn: Mobil Uygulama");
        if (ad != null) {
            Proje yeni = grup.projeEkle(ad);
            comboYenile();
            cmbProje.setSelectedItem(yeni);
            ozetGuncelle();
            lblBilgi.setText("Proje eklendi: " + yeni.getProjeAdi());
        }
    }

    private void uyeEkle() {
        String ad = GorevDialog.metinSor(this, "Yeni Ekip Üyesi", "Ad Soyad", "Örn: Ahmet Yılmaz");
        if (ad != null) {
            GrupUyesi yeni = grup.uyeEkle(ad);
            comboYenile();
            cmbUye.setSelectedItem(yeni);
            lblBilgi.setText("Ekip üyesi eklendi: " + yeni.getUyeAdi());
        }
    }

    private void uyeSil() {
        GrupUyesi u = (GrupUyesi) cmbUye.getSelectedItem();
        if (u == null) return;
        if (!grup.uyeSil(u.getUyeNo())) {
            GorevDialog.uyariGoster(this, "Üye Silinemedi", "Üzerinde atanmış görev bulunan ekip üyesi silinemez.");
        } else {
            comboYenile();
            lblBilgi.setText("Ekip üyesi silindi: " + u.getUyeAdi());
        }
    }

    private void sorumluEkle() {
        String ad = GorevDialog.metinSor(this, "Yeni Sorumlu", "Ad Soyad", "Örn: Ayşe Demir");
        if (ad != null) {
            GrupSorumlusu yeni = grup.sorumluEkle(ad);
            comboYenile();
            cmbSorumlu.setSelectedItem(yeni);
            lblBilgi.setText("Sorumlu eklendi: " + yeni.getSorumluAdi());
        }
    }

    private void sorumluSil() {
        GrupSorumlusu s = (GrupSorumlusu) cmbSorumlu.getSelectedItem();
        if (s == null) return;
        if (!grup.sorumluSil(s.getSorumluNo())) {
            GorevDialog.uyariGoster(this, "Sorumlu Silinemedi", "Üzerinde atanmış görev bulunan sorumlu silinemez.");
        } else {
            comboYenile();
            lblBilgi.setText("Sorumlu silindi: " + s.getSorumluAdi());
        }
    }

    private void yeniGorevAc() {
        if (grup.getProjeler().length == 0 || grup.getUyeler().length == 0 || grup.getSorumlular().length == 0) {
            GorevDialog.uyariGoster(this, "Eksik Bilgi", "Görev oluşturmak için sol menüden en az 1 Proje, 1 Ekip Üyesi ve 1 Sorumlu ekleyin.");
            return;
        }
        if (GorevDialog.yeniGorevAc(this, grup,
                (Proje) cmbProje.getSelectedItem(),
                (GrupUyesi) cmbUye.getSelectedItem(),
                (GrupSorumlusu) cmbSorumlu.getSelectedItem())) {
            listeyiGoster(grup.getTumGorevler(), "Tüm Görevler");
            lblBilgi.setText("Yeni görev kaydedildi.");
        }
    }

    private void gorevGuncelle() {
        int satir = tablo.getSelectedRow();
        if (satir == -1) {
            GorevDialog.uyariGoster(this, "Görev Seçilmedi", "Düzenlemek için tablodan bir görev seçin veya Kanban kartına tıklayın.");
            return;
        }
        int no = (int) tabloModeli.getValueAt(satir, 0);
        Gorev g = grup.gorevAra(no);
        if (g != null && GorevDialog.gorevDuzenleAc(this, grup, g)) {
            listeyiGoster(grup.getTumGorevler(), lblSayfaBaslik.getText());
            lblBilgi.setText("Görev #" + no + " güncellendi.");
        }
    }

    private void gorevSil() {
        int satir = tablo.getSelectedRow();
        if (satir == -1) {
            GorevDialog.uyariGoster(this, "Görev Seçilmedi", "Silmek için tablodan bir görev seçin.");
            return;
        }
        int no = (int) tabloModeli.getValueAt(satir, 0);
        if (grup.gorevSil(no) != null) {
            listeyiGoster(grup.getTumGorevler(), lblSayfaBaslik.getText());
            lblBilgi.setText("Görev #" + no + " ve eski işlem kayıtları silindi.");
        }
    }

    private void geriAl() {
        String sonuc = grup.geriAl();
        if (sonuc == null) {
            GorevDialog.uyariGoster(this, "Geri Alınacak İşlem Yok", "Geri alınabilecek bir görev durumu değişikliği bulunmuyor.");
            return;
        }
        listeyiGoster(grup.getTumGorevler(), lblSayfaBaslik.getText());
        lblBilgi.setText(sonuc);
    }

    private void projeyeGore() {
        Proje p = (Proje) cmbProje.getSelectedItem();
        if (p == null) return;
        listeyiGoster(grup.projeyeGoreGorevler(p.getProjeNo()), "Proje: " + p.getProjeAdi());
        lblBilgi.setText(p.getProjeAdi() + " görevleri listelendi.");
    }

    private void noIleAra() {
        String s = txtAramaNo.getText().trim();
        if (s.isEmpty()) {
            s = GorevDialog.metinSor(this, "Görev Ara", "Görev Numarası", "Örn: 1");
        }
        if (s == null || s.trim().isEmpty()) return;
        try {
            Gorev g = grup.gorevAra(Integer.parseInt(s.trim()));
            if (g != null) {
                listeyiGoster(new Gorev[]{g}, "Arama Sonucu: #" + g.getGorevNo());
                lblBilgi.setText("Görev #" + g.getGorevNo() + " bulundu.");
            } else {
                GorevDialog.uyariGoster(this, "Bulunamadı", "#" + s.trim() + " numaralı görev bulunamadı.");
            }
        } catch (NumberFormatException ex) {
            GorevDialog.uyariGoster(this, "Geçersiz Giriş", "Lütfen geçerli bir görev numarası girin.");
        }
    }

    private void uyeyeGore() {
        GrupUyesi u = (GrupUyesi) cmbUye.getSelectedItem();
        if (u == null) return;
        listeyiGoster(grup.uyeyeGoreGorevler(u.getUyeNo()), "Ekip Üyesi: " + u.getUyeAdi());
        lblBilgi.setText(u.getUyeAdi() + " görevleri listelendi.");
    }

    private void sorumluyaGore() {
        GrupSorumlusu s = (GrupSorumlusu) cmbSorumlu.getSelectedItem();
        if (s == null) return;
        listeyiGoster(grup.sorumluyaGoreGorevler(s.getSorumluNo()), "Sorumlu: " + s.getSorumluAdi());
        lblBilgi.setText(s.getSorumluAdi() + " görevleri listelendi.");
    }

    private void durumaGore() {
        GorevDurumu d = (GorevDurumu) cmbDurum.getSelectedItem();
        if (d == null) return;
        listeyiGoster(grup.durumaGoreGorevler(d), "Durum: " + d);
        lblBilgi.setText(d + " görevleri listelendi.");
    }
}

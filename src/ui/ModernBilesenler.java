package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class ModernBilesenler {

    // Açık çalışma alanı paleti
    public static final Color ARKA_PLAN = new Color(248, 250, 252);
    public static final Color KART_BG = Color.WHITE;
    public static final Color KENARLIK = new Color(226, 232, 240);
    public static final Color GOLGE = new Color(15, 23, 42, 12);
    public static final Color METIN_KOYU = new Color(15, 23, 42);
    public static final Color METIN_ORTA = new Color(71, 85, 105);
    public static final Color METIN_ACIK = new Color(148, 163, 184);

    // Koyu sol menü paleti
    public static final Color MENU_BG = new Color(15, 23, 42);
    public static final Color MENU_KART = new Color(30, 41, 59);
    public static final Color MENU_HOVER = new Color(51, 65, 85);
    public static final Color MENU_KENAR = new Color(51, 65, 85);
    public static final Color MENU_METIN = new Color(241, 245, 249);
    public static final Color MENU_ALT_METIN = new Color(148, 163, 184);

    // Vurgu ve durum renkleri
    public static final Color MAVI = new Color(37, 99, 235);
    public static final Color MAVI_HOVER = new Color(29, 78, 216);
    public static final Color MAVI_ACIK = new Color(239, 246, 255);

    public static final Color YESIL = new Color(5, 150, 105);
    public static final Color YESIL_ACIK = new Color(236, 253, 245);

    public static final Color KIRMIZI = new Color(220, 38, 38);
    public static final Color KIRMIZI_ACIK = new Color(254, 242, 242);

    public static final Color TURUNCU = new Color(217, 119, 6);
    public static final Color TURUNCU_ACIK = new Color(255, 247, 237);

    public static final Color GRIMSI_BG = new Color(241, 245, 249);
    public static final Color GRIMSI_HOVER = new Color(226, 232, 240);

    public static final Font FONT_BASLIK = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_KART_BASLIK = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_NORMAL = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_KALIN = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_KUCUK = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_KUCUK_KALIN = new Font("Segoe UI", Font.BOLD, 11);
    public static final Font FONT_SAYI = new Font("Segoe UI", Font.BOLD, 24);

    // Hafif gölgeli modern yuvarlak kart
    public static class KartPanel extends JPanel {
        private final int yaricap;
        private final Color arkaPlan;
        private final Color kenarRengi;
        private final boolean golgeli;

        public KartPanel(LayoutManager layout, int yaricap, Color arkaPlan, Color kenarRengi, boolean golgeli) {
            super(layout);
            this.yaricap = yaricap;
            this.arkaPlan = arkaPlan;
            this.kenarRengi = kenarRengi;
            this.golgeli = golgeli;
            setOpaque(false);
        }

        public KartPanel(LayoutManager layout) {
            this(layout, 14, KART_BG, KENARLIK, true);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int pad = golgeli ? 2 : 0;
            if (golgeli) {
                g2.setColor(GOLGE);
                g2.fillRoundRect(pad, pad + 2, getWidth() - pad * 2, getHeight() - pad * 2 - 1, yaricap, yaricap);
            }
            g2.setColor(arkaPlan);
            g2.fillRoundRect(0, 0, getWidth() - 1 - pad, getHeight() - 1 - pad, yaricap, yaricap);
            if (kenarRengi != null) {
                g2.setColor(kenarRengi);
                g2.drawRoundRect(0, 0, getWidth() - 1 - pad, getHeight() - 1 - pad, yaricap, yaricap);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Yuvarlak köşeli hover efektli buton
    public static class ModernButon extends JButton {
        private Color normalRenk;
        private Color hoverRenk;
        private Color kenarRengi;
        private final int yaricap;
        private boolean uzerinde = false;

        public ModernButon(String metin, Color normalRenk, Color hoverRenk, Color yaziRengi, Color kenarRengi, int yaricap) {
            super(metin);
            this.normalRenk = normalRenk;
            this.hoverRenk = hoverRenk;
            this.kenarRengi = kenarRengi;
            this.yaricap = yaricap;

            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setForeground(yaziRengi);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(8, 14, 8, 14));

            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { uzerinde = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { uzerinde = false; repaint(); }
            });
        }

        public void renkGuncelle(Color normal, Color hover, Color yazi, Color kenar) {
            this.normalRenk = normal;
            this.hoverRenk = hover;
            this.kenarRengi = kenar;
            setForeground(yazi);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(uzerinde ? hoverRenk : normalRenk);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, yaricap, yaricap);
            if (kenarRengi != null) {
                g2.setColor(kenarRengi);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, yaricap, yaricap);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Gerçek yuvarlak hap rozet (durum ve öncelik için)
    public static class RozetEtiketi extends JLabel {
        private Color arkaPlan;

        public RozetEtiketi(String metin, Color arkaPlan, Color yaziRengi) {
            super(metin, SwingConstants.CENTER);
            this.arkaPlan = arkaPlan;
            setFont(new Font("Segoe UI", Font.BOLD, 11));
            setForeground(yaziRengi);
            setOpaque(false);
            setBorder(new EmptyBorder(4, 10, 4, 10));
        }

        public void guncelle(String metin, Color arkaPlan, Color yaziRengi) {
            setText(metin);
            this.arkaPlan = arkaPlan;
            setForeground(yaziRengi);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(arkaPlan);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Odak halkalı ve placeholder destekli modern metin kutusu
    public static class ModernTextField extends JTextField {
        private final String ipucu;
        private boolean odakli = false;

        public ModernTextField(int sutun, String ipucu) {
            super(sutun);
            this.ipucu = ipucu;
            setFont(FONT_NORMAL);
            setForeground(METIN_KOYU);
            setOpaque(false);
            setBorder(new EmptyBorder(8, 12, 8, 12));
            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { odakli = true; repaint(); }
                @Override public void focusLost(FocusEvent e) { odakli = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            g2.setColor(odakli ? MAVI : KENARLIK);
            g2.setStroke(new BasicStroke(odakli ? 1.5f : 1f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            g2.dispose();
            super.paintComponent(g);

            if (getText().isEmpty() && ipucu != null && !ipucu.isEmpty()) {
                Graphics2D g3 = (Graphics2D) g.create();
                g3.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g3.setFont(FONT_KUCUK);
                g3.setColor(METIN_ACIK);
                FontMetrics fm = g3.getFontMetrics();
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g3.drawString(ipucu, 12, y);
                g3.dispose();
            }
        }
    }

    // Yuvarlak ilerleme çubuğu (proje tamamlanma yüzdesi için)
    public static class IlerlemeCubugu extends JComponent {
        private int yuzde = 0;

        public IlerlemeCubugu() {
            setPreferredSize(new Dimension(130, 8));
        }

        public void setYuzde(int yuzde) {
            this.yuzde = Math.max(0, Math.min(100, yuzde));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(KENARLIK);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            int dolu = (int) (getWidth() * (yuzde / 100.0));
            if (dolu > 0) {
                g2.setColor(yuzde == 100 ? YESIL : MAVI);
                g2.fillRoundRect(0, 0, Math.max(dolu, getHeight()), getHeight(), getHeight(), getHeight());
            }
            g2.dispose();
        }
    }

    // Modern düz ComboBox görünümü (eski Windows kenarlığı olmadan)
    public static <T> void modernCombo(JComboBox<T> cmb, boolean koyuTema) {
        cmb.setFont(FONT_KUCUK);
        Color bg = koyuTema ? MENU_KART : Color.WHITE;
        Color fg = koyuTema ? MENU_METIN : METIN_KOYU;
        Color border = koyuTema ? MENU_KENAR : KENARLIK;

        cmb.setBackground(bg);
        cmb.setForeground(fg);
        cmb.setFocusable(false);
        cmb.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(border, 1, true),
                new EmptyBorder(3, 8, 3, 4)
        ));

        cmb.setUI(new BasicComboBoxUI() {
            @Override
            public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
                g.setColor(bg);
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }

            @Override
            protected JButton createArrowButton() {
                JButton ok = new JButton() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(koyuTema ? MENU_ALT_METIN : METIN_ORTA);
                        g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        int cx = getWidth() / 2;
                        int cy = getHeight() / 2;
                        g2.drawLine(cx - 4, cy - 2, cx, cy + 2);
                        g2.drawLine(cx, cy + 2, cx + 4, cy - 2);
                        g2.dispose();
                    }
                };
                ok.setOpaque(false);
                ok.setContentAreaFilled(false);
                ok.setBorderPainted(false);
                ok.setFocusPainted(false);
                ok.setPreferredSize(new Dimension(24, 24));
                return ok;
            }
        });

        cmb.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean sel, boolean foc) {
                super.getListCellRendererComponent(list, value, index, sel, foc);
                setFont(FONT_KUCUK);
                setOpaque(true);
                setBorder(new EmptyBorder(6, 10, 6, 10));
                if (index == -1) {
                    setBackground(bg);
                    setForeground(fg);
                } else if (sel) {
                    setBackground(MAVI);
                    setForeground(Color.WHITE);
                } else {
                    setBackground(koyuTema ? MENU_KART : Color.WHITE);
                    setForeground(koyuTema ? MENU_METIN : METIN_KOYU);
                }
                return this;
            }
        });
    }

    // İnce modern kaydırma çubuğu
    public static void inceScrollStille(JScrollPane sp) {
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        sp.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 8));
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.getVerticalScrollBar().setUI(yeniScrollUI());
        sp.getHorizontalScrollBar().setUI(yeniScrollUI());
    }

    private static BasicScrollBarUI yeniScrollUI() {
        return new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = new Color(203, 213, 225);
                this.trackColor = new Color(248, 250, 252);
            }

            @Override
            protected JButton createDecreaseButton(int orientation) { return bosButon(); }

            @Override
            protected JButton createIncreaseButton(int orientation) { return bosButon(); }

            private JButton bosButon() {
                JButton b = new JButton();
                b.setPreferredSize(new Dimension(0, 0));
                return b;
            }

            @Override
            protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isThumbRollover() ? new Color(148, 163, 184) : thumbColor);
                g2.fillRoundRect(r.x + 1, r.y + 2, r.width - 2, r.height - 4, 8, 8);
                g2.dispose();
            }

            @Override
            protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
                g.setColor(trackColor);
                g.fillRect(r.x, r.y, r.width, r.height);
            }
        };
    }

    public static ModernButon birincilButon(String metin) {
        return new ModernButon(metin, MAVI, MAVI_HOVER, Color.WHITE, null, 10);
    }

    public static ModernButon ikincilButon(String metin) {
        return new ModernButon(metin, Color.WHITE, GRIMSI_BG, METIN_KOYU, KENARLIK, 10);
    }

    public static ModernButon tehlikeButon(String metin) {
        return new ModernButon(metin, KIRMIZI_ACIK, new Color(254, 226, 226), KIRMIZI, new Color(254, 202, 202), 10);
    }

    public static ModernButon koyuButon(String metin) {
        return new ModernButon(metin, MENU_KART, MENU_HOVER, MENU_METIN, MENU_KENAR, 8);
    }
}

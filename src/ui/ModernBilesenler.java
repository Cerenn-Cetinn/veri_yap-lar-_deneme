package ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class ModernBilesenler {

    public static final Color ARKA_PLAN = new Color(244, 246, 249);
    public static final Color KART_BG = Color.WHITE;
    public static final Color KENARLIK = new Color(226, 232, 240);
    public static final Color METIN_KOYU = new Color(30, 41, 59);
    public static final Color METIN_GRIMSI = new Color(100, 116, 139);

    public static final Color MAVI = new Color(37, 99, 235);
    public static final Color MAVI_HOVER = new Color(29, 78, 216);
    public static final Color MAVI_ACIK = new Color(239, 246, 255);

    public static final Color YESIL = new Color(5, 150, 105);
    public static final Color YESIL_ACIK = new Color(236, 253, 245);

    public static final Color KIRMIZI = new Color(220, 38, 38);
    public static final Color KIRMIZI_ACIK = new Color(254, 242, 242);

    public static final Color TURUNCU = new Color(217, 119, 6);
    public static final Color GRIMSI_BG = new Color(241, 245, 249);
    public static final Color GRIMSI_HOVER = new Color(226, 232, 240);

    public static final Font FONT_BASLIK = new Font("Segoe UI", Font.BOLD, 17);
    public static final Font FONT_ALT_BASLIK = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_NORMAL = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_KUCUK = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_SAYI = new Font("Segoe UI", Font.BOLD, 22);

    // Yuvarlak köşeli kart paneli
    public static class KartPanel extends JPanel {
        private final int yaricap;
        private final Color arkaPlan;
        private final Color kenarRengi;

        public KartPanel(LayoutManager layout, int yaricap, Color arkaPlan, Color kenarRengi) {
            super(layout);
            this.yaricap = yaricap;
            this.arkaPlan = arkaPlan;
            this.kenarRengi = kenarRengi;
            setOpaque(false);
        }

        public KartPanel(LayoutManager layout) {
            this(layout, 12, KART_BG, KENARLIK);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(arkaPlan);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, yaricap, yaricap);
            if (kenarRengi != null) {
                g2.setColor(kenarRengi);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, yaricap, yaricap);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Düz ve modern yuvarlak köşeli buton
    public static class ModernButon extends JButton {
        private final Color normalRenk;
        private final Color hoverRenk;
        private final Color kenarRengi;
        private boolean uzerinde = false;

        public ModernButon(String metin, Color normalRenk, Color hoverRenk, Color yaziRengi, Color kenarRengi) {
            super(metin);
            this.normalRenk = normalRenk;
            this.hoverRenk = hoverRenk;
            this.kenarRengi = kenarRengi;

            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setForeground(yaziRengi);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(7, 13, 7, 13));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    uzerinde = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    uzerinde = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(uzerinde ? hoverRenk : normalRenk);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
            if (kenarRengi != null) {
                g2.setColor(kenarRengi);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static ModernButon birincilButon(String metin) {
        return new ModernButon(metin, MAVI, MAVI_HOVER, Color.WHITE, null);
    }

    public static ModernButon ikincilButon(String metin) {
        return new ModernButon(metin, GRIMSI_BG, GRIMSI_HOVER, METIN_KOYU, KENARLIK);
    }

    public static ModernButon tehlikeButon(String metin) {
        return new ModernButon(metin, KIRMIZI_ACIK, new Color(254, 226, 226), KIRMIZI, new Color(254, 202, 202));
    }

    public static JTextField modernTextField(int sutun) {
        JTextField tf = new JTextField(sutun);
        tf.setFont(FONT_NORMAL);
        tf.setForeground(METIN_KOYU);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(KENARLIK, 1, true),
                new EmptyBorder(6, 8, 6, 8)
        ));
        return tf;
    }

    public static <T> void comboStille(JComboBox<T> cmb) {
        cmb.setFont(FONT_NORMAL);
        cmb.setBackground(Color.WHITE);
        cmb.setForeground(METIN_KOYU);
    }
}

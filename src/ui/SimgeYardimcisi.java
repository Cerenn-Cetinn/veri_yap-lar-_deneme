package ui;

import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;

public class SimgeYardimcisi {

    public static final String ARAMA = "M11 4a7 7 0 1 0 4.9 12l4.1 4.1 1.4-1.4-4.1-4.1A7 7 0 0 0 11 4zm0 2a5 5 0 1 1 0 10 5 5 0 0 1 0-10z";
    public static final String YILDIZ = "M12 2l2.9 6.1L22 9l-5 4.8 1.2 6.8L12 17.3 5.8 20.6 7 13.8 2 9l7.1-.9L12 2z";
    public static final String TAKVIM = "M7 2v2H5a2 2 0 0 0-2 2v13a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V6a2 2 0 0 0-2-2h-2V2h-2v2H9V2H7zm12 7H5v10h14V9z";
    public static final String CANTA = "M9 3h6a2 2 0 0 1 2 2v2h3a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V9a2 2 0 0 1 2-2h3V5a2 2 0 0 1 2-2zm0 4h6V5H9v2z";
    public static final String GOREV_KUTU = "M4 4h16v16H4V4zm3 5l3 3 7-7-1.4-1.4L10 9.2 8.4 7.6 7 9z";
    public static final String TREND = "M3 17l6-6 4 4 7-7v4h2V4h-8v2h4l-5 5-4-4-7 7 1 3z";
    public static final String UYARI = "M12 2L2 20h20L12 2zm0 5l6.5 11h-13L12 7zm-1 4v4h2v-4h-2zm0 5v2h2v-2h-2z";
    public static final String LISTE = "M4 6h2v2H4V6zm4 0h12v2H8V6zm-4 5h2v2H4v-2zm4 0h12v2H8v-2zm-4 5h2v2H4v-2zm4 0h12v2H8v-2z";
    public static final String SAAT = "M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20zm0 2a8 8 0 1 1 0 16 8 8 0 0 1 0-16zm-1 3v6l5 3 1-1.7-4-2.3V7h-2z";
    public static final String ONAY = "M12 2a10 10 0 1 0 0 20 10 10 0 0 0 0-20zm-1.5 13.5l-3.5-3.5 1.4-1.4 2.1 2.1 5.1-5.1 1.4 1.4-6.5 6.5z";
    public static final String KALEM = "M3 17.2V21h3.8L17.8 10l-3.8-3.8L3 17.2zm17.7-10.2a1 1 0 0 0 0-1.4l-2.3-2.3a1 1 0 0 0-1.4 0l-1.8 1.8 3.8 3.8 1.7-1.9z";
    public static final String COP = "M6 7h12v13a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2V7zm3-4h6l1 1h4v2H4V4h4l1-1z";
    public static final String GERI_AL = "M12 5V2L7 6.5 12 11V8c3.3 0 6 2.7 6 6s-2.7 6-6 6a6 6 0 0 1-5.6-4H4.3A8 8 0 0 0 12 22a8 8 0 0 0 0-16z";
    public static final String ZIL = "M12 22a2 2 0 0 0 2-2h-4a2 2 0 0 0 2 2zm6-6v-5a6 6 0 0 0-4.5-5.8V4a1.5 1.5 0 0 0-3 0v1.2A6 6 0 0 0 6 11v5l-2 2v1h16v-1l-2-2z";

    public static SVGPath ikon(String yol, String renkHex, double olcek) {
        SVGPath svg = new SVGPath();
        svg.setContent(yol);
        svg.setFill(Color.web(renkHex));
        svg.setScaleX(olcek);
        svg.setScaleY(olcek);
        return svg;
    }

    public static StackPane kareIkon(String yol, String renkHex, String arkaHex) {
        StackPane kutu = new StackPane(ikon(yol, renkHex, 0.72));
        kutu.setPrefSize(36, 36);
        kutu.setMinSize(36, 36);
        kutu.setMaxSize(36, 36);
        kutu.setStyle("-fx-background-color: " + arkaHex + "; -fx-background-radius: 10;");
        return kutu;
    }
}

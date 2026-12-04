import model.Grup;
import ui.GorevTakipArayuzu;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        Grup sistem = new Grup("Öğrenci Proje Grubu");

        SwingUtilities.invokeLater(() -> {
            GorevTakipArayuzu arayuz = new GorevTakipArayuzu(sistem);
            arayuz.setVisible(true);
        });
    }
}

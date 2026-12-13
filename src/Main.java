import model.Grup;
import storage.VeriDeposu;
import ui.GorevTakipArayuzu;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        Grup sistem = new Grup();
        VeriDeposu depo = new VeriDeposu("vy006_veriler.txt");
        sistem.veriDeposuBagla(depo);

        SwingUtilities.invokeLater(() -> {
            GorevTakipArayuzu ekran = new GorevTakipArayuzu(sistem);
            ekran.setVisible(true);
        });
    }
}

import model.Grup;
import storage.VeriDeposu;
import ui.GorevTakipArayuzu;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        Grup sistem = new Grup("Öğrenci Proje Grubu");

        // Kalıcı veri dosyasını kullanıcı klasörüne bağla ve önceki kayıtları otomatik yükle
        VeriDeposu depo = new VeriDeposu("vy006_gorev_takip_veriler.txt");
        sistem.veriDeposuBagla(depo);

        SwingUtilities.invokeLater(() -> {
            GorevTakipArayuzu arayuz = new GorevTakipArayuzu(sistem);
            arayuz.setVisible(true);
        });
    }
}

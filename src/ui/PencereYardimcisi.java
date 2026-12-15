package ui;

import auth.FirebaseAuthServisi;
import auth.FirebaseAuthServisi.AuthSonuc;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import model.Gorev;
import model.GorevDurumu;
import model.Grup;
import model.GrupUyesi;
import model.Kullanici;
import model.Proje;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class PencereYardimcisi {

    private static final DateTimeFormatter TARIH_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public static void bilgiModal(Stage sahip, String baslik, String mesaj, String cssYolu) {
        Stage modal = modalHazirla(sahip, baslik, 420, 210);

        VBox kok = new VBox(0);
        kok.getStyleClass().add("modal-root");

        HBox header = headerOlustur(baslik, "", modal);

        Label lMesaj = new Label(mesaj);
        lMesaj.setWrapText(true);
        lMesaj.setStyle("-fx-text-fill: #CBD5E1; -fx-font-size: 13px;");
        VBox orta = new VBox(lMesaj);
        orta.setPadding(new Insets(18, 22, 16, 22));
        VBox.setVgrow(orta, Priority.ALWAYS);

        Button btnTamam = new Button("Tamam");
        btnTamam.getStyleClass().add("btn-blue");
        btnTamam.setOnAction(e -> modal.close());
        HBox alt = new HBox(btnTamam);
        alt.setAlignment(Pos.CENTER_RIGHT);
        alt.setPadding(new Insets(0, 22, 18, 22));

        kok.getChildren().addAll(header, orta, alt);
        Scene sc = new Scene(kok, 440, 225, Color.web("#111A2E"));
        if (cssYolu != null) sc.getStylesheets().add(cssYolu);
        modal.setScene(sc);
        modal.showAndWait();
    }

    public static VBox sifreKuralKutusuOlustur(TextField sifreAlani, TextField tekrarAlani) {
        Label lUzunluk = new Label();
        Label lBuyuk = new Label();
        Label lKucuk = new Label();
        Label lRakam = new Label();
        Label lEslesme = (tekrarAlani != null) ? new Label() : null;

        Runnable guncelle = () -> {
            String s1 = sifreAlani.getText() != null ? sifreAlani.getText() : "";
            kuralEtiketiAyarla(lUzunluk, FirebaseAuthServisi.enAzAltiKarakter(s1), "En az 6 karakter");
            kuralEtiketiAyarla(lBuyuk, FirebaseAuthServisi.buyukHarfVarMi(s1), "En az 1 büyük harf (A-Z)");
            kuralEtiketiAyarla(lKucuk, FirebaseAuthServisi.kucukHarfVarMi(s1), "En az 1 küçük harf (a-z)");
            kuralEtiketiAyarla(lRakam, FirebaseAuthServisi.rakamVarMi(s1), "En az 1 rakam (0-9)");
            if (lEslesme != null && tekrarAlani != null) {
                String s2 = tekrarAlani.getText() != null ? tekrarAlani.getText() : "";
                boolean eslesti = !s1.isEmpty() && s1.equals(s2);
                kuralEtiketiAyarla(lEslesme, eslesti, "Şifreler eşleşiyor");
            }
        };

        sifreAlani.textProperty().addListener((obs, o, n) -> guncelle.run());
        if (tekrarAlani != null) {
            tekrarAlani.textProperty().addListener((obs, o, n) -> guncelle.run());
        }
        guncelle.run();

        VBox kutu = new VBox(3);
        kutu.setAlignment(Pos.CENTER_LEFT);
        kutu.setStyle("-fx-background-color: #0D182C; -fx-border-color: #1F3252; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 8 12 8 12;");
        kutu.getChildren().addAll(lUzunluk, lBuyuk, lKucuk, lRakam);
        if (lEslesme != null) {
            kutu.getChildren().add(lEslesme);
        }
        return kutu;
    }

    private static void kuralEtiketiAyarla(Label lbl, boolean gecerli, String metin) {
        if (gecerli) {
            lbl.setText("✓ " + metin);
            lbl.setStyle("-fx-text-fill: #34D399; -fx-font-size: 11.5px; -fx-font-weight: bold;");
        } else {
            lbl.setText("✗ " + metin);
            lbl.setStyle("-fx-text-fill: #F87171; -fx-font-size: 11.5px;");
        }
    }

    public static boolean onayModal(Stage sahip, String baslik, String mesaj, String onayMetni, String cssYolu) {
        final boolean[] onay = {false};
        Stage modal = modalHazirla(sahip, baslik, 440, 220);

        VBox kok = new VBox(0);
        kok.getStyleClass().add("modal-root");

        HBox header = headerOlustur(baslik, "", modal);

        Label lMesaj = new Label(mesaj);
        lMesaj.setWrapText(true);
        lMesaj.setStyle("-fx-text-fill: #CBD5E1; -fx-font-size: 13px;");
        VBox orta = new VBox(lMesaj);
        orta.setPadding(new Insets(18, 22, 16, 22));
        VBox.setVgrow(orta, Priority.ALWAYS);

        Button btnIptal = new Button("İptal");
        btnIptal.getStyleClass().add("btn-dark");
        btnIptal.setOnAction(e -> modal.close());

        Button btnOnay = new Button(onayMetni);
        btnOnay.getStyleClass().add("btn-danger-dark");
        btnOnay.setOnAction(e -> {
            onay[0] = true;
            modal.close();
        });

        HBox alt = new HBox(10, btnIptal, btnOnay);
        alt.setAlignment(Pos.CENTER_RIGHT);
        alt.setPadding(new Insets(0, 22, 18, 22));

        kok.getChildren().addAll(header, orta, alt);
        Scene sc = new Scene(kok, 440, 220);
        if (cssYolu != null) sc.getStylesheets().add(cssYolu);
        modal.setScene(sc);
        modal.showAndWait();
        return onay[0];
    }

    public static String tekSatirSor(Stage sahip, String baslik, String altYazi, String etiket, String varsayilan, String cssYolu) {
        final String[] sonuc = {null};
        Stage modal = modalHazirla(sahip, baslik, 420, 235);

        VBox kok = new VBox(0);
        kok.getStyleClass().add("modal-root");

        HBox header = headerOlustur(baslik, altYazi, modal);

        Label lEtiket = new Label(etiket);
        lEtiket.getStyleClass().add("field-label");
        TextField tf = new TextField(varsayilan != null ? varsayilan : "");
        tf.getStyleClass().add("dark-input");
        VBox orta = new VBox(8, lEtiket, tf);
        orta.setPadding(new Insets(16, 22, 14, 22));

        Button btnIptal = new Button("İptal");
        btnIptal.getStyleClass().add("btn-dark");
        btnIptal.setOnAction(e -> modal.close());

        Button btnKaydet = new Button("Kaydet");
        btnKaydet.getStyleClass().add("btn-blue");
        btnKaydet.setOnAction(e -> {
            String d = tf.getText().trim();
            if (!d.isEmpty()) {
                sonuc[0] = d;
                modal.close();
            }
        });
        tf.setOnAction(e -> btnKaydet.fire());

        HBox alt = new HBox(10, btnIptal, btnKaydet);
        alt.setAlignment(Pos.CENTER_RIGHT);
        alt.setPadding(new Insets(4, 22, 18, 22));

        kok.getChildren().addAll(header, orta, alt);
        Scene sc = new Scene(kok, 420, 235);
        if (cssYolu != null) sc.getStylesheets().add(cssYolu);
        modal.setScene(sc);
        modal.showAndWait();
        return sonuc[0];
    }

    public static void sifreSifirlaModal(Stage sahip, FirebaseAuthServisi firebaseAuth, String varsayilanEposta, String cssYolu) {
        final String[] sonucBaslik = {null};
        final String[] sonucMesaj = {null};

        Stage modal = modalHazirla(sahip, "Şifre Sıfırlama", 500, 560);

        VBox kok = new VBox(0);
        kok.getStyleClass().add("modal-root");
        HBox header = headerOlustur("Şifremi Unuttum", "1) Mailinize sıfırlama bağlantısı gönderin, 2) Kurallara uygun yeni şifrenizi belirleyin.", modal);

        Label lAdim1 = new Label("1. Adım — Sıfırlama Maili Gönder");
        lAdim1.setStyle("-fx-text-fill: #38BDF8; -fx-font-size: 12.5px; -fx-font-weight: bold;");

        TextField tfMail = new TextField(varsayilanEposta != null ? varsayilanEposta : "");
        tfMail.setPromptText("Kayıtlı e-posta adresiniz...");
        tfMail.getStyleClass().add("dark-input");
        HBox.setHgrow(tfMail, Priority.ALWAYS);

        Button btnMailGonder = new Button("Mail Gönder");
        btnMailGonder.getStyleClass().add("btn-blue");

        HBox mailSatir = new HBox(8, tfMail, btnMailGonder);
        mailSatir.setAlignment(Pos.CENTER_LEFT);

        Label lMailDurum = new Label();
        lMailDurum.setWrapText(true);
        lMailDurum.setVisible(false);
        lMailDurum.setManaged(false);

        btnMailGonder.setOnAction(e -> {
            String mail = tfMail.getText().trim();
            if (mail.isEmpty() || !mail.contains("@")) {
                lMailDurum.setStyle("-fx-text-fill: #F87171; -fx-font-size: 12px;");
                lMailDurum.setText("Lütfen geçerli bir e-posta adresi girin.");
                lMailDurum.setVisible(true);
                lMailDurum.setManaged(true);
                return;
            }
            btnMailGonder.setDisable(true);
            btnMailGonder.setText("Gönderiliyor...");
            lMailDurum.setVisible(false);
            lMailDurum.setManaged(false);

            new Thread(() -> {
                AuthSonuc sonuc = firebaseAuth.sifreSifirlamaMailiGonder(mail);
                Platform.runLater(() -> {
                    btnMailGonder.setDisable(false);
                    btnMailGonder.setText("Mail Gönder");
                    lMailDurum.setStyle(sonuc.basarili
                            ? "-fx-text-fill: #34D399; -fx-font-size: 12px;"
                            : "-fx-text-fill: #F87171; -fx-font-size: 12px;");
                    lMailDurum.setText(sonuc.mesaj);
                    lMailDurum.setVisible(true);
                    lMailDurum.setManaged(true);
                });
            }, "firebase-reset-mail").start();
        });

        Separator ayirici = new Separator();
        ayirici.setStyle("-fx-opacity: 0.25;");

        Label lAdim2 = new Label("2. Adım — Maildeki Bağlantı/Kod ile Yeni Şifre Belirle");
        lAdim2.setStyle("-fx-text-fill: #38BDF8; -fx-font-size: 12.5px; -fx-font-weight: bold;");

        Label lKod = new Label("Maildeki Bağlantı (veya oobCode)");
        lKod.getStyleClass().add("field-label");
        TextField tfKod = new TextField();
        tfKod.setPromptText("Gelen maildeki linki buraya yapıştırın (veya doğrudan linkten değiştirin)");
        tfKod.getStyleClass().add("dark-input");

        Label lYeni = new Label("Yeni Şifre");
        lYeni.getStyleClass().add("field-label");
        PasswordField pfYeni = new PasswordField();
        pfYeni.setPromptText("Örn: Proje2026");
        pfYeni.getStyleClass().add("dark-input");

        Label lTekrar = new Label("Yeni Şifre (Tekrar)");
        lTekrar.getStyleClass().add("field-label");
        PasswordField pfTekrar = new PasswordField();
        pfTekrar.setPromptText("Yeni şifreyi tekrar girin");
        pfTekrar.getStyleClass().add("dark-input");

        VBox kuralKutusu = sifreKuralKutusuOlustur(pfYeni, pfTekrar);

        Label lOnayHata = new Label();
        lOnayHata.setWrapText(true);
        lOnayHata.setStyle("-fx-text-fill: #F87171; -fx-font-size: 12px;");
        lOnayHata.setVisible(false);
        lOnayHata.setManaged(false);

        VBox orta = new VBox(8, lAdim1, mailSatir, lMailDurum, ayirici, lAdim2, lKod, tfKod, lYeni, pfYeni, lTekrar, pfTekrar, kuralKutusu, lOnayHata);
        orta.setPadding(new Insets(14, 22, 12, 22));

        Button btnKapat = new Button("Kapat");
        btnKapat.getStyleClass().add("btn-dark");
        btnKapat.setOnAction(e -> modal.close());

        Button btnSifreKaydet = new Button("Yeni Şifreyi Kaydet");
        btnSifreKaydet.getStyleClass().add("btn-blue");
        btnSifreKaydet.setOnAction(e -> {
            String kod = tfKod.getText().trim();
            String s1 = pfYeni.getText();
            String s2 = pfTekrar.getText();
            if (kod.isEmpty()) {
                lOnayHata.setText("Önce 1. adımdan gelen maildeki bağlantıyı (veya kodu) yapıştırın.");
                lOnayHata.setVisible(true);
                lOnayHata.setManaged(true);
                return;
            }
            if (!FirebaseAuthServisi.sifreGecerliMi(s1)) {
                lOnayHata.setText("Şifre tüm kuralları sağlamalıdır (en az 6 karakter, 1 büyük harf, 1 küçük harf, 1 rakam).");
                lOnayHata.setVisible(true);
                lOnayHata.setManaged(true);
                return;
            }
            if (!s1.equals(s2)) {
                lOnayHata.setText("Yeni şifreler eşleşmiyor.");
                lOnayHata.setVisible(true);
                lOnayHata.setManaged(true);
                return;
            }
            btnSifreKaydet.setDisable(true);
            btnSifreKaydet.setText("Güncelleniyor...");
            lOnayHata.setVisible(false);
            lOnayHata.setManaged(false);

            new Thread(() -> {
                AuthSonuc sonuc = firebaseAuth.sifreSifirlamayiOnayla(kod, s1);
                Platform.runLater(() -> {
                    btnSifreKaydet.setDisable(false);
                    btnSifreKaydet.setText("Yeni Şifreyi Kaydet");
                    if (!sonuc.basarili) {
                        lOnayHata.setText(sonuc.mesaj);
                        lOnayHata.setVisible(true);
                        lOnayHata.setManaged(true);
                    } else {
                        sonucBaslik[0] = "Şifre Güncellendi";
                        sonucMesaj[0] = sonuc.mesaj;
                        modal.close();
                    }
                });
            }, "firebase-reset-confirm").start();
        });

        HBox alt = new HBox(10, btnKapat, btnSifreKaydet);
        alt.setAlignment(Pos.CENTER_RIGHT);
        alt.setPadding(new Insets(4, 22, 18, 22));

        kok.getChildren().addAll(header, orta, alt);
        Scene sc = new Scene(kok, 500, 580, Color.web("#111A2E"));
        if (cssYolu != null) sc.getStylesheets().add(cssYolu);
        modal.setScene(sc);
        modal.showAndWait();

        if (sonucMesaj[0] != null) {
            bilgiModal(sahip, sonucBaslik[0], sonucMesaj[0], cssYolu);
        }
    }

    public static void dogrulamaBekleniyorModal(Stage sahip, FirebaseAuthServisi firebaseAuth,
                                                String eposta, String idToken, String mesaj, String cssYolu) {
        final String[] sonucBaslik = {null};
        final String[] sonucMesaj = {null};

        Stage modal = modalHazirla(sahip, "E-posta Doğrulaması Gerekli", 460, 245);

        VBox kok = new VBox(0);
        kok.getStyleClass().add("modal-root");
        HBox header = headerOlustur("E-posta Doğrulanmadı", eposta, modal);

        Label lMesaj = new Label(mesaj);
        lMesaj.setWrapText(true);
        lMesaj.setStyle("-fx-text-fill: #CBD5E1; -fx-font-size: 13px;");
        VBox orta = new VBox(lMesaj);
        orta.setPadding(new Insets(16, 22, 14, 22));
        VBox.setVgrow(orta, Priority.ALWAYS);

        Button btnTekrar = new Button("Doğrulama Mailini Tekrar Gönder");
        btnTekrar.getStyleClass().add("btn-dark");
        btnTekrar.setOnAction(e -> {
            btnTekrar.setDisable(true);
            btnTekrar.setText("Gönderiliyor...");
            new Thread(() -> {
                AuthSonuc s = firebaseAuth.dogrulamaMailiGonder(idToken);
                Platform.runLater(() -> {
                    sonucBaslik[0] = s.basarili ? "Doğrulama Maili Gönderildi" : "Gönderilemedi";
                    sonucMesaj[0] = s.basarili ? eposta + " adresine yeni doğrulama bağlantısı gönderildi." : s.mesaj;
                    modal.close();
                });
            }, "firebase-resend").start();
        });

        Button btnTamam = new Button("Tamam");
        btnTamam.getStyleClass().add("btn-blue");
        btnTamam.setOnAction(e -> modal.close());

        HBox alt = new HBox(10, btnTekrar, btnTamam);
        alt.setAlignment(Pos.CENTER_RIGHT);
        alt.setPadding(new Insets(0, 22, 18, 22));

        kok.getChildren().addAll(header, orta, alt);
        Scene sc = new Scene(kok, 460, 245, Color.web("#111A2E"));
        if (cssYolu != null) sc.getStylesheets().add(cssYolu);
        modal.setScene(sc);
        modal.showAndWait();

        if (sonucMesaj[0] != null) {
            bilgiModal(sahip, sonucBaslik[0], sonucMesaj[0], cssYolu);
        }
    }

    public static int profilModal(Stage sahip, Grup grup, FirebaseAuthServisi firebaseAuth, String aktifAd, String cssYolu) {
        // 0: iptal, 1: ad guncellendi, 2: cikis yap
        final int[] sonuc = {0};
        Kullanici k = grup.getAktifKullanici();

        Stage modal = modalHazirla(sahip, "Kullanıcı Profili", 430, 275);
        VBox kok = new VBox(0);
        kok.getStyleClass().add("modal-root");

        String altYazi = (k != null && !k.getEposta().isEmpty())
                ? k.getEposta() + " • " + k.getRol()
                : "Üst panel kullanıcı ayarları";
        HBox header = headerOlustur("Kullanıcı Profili", altYazi, modal);

        Label lAd = new Label("Ad Soyad");
        lAd.getStyleClass().add("field-label");
        TextField tfAd = new TextField(k != null ? k.getAdSoyad() : aktifAd);
        tfAd.getStyleClass().add("dark-input");

        VBox orta = new VBox(8, lAd, tfAd);
        orta.setPadding(new Insets(16, 22, 14, 22));

        Button btnCikis = new Button("Çıkış Yap");
        btnCikis.getStyleClass().add("btn-danger-dark");
        btnCikis.setOnAction(e -> {
            sonuc[0] = 2;
            modal.close();
        });

        Region bos = new Region();
        HBox.setHgrow(bos, Priority.ALWAYS);

        Button btnIptal = new Button("İptal");
        btnIptal.getStyleClass().add("btn-dark");
        btnIptal.setOnAction(e -> modal.close());

        Button btnKaydet = new Button("Kaydet");
        btnKaydet.getStyleClass().add("btn-blue");
        btnKaydet.setOnAction(e -> {
            String yeniAd = tfAd.getText().trim();
            if (!yeniAd.isEmpty()) {
                if (k != null) {
                    k.setAdSoyad(yeniAd);
                    grup.verileriKaydet();
                    String token = k.getIdToken();
                    if (firebaseAuth != null && token != null && !token.isEmpty()) {
                        new Thread(() -> firebaseAuth.adSoyadGuncelle(token, yeniAd), "firebase-profile").start();
                    }
                }
                sonuc[0] = 1;
                modal.close();
            }
        });

        HBox alt = new HBox(10, btnCikis, bos, btnIptal, btnKaydet);
        alt.setAlignment(Pos.CENTER_LEFT);
        alt.setPadding(new Insets(4, 22, 18, 22));

        kok.getChildren().addAll(header, orta, alt);
        Scene sc = new Scene(kok, 430, 260);
        if (cssYolu != null) sc.getStylesheets().add(cssYolu);
        modal.setScene(sc);
        modal.showAndWait();
        return sonuc[0];
    }

    public static boolean yeniProjeModal(Stage sahip, Grup grup, String cssYolu) {
        final boolean[] eklendi = {false};
        Stage modal = modalHazirla(sahip, "Yeni Proje Oluştur", 460, 360);

        VBox kok = new VBox(0);
        kok.getStyleClass().add("modal-root");

        HBox header = headerOlustur("Yeni Proje Oluştur", "Proje adı, grup ve başlangıç sorumlusunu belirleyin.", modal);

        Label lAd = new Label("Proje Adı");
        lAd.getStyleClass().add("field-label");
        TextField tfAd = new TextField();
        tfAd.setPromptText("Örn: AVL Ağacı Görselleştirme");
        tfAd.getStyleClass().add("dark-input");

        Label lGrup = new Label("Grup Adı");
        lGrup.getStyleClass().add("field-label");
        ComboBox<String> cbGrup = new ComboBox<>(FXCollections.observableArrayList(grup.grupAdlari()));
        cbGrup.setEditable(true);
        cbGrup.getStyleClass().add("dark-combo");
        cbGrup.setMaxWidth(Double.MAX_VALUE);
        cbGrup.getSelectionModel().selectFirst();

        Label lUye = new Label("Ekip Üyesi / Sorumlu (İsteğe Bağlı)");
        lUye.getStyleClass().add("field-label");
        TextField tfUye = new TextField();
        tfUye.setPromptText("Örn: Elif Kaya");
        tfUye.getStyleClass().add("dark-input");

        VBox form = new VBox(10, lAd, tfAd, lGrup, cbGrup, lUye, tfUye);
        form.setPadding(new Insets(16, 22, 14, 22));

        Button btnIptal = new Button("İptal");
        btnIptal.getStyleClass().add("btn-dark");
        btnIptal.setOnAction(e -> modal.close());

        Button btnOlustur = new Button("Proje Oluştur");
        btnOlustur.getStyleClass().add("btn-blue");
        btnOlustur.setOnAction(e -> {
            String ad = tfAd.getText().trim();
            if (ad.isEmpty()) {
                bilgiModal(modal, "Eksik Bilgi", "Proje adı boş bırakılamaz.", cssYolu);
                return;
            }
            String gAd = cbGrup.getEditor().getText().trim();
            if (gAd.isEmpty()) gAd = "Grup A";
            grup.projeEkle(ad, gAd);
            String uyeAd = tfUye.getText().trim();
            if (!uyeAd.isEmpty()) {
                grup.uyeEkle(uyeAd, gAd);
            }
            eklendi[0] = true;
            modal.close();
        });

        HBox footer = new HBox(10, btnIptal, btnOlustur);
        footer.setAlignment(Pos.CENTER_RIGHT);
        footer.setPadding(new Insets(4, 22, 18, 22));

        kok.getChildren().addAll(header, form, footer);
        Scene sc = new Scene(kok, 460, 360);
        if (cssYolu != null) sc.getStylesheets().add(cssYolu);
        modal.setScene(sc);
        modal.showAndWait();
        return eklendi[0];
    }

    public static boolean yeniGorevModal(Stage sahip, Grup grup, Proje varsayilanProje, String cssYolu) {
        if (grup.getProjeler().length == 0) {
            bilgiModal(sahip, "Proje Gerekli", "Görev oluşturmak için önce en az bir proje ekleyin.", cssYolu);
            return false;
        }
        return gorevFormModal(sahip, grup, null, varsayilanProje, cssYolu);
    }

    public static boolean gorevDuzenleModal(Stage sahip, Grup grup, Gorev gorev, String cssYolu) {
        if (gorev == null) return false;
        return gorevFormModal(sahip, grup, gorev, gorev.getProje(), cssYolu);
    }

    private static boolean gorevFormModal(Stage sahip, Grup grup, Gorev duzenlenen, Proje varsayilanProje, String cssYolu) {
        final boolean[] kaydedildi = {false};
        boolean duzenlemeModu = (duzenlenen != null);
        String baslik = duzenlemeModu ? "Görevi Düzenle" : "Yeni Görev Oluştur";
        String altBaslik = duzenlemeModu
                ? duzenlenen.getFormatliKod() + " numaralı görevin kriterlerini, grubunu ve üyelerini güncelleyin."
                : "Proje, sorumlu, öncelik ve teslim tarihini belirleyerek yeni görev kaydı oluşturun.";

        Stage modal = modalHazirla(sahip, baslik, 575, duzenlemeModu ? 595 : 655);

        VBox kok = new VBox(0);
        kok.getStyleClass().add("modal-root");

        HBox header = headerOlustur(baslik, altBaslik, modal);

        VBox form = new VBox(12);
        form.setPadding(new Insets(16, 22, 14, 22));

        ComboBox<Proje> cbProje = new ComboBox<>(FXCollections.observableArrayList(grup.getProjeler()));
        cbProje.getStyleClass().add("dark-combo");
        cbProje.setMaxWidth(Double.MAX_VALUE);
        if (varsayilanProje != null) cbProje.setValue(varsayilanProje);
        else if (!cbProje.getItems().isEmpty()) cbProje.getSelectionModel().selectFirst();

        if (!duzenlemeModu) {
            Label lProje = new Label("Proje");
            lProje.getStyleClass().add("field-label");
            form.getChildren().add(new VBox(5, lProje, cbProje));
        }

        Label lAd = new Label("Görev Adı / Açıklama");
        lAd.getStyleClass().add("field-label");
        TextField tfAd = new TextField(duzenlemeModu ? duzenlenen.getGorevAdi() : "");
        tfAd.setPromptText("Görev adını yazın...");
        tfAd.getStyleClass().add("dark-input");
        form.getChildren().add(new VBox(5, lAd, tfAd));

        String baslangicGrup = duzenlemeModu
                ? duzenlenen.getGrupAdi()
                : (cbProje.getValue() != null ? cbProje.getValue().getGrupAdi() : "Grup A");

        Label lSor = new Label("Sorumlu");
        lSor.getStyleClass().add("field-label");
        ComboBox<GrupUyesi> cbSorumlu = new ComboBox<>(FXCollections.observableArrayList(grup.getUyeler()));
        cbSorumlu.getStyleClass().add("dark-combo");
        cbSorumlu.setMaxWidth(Double.MAX_VALUE);
        if (duzenlemeModu && duzenlenen.getSorumlu() != null) cbSorumlu.setValue(duzenlenen.getSorumlu());
        else if (!cbSorumlu.getItems().isEmpty()) cbSorumlu.getSelectionModel().selectFirst();
        VBox sorBlok = new VBox(5, lSor, cbSorumlu);
        HBox.setHgrow(sorBlok, Priority.ALWAYS);

        Label lGrup = new Label("Grup Adı");
        lGrup.getStyleClass().add("field-label");
        ComboBox<String> cbGrup = new ComboBox<>(FXCollections.observableArrayList(grup.grupAdlari()));
        cbGrup.setEditable(true);
        cbGrup.getStyleClass().add("dark-combo");
        cbGrup.setMaxWidth(Double.MAX_VALUE);
        cbGrup.setValue(baslangicGrup);
        cbGrup.getEditor().setText(baslangicGrup);
        VBox grupBlok = new VBox(5, lGrup, cbGrup);
        HBox.setHgrow(grupBlok, Priority.ALWAYS);

        form.getChildren().add(new HBox(14, sorBlok, grupBlok));

        Label lOnc = new Label("Öncelik");
        lOnc.getStyleClass().add("field-label");
        ComboBox<String> cbOncelik = new ComboBox<>(FXCollections.observableArrayList("Kritik", "Yüksek", "Normal", "Düşük"));
        cbOncelik.getStyleClass().add("dark-combo");
        cbOncelik.setMaxWidth(Double.MAX_VALUE);
        cbOncelik.getSelectionModel().select(duzenlemeModu ? Math.max(0, Math.min(3, duzenlenen.getOncelik() - 1)) : 1);
        VBox oncBlok = new VBox(5, lOnc, cbOncelik);
        HBox.setHgrow(oncBlok, Priority.ALWAYS);

        Label lTar = new Label("Teslim Tarihi");
        lTar.getStyleClass().add("field-label");
        DatePicker dpTarih = new DatePicker(duzenlemeModu ? duzenlenen.getTeslimTarihi() : LocalDate.now().plusDays(7));
        dpTarih.setMaxWidth(Double.MAX_VALUE);
        dpTarih.setConverter(new StringConverter<LocalDate>() {
            @Override public String toString(LocalDate d) { return d != null ? TARIH_FMT.format(d) : ""; }
            @Override public LocalDate fromString(String s) {
                if (s == null || s.trim().isEmpty()) return null;
                return LocalDate.parse(s.trim(), TARIH_FMT);
            }
        });
        VBox tarBlok = new VBox(5, lTar, dpTarih);
        HBox.setHgrow(tarBlok, Priority.ALWAYS);

        Label lDur = new Label("Durum");
        lDur.getStyleClass().add("field-label");
        ComboBox<GorevDurumu> cbDurum = new ComboBox<>(FXCollections.observableArrayList(GorevDurumu.values()));
        cbDurum.getStyleClass().add("dark-combo");
        cbDurum.setMaxWidth(Double.MAX_VALUE);
        cbDurum.setValue(duzenlemeModu ? duzenlenen.getGorevDurumu() : GorevDurumu.YAPILACAK);
        VBox durBlok = new VBox(5, lDur, cbDurum);
        HBox.setHgrow(durBlok, Priority.ALWAYS);

        form.getChildren().add(new HBox(12, oncBlok, tarBlok, durBlok));

        Label lUyelerBas = new Label("Grup Üyeleri (" + baslangicGrup + ")");
        lUyelerBas.getStyleClass().add("field-label");
        FlowPane chipAlani = new FlowPane(8, 8);
        chipAlani.getStyleClass().add("chip-box");

        Runnable[] chipleriYenile = new Runnable[1];
        chipleriYenile[0] = () -> {
            String aktifGrup = cbGrup.getEditor().getText().trim();
            if (aktifGrup.isEmpty()) aktifGrup = "Grup A";
            lUyelerBas.setText("Grup Üyeleri (" + aktifGrup + ")");
            chipAlani.getChildren().clear();

            GrupUyesi[] uyeler = grup.grubaGoreUyeler(aktifGrup);
            if (uyeler.length == 0) {
                uyeler = grup.getUyeler();
            }

            GrupUyesi seciliSorumlu = cbSorumlu.getValue();
            for (int i = 0; i < uyeler.length; i++) {
                GrupUyesi u = uyeler[i];
                boolean liderMi = (seciliSorumlu != null && seciliSorumlu.getUyeNo() == u.getUyeNo());
                Label uAd = new Label(liderMi ? u.getUyeAdi() + " (Lider)" : u.getUyeAdi());
                uAd.setStyle("-fx-text-fill: #E2E8F0; -fx-font-size: 11.5px;");

                Button xBtn = new Button("×");
                xBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #94A3B8; -fx-padding: 0 0 0 4; -fx-cursor: hand;");
                xBtn.setOnAction(ev -> {
                    if (!grup.uyeSil(u.getUyeNo())) {
                        bilgiModal(modal, "Üye Kaldırılamadı", "Üzerinde atanmış görev bulunan ekip üyesi silinemez.", cssYolu);
                    } else {
                        GrupUyesi onceki = cbSorumlu.getValue();
                        cbSorumlu.setItems(FXCollections.observableArrayList(grup.getUyeler()));
                        if (onceki != null && onceki.getUyeNo() != u.getUyeNo()) cbSorumlu.setValue(onceki);
                        else if (!cbSorumlu.getItems().isEmpty()) cbSorumlu.getSelectionModel().selectFirst();
                        chipleriYenile[0].run();
                    }
                });

                HBox chip = new HBox(4, uAd, xBtn);
                chip.getStyleClass().add("member-chip");
                chip.setAlignment(Pos.CENTER_LEFT);
                chipAlani.getChildren().add(chip);
            }

            final String gHedef = aktifGrup;
            Button btnUyeEkle = new Button("+ Üye Ekle");
            btnUyeEkle.getStyleClass().add("btn-dashed");
            btnUyeEkle.setOnAction(ev -> {
                String yeniAd = tekSatirSor(modal, "Yeni Grup Üyesi", gHedef + " grubuna yeni üye ekleyin.", "Ad Soyad", "", cssYolu);
                if (yeniAd != null) {
                    GrupUyesi yeni = grup.uyeEkle(yeniAd, gHedef);
                    cbSorumlu.setItems(FXCollections.observableArrayList(grup.getUyeler()));
                    if (cbSorumlu.getValue() == null) cbSorumlu.setValue(yeni);
                    chipleriYenile[0].run();
                }
            });
            chipAlani.getChildren().add(btnUyeEkle);
        };

        cbSorumlu.setOnAction(e -> chipleriYenile[0].run());
        cbGrup.setOnAction(e -> chipleriYenile[0].run());
        cbGrup.getEditor().textProperty().addListener((obs, oldV, newV) -> chipleriYenile[0].run());
        if (!duzenlemeModu) {
            cbProje.setOnAction(e -> {
                Proje secilenP = cbProje.getValue();
                if (secilenP != null && secilenP.getGrupAdi() != null && !secilenP.getGrupAdi().isEmpty()) {
                    cbGrup.setValue(secilenP.getGrupAdi());
                    cbGrup.getEditor().setText(secilenP.getGrupAdi());
                    chipleriYenile[0].run();
                }
            });
        }
        chipleriYenile[0].run();

        Label lIpucu = new Label("Grup üyelerini ekleyin veya çıkarın.");
        lIpucu.getStyleClass().add("muted-text");
        form.getChildren().add(new VBox(5, lUyelerBas, chipAlani, lIpucu));

        Label lAcik = new Label("Açıklama / Notlar");
        lAcik.getStyleClass().add("field-label");
        TextArea taNotlar = new TextArea(duzenlemeModu ? duzenlenen.getAciklama() : "");
        taNotlar.setPromptText("Görevle ilgili ek notlar...");
        taNotlar.setPrefRowCount(3);
        taNotlar.setWrapText(true);
        taNotlar.getStyleClass().add("dark-textarea");
        form.getChildren().add(new VBox(5, lAcik, taNotlar));

        Button btnIptal = new Button("İptal");
        btnIptal.getStyleClass().add("btn-dark");
        btnIptal.setOnAction(e -> modal.close());

        Button btnKaydet = new Button(duzenlemeModu ? "Değişiklikleri Kaydet" : "Yeni Görev Kaydet");
        btnKaydet.getStyleClass().add("btn-blue");
        btnKaydet.setOnAction(e -> {
            String ad = tfAd.getText().trim();
            if (ad.isEmpty()) {
                bilgiModal(modal, "Eksik Bilgi", "Görev adı boş bırakılamaz.", cssYolu);
                return;
            }
            if (cbSorumlu.getValue() == null) {
                bilgiModal(modal, "Eksik Bilgi", "Lütfen + Üye Ekle ile bir ekip üyesi/sorumlu ekleyin.", cssYolu);
                return;
            }
            LocalDate secilenTarih = dpTarih.getValue();
            String tarihMetin = dpTarih.getEditor().getText() != null ? dpTarih.getEditor().getText().trim() : "";
            if (!tarihMetin.isEmpty()) {
                try {
                    secilenTarih = LocalDate.parse(tarihMetin, TARIH_FMT);
                    dpTarih.setValue(secilenTarih);
                } catch (Exception ex1) {
                    try {
                        secilenTarih = LocalDate.parse(tarihMetin);
                        dpTarih.setValue(secilenTarih);
                    } catch (Exception ex2) {
                        bilgiModal(modal, "Geçersiz Tarih", "Teslim tarihini GG.AA.YYYY biçiminde girin (ör. 18.12.2026).", cssYolu);
                        return;
                    }
                }
            }
            if (secilenTarih == null) {
                bilgiModal(modal, "Eksik Bilgi", "Lütfen geçerli bir teslim tarihi seçin.", cssYolu);
                return;
            }
            String grupAdi = cbGrup.getEditor().getText().trim();
            if (grupAdi.isEmpty()) grupAdi = "Grup A";
            int oncelik = cbOncelik.getSelectionModel().getSelectedIndex() + 1;

            if (duzenlemeModu) {
                grup.gorevBilgileriniGuncelle(
                        duzenlenen.getGorevNo(), ad, taNotlar.getText().trim(),
                        cbSorumlu.getValue(), grupAdi, oncelik, secilenTarih, cbDurum.getValue()
                );
            } else {
                grup.gorevEkle(
                        cbProje.getValue(), ad, taNotlar.getText().trim(),
                        cbSorumlu.getValue(), grupAdi, oncelik, secilenTarih, cbDurum.getValue()
                );
            }
            kaydedildi[0] = true;
            modal.close();
        });

        HBox footer = new HBox(10, btnIptal, btnKaydet);
        footer.setAlignment(Pos.CENTER_RIGHT);
        footer.setPadding(new Insets(4, 22, 18, 22));

        kok.getChildren().addAll(header, form, footer);
        Scene sc = new Scene(kok, 575, duzenlemeModu ? 595 : 655);
        if (cssYolu != null) sc.getStylesheets().add(cssYolu);
        modal.setScene(sc);
        modal.showAndWait();
        return kaydedildi[0];
    }

    private static Stage modalHazirla(Stage sahip, String baslik, double w, double h) {
        Stage modal = new Stage();
        modal.initOwner(sahip);
        modal.initModality(Modality.APPLICATION_MODAL);
        modal.setTitle(baslik);
        modal.setResizable(false);
        modal.setMinWidth(w);
        modal.setMinHeight(h);
        return modal;
    }

    private static HBox headerOlustur(String baslik, String altYazi, Stage modal) {
        Label lBas = new Label(baslik);
        lBas.getStyleClass().add("modal-title");
        VBox sol = new VBox(3, lBas);
        if (altYazi != null && !altYazi.isEmpty()) {
            Label lAlt = new Label(altYazi);
            lAlt.getStyleClass().add("muted-text");
            lAlt.setWrapText(true);
            sol.getChildren().add(lAlt);
        }

        Button btnKapat = new Button("✕");
        btnKapat.getStyleClass().add("nav-btn");
        btnKapat.setOnAction(e -> modal.close());

        Region ara = new Region();
        HBox.setHgrow(ara, Priority.ALWAYS);
        HBox header = new HBox(10, sol, ara, btnKapat);
        header.getStyleClass().add("modal-header");
        header.setAlignment(Pos.TOP_LEFT);
        return header;
    }
}

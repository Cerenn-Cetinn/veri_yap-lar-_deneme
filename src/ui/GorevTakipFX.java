package ui;

import auth.FirebaseAuthServisi;
import auth.FirebaseAuthServisi.AuthSonuc;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;
import model.Gorev;
import model.GorevDurumu;
import model.Grup;
import model.Kullanici;
import model.Proje;
import model.ProjeDurumu;
import storage.VeriDeposu;

import java.io.File;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class GorevTakipFX extends Application {

    private static final DateTimeFormatter TARIH_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final Grup grup = new Grup();
    private final FirebaseAuthServisi firebaseAuth = new FirebaseAuthServisi();
    private Stage anaPencere;
    private String cssYolu = null;
    private Proje seciliProje = null;
    private String projeFiltreModu = "TUMU";
    private boolean detayOncelikSirali = false;

    private final StackPane anaKok = new StackPane();
    private StackPane girisEkrani;
    private StackPane kayitEkrani;
    private BorderPane panelKok;
    private TextField txtGirisMail;
    private PasswordField pfGirisSifre;

    private final TextField txtArama = new TextField();
    private final Label lblProfilAd = new Label("Kullanıcı");
    private final Label lblProfilRol = new Label("Admin");
    private final HBox ustSagButonlar = new HBox(10);
    private Button btnUstUndo;

    private final VBox solUstAlan = new VBox(8);

    private final Label lblAnaProjeSayi = new Label("0");
    private final Label lblAnaGorevSayi = new Label("0");
    private final Label lblAnaIlerleme = new Label("0%");
    private final ProgressBar anaIlerlemeBar = new ProgressBar(0);
    private final Label lblAnaGeciken = new Label("0");
    private final GridPane projeGrid = new GridPane();
    private final ComboBox<String> cmbProjeSirala = new ComboBox<>();
    private final ComboBox<String> cmbProjeGorunum = new ComboBox<>();
    private Button pillTumProjeler;
    private Button pillAktifProjeler;
    private Button pillTamamProjeler;
    private Button pillGecikenProjeler;
    private Button aktifProjePill;

    private final Label lblDetayToplam = new Label("0");
    private final Label lblDetayDevam = new Label("0");
    private final Label lblDetayTamam = new Label("0");
    private final Label lblDetayGeciken = new Label("0");
    private final Label lblBilgi = new Label("Hazır.");

    private final Label lblArcYuzde = new Label("0%");
    private final Label lblArcBilgi = new Label("0 / 0 görev bitti");
    private final Canvas arcCanvas = new Canvas(185, 118);
    private final Label lblArcTamam = new Label("Tamamlandı");
    private final Label lblArcDevam = new Label("Devam Ediyor");

    private final TableView<Gorev> tablo = new TableView<>();
    private CheckBox chkTumunuSec;
    private Button btnKartUndo;
    private Button btnAltUndo;
    private Button aktifGorevPill;

    private final StackPane sayfaAlani = new StackPane();
    private VBox anaSayfa;
    private VBox detaySayfasi;

    @Override
    public void start(Stage stage) {
        this.anaPencere = stage;
        VeriDeposu depo = new VeriDeposu(VeriDeposu.varsayilanDosyaYolu());
        grup.veriDeposuBagla(depo);

        URL cssUrl = getClass().getResource("/ui/style.css");
        if (cssUrl != null) {
            cssYolu = cssUrl.toExternalForm();
        } else {
            File f = new File("src/ui/style.css");
            if (f.exists()) cssYolu = f.toURI().toString();
        }

        girisEkrani = girisSayfasiOlustur();
        kayitEkrani = kayitSayfasiOlustur();
        panelKok = panelOlustur();

        anaKok.getChildren().addAll(girisEkrani, kayitEkrani, panelKok);
        katmanGoster(girisEkrani);

        Scene sahne = new Scene(anaKok, 1340, 820, Color.web("#070D19"));
        if (cssYolu != null) sahne.getStylesheets().add(cssYolu);

        stage.setTitle("Öğrenci Proje ve Görev Takip Sistemi");
        stage.setMinWidth(1100);
        stage.setMinHeight(700);
        stage.setScene(sahne);
        stage.setOnCloseRequest(e -> grup.degisiklikVarsaKaydet());
        stage.show();
    }

    @Override
    public void stop() {
        grup.degisiklikVarsaKaydet();
    }

    private void katmanGoster(Node hedef) {
        girisEkrani.setVisible(hedef == girisEkrani);
        girisEkrani.setManaged(hedef == girisEkrani);
        kayitEkrani.setVisible(hedef == kayitEkrani);
        kayitEkrani.setManaged(hedef == kayitEkrani);
        panelKok.setVisible(hedef == panelKok);
        panelKok.setManaged(hedef == panelKok);
    }

    private StackPane girisSayfasiOlustur() {
        StackPane kok = new StackPane();
        kok.getStyleClass().add("auth-bg");

        VBox kart = new VBox(14);
        kart.getStyleClass().add("auth-card");
        kart.setMaxWidth(420);
        kart.setMaxHeight(540);
        kart.setAlignment(Pos.TOP_CENTER);

        Label lBaslik = new Label("Giriş Yap");
        lBaslik.getStyleClass().add("auth-title");

        Label lAlt = new Label("Hesabınıza giriş yaparak projelerinizi\nyönetmeye devam edin.");
        lAlt.getStyleClass().add("auth-subtitle");
        lAlt.setTextAlignment(TextAlignment.CENTER);
        lAlt.setWrapText(true);

        txtGirisMail = new TextField();
        txtGirisMail.setPromptText("E-posta Adresi");
        txtGirisMail.getStyleClass().add("auth-input");
        if (grup.isBeniHatirla() && !grup.getHatirlananEposta().isEmpty()) {
            txtGirisMail.setText(grup.getHatirlananEposta());
        }
        HBox mailKutusu = simgeliGirisKutusu(SimgeYardimcisi.ZARF, txtGirisMail, null);

        pfGirisSifre = new PasswordField();
        TextField tfSifreAcik = new TextField();
        HBox sifreKutusu = sifreKutusuOlustur("Şifre", pfGirisSifre, tfSifreAcik);

        CheckBox chkHatirla = new CheckBox("Beni Hatırla");
        chkHatirla.setSelected(grup.isBeniHatirla());

        Button btnUnuttum = new Button("Şifremi Unuttum?");
        btnUnuttum.getStyleClass().add("auth-link");
        btnUnuttum.setOnAction(e -> PencereYardimcisi.sifreSifirlaModal(anaPencere, firebaseAuth, txtGirisMail.getText().trim(), cssYolu));

        Region rAra = new Region();
        HBox.setHgrow(rAra, Priority.ALWAYS);
        HBox secenekler = new HBox(8, chkHatirla, rAra, btnUnuttum);
        secenekler.setAlignment(Pos.CENTER_LEFT);

        Label lHata = new Label();
        lHata.setWrapText(true);
        lHata.setStyle("-fx-text-fill: #F87171; -fx-font-size: 12px;");
        lHata.setVisible(false);
        lHata.setManaged(false);

        Button btnGiris = new Button("Giriş Yap");
        btnGiris.setGraphic(SimgeYardimcisi.ikon(SimgeYardimcisi.GIRIS, "#FFFFFF", 0.85));
        btnGiris.setGraphicTextGap(8);
        btnGiris.getStyleClass().add("btn-auth-gradient");
        btnGiris.setMaxWidth(Double.MAX_VALUE);

        Runnable girisDenemesi = () -> {
            String mail = txtGirisMail.getText().trim();
            String sifre = pfGirisSifre.isVisible() ? pfGirisSifre.getText() : tfSifreAcik.getText();
            if (mail.isEmpty() || sifre.isEmpty()) {
                hataGoster(lHata, "E-posta ve şifre alanlarını doldurun.");
                return;
            }
            btnGiris.setDisable(true);
            btnGiris.setText("Giriş yapılıyor...");
            lHata.setVisible(false);
            lHata.setManaged(false);

            boolean hatirla = chkHatirla.isSelected();
            new Thread(() -> {
                AuthSonuc sonuc = firebaseAuth.girisYap(mail, sifre);
                Platform.runLater(() -> {
                    btnGiris.setDisable(false);
                    btnGiris.setText("Giriş Yap");
                    if (sonuc.basarili) {
                        Kullanici k = grup.firebaseOturumuKaydet(sonuc.adSoyad, sonuc.eposta, sonuc.idToken, hatirla);
                        oturumuBaslat(k);
                    } else if (sonuc.dogrulamaGerekli) {
                        hataGoster(lHata, "E-posta doğrulanmadı. Gelen kutunuzdaki bağlantıya tıklayın.");
                        PencereYardimcisi.dogrulamaBekleniyorModal(
                                anaPencere, firebaseAuth, mail, sonuc.idToken, sonuc.mesaj, cssYolu);
                    } else {
                        hataGoster(lHata, sonuc.mesaj);
                    }
                });
            }, "firebase-login").start();
        };
        btnGiris.setOnAction(e -> girisDenemesi.run());
        pfGirisSifre.setOnAction(e -> girisDenemesi.run());
        tfSifreAcik.setOnAction(e -> girisDenemesi.run());

        Region dikeyAra = new Region();
        VBox.setVgrow(dikeyAra, Priority.ALWAYS);

        Label lYokMu = new Label("Hesabınız yok mu?");
        lYokMu.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 12.5px;");
        Button btnKayitGit = new Button("Kayıt Ol");
        btnKayitGit.getStyleClass().add("auth-link");
        btnKayitGit.setOnAction(e -> katmanGoster(kayitEkrani));
        HBox alt = new HBox(4, lYokMu, btnKayitGit);
        alt.setAlignment(Pos.CENTER);

        kart.getChildren().addAll(
                parlakLogoOlustur(), lBaslik, lAlt,
                mailKutusu, sifreKutusu, secenekler,
                lHata, btnGiris, dikeyAra, alt
        );
        VBox.setMargin(mailKutusu, new Insets(8, 0, 0, 0));
        VBox.setMargin(btnGiris, new Insets(4, 0, 0, 0));

        kok.getChildren().add(kart);
        return kok;
    }

    private StackPane kayitSayfasiOlustur() {
        StackPane kok = new StackPane();
        kok.getStyleClass().add("auth-bg");

        VBox kart = new VBox(10);
        kart.getStyleClass().add("auth-card");
        kart.setMaxWidth(430);
        kart.setMaxHeight(695);
        kart.setAlignment(Pos.TOP_CENTER);

        Label lBaslik = new Label("Hesap Oluştur");
        lBaslik.getStyleClass().add("auth-title");

        Label lAlt = new Label("Projelerinizi daha verimli yönetmek için\nhemen kaydolun.");
        lAlt.getStyleClass().add("auth-subtitle");
        lAlt.setTextAlignment(TextAlignment.CENTER);
        lAlt.setWrapText(true);

        TextField txtAd = new TextField();
        txtAd.setPromptText("Ad Soyad");
        txtAd.getStyleClass().add("auth-input");
        HBox adKutusu = simgeliGirisKutusu(SimgeYardimcisi.KULLANICI, txtAd, null);

        TextField txtMail = new TextField();
        txtMail.setPromptText("E-posta Adresi");
        txtMail.getStyleClass().add("auth-input");
        HBox mailKutusu = simgeliGirisKutusu(SimgeYardimcisi.ZARF, txtMail, null);

        PasswordField pf1 = new PasswordField();
        TextField tf1 = new TextField();
        HBox sifre1Kutusu = sifreKutusuOlustur("Şifre", pf1, tf1);

        PasswordField pf2 = new PasswordField();
        TextField tf2 = new TextField();
        HBox sifre2Kutusu = sifreKutusuOlustur("Şifreyi Tekrar Girin", pf2, tf2);

        VBox sifreKurallari = PencereYardimcisi.sifreKuralKutusuOlustur(pf1, pf2);

        Label lHata = new Label();
        lHata.setWrapText(true);
        lHata.setStyle("-fx-text-fill: #F87171; -fx-font-size: 12px;");
        lHata.setVisible(false);
        lHata.setManaged(false);

        Button btnKayit = new Button("Kayıt Ol");
        btnKayit.setGraphic(SimgeYardimcisi.ikon(SimgeYardimcisi.KULLANICI_EKLE, "#FFFFFF", 0.85));
        btnKayit.setGraphicTextGap(8);
        btnKayit.getStyleClass().add("btn-auth-gradient");
        btnKayit.setMaxWidth(Double.MAX_VALUE);

        btnKayit.setOnAction(e -> {
            String ad = txtAd.getText().trim();
            String mail = txtMail.getText().trim();
            String s1 = pf1.isVisible() ? pf1.getText() : tf1.getText();
            String s2 = pf2.isVisible() ? pf2.getText() : tf2.getText();

            if (ad.isEmpty() || mail.isEmpty() || s1.isEmpty() || s2.isEmpty()) {
                hataGoster(lHata, "Tüm alanları doldurun.");
                return;
            }
            if (!mail.contains("@") || !mail.contains(".")) {
                hataGoster(lHata, "Geçerli bir e-posta adresi girin.");
                return;
            }
            if (!FirebaseAuthServisi.sifreGecerliMi(s1)) {
                hataGoster(lHata, "Şifre en az 6 karakter olmalı; en az 1 büyük harf, 1 küçük harf ve 1 rakam içermelidir.");
                return;
            }
            if (!s1.equals(s2)) {
                hataGoster(lHata, "Şifreler eşleşmiyor.");
                return;
            }

            btnKayit.setDisable(true);
            btnKayit.setText("Doğrulama maili gönderiliyor...");
            lHata.setVisible(false);
            lHata.setManaged(false);

            new Thread(() -> {
                AuthSonuc sonuc = firebaseAuth.kayitOl(ad, mail, s1);
                Platform.runLater(() -> {
                    btnKayit.setDisable(false);
                    btnKayit.setText("Kayıt Ol");
                    if (!sonuc.basarili) {
                        hataGoster(lHata, sonuc.mesaj);
                        return;
                    }
                    txtAd.clear();
                    txtMail.clear();
                    pf1.clear();
                    pf2.clear();
                    if (txtGirisMail != null) txtGirisMail.setText(mail);
                    if (pfGirisSifre != null) pfGirisSifre.clear();
                    katmanGoster(girisEkrani);
                    PencereYardimcisi.bilgiModal(anaPencere, "Doğrulama E-postası Gönderildi", sonuc.mesaj, cssYolu);
                });
            }, "firebase-signup").start();
        });

        Region dikeyAra = new Region();
        VBox.setVgrow(dikeyAra, Priority.ALWAYS);

        Label lVarMi = new Label("Zaten bir hesabınız var mı?");
        lVarMi.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 12.5px;");
        Button btnGirisGit = new Button("Giriş Yap");
        btnGirisGit.getStyleClass().add("auth-link");
        btnGirisGit.setOnAction(e -> katmanGoster(girisEkrani));
        HBox alt = new HBox(4, lVarMi, btnGirisGit);
        alt.setAlignment(Pos.CENTER);

        kart.getChildren().addAll(
                parlakLogoOlustur(), lBaslik, lAlt,
                adKutusu, mailKutusu, sifre1Kutusu, sifre2Kutusu, sifreKurallari,
                lHata, btnKayit, dikeyAra, alt
        );
        VBox.setMargin(adKutusu, new Insets(6, 0, 0, 0));
        VBox.setMargin(btnKayit, new Insets(6, 0, 0, 0));

        kok.getChildren().add(kart);
        return kok;
    }

    private Canvas parlakLogoOlustur() {
        Canvas c = new Canvas(84, 72);
        GraphicsContext gc = c.getGraphicsContext2D();

        gc.save();
        gc.translate(42, 36);
        gc.rotate(-18);
        gc.setStroke(Color.web("#22D3EE", 0.35));
        gc.setLineWidth(1.6);
        gc.strokeOval(-36, -16, 72, 32);
        gc.restore();

        LinearGradient grad = new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#2563EB")),
                new Stop(1, Color.web("#14B8A6")));
        gc.setStroke(grad);
        gc.setLineWidth(4.5);
        gc.strokeRoundRect(20, 14, 44, 44, 14, 14);

        gc.setStroke(Color.web("#38BDF8"));
        gc.setLineWidth(4.2);
        gc.setLineCap(StrokeLineCap.ROUND);
        gc.strokeLine(33, 36, 40, 43);
        gc.strokeLine(40, 43, 53, 28);
        return c;
    }

    private HBox simgeliGirisKutusu(String ikonYolu, TextField alan, Node sagEleman) {
        HBox kutu = new HBox(10);
        kutu.getStyleClass().add("auth-input-box");
        kutu.setAlignment(Pos.CENTER_LEFT);
        SVGPath ikon = SimgeYardimcisi.ikon(ikonYolu, "#7B8FA8", 0.8);
        HBox.setHgrow(alan, Priority.ALWAYS);
        kutu.getChildren().addAll(ikon, alan);
        if (sagEleman != null) kutu.getChildren().add(sagEleman);
        return kutu;
    }

    private HBox sifreKutusuOlustur(String ipucu, PasswordField pf, TextField tfAcik) {
        pf.setPromptText(ipucu);
        pf.getStyleClass().add("auth-input");

        tfAcik.setPromptText(ipucu);
        tfAcik.getStyleClass().add("auth-input");
        tfAcik.setVisible(false);
        tfAcik.setManaged(false);

        pf.textProperty().bindBidirectional(tfAcik.textProperty());

        Button btnGoz = new Button();
        btnGoz.setStyle("-fx-background-color: transparent; -fx-cursor: hand; -fx-padding: 2 4 2 4;");
        btnGoz.setGraphic(SimgeYardimcisi.ikon(SimgeYardimcisi.GOZ, "#7B8FA8", 0.78));
        btnGoz.setOnAction(e -> {
            boolean goster = !tfAcik.isVisible();
            tfAcik.setVisible(goster);
            tfAcik.setManaged(goster);
            pf.setVisible(!goster);
            pf.setManaged(!goster);
            btnGoz.setGraphic(SimgeYardimcisi.ikon(
                    goster ? SimgeYardimcisi.GOZ_KAPALI : SimgeYardimcisi.GOZ,
                    "#94A3B8", 0.78));
        });

        StackPane alanYigini = new StackPane(pf, tfAcik);
        HBox.setHgrow(alanYigini, Priority.ALWAYS);

        HBox kutu = new HBox(10, SimgeYardimcisi.ikon(SimgeYardimcisi.KILIT, "#7B8FA8", 0.8), alanYigini, btnGoz);
        kutu.getStyleClass().add("auth-input-box");
        kutu.setAlignment(Pos.CENTER_LEFT);
        return kutu;
    }

    private void hataGoster(Label lbl, String mesaj) {
        lbl.setText(mesaj);
        lbl.setVisible(true);
        lbl.setManaged(true);
    }

    private void oturumuBaslat(Kullanici k) {
        lblProfilAd.setText(k.getAdSoyad());
        lblProfilRol.setText(k.getRol());
        katmanGoster(panelKok);
        anaSayfayiAc();
    }

    private BorderPane panelOlustur() {
        BorderPane kok = new BorderPane();
        kok.setTop(ustBarOlustur());
        kok.setLeft(solMenuOlustur());

        anaSayfa = anaSayfaOlustur();
        detaySayfasi = detaySayfasiOlustur();
        sayfaAlani.getChildren().addAll(anaSayfa, detaySayfasi);
        kok.setCenter(sayfaAlani);
        return kok;
    }

    private HBox ustBarOlustur() {
        HBox bar = new HBox(14);
        bar.getStyleClass().add("top-bar");
        bar.setAlignment(Pos.CENTER_LEFT);

        Region solBosluk = new Region();
        solBosluk.setPrefWidth(210);

        txtArama.getStyleClass().add("search-input");
        txtArama.setPromptText("Proje, görev no, sorumlu, durum veya geciken görev ara...");
        txtArama.setOnAction(e -> akilliAra());
        HBox.setHgrow(txtArama, Priority.ALWAYS);

        Button btnAraIkon = new Button();
        btnAraIkon.setGraphic(SimgeYardimcisi.ikon(SimgeYardimcisi.ARAMA, "#7B8FA8", 0.78));
        btnAraIkon.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");
        btnAraIkon.setOnAction(e -> akilliAra());

        Button btnFiltreIkon = new Button();
        btnFiltreIkon.setGraphic(SimgeYardimcisi.ikon(SimgeYardimcisi.FILTRE, "#7B8FA8", 0.78));
        btnFiltreIkon.setStyle("-fx-background-color: transparent; -fx-cursor: hand;");
        btnFiltreIkon.setTooltip(new Tooltip("Geciken Görevleri Listele"));
        btnFiltreIkon.setOnAction(e -> {
            seciliProje = null;
            solMenuyuGuncelle(false);
            sayfaDegistir(detaySayfasi);
            tabloyuGuncelle(grup.gecikenGorevler());
            lblBilgi.setText("Geciken görevler filtrelendi.");
        });

        HBox aramaKutusu = new HBox(6, btnAraIkon, txtArama, btnFiltreIkon);
        aramaKutusu.getStyleClass().add("search-wrap");
        aramaKutusu.setAlignment(Pos.CENTER_LEFT);
        aramaKutusu.setPrefWidth(480);

        Region ara = new Region();
        HBox.setHgrow(ara, Priority.ALWAYS);

        btnUstUndo = koyuButon("Geri Al (0)", this::geriAl);
        Button btnUstYeni = new Button("+ Yeni Görev");
        btnUstYeni.getStyleClass().add("btn-blue");
        btnUstYeni.setOnAction(e -> yeniGorevAc());

        ustSagButonlar.setAlignment(Pos.CENTER_RIGHT);
        ustSagButonlar.getChildren().addAll(btnUstUndo, btnUstYeni);

        StackPane avatar = new StackPane(SimgeYardimcisi.ikon(SimgeYardimcisi.KULLANICI, "#FFFFFF", 0.78));
        avatar.getStyleClass().add("profile-avatar");

        lblProfilAd.setStyle("-fx-text-fill: #F8FAFC; -fx-font-weight: bold; -fx-font-size: 12.5px;");
        lblProfilRol.setStyle("-fx-text-fill: #7B8FA8; -fx-font-size: 10.5px;");

        SVGPath zil = SimgeYardimcisi.ikon(SimgeYardimcisi.ZIL, "#94A3B8", 0.72);
        Circle bildirimNokta = new Circle(3.5, Color.web("#3B82F6"));
        StackPane zilKutusu = new StackPane(zil, bildirimNokta);
        StackPane.setAlignment(bildirimNokta, Pos.TOP_RIGHT);

        HBox profilKarti = new HBox(10, avatar, new VBox(1, lblProfilAd, lblProfilRol), zilKutusu);
        profilKarti.getStyleClass().add("profile-chip");
        profilKarti.setAlignment(Pos.CENTER_LEFT);
        profilKarti.setOnMouseClicked(e -> {
            int karar = PencereYardimcisi.profilModal(anaPencere, grup, firebaseAuth, lblProfilAd.getText(), cssYolu);
            if (karar == 1 && grup.getAktifKullanici() != null) {
                lblProfilAd.setText(grup.getAktifKullanici().getAdSoyad());
            } else if (karar == 2) {
                grup.degisiklikVarsaKaydet();
                grup.cikisYap();
                if (txtGirisMail != null && grup.isBeniHatirla()) {
                    txtGirisMail.setText(grup.getHatirlananEposta());
                }
                if (pfGirisSifre != null) {
                    pfGirisSifre.clear();
                }
                katmanGoster(girisEkrani);
            }
        });

        bar.getChildren().addAll(solBosluk, aramaKutusu, ara, ustSagButonlar, profilKarti);
        return bar;
    }

    private VBox solMenuOlustur() {
        VBox sol = new VBox(10);
        sol.getStyleClass().add("sidebar");
        sol.setPrefWidth(230);

        Region altBosluk = new Region();
        VBox.setVgrow(altBosluk, Priority.ALWAYS);

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("tr-TR"));
        Label lBugun = new Label("Bugün:");
        lBugun.setStyle("-fx-text-fill: #7B8FA8; -fx-font-size: 11px;");
        Label lTarih = new Label(LocalDate.now().format(fmt));
        lTarih.setStyle("-fx-text-fill: #F1F5F9; -fx-font-size: 12.5px; -fx-font-weight: bold;");
        HBox tarihKarti = new HBox(10, SimgeYardimcisi.ikon(SimgeYardimcisi.TAKVIM, "#60A5FA", 0.78), new VBox(1, lBugun, lTarih));
        tarihKarti.getStyleClass().add("date-card");
        tarihKarti.setAlignment(Pos.CENTER_LEFT);

        sol.getChildren().addAll(solUstAlan, altBosluk, tarihKarti);
        return sol;
    }

    private void solMenuyuGuncelle(boolean anaSayfada) {
        solUstAlan.getChildren().clear();
        ustSagButonlar.setVisible(!anaSayfada);
        ustSagButonlar.setManaged(!anaSayfada);

        if (anaSayfada) {
            Button btnAna = new Button("Tüm Projeler (Ana Sayfa)");
            btnAna.setGraphic(SimgeYardimcisi.ikon(SimgeYardimcisi.YILDIZ, "#2563EB", 0.72));
            btnAna.getStyleClass().add("home-pill");
            btnAna.setMaxWidth(Double.MAX_VALUE);
            btnAna.setOnAction(e -> anaSayfayiAc());
            solUstAlan.getChildren().add(btnAna);
        } else {
            String baslik = (seciliProje != null) ? seciliProje.getProjeAdi() + " projesi" : "Tüm Projeler";
            Label lProje = new Label(baslik);
            lProje.getStyleClass().add("project-box-title");
            lProje.setWrapText(true);
            VBox kutu = new VBox(lProje);
            kutu.getStyleClass().add("project-box");

            Button btnGeri = new Button("← Tüm Projeler (Ana Sayfa)");
            btnGeri.getStyleClass().add("nav-btn");
            btnGeri.setMaxWidth(Double.MAX_VALUE);
            btnGeri.setOnAction(e -> anaSayfayiAc());

            solUstAlan.getChildren().addAll(kutu, btnGeri);
            if (seciliProje != null) {
                Proje silinecek = seciliProje;
                Button btnProjeSil = new Button("Projeyi Sil");
                btnProjeSil.setGraphic(SimgeYardimcisi.ikon(SimgeYardimcisi.COP, "#F87171", 0.65));
                btnProjeSil.getStyleClass().add("btn-danger-dark");
                btnProjeSil.setMaxWidth(Double.MAX_VALUE);
                btnProjeSil.setOnAction(e -> projeyiSilOnayli(silinecek));
                solUstAlan.getChildren().add(btnProjeSil);
            }
        }
    }

    private VBox anaSayfaOlustur() {
        VBox ana = new VBox(14);
        ana.getStyleClass().add("main-area");

        Label lBaslik = new Label("Proje ve Ekip Yönetim Merkezi");
        lBaslik.getStyleClass().add("page-title");
        Label lAlt = new Label("Veri Yapıları Dersi Dönem Projeleri (TÜBİTAK 2209-A & Akademik Projeler)");
        lAlt.getStyleClass().add("muted-text");
        VBox baslikBlok = new VBox(2, lBaslik, lAlt);

        pillTumProjeler = projePill("Tüm Projeler (0)", "TUMU");
        pillAktifProjeler = projePill("Aktif Çalışmalar (0)", "AKTIF");
        pillTamamProjeler = projePill("Tamamlanan (0)", "TAMAM");
        pillGecikenProjeler = projePill("Geciken / Kritik (0)", "GECIKEN");
        aktifProjePillSec(pillTumProjeler);

        cmbProjeSirala.setItems(FXCollections.observableArrayList(
                "Sırala: Son Güncelleme", "Sırala: İlerleme Oranı", "Sırala: Görev Sayısı", "Sırala: Proje Adı"
        ));
        cmbProjeSirala.getSelectionModel().selectFirst();
        cmbProjeSirala.getStyleClass().add("dark-combo");
        cmbProjeSirala.setOnAction(e -> anaSayfayiYenile());

        cmbProjeGorunum.setItems(FXCollections.observableArrayList("Görünüm: Kart", "Görünüm: Kompakt"));
        cmbProjeGorunum.getSelectionModel().selectFirst();
        cmbProjeGorunum.getStyleClass().add("dark-combo");
        cmbProjeGorunum.setOnAction(e -> anaSayfayiYenile());

        Button btnYeniProje = koyuButon("+ Yeni Proje Ekle", this::hizliProjeEkle);

        Region ara = new Region();
        HBox.setHgrow(ara, Priority.ALWAYS);
        HBox filtreBar = new HBox(8,
                pillTumProjeler, pillAktifProjeler, pillTamamProjeler, pillGecikenProjeler,
                ara, cmbProjeSirala, cmbProjeGorunum, btnYeniProje
        );
        filtreBar.setAlignment(Pos.CENTER_LEFT);

        HBox kpiSatir = new HBox(12,
                anaKpiKart("Toplam Proje Grubu", lblAnaProjeSayi, SimgeYardimcisi.CANTA, "#2DD4BF", "#122E35", null, null),
                anaKpiKart("Toplam Görev", lblAnaGorevSayi, SimgeYardimcisi.GOREV_KUTU, "#60A5FA", "#162A4A", null, null),
                anaKpiKart("Genel İlerleme", lblAnaIlerleme, SimgeYardimcisi.TREND, "#38BDF8", "#132E47", anaIlerlemeBar, null),
                anaKpiKart("Geciken Proje/Görev", lblAnaGeciken, SimgeYardimcisi.UYARI, "#F87171", "#381B24", null, "Geciken Proje/Görev")
        );

        Label lTumBas = new Label("TÜM PROJELER");
        lTumBas.getStyleClass().add("section-header");

        projeGrid.setHgap(14);
        projeGrid.setVgap(14);
        for (int i = 0; i < 3; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(33.33);
            projeGrid.getColumnConstraints().add(cc);
        }

        ScrollPane sp = new ScrollPane(projeGrid);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background-color: transparent; -fx-background: #111A2E;");
        VBox.setVgrow(sp, Priority.ALWAYS);

        VBox projelerKonteyner = new VBox(12, lTumBas, sp);
        projelerKonteyner.getStyleClass().add("dark-card");
        VBox.setVgrow(projelerKonteyner, Priority.ALWAYS);

        ana.getChildren().addAll(baslikBlok, filtreBar, kpiSatir, projelerKonteyner);
        return ana;
    }

    private HBox anaKpiKart(String etiket, Label deger, String ikonYolu, String renk, String ikonBg, ProgressBar bar, String uyariRozet) {
        HBox kart = new HBox(12);
        kart.getStyleClass().add("kpi-card");
        kart.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(kart, Priority.ALWAYS);

        deger.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 22px; -fx-font-weight: bold;");
        Label lAlt = new Label(etiket);
        lAlt.getStyleClass().add("muted-text");

        VBox metin = new VBox(2, deger, lAlt);
        if (bar != null) {
            bar.setPrefWidth(80);
            HBox ustSatir = new HBox(10, deger, bar);
            ustSatir.setAlignment(Pos.CENTER_LEFT);
            metin = new VBox(2, ustSatir, lAlt);
        } else if (uyariRozet != null) {
            Label roz = new Label(uyariRozet);
            roz.getStyleClass().addAll("badge", "badge-kritik");
            HBox ustSatir = new HBox(10, deger, roz);
            ustSatir.setAlignment(Pos.CENTER_LEFT);
            metin = new VBox(2, ustSatir, lAlt);
        }

        kart.getChildren().addAll(SimgeYardimcisi.kareIkon(ikonYolu, renk, ikonBg), metin);
        return kart;
    }

    private Button projePill(String metin, String mod) {
        Button b = new Button(metin);
        b.getStyleClass().add("pill-tab");
        b.setOnAction(e -> {
            projeFiltreModu = mod;
            aktifProjePillSec(b);
            anaSayfayiYenile();
        });
        return b;
    }

    private void aktifProjePillSec(Button b) {
        if (aktifProjePill != null) aktifProjePill.getStyleClass().remove("pill-active");
        aktifProjePill = b;
        if (aktifProjePill != null && !aktifProjePill.getStyleClass().contains("pill-active")) {
            aktifProjePill.getStyleClass().add("pill-active");
        }
    }

    private void anaSayfayiAc() {
        seciliProje = null;
        solMenuyuGuncelle(true);
        sayfaDegistir(anaSayfa);
        anaSayfayiYenile();
    }

    private void anaSayfayiYenile() {
        Proje[] projeler = grup.getProjeler();
        Gorev[] tumGorevler = grup.getTumGorevler();

        int aktifSayi = 0, tamamSayi = 0, gecikenProjeSayi = 0;
        int topTamam = 0, topGeciken = 0;

        for (Gorev g : tumGorevler) {
            if (g.getGorevDurumu() == GorevDurumu.TAMAMLANDI) topTamam++;
            else if (g.gecikmisMi()) topGeciken++;
        }

        for (Proje p : projeler) {
            grup.projeOzetiniGuncelle(p);
            if (p.getProjeDurumu() == ProjeDurumu.TAMAMLANDI) tamamSayi++;
            else aktifSayi++;
            if (projedeGecikenVarMi(p)) gecikenProjeSayi++;
        }

        double genelOran = (tumGorevler.length == 0) ? 0.0 : ((double) topTamam / tumGorevler.length);
        lblAnaProjeSayi.setText(String.valueOf(projeler.length));
        lblAnaGorevSayi.setText(String.valueOf(tumGorevler.length));
        lblAnaIlerleme.setText((int) Math.round(genelOran * 100) + "%");
        anaIlerlemeBar.setProgress(genelOran);
        lblAnaGeciken.setText(String.valueOf(topGeciken));

        pillTumProjeler.setText("Tüm Projeler (" + projeler.length + ")");
        pillAktifProjeler.setText("Aktif Çalışmalar (" + aktifSayi + ")");
        pillTamamProjeler.setText("Tamamlanan (" + tamamSayi + ")");
        pillGecikenProjeler.setText("Geciken / Kritik (" + gecikenProjeSayi + ")");

        Proje[] filtrelenmis = projeleriFiltreleVeSirala(projeler);
        projeGrid.getChildren().clear();

        if (filtrelenmis.length == 0) {
            VBox bos = new VBox(10);
            bos.getStyleClass().add("project-card");
            Label l1 = new Label(projeler.length == 0 ? "Henüz proje eklenmedi" : "Bu filtrede proje bulunamadı");
            l1.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 15px; -fx-font-weight: bold;");
            Button b = new Button("+ Yeni Proje Ekle");
            b.getStyleClass().add("btn-blue");
            b.setOnAction(e -> hizliProjeEkle());
            bos.getChildren().addAll(l1, b);
            projeGrid.add(bos, 0, 0);
            return;
        }

        boolean kompakt = cmbProjeGorunum.getSelectionModel().getSelectedIndex() == 1;
        int sutunSayisi = kompakt ? 2 : 3;
        projeGrid.getColumnConstraints().clear();
        for (int i = 0; i < sutunSayisi; i++) {
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(100.0 / sutunSayisi);
            projeGrid.getColumnConstraints().add(cc);
        }

        for (int i = 0; i < filtrelenmis.length; i++) {
            projeGrid.add(projeKartiOlustur(filtrelenmis[i], kompakt, i == 0), i % sutunSayisi, i / sutunSayisi);
        }
    }

    private Proje[] projeleriFiltreleVeSirala(Proje[] kaynak) {
        Proje[] gecici = new Proje[kaynak.length];
        int adet = 0;
        for (Proje p : kaynak) {
            if ("AKTIF".equals(projeFiltreModu) && p.getProjeDurumu() == ProjeDurumu.TAMAMLANDI) continue;
            if ("TAMAM".equals(projeFiltreModu) && p.getProjeDurumu() != ProjeDurumu.TAMAMLANDI) continue;
            if ("GECIKEN".equals(projeFiltreModu) && !projedeGecikenVarMi(p)) continue;
            gecici[adet++] = p;
        }
        Proje[] sonuc = new Proje[adet];
        for (int i = 0; i < adet; i++) sonuc[i] = gecici[i];

        int mod = cmbProjeSirala.getSelectionModel().getSelectedIndex();
        if (mod <= 0) return sonuc;

        for (int i = 0; i < adet - 1; i++) {
            for (int j = i + 1; j < adet; j++) {
                boolean degistir = false;
                if (mod == 1) degistir = projeYuzde(sonuc[j]) > projeYuzde(sonuc[i]);
                else if (mod == 2) degistir = grup.projeyeGoreGorevler(sonuc[j].getProjeNo()).length > grup.projeyeGoreGorevler(sonuc[i].getProjeNo()).length;
                else if (mod == 3) degistir = sonuc[j].getProjeAdi().compareToIgnoreCase(sonuc[i].getProjeAdi()) < 0;
                if (degistir) {
                    Proje tmp = sonuc[i];
                    sonuc[i] = sonuc[j];
                    sonuc[j] = tmp;
                }
            }
        }
        return sonuc;
    }

    private int projeYuzde(Proje p) {
        Gorev[] liste = grup.projeyeGoreGorevler(p.getProjeNo());
        if (liste.length == 0) return 0;
        int tam = 0;
        for (Gorev g : liste) if (g.getGorevDurumu() == GorevDurumu.TAMAMLANDI) tam++;
        return (int) Math.round((double) tam * 100.0 / liste.length);
    }

    private boolean projedeGecikenVarMi(Proje p) {
        for (Gorev g : grup.projeyeGoreGorevler(p.getProjeNo())) {
            if (g.gecikmisMi()) return true;
        }
        return false;
    }

    private VBox projeKartiOlustur(Proje p, boolean kompakt, boolean vurgulu) {
        Gorev[] liste = grup.projeyeGoreGorevler(p.getProjeNo());
        int yuzde = projeYuzde(p);
        double oran = yuzde / 100.0;

        String ilkSorumlu = "Atanmadı";
        for (Gorev g : liste) {
            if (g.getSorumlu() != null) {
                ilkSorumlu = g.getSorumlu().getUyeAdi();
                break;
            }
        }

        VBox kart = new VBox(kompakt ? 6 : 10);
        kart.getStyleClass().add("project-card");
        if (vurgulu) kart.getStyleClass().add("project-card-active");

        Label lBaslik = new Label("P#" + p.getProjeNo() + " - " + p.getProjeAdi());
        lBaslik.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 15.5px; -fx-font-weight: bold;");
        lBaslik.setWrapText(true);
        HBox.setHgrow(lBaslik, Priority.ALWAYS);

        Button btnSil = new Button();
        btnSil.setGraphic(SimgeYardimcisi.ikon(SimgeYardimcisi.COP, "#F87171", 0.62));
        btnSil.getStyleClass().addAll("icon-action-btn", "icon-delete-btn");
        btnSil.setTooltip(new Tooltip("Projeyi Sil"));
        btnSil.setOnMouseClicked(ev -> ev.consume());
        btnSil.setOnAction(ev -> {
            ev.consume();
            projeyiSilOnayli(p);
        });

        HBox baslikSatiri = new HBox(8, lBaslik, btnSil);
        baslikSatiri.setAlignment(Pos.TOP_LEFT);

        Label lGrup = new Label(p.getGrupAdi() + " - " + ilkSorumlu);
        lGrup.getStyleClass().add("muted-text");

        Label lYuzde = new Label(yuzde + "% Tamamlandı");
        lYuzde.setStyle("-fx-text-fill: #E2E8F0; -fx-font-size: 12px; -fx-font-weight: bold;");

        ProgressBar pb = new ProgressBar(oran);
        pb.setMaxWidth(Double.MAX_VALUE);
        if (yuzde == 100 && liste.length > 0) pb.getStyleClass().add("progress-green");

        Label lGorev = new Label(liste.length + " Görev");
        lGorev.getStyleClass().add("muted-text");

        kart.getChildren().addAll(baslikSatiri, lGrup, lYuzde, pb, lGorev);
        kart.setOnMouseClicked(e -> projeyiAc(p));
        return kart;
    }

    private void projeyiSilOnayli(Proje p) {
        if (p == null) return;
        int gorevAdedi = grup.projeyeGoreGorevler(p.getProjeNo()).length;
        String mesaj = "\"P#" + p.getProjeNo() + " - " + p.getProjeAdi() + "\" projesi";
        if (gorevAdedi > 0) {
            mesaj += " ve bağlı " + gorevAdedi + " görev";
        }
        mesaj += " kalıcı olarak silinecek. Devam edilsin mi?";

        if (!PencereYardimcisi.onayModal(anaPencere, "Projeyi Sil", mesaj, "Projeyi Sil", cssYolu)) {
            return;
        }

        if (grup.projeSil(p.getProjeNo())) {
            anaSayfayiAc();
            lblBilgi.setText("P#" + p.getProjeNo() + " projesi silindi.");
        }
    }

    private void projeyiAc(Proje p) {
        seciliProje = p;
        solMenuyuGuncelle(false);
        sayfaDegistir(detaySayfasi);
        tabloyuGuncelle(grup.projeyeGoreGorevler(p.getProjeNo()));
        lblBilgi.setText(p.getProjeAdi() + " projesi açıldı.");
    }

    private VBox detaySayfasiOlustur() {
        VBox ana = new VBox(14);
        ana.getStyleClass().add("main-area");

        Label lBaslik = new Label("Görev Yönetimi");
        lBaslik.getStyleClass().add("page-title");

        Button pTumu = gorevPill("Tümü", () -> {
            seciliProje = null;
            solMenuyuGuncelle(false);
            tabloyuGuncelle(grup.getTumGorevler());
        });
        Button pSecili = gorevPill("Seçili Proje", () -> tabloyuGuncelle(aktifKaynakGorevler()));
        Button pYap = gorevPill("Yapılacak", () -> durumFiltrele(GorevDurumu.YAPILACAK));
        Button pDev = gorevPill("Devam Ediyor", () -> durumFiltrele(GorevDurumu.DEVAM_EDIYOR));
        Button pTam = gorevPill("Tamamlandı", () -> durumFiltrele(GorevDurumu.TAMAMLANDI));
        Button pGec = gorevPill("Gecikti", this::gecikenleriFiltrele);
        aktifGorevPillSec(pSecili);

        Button btnOnc = koyuButon("Önceliğe Göre ▾", () -> {
            detayOncelikSirali = true;
            tabloyuGuncelle(filtreliSirala(true));
            lblBilgi.setText("Önceliğe göre sıralandı.");
        });
        Button btnTar = koyuButon("Tarihe Göre ▾", () -> {
            detayOncelikSirali = false;
            tabloyuGuncelle(filtreliSirala(false));
            lblBilgi.setText("Teslim tarihine göre sıralandı.");
        });

        Region r1 = new Region();
        HBox.setHgrow(r1, Priority.ALWAYS);
        HBox filtreSatiri = new HBox(8, pTumu, pSecili, pYap, pDev, pTam, pGec, r1, btnOnc, btnTar);
        filtreSatiri.setAlignment(Pos.CENTER_LEFT);

        HBox kpiSatiri = new HBox(12,
                detayKpiKart("Toplam görev", lblDetayToplam, SimgeYardimcisi.LISTE, "#60A5FA", "#162A4A"),
                detayKpiKart("Devam ediyor", lblDetayDevam, SimgeYardimcisi.SAAT, "#38BDF8", "#132E47"),
                detayKpiKart("Tamamlandı", lblDetayTamam, SimgeYardimcisi.ONAY, "#34D399", "#113328"),
                detayKpiKart("Geciken", lblDetayGeciken, SimgeYardimcisi.UYARI, "#F87171", "#381B24")
        );

        Label lKartBaslik = new Label("Görev Listesi ve Durum Yönetimi");
        lKartBaslik.setStyle("-fx-text-fill: #F8FAFC; -fx-font-size: 14.5px; -fx-font-weight: bold;");

        Button btnEkle = new Button("+ Görev Ekle");
        btnEkle.getStyleClass().add("btn-blue");
        btnEkle.setOnAction(e -> yeniGorevAc());

        Button btnSirTar = koyuButon("Sırala: Teslim Tarihi", () -> tabloyuGuncelle(filtreliSirala(false)));
        btnSirTar.setGraphic(SimgeYardimcisi.ikon(SimgeYardimcisi.SIRALA_BAR, "#94A3B8", 0.65));

        Button btnSirOnc = koyuButon("Sırala: Öncelik", () -> tabloyuGuncelle(filtreliSirala(true)));
        btnSirOnc.setGraphic(SimgeYardimcisi.ikon(SimgeYardimcisi.SIRALA_OK, "#94A3B8", 0.65));

        btnKartUndo = koyuButon("Geri Al (Undo)", this::geriAl);
        btnKartUndo.setGraphic(SimgeYardimcisi.ikon(SimgeYardimcisi.GERI_AL, "#CBD5E1", 0.65));
        Label lUndoNot = new Label("Son durumu geri al");
        lUndoNot.getStyleClass().add("muted-text");

        Region r2 = new Region();
        HBox.setHgrow(r2, Priority.ALWAYS);
        HBox kartUst = new HBox(8, btnEkle, btnSirTar, btnSirOnc, r2, btnKartUndo, lUndoNot);
        kartUst.setAlignment(Pos.CENTER_LEFT);

        tabloHazirla();
        VBox.setVgrow(tablo, Priority.ALWAYS);

        btnAltUndo = koyuButon("Geri Al (Undo Last Action)", this::geriAl);
        btnAltUndo.setGraphic(SimgeYardimcisi.ikon(SimgeYardimcisi.GERI_AL, "#CBD5E1", 0.65));

        Button btnSeciliSil = new Button("Seçilenleri Sil");
        btnSeciliSil.setGraphic(SimgeYardimcisi.ikon(SimgeYardimcisi.COP, "#F87171", 0.65));
        btnSeciliSil.getStyleClass().add("btn-danger-dark");
        btnSeciliSil.setOnAction(e -> secilenleriSil());

        Button btnYeniKaydet = new Button("Yeni Görev Kaydet");
        btnYeniKaydet.setGraphic(SimgeYardimcisi.ikon(SimgeYardimcisi.KAYDET, "#FFFFFF", 0.68));
        btnYeniKaydet.getStyleClass().add("btn-blue");
        btnYeniKaydet.setOnAction(e -> yeniGorevAc());

        Region r3 = new Region();
        HBox.setHgrow(r3, Priority.ALWAYS);
        lblBilgi.getStyleClass().add("muted-text");
        HBox kartAlt = new HBox(10, btnAltUndo, lblBilgi, r3, btnSeciliSil, btnYeniKaydet);
        kartAlt.setAlignment(Pos.CENTER_LEFT);

        VBox solKart = new VBox(10, lKartBaslik, kartUst, tablo, kartAlt);
        solKart.getStyleClass().add("dark-card");
        HBox.setHgrow(solKart, Priority.ALWAYS);

        VBox sagKart = new VBox(14);
        sagKart.getStyleClass().add("dark-card");
        sagKart.setPrefWidth(250);
        sagKart.setMinWidth(235);
        sagKart.setAlignment(Pos.TOP_CENTER);

        Label lArcBas = new Label("Görev Tamamlanma");
        lArcBas.setStyle("-fx-text-fill: #F8FAFC; -fx-font-size: 14px; -fx-font-weight: bold;");

        lblArcYuzde.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 26px; -fx-font-weight: bold;");
        lblArcBilgi.setStyle("-fx-text-fill: #2DD4BF; -fx-font-size: 11px;");
        VBox arcMetin = new VBox(2, lblArcYuzde, lblArcBilgi);
        arcMetin.setAlignment(Pos.CENTER);

        StackPane arcKutu = new StackPane(arcCanvas, arcMetin);
        StackPane.setAlignment(arcMetin, Pos.BOTTOM_CENTER);
        StackPane.setMargin(arcMetin, new Insets(0, 0, 8, 0));

        lblArcTamam.setGraphic(new Circle(4, Color.web("#14B8A6")));
        lblArcTamam.getStyleClass().addAll("badge", "badge-done");
        lblArcDevam.setGraphic(new Circle(4, Color.web("#3B82F6")));
        lblArcDevam.getStyleClass().addAll("badge", "badge-yuksek");
        HBox arcRozetler = new HBox(8, lblArcTamam, lblArcDevam);
        arcRozetler.setAlignment(Pos.CENTER);

        sagKart.getChildren().addAll(lArcBas, arcKutu, arcRozetler);

        HBox altBolum = new HBox(14, solKart, sagKart);
        VBox.setVgrow(altBolum, Priority.ALWAYS);

        ana.getChildren().addAll(lBaslik, filtreSatiri, kpiSatiri, altBolum);
        return ana;
    }

    private HBox detayKpiKart(String etiket, Label sayi, String ikonYolu, String renk, String ikonBg) {
        HBox kart = new HBox(12);
        kart.getStyleClass().add("kpi-card");
        kart.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(kart, Priority.ALWAYS);

        sayi.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 22px; -fx-font-weight: bold;");
        Label l = new Label(etiket);
        l.getStyleClass().add("muted-text");

        kart.getChildren().addAll(SimgeYardimcisi.kareIkon(ikonYolu, renk, ikonBg), new VBox(1, sayi, l));
        return kart;
    }

    private void yarimHalkaCiz(int yuzde) {
        GraphicsContext gc = arcCanvas.getGraphicsContext2D();
        double w = arcCanvas.getWidth();
        double h = arcCanvas.getHeight();
        gc.clearRect(0, 0, w, h);

        double pad = 20;
        double d = w - pad * 2;
        gc.setLineWidth(14);
        gc.setLineCap(StrokeLineCap.ROUND);

        gc.setStroke(Color.web("#1E2D47"));
        gc.strokeArc(pad, pad - 2, d, d, 190, -200, ArcType.OPEN);

        if (yuzde > 0) {
            LinearGradient grad = new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                    new Stop(0, Color.web("#14B8A6")),
                    new Stop(1, Color.web("#38BDF8")));
            gc.setStroke(grad);
            gc.strokeArc(pad, pad - 2, d, d, 190, -(200.0 * yuzde / 100.0), ArcType.OPEN);
        }
        lblArcYuzde.setText(yuzde + "%");
    }

    @SuppressWarnings("unchecked")
    private void tabloHazirla() {
        tablo.setEditable(true);
        tablo.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        Label bos = new Label("Bu görünümde görev bulunmuyor.");
        bos.getStyleClass().add("muted-text");
        tablo.setPlaceholder(bos);

        chkTumunuSec = new CheckBox();
        chkTumunuSec.setOnAction(e -> {
            boolean sec = chkTumunuSec.isSelected();
            for (Gorev g : tablo.getItems()) {
                g.setSecili(sec);
            }
            tablo.refresh();
        });

        TableColumn<Gorev, Boolean> cSec = new TableColumn<>("");
        cSec.setGraphic(chkTumunuSec);
        cSec.setSortable(false);
        cSec.setMinWidth(40);
        cSec.setMaxWidth(42);
        cSec.setCellValueFactory(d -> {
            SimpleBooleanProperty prop = new SimpleBooleanProperty(d.getValue().isSecili());
            prop.addListener((obs, oldV, newV) -> d.getValue().setSecili(newV));
            return prop;
        });
        cSec.setCellFactory(CheckBoxTableCell.forTableColumn(cSec));
        cSec.setEditable(true);

        TableColumn<Gorev, String> cNo = new TableColumn<>("No");
        cNo.setMinWidth(60);
        cNo.setMaxWidth(68);
        cNo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getFormatliKod()));

        TableColumn<Gorev, String> cAd = new TableColumn<>("Görev Adı / Açıklama");
        cAd.setCellValueFactory(d -> {
            Gorev g = d.getValue();
            String s = g.getGorevAdi() + (g.getAciklama().isEmpty() ? "" : " — " + g.getAciklama());
            return new SimpleStringProperty(s);
        });

        TableColumn<Gorev, String> cSorumlu = new TableColumn<>("Sorumlu");
        cSorumlu.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getSorumlu() != null ? d.getValue().getSorumlu().getUyeAdi() : "-"));

        TableColumn<Gorev, String> cGrup = new TableColumn<>("Grup Adı");
        cGrup.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getGrupAdi()));

        TableColumn<Gorev, String> cOnc = new TableColumn<>("Öncelik");
        cOnc.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getOncelikEtiketi()));
        cOnc.setCellFactory(col -> new TableCell<Gorev, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setGraphic(null); return; }
                Label r = new Label(item);
                r.getStyleClass().add("badge");
                if ("Kritik".equals(item)) r.getStyleClass().add("badge-kritik");
                else if ("Yüksek".equals(item)) r.getStyleClass().add("badge-yuksek");
                else if ("Normal".equals(item)) r.getStyleClass().add("badge-normal");
                else r.getStyleClass().add("badge-dusuk");
                setGraphic(r);
            }
        });

        TableColumn<Gorev, String> cTarih = new TableColumn<>("Teslim Tarihi");
        cTarih.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getTeslimTarihi() != null ? TARIH_FMT.format(d.getValue().getTeslimTarihi()) : "-"));

        TableColumn<Gorev, String> cDurum = new TableColumn<>("Durum");
        cDurum.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getGosterimDurumu()));
        cDurum.setCellFactory(col -> new TableCell<Gorev, String>() {
            @Override
            protected void updateItem(String durum, boolean empty) {
                super.updateItem(durum, empty);
                if (empty || durum == null) { setGraphic(null); return; }
                Label r = new Label(durum);
                r.getStyleClass().add("badge");
                if ("Tamamlandı".equals(durum)) r.getStyleClass().add("badge-done");
                else if ("Devam Ediyor".equals(durum)) r.getStyleClass().add("badge-devam");
                else if ("Geciken".equals(durum)) r.getStyleClass().add("badge-geciken");
                else r.getStyleClass().add("badge-yapilacak");
                setGraphic(r);
            }
        });

        TableColumn<Gorev, Void> cIslem = new TableColumn<>("İşlemler");
        cIslem.setMinWidth(112);
        cIslem.setMaxWidth(120);
        cIslem.setCellFactory(col -> new TableCell<Gorev, Void>() {
            private final Button bDuz = new Button();
            private final Button bSil = new Button();
            private final Button bDur = new Button();
            private final HBox kutu = new HBox(5, bDuz, bSil, bDur);
            {
                bDuz.setGraphic(SimgeYardimcisi.ikon(SimgeYardimcisi.KALEM, "#CBD5E1", 0.62));
                bDuz.getStyleClass().add("icon-action-btn");
                bDuz.setTooltip(new Tooltip("Görevi Düzenle"));

                bSil.setGraphic(SimgeYardimcisi.ikon(SimgeYardimcisi.COP, "#F87171", 0.62));
                bSil.getStyleClass().addAll("icon-action-btn", "icon-delete-btn");
                bSil.setTooltip(new Tooltip("Görevi Sil"));

                bDur.setGraphic(SimgeYardimcisi.ikon(SimgeYardimcisi.GERI_AL, "#38BDF8", 0.62));
                bDur.getStyleClass().add("icon-action-btn");
                bDur.setTooltip(new Tooltip("Sonraki Duruma Geçir"));

                kutu.setAlignment(Pos.CENTER_LEFT);

                bDuz.setOnAction(e -> gorevDuzenleAc(getTableView().getItems().get(getIndex())));
                bSil.setOnAction(e -> {
                    Gorev g = getTableView().getItems().get(getIndex());
                    grup.gorevSil(g.getGorevNo());
                    tabloyuGuncelle(aktifKaynakGorevler());
                    lblBilgi.setText(g.getFormatliKod() + " ve eski kayıtları silindi.");
                });
                bDur.setOnAction(e -> durumIlerlet(getTableView().getItems().get(getIndex())));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : kutu);
            }
        });

        tablo.getColumns().addAll(cSec, cNo, cAd, cSorumlu, cGrup, cOnc, cTarih, cDurum, cIslem);
        tablo.setRowFactory(tv -> {
            TableRow<Gorev> row = new TableRow<>();
            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty()) gorevDuzenleAc(row.getItem());
            });
            return row;
        });
    }

    private void durumIlerlet(Gorev g) {
        if (g == null) return;
        GorevDurumu sonraki;
        if (g.getGorevDurumu() == GorevDurumu.YAPILACAK) sonraki = GorevDurumu.DEVAM_EDIYOR;
        else if (g.getGorevDurumu() == GorevDurumu.DEVAM_EDIYOR) sonraki = GorevDurumu.TAMAMLANDI;
        else sonraki = GorevDurumu.YAPILACAK;

        grup.gorevBilgileriniGuncelle(
                g.getGorevNo(), g.getGorevAdi(), g.getAciklama(),
                g.getSorumlu(), g.getGrupAdi(), g.getOncelik(), g.getTeslimTarihi(), sonraki
        );
        tabloyuGuncelle(aktifKaynakGorevler());
        lblBilgi.setText(g.getFormatliKod() + " durumu '" + sonraki + "' olarak güncellendi.");
    }

    private void secilenleriSil() {
        Gorev[] liste = tablo.getItems().toArray(new Gorev[0]);
        int silinen = 0;
        for (Gorev g : liste) {
            if (g.isSecili()) {
                grup.gorevSil(g.getGorevNo());
                silinen++;
            }
        }
        if (silinen == 0) {
            Gorev tek = tablo.getSelectionModel().getSelectedItem();
            if (tek != null) {
                grup.gorevSil(tek.getGorevNo());
                silinen = 1;
            }
        }
        if (silinen == 0) {
            PencereYardimcisi.bilgiModal(anaPencere, "Seçim Yok", "Silmek için tablodaki kutucukları işaretleyin veya bir satır seçin.", cssYolu);
            return;
        }
        if (chkTumunuSec != null) chkTumunuSec.setSelected(false);
        tabloyuGuncelle(aktifKaynakGorevler());
        lblBilgi.setText(silinen + " görev ve geçersiz işlem geçmişi silindi.");
    }

    private Gorev[] aktifKaynakGorevler() {
        return (seciliProje != null) ? grup.projeyeGoreGorevler(seciliProje.getProjeNo()) : grup.getTumGorevler();
    }

    private Gorev[] filtreliSirala(boolean onceligeGore) {
        Gorev[] sirali = onceligeGore ? grup.onceligeGoreSirala() : grup.teslimTarihineGoreSirala();
        if (seciliProje == null) return sirali;
        int sayac = 0;
        for (Gorev g : sirali) if (g.getProje() != null && g.getProje().getProjeNo() == seciliProje.getProjeNo()) sayac++;
        Gorev[] sonuc = new Gorev[sayac];
        int k = 0;
        for (Gorev g : sirali) if (g.getProje() != null && g.getProje().getProjeNo() == seciliProje.getProjeNo()) sonuc[k++] = g;
        return sonuc;
    }

    private void durumFiltrele(GorevDurumu hedef) {
        Gorev[] kaynak = aktifKaynakGorevler();
        int sayac = 0;
        for (Gorev g : kaynak) if (!g.gecikmisMi() && g.getGorevDurumu() == hedef) sayac++;
        Gorev[] sonuc = new Gorev[sayac];
        int k = 0;
        for (Gorev g : kaynak) if (!g.gecikmisMi() && g.getGorevDurumu() == hedef) sonuc[k++] = g;
        tabloyuGuncelle(sonuc);
    }

    private void gecikenleriFiltrele() {
        Gorev[] kaynak = aktifKaynakGorevler();
        int sayac = 0;
        for (Gorev g : kaynak) if (g.gecikmisMi()) sayac++;
        Gorev[] sonuc = new Gorev[sayac];
        int k = 0;
        for (Gorev g : kaynak) if (g.gecikmisMi()) sonuc[k++] = g;
        tabloyuGuncelle(sonuc);
    }

    private void akilliAra() {
        String q = txtArama.getText().trim();
        if (q.isEmpty()) {
            anaSayfayiAc();
            return;
        }
        String noStr = q.toUpperCase().startsWith("G-") ? q.substring(2).trim() : q;
        try {
            int girilen = Integer.parseInt(noStr);
            Gorev g = grup.gorevAra(girilen);
            if (g == null && girilen > 100) {
                g = grup.gorevAra(girilen - 100);
            }
            if (g != null) {
                seciliProje = g.getProje();
                solMenuyuGuncelle(false);
                sayfaDegistir(detaySayfasi);
                tabloyuGuncelle(new Gorev[]{g});
                lblBilgi.setText("Arama sonucu: " + g.getFormatliKod());
                return;
            }
        } catch (NumberFormatException ignored) {
        }

        String kucuk = q.toLowerCase(Locale.forLanguageTag("tr-TR"));
        if (kucuk.contains("gecik")) {
            seciliProje = null;
            solMenuyuGuncelle(false);
            sayfaDegistir(detaySayfasi);
            tabloyuGuncelle(grup.gecikenGorevler());
            lblBilgi.setText("Geciken görevler listelendi.");
            return;
        }

        Gorev[] tum = grup.getTumGorevler();
        int sayac = 0;
        for (Gorev g : tum) if (eslesiyorMu(g, kucuk)) sayac++;
        Gorev[] sonuc = new Gorev[sayac];
        int k = 0;
        for (Gorev g : tum) if (eslesiyorMu(g, kucuk)) sonuc[k++] = g;

        seciliProje = null;
        solMenuyuGuncelle(false);
        sayfaDegistir(detaySayfasi);
        tabloyuGuncelle(sonuc);
        lblBilgi.setText("\"" + q + "\" araması için " + sonuc.length + " görev bulundu.");
    }

    private boolean eslesiyorMu(Gorev g, String q) {
        Locale tr = Locale.forLanguageTag("tr-TR");
        if (g.getGorevAdi().toLowerCase(tr).contains(q)) return true;
        if (g.getAciklama().toLowerCase(tr).contains(q)) return true;
        if (g.getGrupAdi().toLowerCase(tr).contains(q)) return true;
        if (g.getFormatliKod().toLowerCase(tr).contains(q)) return true;
        if (g.getProje() != null && g.getProje().getProjeAdi().toLowerCase(tr).contains(q)) return true;
        if (g.getSorumlu() != null && g.getSorumlu().getUyeAdi().toLowerCase(tr).contains(q)) return true;
        return g.getGosterimDurumu().toLowerCase(tr).contains(q);
    }

    private void hizliProjeEkle() {
        if (PencereYardimcisi.yeniProjeModal(anaPencere, grup, cssYolu)) {
            anaSayfayiYenile();
        }
    }

    private void yeniGorevAc() {
        if (PencereYardimcisi.yeniGorevModal(anaPencere, grup, seciliProje, cssYolu)) {
            if (anaSayfa.isVisible()) anaSayfayiYenile();
            else tabloyuGuncelle(detayOncelikSirali ? filtreliSirala(true) : aktifKaynakGorevler());
            lblBilgi.setText("Yeni görev kaydedildi.");
        }
    }

    private void gorevDuzenleAc(Gorev g) {
        if (PencereYardimcisi.gorevDuzenleModal(anaPencere, grup, g, cssYolu)) {
            tabloyuGuncelle(aktifKaynakGorevler());
            lblBilgi.setText(g.getFormatliKod() + " güncellendi.");
        }
    }

    private void geriAl() {
        String sonuc = grup.geriAl();
        if (sonuc == null) {
            PencereYardimcisi.bilgiModal(anaPencere, "Geri Alınacak İşlem Yok", "Geri alınabilecek bir görev durumu değişikliği bulunmuyor.", cssYolu);
            return;
        }
        if (anaSayfa.isVisible()) anaSayfayiYenile();
        else tabloyuGuncelle(aktifKaynakGorevler());
        lblBilgi.setText(sonuc);
    }

    private void tabloyuGuncelle(Gorev[] liste) {
        if (chkTumunuSec != null) chkTumunuSec.setSelected(false);
        tablo.setItems(FXCollections.observableArrayList(liste));
        tablo.refresh();
        detayOzetGuncelle();
    }

    private void detayOzetGuncelle() {
        Gorev[] kaynak = aktifKaynakGorevler();
        if (seciliProje != null) grup.projeOzetiniGuncelle(seciliProje);

        int dev = 0, tam = 0, gec = 0;
        for (Gorev g : kaynak) {
            if (g.getGorevDurumu() == GorevDurumu.TAMAMLANDI) tam++;
            else if (g.gecikmisMi()) gec++;
            else if (g.getGorevDurumu() == GorevDurumu.DEVAM_EDIYOR) dev++;
        }

        lblDetayToplam.setText(String.valueOf(kaynak.length));
        lblDetayDevam.setText(String.valueOf(dev));
        lblDetayTamam.setText(String.valueOf(tam));
        lblDetayGeciken.setText(String.valueOf(gec));

        lblArcBilgi.setText(tam + " / " + kaynak.length + " görev bitti");
        lblArcTamam.setText("Tamamlandı (" + tam + ")");
        lblArcDevam.setText("Devam Ediyor (" + dev + ")");

        int yuzde = (kaynak.length == 0) ? 0 : (int) Math.round((double) tam * 100.0 / kaynak.length);
        yarimHalkaCiz(yuzde);

        int undoSayi = grup.undoSayisi();
        if (btnUstUndo != null) btnUstUndo.setText("Geri Al (" + undoSayi + ")");
        if (btnKartUndo != null) btnKartUndo.setText("Geri Al (" + undoSayi + ")");
        if (btnAltUndo != null) btnAltUndo.setText("Geri Al (Undo Last Action)");
    }

    private void sayfaDegistir(VBox hedef) {
        anaSayfa.setVisible(hedef == anaSayfa);
        detaySayfasi.setVisible(hedef == detaySayfasi);
    }

    private Button gorevPill(String metin, Runnable r) {
        Button b = new Button(metin);
        b.getStyleClass().add("pill-tab");
        b.setOnAction(e -> { aktifGorevPillSec(b); r.run(); });
        return b;
    }

    private void aktifGorevPillSec(Button b) {
        if (aktifGorevPill != null) aktifGorevPill.getStyleClass().remove("pill-active");
        aktifGorevPill = b;
        if (aktifGorevPill != null && !aktifGorevPill.getStyleClass().contains("pill-active")) {
            aktifGorevPill.getStyleClass().add("pill-active");
        }
    }

    private Button koyuButon(String metin, Runnable r) {
        Button b = new Button(metin);
        b.getStyleClass().add("btn-dark");
        b.setOnAction(e -> r.run());
        return b;
    }
}

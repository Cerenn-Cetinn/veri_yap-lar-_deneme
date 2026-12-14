package ui;

import javafx.application.Application;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.StrokeLineCap;
import javafx.stage.Stage;
import model.Gorev;
import model.GorevDurumu;
import model.Grup;
import model.GrupSorumlusu;
import model.GrupUyesi;
import model.Proje;
import storage.VeriDeposu;

import java.io.File;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class GorevTakipFX extends Application {

    private final Grup grup = new Grup();
    private String cssYolu = null;

    private final ComboBox<Proje> cmbProje = new ComboBox<>();
    private final ComboBox<GrupUyesi> cmbUyeFiltre = new ComboBox<>();
    private final ComboBox<GrupSorumlusu> cmbSorumluFiltre = new ComboBox<>();
    private final TextField txtAraNo = new TextField();

    private final Label lblSayfaBaslik = new Label("Görev Yönetimi");
    private final Label lblIlerlemeYuzde = new Label("%0");
    private final Label lblIlerlemeAlt = new Label("0 / 0 tamamlandı");
    private final ProgressBar ilerlemeBar = new ProgressBar(0);

    private final Label lblToplamSayi = new Label("0");
    private final Label lblToplamDetay = new Label("Yapılacak: 0  •  Devam: 0");
    private final Label lblGecikenSayi = new Label("0");
    private final Label lblGecikenAlt = new Label("Zamanında ilerliyor");
    private final Label lblBilgi = new Label("Hazır.");

    private final Label lblHalkaYuzde = new Label("%0");
    private final Canvas halkaCanvas = new Canvas(156, 156);
    private final Label lblLegTamam = new Label("Tamamlandı: 0");
    private final Label lblLegDevam = new Label("Devam Ediyor: 0");
    private final Label lblLegYapilacak = new Label("Yapılacak: 0");
    private final Label lblLegGeciken = new Label("Gecikti: 0");

    private final TableView<Gorev> tablo = new TableView<>();
    private final ListView<Proje> lstProjeler = new ListView<>();
    private final ListView<GrupUyesi> lstUyeler = new ListView<>();
    private final ListView<GrupSorumlusu> lstSorumlular = new ListView<>();

    private final StackPane sayfaAlani = new StackPane();
    private VBox gorevSayfasi;
    private VBox yonetimSayfasi;

    private Button btnGeriAl;
    private Button btnNavGenel;
    private Button btnNavGeciken;
    private Button btnNavYonetim;
    private Button aktifNav;
    private Button aktifPill;

    @Override
    public void start(Stage stage) {
        VeriDeposu depo = new VeriDeposu("vy006_veriler.txt");
        grup.veriDeposuBagla(depo);

        URL cssUrl = getClass().getResource("/ui/style.css");
        if (cssUrl != null) {
            cssYolu = cssUrl.toExternalForm();
        } else {
            File f = new File("src/ui/style.css");
            if (f.exists()) cssYolu = f.toURI().toString();
        }

        BorderPane kok = new BorderPane();
        kok.setTop(ustBarOlustur());
        kok.setLeft(solMenuOlustur());

        gorevSayfasi = gorevSayfasiOlustur();
        yonetimSayfasi = yonetimSayfasiOlustur();
        yonetimSayfasi.setVisible(false);
        sayfaAlani.getChildren().addAll(gorevSayfasi, yonetimSayfasi);
        kok.setCenter(sayfaAlani);

        Scene sahne = new Scene(kok, 1300, 780);
        if (cssYolu != null) sahne.getStylesheets().add(cssYolu);

        stage.setTitle("Öğrenci Proje ve Görev Takip Sistemi");
        stage.setMinWidth(1080);
        stage.setMinHeight(660);
        stage.setScene(sahne);
        stage.setOnCloseRequest(e -> grup.verileriKaydet());
        stage.show();

        listeleriYenile();
        aktifNavSec(btnNavGenel);
        tabloyuGuncelle(grup.getTumGorevler());
        lblBilgi.setText("Yüklenen görev: " + grup.gorevSayisi() + "  •  Satıra sağ tıklayarak hızlı durum değiştirebilirsiniz.");
    }

    private HBox ustBarOlustur() {
        HBox bar = new HBox(14);
        bar.getStyleClass().add("top-bar");
        bar.setAlignment(Pos.CENTER_LEFT);

        Label lMarka = new Label("gorevtakip");
        lMarka.getStyleClass().add("brand-title");
        Label lNokta = new Label(".");
        lNokta.getStyleClass().add("brand-dot");
        HBox marka = new HBox(0, lMarka, lNokta);
        marka.setAlignment(Pos.CENTER_LEFT);
        marka.setPrefWidth(205);

        cmbProje.getStyleClass().add("dark-combo");
        cmbProje.setPrefWidth(210);
        cmbProje.setPromptText("Proje seçin...");
        cmbProje.setOnAction(e -> ozetleriGuncelle());

        txtAraNo.getStyleClass().add("dark-input");
        txtAraNo.setPromptText("Görev No ile ara...");
        txtAraNo.setPrefWidth(190);
        txtAraNo.setOnAction(e -> noIleAra());

        Button btnAra = koyuButon("Ara", this::noIleAra);

        Region bosluk = new Region();
        HBox.setHgrow(bosluk, Priority.ALWAYS);

        btnGeriAl = koyuButon("Geri Al (0)", this::geriAl);

        Button btnYeni = new Button("+ Yeni Görev");
        btnYeni.getStyleClass().add("btn-amber");
        btnYeni.setOnAction(e -> yeniGorevAc());

        bar.getChildren().addAll(marka, cmbProje, txtAraNo, btnAra, bosluk, btnGeriAl, btnYeni);
        return bar;
    }

    private VBox solMenuOlustur() {
        VBox sol = new VBox(8);
        sol.getStyleClass().add("sidebar");
        sol.setPrefWidth(220);

        btnNavGenel = navButon("Genel Bakış", () -> {
            aktifNavSec(btnNavGenel);
            sayfaGoster(false);
            lblSayfaBaslik.setText("Görev Yönetimi");
            tabloyuGuncelle(grup.getTumGorevler());
        });

        btnNavGeciken = navButon("Gecikenler", () -> {
            aktifNavSec(btnNavGeciken);
            sayfaGoster(false);
            lblSayfaBaslik.setText("Geciken Görevler");
            tabloyuGuncelle(grup.gecikenGorevler());
        });

        btnNavYonetim = navButon("Proje & Kişiler", () -> {
            aktifNavSec(btnNavYonetim);
            sayfaGoster(true);
            listeleriYenile();
        });

        // Sol menüde hızlı kişi filtreleri
        Label lFiltre = new Label("KİŞİ FİLTRELERİ");
        lFiltre.setStyle("-fx-text-fill: #64748B; -fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 16 0 4 4;");

        cmbUyeFiltre.getStyleClass().add("dark-combo");
        cmbUyeFiltre.setMaxWidth(Double.MAX_VALUE);
        cmbUyeFiltre.setPromptText("Ekip Üyesi");
        Button btnUyeF = koyuButon("Üyeye Göre", () -> {
            sayfaGoster(false);
            uyeyeGore();
        });
        btnUyeF.setMaxWidth(Double.MAX_VALUE);

        cmbSorumluFiltre.getStyleClass().add("dark-combo");
        cmbSorumluFiltre.setMaxWidth(Double.MAX_VALUE);
        cmbSorumluFiltre.setPromptText("Sorumlu");
        Button btnSorF = koyuButon("Sorumluya Göre", () -> {
            sayfaGoster(false);
            sorumluyaGore();
        });
        btnSorF.setMaxWidth(Double.MAX_VALUE);

        Region altBosluk = new Region();
        VBox.setVgrow(altBosluk, Priority.ALWAYS);

        // Referans tasarımlardaki alt tarih kartı
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("tr-TR"));
        Label lBugun = new Label("Bugün");
        lBugun.getStyleClass().add("date-label-small");
        Label lTarih = new Label(LocalDate.now().format(fmt));
        lTarih.getStyleClass().add("date-label-main");
        VBox tarihKarti = new VBox(2, lBugun, lTarih);
        tarihKarti.getStyleClass().add("date-card");

        sol.getChildren().addAll(
                btnNavGenel, btnNavGeciken, btnNavYonetim,
                lFiltre, cmbUyeFiltre, btnUyeF, cmbSorumluFiltre, btnSorF,
                altBosluk, tarihKarti
        );
        return sol;
    }

    private VBox gorevSayfasiOlustur() {
        VBox ana = new VBox(16);
        ana.getStyleClass().add("main-area");

        lblSayfaBaslik.getStyleClass().add("page-title");

        // Filtre hap sekmeleri + sıralama butonları
        Button pTumu = pillButon("Tümü", () -> {
            lblSayfaBaslik.setText("Tüm Görevler");
            tabloyuGuncelle(grup.getTumGorevler());
        });
        Button pProje = pillButon("Seçili Proje", this::projeyeGore);
        Button pYap = pillButon("Yapılacak", () -> durumaGore(GorevDurumu.YAPILACAK));
        Button pDevam = pillButon("Devam Ediyor", () -> durumaGore(GorevDurumu.DEVAM_EDIYOR));
        Button pTamam = pillButon("Tamamlandı", () -> durumaGore(GorevDurumu.TAMAMLANDI));
        Button pGec = pillButon("Gecikti", () -> {
            lblSayfaBaslik.setText("Geciken Görevler");
            tabloyuGuncelle(grup.gecikenGorevler());
        });
        aktifPillSec(pTumu);

        Button btnOncelik = koyuButon("Önceliğe Göre", () -> {
            tabloyuGuncelle(grup.onceligeGoreSirala());
            lblBilgi.setText("Görevler önceliğe göre sıralandı.");
        });
        Button btnTarih = koyuButon("Tarihe Göre", () -> {
            tabloyuGuncelle(grup.teslimTarihineGoreSirala());
            lblBilgi.setText("Görevler teslim tarihine göre sıralandı.");
        });

        Region bos = new Region();
        HBox.setHgrow(bos, Priority.ALWAYS);
        HBox filtreSatiri = new HBox(8, pTumu, pProje, pYap, pDevam, pTamam, pGec, bos, btnOncelik, btnTarih);
        filtreSatiri.setAlignment(Pos.CENTER_LEFT);

        // Üst 3 Koyu Metrik Kartı
        VBox kart1 = new VBox(8);
        kart1.getStyleClass().add("dark-card");
        HBox.setHgrow(kart1, Priority.ALWAYS);
        Label k1Bas = new Label("Proje İlerlemesi");
        k1Bas.getStyleClass().add("card-title");
        lblIlerlemeYuzde.getStyleClass().add("card-big-num");
        lblIlerlemeYuzde.setStyle("-fx-text-fill: #2DD4BF;");
        ilerlemeBar.setMaxWidth(Double.MAX_VALUE);
        lblIlerlemeAlt.getStyleClass().add("muted-text");
        kart1.getChildren().addAll(k1Bas, lblIlerlemeYuzde, ilerlemeBar, lblIlerlemeAlt);

        VBox kart2 = new VBox(8);
        kart2.getStyleClass().add("dark-card");
        HBox.setHgrow(kart2, Priority.ALWAYS);
        Label k2Bas = new Label("Toplam Görev");
        k2Bas.getStyleClass().add("card-title");
        lblToplamSayi.getStyleClass().add("card-big-num");
        lblToplamDetay.getStyleClass().add("muted-text");
        kart2.getChildren().addAll(k2Bas, lblToplamSayi, lblToplamDetay);

        VBox kart3 = new VBox(8);
        kart3.getStyleClass().add("dark-card");
        HBox.setHgrow(kart3, Priority.ALWAYS);
        Label k3Bas = new Label("Geciken Görevler");
        k3Bas.getStyleClass().add("card-title");
        lblGecikenSayi.getStyleClass().add("card-big-num");
        lblGecikenSayi.setStyle("-fx-text-fill: #F87171;");
        lblGecikenAlt.getStyleClass().add("muted-text");
        kart3.getChildren().addAll(k3Bas, lblGecikenSayi, lblGecikenAlt);

        HBox kartSatiri = new HBox(14, kart1, kart2, kart3);

        // Alt Ana Bölüm: Sol Tablo Kartı + Sağ Halka Grafik Kartı
        tabloHazirla();
        Button btnDuzenle = koyuButon("Seçili Görevi Düzenle", this::gorevDuzenleSecili);
        Button btnSil = new Button("Seçili Görevi Sil");
        btnSil.getStyleClass().add("btn-danger-dark");
        btnSil.setOnAction(e -> gorevSil());

        Region tabloBos = new Region();
        HBox.setHgrow(tabloBos, Priority.ALWAYS);
        lblBilgi.getStyleClass().add("muted-text");
        HBox tabloAlt = new HBox(8, lblBilgi, tabloBos, btnDuzenle, btnSil);
        tabloAlt.setAlignment(Pos.CENTER_LEFT);

        VBox tabloKarti = new VBox(10, tablo, tabloAlt);
        tabloKarti.getStyleClass().add("dark-card");
        VBox.setVgrow(tablo, Priority.ALWAYS);
        HBox.setHgrow(tabloKarti, Priority.ALWAYS);

        // Sağ Donut Grafik Kartı
        VBox grafikKarti = new VBox(14);
        grafikKarti.getStyleClass().add("dark-card");
        grafikKarti.setPrefWidth(255);
        grafikKarti.setMinWidth(240);
        grafikKarti.setAlignment(Pos.TOP_CENTER);

        Label lGrafikBas = new Label("Durum Dağılımı");
        lGrafikBas.getStyleClass().add("card-title");

        lblHalkaYuzde.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 24px; -fx-font-weight: bold;");
        Label lTamamAlt = new Label("tamamlandı");
        lTamamAlt.getStyleClass().add("muted-text");
        VBox halkaOrta = new VBox(0, lblHalkaYuzde, lTamamAlt);
        halkaOrta.setAlignment(Pos.CENTER);
        StackPane halkaKutu = new StackPane(halkaCanvas, halkaOrta);

        VBox lejant = new VBox(8,
                lejantSatiri("#2DD4BF", lblLegTamam),
                lejantSatiri("#38BDF8", lblLegDevam),
                lejantSatiri("#94A3B8", lblLegYapilacak),
                lejantSatiri("#F87171", lblLegGeciken)
        );
        lejant.setPadding(new Insets(6, 4, 0, 4));

        grafikKarti.getChildren().addAll(lGrafikBas, halkaKutu, lejant);

        HBox ortaBolum = new HBox(14, tabloKarti, grafikKarti);
        VBox.setVgrow(ortaBolum, Priority.ALWAYS);

        ana.getChildren().addAll(lblSayfaBaslik, filtreSatiri, kartSatiri, ortaBolum);
        return ana;
    }

    private HBox lejantSatiri(String renkHex, Label etiket) {
        Region nokta = new Region();
        nokta.setPrefSize(10, 10);
        nokta.setMinSize(10, 10);
        nokta.setMaxSize(10, 10);
        nokta.setStyle("-fx-background-color: " + renkHex + "; -fx-background-radius: 10;");
        etiket.setStyle("-fx-text-fill: #CBD5E1; -fx-font-size: 12.5px;");
        HBox satir = new HBox(10, nokta, etiket);
        satir.setAlignment(Pos.CENTER_LEFT);
        return satir;
    }

    private void halkaCiz(int tamam, int devam, int yapilacak, int geciken) {
        GraphicsContext gc = halkaCanvas.getGraphicsContext2D();
        double w = halkaCanvas.getWidth();
        double h = halkaCanvas.getHeight();
        gc.clearRect(0, 0, w, h);

        double pad = 16;
        double d = w - pad * 2;
        gc.setLineWidth(14);
        gc.setLineCap(StrokeLineCap.ROUND);

        // Arka plan halkası
        gc.setStroke(Color.web("#252936"));
        gc.strokeOval(pad, pad, d, d);

        int toplam = tamam + devam + yapilacak + geciken;
        if (toplam == 0) {
            lblHalkaYuzde.setText("%0");
            return;
        }

        double baslangic = 90;
        double[] oranlar = {
                (double) tamam / toplam,
                (double) devam / toplam,
                (double) yapilacak / toplam,
                (double) geciken / toplam
        };
        Color[] renkler = {
                Color.web("#2DD4BF"),
                Color.web("#38BDF8"),
                Color.web("#94A3B8"),
                Color.web("#F87171")
        };

        for (int i = 0; i < oranlar.length; i++) {
            if (oranlar[i] <= 0) continue;
            double aci = oranlar[i] * 360.0;
            gc.setStroke(renkler[i]);
            gc.strokeArc(pad, pad, d, d, baslangic, -aci, ArcType.OPEN);
            baslangic -= aci;
        }

        int yuzde = (int) Math.round((double) tamam * 100.0 / toplam);
        lblHalkaYuzde.setText("%" + yuzde);
    }

    private VBox yonetimSayfasiOlustur() {
        VBox ana = new VBox(16);
        ana.getStyleClass().add("main-area");

        Label lBaslik = new Label("Proje, Ekip Üyesi ve Sorumlu Yönetimi");
        lBaslik.getStyleClass().add("page-title");

        // 1) Projeler
        TextField tfP = new TextField();
        tfP.getStyleClass().add("dark-input");
        tfP.setPromptText("Yeni proje adı...");
        Button btnP = new Button("Ekle");
        btnP.getStyleClass().add("btn-amber");
        btnP.setOnAction(e -> {
            String ad = tfP.getText().trim();
            if (!ad.isEmpty()) {
                grup.projeEkle(ad);
                tfP.clear();
                listeleriYenile();
            }
        });
        VBox pKart = yonetimKarti("Projeler", tfP, btnP, lstProjeler, null);

        // 2) Ekip Üyeleri
        TextField tfU = new TextField();
        tfU.getStyleClass().add("dark-input");
        tfU.setPromptText("Yeni ekip üyesi...");
        Button btnU = new Button("Ekle");
        btnU.getStyleClass().add("btn-amber");
        btnU.setOnAction(e -> {
            String ad = tfU.getText().trim();
            if (!ad.isEmpty()) {
                grup.uyeEkle(ad);
                tfU.clear();
                listeleriYenile();
            }
        });
        Button btnUSil = new Button("Seçili Üyeyi Sil");
        btnUSil.getStyleClass().add("btn-danger-dark");
        btnUSil.setMaxWidth(Double.MAX_VALUE);
        btnUSil.setOnAction(e -> {
            GrupUyesi u = lstUyeler.getSelectionModel().getSelectedItem();
            if (u == null) return;
            if (!grup.uyeSil(u.getUyeNo())) uyari("Üye Silinemedi", "Üzerinde görev bulunan ekip üyesi silinemez.");
            else listeleriYenile();
        });
        VBox uKart = yonetimKarti("Ekip Üyeleri", tfU, btnU, lstUyeler, btnUSil);

        // 3) Sorumlular
        TextField tfS = new TextField();
        tfS.getStyleClass().add("dark-input");
        tfS.setPromptText("Yeni sorumlu...");
        Button btnS = new Button("Ekle");
        btnS.getStyleClass().add("btn-amber");
        btnS.setOnAction(e -> {
            String ad = tfS.getText().trim();
            if (!ad.isEmpty()) {
                grup.sorumluEkle(ad);
                tfS.clear();
                listeleriYenile();
            }
        });
        Button btnSSil = new Button("Seçili Sorumluyu Sil");
        btnSSil.getStyleClass().add("btn-danger-dark");
        btnSSil.setMaxWidth(Double.MAX_VALUE);
        btnSSil.setOnAction(e -> {
            GrupSorumlusu s = lstSorumlular.getSelectionModel().getSelectedItem();
            if (s == null) return;
            if (!grup.sorumluSil(s.getSorumluNo())) uyari("Sorumlu Silinemedi", "Üzerinde görev bulunan sorumlu silinemez.");
            else listeleriYenile();
        });
        VBox sKart = yonetimKarti("Sorumlular", tfS, btnS, lstSorumlular, btnSSil);

        HBox kartlar = new HBox(16, pKart, uKart, sKart);
        VBox.setVgrow(kartlar, Priority.ALWAYS);

        ana.getChildren().addAll(lBaslik, kartlar);
        return ana;
    }

    private <T> VBox yonetimKarti(String baslik, TextField tf, Button ekleBtn, ListView<T> liste, Button silBtn) {
        VBox kart = new VBox(10);
        kart.getStyleClass().add("dark-card");
        HBox.setHgrow(kart, Priority.ALWAYS);

        Label l = new Label(baslik);
        l.setStyle("-fx-text-fill: #F8FAFC; -fx-font-size: 15px; -fx-font-weight: bold;");

        HBox form = new HBox(8, tf, ekleBtn);
        HBox.setHgrow(tf, Priority.ALWAYS);
        VBox.setVgrow(liste, Priority.ALWAYS);

        kart.getChildren().addAll(l, form, liste);
        if (silBtn != null) kart.getChildren().add(silBtn);
        return kart;
    }

    @SuppressWarnings("unchecked")
    private void tabloHazirla() {
        tablo.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        Label bos = new Label("Gösterilecek görev bulunmuyor.");
        bos.getStyleClass().add("muted-text");
        tablo.setPlaceholder(bos);

        TableColumn<Gorev, Integer> cNo = new TableColumn<>("No");
        cNo.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getGorevNo()));
        cNo.setMaxWidth(50);

        TableColumn<Gorev, String> cProje = new TableColumn<>("Proje");
        cProje.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getProje() != null ? d.getValue().getProje().getProjeAdi() : "-"));

        TableColumn<Gorev, String> cAd = new TableColumn<>("Görev Adı");
        cAd.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getGorevAdi()));

        TableColumn<Gorev, String> cUye = new TableColumn<>("Ekip Üyesi");
        cUye.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getEkipUyesi() != null ? d.getValue().getEkipUyesi().getUyeAdi() : "-"));

        TableColumn<Gorev, String> cSorumlu = new TableColumn<>("Sorumlu");
        cSorumlu.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getSorumlu() != null ? d.getValue().getSorumlu().getSorumluAdi() : "-"));

        TableColumn<Gorev, String> cOncelik = new TableColumn<>("Öncelik");
        cOncelik.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getOncelikMetni()));
        cOncelik.setCellFactory(col -> new TableCell<Gorev, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else if (item.startsWith("1")) {
                    setText("● Yüksek");
                    setStyle("-fx-text-fill: #F87171; -fx-font-weight: bold;");
                } else if (item.startsWith("2")) {
                    setText("● Orta");
                    setStyle("-fx-text-fill: #2DD4BF; -fx-font-weight: bold;");
                } else {
                    setText("● Düşük");
                    setStyle("-fx-text-fill: #94A3B8;");
                }
            }
        });

        TableColumn<Gorev, String> cTarih = new TableColumn<>("Teslim");
        cTarih.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getTeslimTarihi())));

        TableColumn<Gorev, String> cDurum = new TableColumn<>("Durum");
        cDurum.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getGosterimDurumu()));
        cDurum.setCellFactory(col -> new TableCell<Gorev, String>() {
            @Override
            protected void updateItem(String durum, boolean empty) {
                super.updateItem(durum, empty);
                if (empty || durum == null) {
                    setGraphic(null);
                } else {
                    Label rozet = new Label(durum);
                    rozet.getStyleClass().add("badge");
                    if ("Tamamlandı".equals(durum)) rozet.getStyleClass().add("badge-done");
                    else if ("Devam Ediyor".equals(durum)) rozet.getStyleClass().add("badge-progress");
                    else if ("Gecikti".equals(durum)) rozet.getStyleClass().add("badge-late");
                    else rozet.getStyleClass().add("badge-todo");
                    setGraphic(rozet);
                }
            }
        });

        tablo.getColumns().addAll(cNo, cProje, cAd, cUye, cSorumlu, cOncelik, cTarih, cDurum);

        tablo.setRowFactory(tv -> {
            TableRow<Gorev> row = new TableRow<>();
            ContextMenu menu = new ContextMenu();
            MenuItem m1 = new MenuItem("Yapılacak Yap");
            m1.setOnAction(e -> hizliDurum(row.getItem(), GorevDurumu.YAPILACAK));
            MenuItem m2 = new MenuItem("Devam Ediyor Yap");
            m2.setOnAction(e -> hizliDurum(row.getItem(), GorevDurumu.DEVAM_EDIYOR));
            MenuItem m3 = new MenuItem("Tamamlandı Yap");
            m3.setOnAction(e -> hizliDurum(row.getItem(), GorevDurumu.TAMAMLANDI));
            MenuItem m4 = new MenuItem("Düzenle...");
            m4.setOnAction(e -> gorevDuzenleAc(row.getItem()));
            menu.getItems().addAll(m1, m2, m3, new SeparatorMenuItem(), m4);

            row.emptyProperty().addListener((o, w, empty) -> row.setContextMenu(empty ? null : menu));
            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty()) gorevDuzenleAc(row.getItem());
            });
            return row;
        });
    }

    private void hizliDurum(Gorev g, GorevDurumu d) {
        if (g == null) return;
        grup.gorevBilgileriniGuncelle(g.getGorevNo(), g.getAciklama(), g.getEkipUyesi(), g.getSorumlu(), g.getOncelik(), g.getTeslimTarihi(), d);
        tabloyuGuncelle(grup.getTumGorevler());
        lblBilgi.setText("Görev #" + g.getGorevNo() + " durumu '" + d + "' yapıldı.");
    }

    private void sayfaGoster(boolean yonetim) {
        gorevSayfasi.setVisible(!yonetim);
        yonetimSayfasi.setVisible(yonetim);
    }

    private void aktifNavSec(Button b) {
        if (aktifNav != null) aktifNav.getStyleClass().remove("nav-btn-active");
        aktifNav = b;
        if (aktifNav != null && !aktifNav.getStyleClass().contains("nav-btn-active")) {
            aktifNav.getStyleClass().add("nav-btn-active");
        }
    }

    private void aktifPillSec(Button b) {
        if (aktifPill != null) aktifPill.getStyleClass().remove("pill-tab-active");
        aktifPill = b;
        if (aktifPill != null && !aktifPill.getStyleClass().contains("pill-tab-active")) {
            aktifPill.getStyleClass().add("pill-tab-active");
        }
    }

    private Button navButon(String metin, Runnable r) {
        Button b = new Button(metin);
        b.getStyleClass().add("nav-btn");
        b.setMaxWidth(Double.MAX_VALUE);
        b.setOnAction(e -> r.run());
        return b;
    }

    private Button pillButon(String metin, Runnable r) {
        Button b = new Button(metin);
        b.getStyleClass().add("pill-tab");
        b.setOnAction(e -> {
            aktifPillSec(b);
            r.run();
        });
        return b;
    }

    private Button koyuButon(String metin, Runnable r) {
        Button b = new Button(metin);
        b.getStyleClass().add("btn-dark");
        b.setOnAction(e -> r.run());
        return b;
    }

    private void dialogStille(Dialog<?> d) {
        if (cssYolu != null) d.getDialogPane().getStylesheets().add(cssYolu);
    }

    private void listeleriYenile() {
        Proje sp = cmbProje.getValue();
        cmbProje.setItems(FXCollections.observableArrayList(grup.getProjeler()));
        if (sp != null) cmbProje.setValue(sp);
        else if (!cmbProje.getItems().isEmpty()) cmbProje.getSelectionModel().selectFirst();

        GrupUyesi su = cmbUyeFiltre.getValue();
        cmbUyeFiltre.setItems(FXCollections.observableArrayList(grup.getUyeler()));
        if (su != null) cmbUyeFiltre.setValue(su);
        else if (!cmbUyeFiltre.getItems().isEmpty()) cmbUyeFiltre.getSelectionModel().selectFirst();

        GrupSorumlusu ss = cmbSorumluFiltre.getValue();
        cmbSorumluFiltre.setItems(FXCollections.observableArrayList(grup.getSorumlular()));
        if (ss != null) cmbSorumluFiltre.setValue(ss);
        else if (!cmbSorumluFiltre.getItems().isEmpty()) cmbSorumluFiltre.getSelectionModel().selectFirst();

        lstProjeler.setItems(FXCollections.observableArrayList(grup.getProjeler()));
        lstUyeler.setItems(FXCollections.observableArrayList(grup.getUyeler()));
        lstSorumlular.setItems(FXCollections.observableArrayList(grup.getSorumlular()));
        ozetleriGuncelle();
    }

    private void tabloyuGuncelle(Gorev[] liste) {
        tablo.setItems(FXCollections.observableArrayList(liste));
        tablo.refresh();
        listeleriYenile();
    }

    private void ozetleriGuncelle() {
        Proje secili = cmbProje.getValue();
        Gorev[] kaynak = (secili != null) ? grup.projeyeGoreGorevler(secili.getProjeNo()) : grup.getTumGorevler();
        if (secili != null) grup.projeOzetiniGuncelle(secili);

        int yap = 0, dev = 0, tam = 0, gec = 0;
        for (Gorev g : kaynak) {
            if (g.getGorevDurumu() == GorevDurumu.TAMAMLANDI) tam++;
            else if (g.gecikmisMi()) gec++;
            else if (g.getGorevDurumu() == GorevDurumu.DEVAM_EDIYOR) dev++;
            else yap++;
        }

        int top = kaynak.length;
        double oran = (top == 0) ? 0.0 : ((double) tam / top);
        int yuzde = (int) Math.round(oran * 100);

        lblIlerlemeYuzde.setText("%" + yuzde);
        ilerlemeBar.setProgress(oran);
        lblIlerlemeAlt.setText(tam + " / " + top + " tamamlandı");

        lblToplamSayi.setText(String.valueOf(top));
        lblToplamDetay.setText("Yapılacak: " + yap + "  •  Devam: " + dev);

        lblGecikenSayi.setText(String.valueOf(gec));
        lblGecikenAlt.setText(gec > 0 ? "Teslim tarihi geçen görev var" : "Geciken görev yok");

        lblLegTamam.setText("Tamamlandı: " + tam);
        lblLegDevam.setText("Devam Ediyor: " + dev);
        lblLegYapilacak.setText("Yapılacak: " + yap);
        lblLegGeciken.setText("Gecikti: " + gec);
        halkaCiz(tam, dev, yap, gec);

        if (btnGeriAl != null) btnGeriAl.setText("Geri Al (" + grup.undoSayisi() + ")");
        int tumGec = grup.gecikenGorevler().length;
        if (btnNavGeciken != null) btnNavGeciken.setText(tumGec > 0 ? "Gecikenler (" + tumGec + ")" : "Gecikenler");
    }

    private void yeniGorevAc() {
        if (grup.getProjeler().length == 0 || grup.getUyeler().length == 0 || grup.getSorumlular().length == 0) {
            uyari("Eksik Bilgi", "Görev oluşturmak için sol menüdeki 'Proje & Kişiler' bölümünden en az 1 Proje, 1 Ekip Üyesi ve 1 Sorumlu ekleyin.");
            return;
        }

        Dialog<ButtonType> dlg = new Dialog<>();
        dlg.setTitle("Yeni Görev");
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialogStille(dlg);

        ComboBox<Proje> cbP = new ComboBox<>(FXCollections.observableArrayList(grup.getProjeler()));
        cbP.getStyleClass().add("dark-combo");
        cbP.setValue(cmbProje.getValue());
        TextField tfAd = new TextField(); tfAd.getStyleClass().add("dark-input");
        TextField tfAcik = new TextField(); tfAcik.getStyleClass().add("dark-input");
        ComboBox<GrupUyesi> cbU = new ComboBox<>(FXCollections.observableArrayList(grup.getUyeler()));
        cbU.getStyleClass().add("dark-combo"); cbU.setValue(cmbUyeFiltre.getValue());
        ComboBox<GrupSorumlusu> cbS = new ComboBox<>(FXCollections.observableArrayList(grup.getSorumlular()));
        cbS.getStyleClass().add("dark-combo"); cbS.setValue(cmbSorumluFiltre.getValue());
        ComboBox<String> cbO = new ComboBox<>(FXCollections.observableArrayList("1 - Yüksek", "2 - Orta", "3 - Düşük"));
        cbO.getStyleClass().add("dark-combo"); cbO.getSelectionModel().selectFirst();
        DatePicker dpT = new DatePicker(LocalDate.now().plusDays(7));

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(10); grid.setPadding(new Insets(16));
        grid.addRow(0, new Label("Proje:"), cbP);
        grid.addRow(1, new Label("Görev Adı:"), tfAd);
        grid.addRow(2, new Label("Açıklama:"), tfAcik);
        grid.addRow(3, new Label("Ekip Üyesi:"), cbU);
        grid.addRow(4, new Label("Sorumlu:"), cbS);
        grid.addRow(5, new Label("Öncelik:"), cbO);
        grid.addRow(6, new Label("Teslim Tarihi:"), dpT);
        dlg.getDialogPane().setContent(grid);

        if (dlg.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            String ad = tfAd.getText().trim();
            if (ad.isEmpty() || dpT.getValue() == null) {
                uyari("Uyarı", "Görev adı ve teslim tarihi boş bırakılamaz.");
                return;
            }
            grup.gorevEkle(cbP.getValue(), ad, tfAcik.getText().trim(), dpT.getValue(),
                    GorevDurumu.YAPILACAK, cbO.getSelectionModel().getSelectedIndex() + 1,
                    cbU.getValue(), cbS.getValue());
            sayfaGoster(false);
            tabloyuGuncelle(grup.getTumGorevler());
            lblBilgi.setText("Görev eklendi: " + ad);
        }
    }

    private void gorevDuzenleSecili() {
        Gorev g = tablo.getSelectionModel().getSelectedItem();
        if (g == null) { uyari("Uyarı", "Düzenlemek için tablodan bir görev seçin."); return; }
        gorevDuzenleAc(g);
    }

    private void gorevDuzenleAc(Gorev g) {
        if (g == null) return;
        Dialog<ButtonType> dlg = new Dialog<>();
        dlg.setTitle("Görev #" + g.getGorevNo() + " Düzenle");
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialogStille(dlg);

        TextField tfAcik = new TextField(g.getAciklama()); tfAcik.getStyleClass().add("dark-input");
        ComboBox<GrupUyesi> cbU = new ComboBox<>(FXCollections.observableArrayList(grup.getUyeler()));
        cbU.getStyleClass().add("dark-combo"); cbU.setValue(g.getEkipUyesi());
        ComboBox<GrupSorumlusu> cbS = new ComboBox<>(FXCollections.observableArrayList(grup.getSorumlular()));
        cbS.getStyleClass().add("dark-combo"); cbS.setValue(g.getSorumlu());
        ComboBox<String> cbO = new ComboBox<>(FXCollections.observableArrayList("1 - Yüksek", "2 - Orta", "3 - Düşük"));
        cbO.getStyleClass().add("dark-combo"); cbO.getSelectionModel().select(g.getOncelik() - 1);
        DatePicker dpT = new DatePicker(g.getTeslimTarihi());
        ComboBox<GorevDurumu> cbD = new ComboBox<>(FXCollections.observableArrayList(GorevDurumu.values()));
        cbD.getStyleClass().add("dark-combo"); cbD.setValue(g.getGorevDurumu());

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(10); grid.setPadding(new Insets(16));
        grid.addRow(0, new Label("Açıklama:"), tfAcik);
        grid.addRow(1, new Label("Ekip Üyesi:"), cbU);
        grid.addRow(2, new Label("Sorumlu:"), cbS);
        grid.addRow(3, new Label("Öncelik:"), cbO);
        grid.addRow(4, new Label("Teslim Tarihi:"), dpT);
        grid.addRow(5, new Label("Durum:"), cbD);
        dlg.getDialogPane().setContent(grid);

        if (dlg.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK && dpT.getValue() != null) {
            grup.gorevBilgileriniGuncelle(g.getGorevNo(), tfAcik.getText().trim(), cbU.getValue(), cbS.getValue(),
                    cbO.getSelectionModel().getSelectedIndex() + 1, dpT.getValue(), cbD.getValue());
            tabloyuGuncelle(grup.getTumGorevler());
            lblBilgi.setText("Görev #" + g.getGorevNo() + " güncellendi.");
        }
    }

    private void gorevSil() {
        Gorev g = tablo.getSelectionModel().getSelectedItem();
        if (g == null) { uyari("Uyarı", "Silmek için tablodan bir görev seçin."); return; }
        grup.gorevSil(g.getGorevNo());
        tabloyuGuncelle(grup.getTumGorevler());
        lblBilgi.setText("Görev #" + g.getGorevNo() + " ve eski işlem kayıtları silindi.");
    }

    private void geriAl() {
        String sonuc = grup.geriAl();
        if (sonuc == null) { uyari("Bilgi", "Geri alınacak durum değişikliği bulunmuyor."); return; }
        tabloyuGuncelle(grup.getTumGorevler());
        lblBilgi.setText(sonuc);
    }

    private void noIleAra() {
        String s = txtAraNo.getText().trim();
        if (s.isEmpty()) return;
        try {
            Gorev g = grup.gorevAra(Integer.parseInt(s));
            if (g != null) {
                sayfaGoster(false);
                lblSayfaBaslik.setText("Arama Sonucu: #" + g.getGorevNo());
                tabloyuGuncelle(new Gorev[]{g});
            } else uyari("Bulunamadı", "#" + s + " numaralı görev bulunamadı.");
        } catch (NumberFormatException ex) {
            uyari("Uyarı", "Lütfen geçerli bir sayı girin.");
        }
    }

    private void projeyeGore() {
        Proje p = cmbProje.getValue();
        if (p == null) return;
        lblSayfaBaslik.setText("Proje: " + p.getProjeAdi());
        tabloyuGuncelle(grup.projeyeGoreGorevler(p.getProjeNo()));
    }

    private void uyeyeGore() {
        GrupUyesi u = cmbUyeFiltre.getValue();
        if (u == null) return;
        lblSayfaBaslik.setText("Ekip Üyesi: " + u.getUyeAdi());
        tabloyuGuncelle(grup.uyeyeGoreGorevler(u.getUyeNo()));
    }

    private void sorumluyaGore() {
        GrupSorumlusu s = cmbSorumluFiltre.getValue();
        if (s == null) return;
        lblSayfaBaslik.setText("Sorumlu: " + s.getSorumluAdi());
        tabloyuGuncelle(grup.sorumluyaGoreGorevler(s.getSorumluNo()));
    }

    private void durumaGore(GorevDurumu d) {
        lblSayfaBaslik.setText("Durum: " + d);
        tabloyuGuncelle(grup.durumaGoreGorevler(d));
    }

    private void uyari(String baslik, String mesaj) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(baslik);
        a.setHeaderText(null);
        a.setContentText(mesaj);
        dialogStille(a);
        a.showAndWait();
    }
}

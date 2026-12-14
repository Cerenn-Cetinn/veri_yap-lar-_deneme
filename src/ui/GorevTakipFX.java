package ui;

import javafx.application.Application;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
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
import java.util.Optional;

public class GorevTakipFX extends Application {

    private final Grup grup = new Grup();
    private Gorev[] aktifListe = new Gorev[0];
    private boolean panoAktif = false;
    private String cssYolu = null;

    private final ComboBox<Proje> cmbProje = new ComboBox<>();
    private final ComboBox<GrupUyesi> cmbUye = new ComboBox<>();
    private final ComboBox<GrupSorumlusu> cmbSorumlu = new ComboBox<>();
    private final ComboBox<GorevDurumu> cmbDurum = new ComboBox<>();
    private final TextField txtAramaNo = new TextField();

    private final Label lblSayfaBaslik = new Label("Tüm Görevler");
    private final Label lblAktifProje = new Label("Genel Özet");
    private final Label lblYuzde = new Label("%0");
    private final ProgressBar ilerleme = new ProgressBar(0);

    private final Label lblToplam = new Label("0");
    private final Label lblDevam = new Label("0");
    private final Label lblTamam = new Label("0");
    private final Label lblGeciken = new Label("0");
    private final Label lblBilgi = new Label("Hazır.");

    private final TableView<Gorev> tablo = new TableView<>();
    private final HBox panoKutusu = new HBox(14);
    private final StackPane gorunumAlani = new StackPane();

    private Button btnTablo;
    private Button btnPano;
    private Button btnUndo;
    private Button btnNavTumu;
    private Button btnNavProje;
    private Button btnNavUye;
    private Button btnNavSorumlu;
    private Button btnNavGeciken;
    private Button aktifNavButon;

    @Override
    public void start(Stage stage) {
        VeriDeposu depo = new VeriDeposu("vy006_veriler.txt");
        grup.veriDeposuBagla(depo);

        cmbDurum.setItems(FXCollections.observableArrayList(GorevDurumu.values()));
        cmbDurum.getSelectionModel().selectFirst();

        URL cssUrl = getClass().getResource("/ui/style.css");
        if (cssUrl != null) {
            cssYolu = cssUrl.toExternalForm();
        } else {
            File cssDosya = new File("src/ui/style.css");
            if (cssDosya.exists()) {
                cssYolu = cssDosya.toURI().toString();
            }
        }

        BorderPane kok = new BorderPane();
        kok.setLeft(solMenuOlustur());
        kok.setCenter(anaAlanOlustur());

        Scene sahne = new Scene(kok, 1280, 760);
        if (cssYolu != null) {
            sahne.getStylesheets().add(cssYolu);
        }

        stage.setTitle("Öğrenci Proje ve Görev Takip Sistemi");
        stage.setMinWidth(1040);
        stage.setMinHeight(640);
        stage.setScene(sahne);
        stage.setOnCloseRequest(e -> grup.verileriKaydet());
        stage.show();

        comboYenile();
        aktifNavSec(btnNavTumu);
        listeyiGoster(grup.getTumGorevler(), "Tüm Görevler");
        lblBilgi.setText("Yüklenen görev: " + grup.gorevSayisi() + "  •  Hızlı durum değiştirmek için satıra sağ tıklayın, düzenlemek için çift tıklayın.");
    }

    private VBox solMenuOlustur() {
        VBox sol = new VBox(6);
        sol.getStyleClass().add("sidebar");
        sol.setPrefWidth(268);

        // Vektör onay ikonlu logo rozeti
        SVGPath tik = new SVGPath();
        tik.setContent("M4 11 L9 16 L18 6");
        tik.setStroke(Color.WHITE);
        tik.setStrokeWidth(2.4);
        tik.setFill(Color.TRANSPARENT);
        StackPane logoRozet = new StackPane(tik);
        logoRozet.getStyleClass().add("logo-badge");

        Label lBaslik = new Label("Proje & Görev");
        lBaslik.getStyleClass().add("app-title");
        Label lAlt = new Label("Takip Sistemi");
        lAlt.getStyleClass().add("app-subtitle");
        HBox baslikSatiri = new HBox(10, logoRozet, new VBox(1, lBaslik, lAlt));
        baslikSatiri.setAlignment(Pos.CENTER_LEFT);
        VBox.setMargin(baslikSatiri, new Insets(0, 0, 14, 0));

        btnNavTumu = navButon("Tüm Görevler", () -> {
            aktifNavSec(btnNavTumu);
            listeyiGoster(grup.getTumGorevler(), "Tüm Görevler");
        });
        btnNavProje = navButon("Seçili Proje", () -> {
            aktifNavSec(btnNavProje);
            projeyeGore();
        });
        btnNavUye = navButon("Seçili Ekip Üyesi", () -> {
            aktifNavSec(btnNavUye);
            uyeyeGore();
        });
        btnNavSorumlu = navButon("Seçili Sorumlu", () -> {
            aktifNavSec(btnNavSorumlu);
            sorumluyaGore();
        });
        btnNavGeciken = navButon("Geciken Görevler", () -> {
            aktifNavSec(btnNavGeciken);
            listeyiGoster(grup.gecikenGorevler(), "Geciken Görevler");
        });

        sol.getChildren().add(baslikSatiri);
        sol.getChildren().add(bolumEtiketi("GÖRÜNÜMLER"));
        sol.getChildren().addAll(btnNavTumu, btnNavProje, btnNavUye, btnNavSorumlu, btnNavGeciken);

        // Proje
        sol.getChildren().add(bolumEtiketi("PROJE"));
        cmbProje.getStyleClass().add("dark-combo");
        cmbProje.setMaxWidth(Double.MAX_VALUE);
        cmbProje.setOnAction(e -> ozetGuncelle());
        Button btnProjeEkle = koyuButon("+ Yeni Proje", this::projeEkle);
        btnProjeEkle.setMaxWidth(Double.MAX_VALUE);
        sol.getChildren().addAll(cmbProje, btnProjeEkle);

        // Ekip Üyesi
        sol.getChildren().add(bolumEtiketi("EKİP ÜYESİ"));
        cmbUye.getStyleClass().add("dark-combo");
        cmbUye.setMaxWidth(Double.MAX_VALUE);
        HBox uyeButonlar = new HBox(6,
                genisKoyuButon("+ Ekle", this::uyeEkle),
                genisKoyuButon("Sil", this::uyeSil));
        sol.getChildren().addAll(cmbUye, uyeButonlar);

        // Sorumlu
        sol.getChildren().add(bolumEtiketi("SORUMLU"));
        cmbSorumlu.getStyleClass().add("dark-combo");
        cmbSorumlu.setMaxWidth(Double.MAX_VALUE);
        HBox sorumluButonlar = new HBox(6,
                genisKoyuButon("+ Ekle", this::sorumluEkle),
                genisKoyuButon("Sil", this::sorumluSil));
        sol.getChildren().addAll(cmbSorumlu, sorumluButonlar);

        // Duruma göre filtre
        sol.getChildren().add(bolumEtiketi("DURUMA GÖRE FİLTRE"));
        cmbDurum.getStyleClass().add("dark-combo");
        cmbDurum.setMaxWidth(Double.MAX_VALUE);
        Button btnDurum = koyuButon("Filtrele", this::durumaGore);
        btnDurum.setMaxWidth(Double.MAX_VALUE);
        sol.getChildren().addAll(cmbDurum, btnDurum);

        return sol;
    }

    private void aktifNavSec(Button secilen) {
        if (aktifNavButon != null) {
            aktifNavButon.getStyleClass().remove("nav-btn-active");
        }
        aktifNavButon = secilen;
        if (aktifNavButon != null && !aktifNavButon.getStyleClass().contains("nav-btn-active")) {
            aktifNavButon.getStyleClass().add("nav-btn-active");
        }
    }

    private VBox anaAlanOlustur() {
        VBox ana = new VBox(14);
        ana.getStyleClass().add("main-area");

        lblSayfaBaslik.getStyleClass().add("page-title");
        lblAktifProje.getStyleClass().add("muted-text");
        lblYuzde.setStyle("-fx-font-weight: bold; -fx-text-fill: #2563EB; -fx-font-size: 12px;");
        ilerleme.setPrefWidth(135);

        HBox ilerlemeSatir = new HBox(10, lblAktifProje, ilerleme, lblYuzde);
        ilerlemeSatir.setAlignment(Pos.CENTER_LEFT);
        VBox solBaslik = new VBox(3, lblSayfaBaslik, ilerlemeSatir);

        btnTablo = new Button("Tablo");
        btnTablo.getStyleClass().add("btn-primary");
        btnTablo.setOnAction(e -> gorunumDegistir(false));

        btnPano = new Button("Pano");
        btnPano.getStyleClass().add("btn-secondary");
        btnPano.setOnAction(e -> gorunumDegistir(true));

        Button btnYeni = new Button("+ Yeni Görev");
        btnYeni.getStyleClass().add("btn-primary");
        btnYeni.setOnAction(e -> yeniGorevDialog());

        Region bosluk = new Region();
        HBox.setHgrow(bosluk, Priority.ALWAYS);
        HBox ustBaslik = new HBox(8, solBaslik, bosluk, btnTablo, btnPano, btnYeni);
        ustBaslik.setAlignment(Pos.CENTER_LEFT);

        // 4 KPI Kartı
        HBox kpiSatir = new HBox(14,
                kpiKart("Toplam Görev", lblToplam, "#0F172A"),
                kpiKart("Devam Ediyor", lblDevam, "#2563EB"),
                kpiKart("Tamamlandı", lblTamam, "#059669"),
                kpiKart("Geciken", lblGeciken, "#DC2626")
        );

        // Araç çubuğu
        txtAramaNo.setPromptText("Görev No...");
        txtAramaNo.getStyleClass().add("modern-input");
        txtAramaNo.setPrefWidth(115);
        txtAramaNo.setOnAction(e -> noIleAra());

        Button btnAra = ikincilButon("Ara", this::noIleAra);
        Button btnOncelik = ikincilButon("Önceliğe Göre", () -> {
            listeyiGoster(grup.onceligeGoreSirala(), "Önceliğe Göre Sıralı");
            lblBilgi.setText("Görevler önceliğe göre sıralandı.");
        });
        Button btnTarih = ikincilButon("Tarihe Göre", () -> {
            listeyiGoster(grup.teslimTarihineGoreSirala(), "Teslim Tarihine Göre Sıralı");
            lblBilgi.setText("Görevler teslim tarihine göre sıralandı.");
        });

        Button btnDuzenle = ikincilButon("Düzenle", this::gorevDuzenleSecili);
        btnUndo = ikincilButon("Geri Al (0)", this::geriAl);
        Button btnSil = new Button("Sil");
        btnSil.getStyleClass().add("btn-danger");
        btnSil.setOnAction(e -> gorevSil());

        Region aracBosluk = new Region();
        HBox.setHgrow(aracBosluk, Priority.ALWAYS);
        HBox aracBar = new HBox(8, txtAramaNo, btnAra, btnOncelik, btnTarih, aracBosluk, btnDuzenle, btnUndo, btnSil);
        aracBar.getStyleClass().add("card");
        aracBar.setPadding(new Insets(10, 14, 10, 14));
        aracBar.setAlignment(Pos.CENTER_LEFT);

        // Tablo
        tabloHazirla();
        StackPane tabloKarti = new StackPane(tablo);
        tabloKarti.getStyleClass().add("card");
        tabloKarti.setPadding(new Insets(8));

        // Pano
        ScrollPane panoScroll = new ScrollPane(panoKutusu);
        panoScroll.setFitToWidth(true);
        panoScroll.setFitToHeight(true);
        panoScroll.setStyle("-fx-background-color: transparent; -fx-background: #F8FAFC;");
        panoScroll.setVisible(false);

        gorunumAlani.getChildren().addAll(tabloKarti, panoScroll);
        VBox.setVgrow(gorunumAlani, Priority.ALWAYS);

        lblBilgi.getStyleClass().add("muted-text");

        ana.getChildren().addAll(ustBaslik, kpiSatir, aracBar, gorunumAlani, lblBilgi);
        return ana;
    }

    @SuppressWarnings("unchecked")
    private void tabloHazirla() {
        tablo.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tablo.setPlaceholder(new Label("Gösterilecek görev bulunmuyor."));

        TableColumn<Gorev, Integer> cNo = new TableColumn<>("No");
        cNo.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getGorevNo()));
        cNo.setMaxWidth(55);

        TableColumn<Gorev, String> cProje = new TableColumn<>("Proje");
        cProje.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getProje() != null ? d.getValue().getProje().getProjeAdi() : "-"));

        TableColumn<Gorev, String> cAd = new TableColumn<>("Görev Adı");
        cAd.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getGorevAdi()));

        TableColumn<Gorev, String> cAciklama = new TableColumn<>("Açıklama");
        cAciklama.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAciklama()));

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
                    setStyle("-fx-text-fill: #DC2626; -fx-font-weight: bold;");
                } else if (item.startsWith("2")) {
                    setText("● Orta");
                    setStyle("-fx-text-fill: #D97706; -fx-font-weight: bold;");
                } else {
                    setText("● Düşük");
                    setStyle("-fx-text-fill: #64748B;");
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
                    setGraphic(durumRozeti(durum));
                }
            }
        });

        tablo.getColumns().addAll(cNo, cProje, cAd, cAciklama, cUye, cSorumlu, cOncelik, cTarih, cDurum);

        // Çift tıklama ile düzenleme + sağ tık ile hızlı durum değiştirme menüsü
        tablo.setRowFactory(tv -> {
            TableRow<Gorev> row = new TableRow<>();

            ContextMenu menu = new ContextMenu();
            MenuItem miYapilacak = new MenuItem("Durumu 'Yapılacak' Yap");
            miYapilacak.setOnAction(e -> hizliDurumDegistir(row.getItem(), GorevDurumu.YAPILACAK));
            MenuItem miDevam = new MenuItem("Durumu 'Devam Ediyor' Yap");
            miDevam.setOnAction(e -> hizliDurumDegistir(row.getItem(), GorevDurumu.DEVAM_EDIYOR));
            MenuItem miTamam = new MenuItem("Durumu 'Tamamlandı' Yap");
            miTamam.setOnAction(e -> hizliDurumDegistir(row.getItem(), GorevDurumu.TAMAMLANDI));
            MenuItem miDuzenle = new MenuItem("Düzenle...");
            miDuzenle.setOnAction(e -> gorevDuzenleDialog(row.getItem()));
            MenuItem miSil = new MenuItem("Görevi Sil");
            miSil.setOnAction(e -> {
                if (row.getItem() != null) {
                    grup.gorevSil(row.getItem().getGorevNo());
                    listeyiGoster(grup.getTumGorevler(), lblSayfaBaslik.getText());
                    lblBilgi.setText("Görev #" + row.getItem().getGorevNo() + " silindi.");
                }
            });
            menu.getItems().addAll(miYapilacak, miDevam, miTamam, new SeparatorMenuItem(), miDuzenle, miSil);

            row.emptyProperty().addListener((obs, wasEmpty, isNowEmpty) ->
                    row.setContextMenu(isNowEmpty ? null : menu));

            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty()) {
                    gorevDuzenleDialog(row.getItem());
                }
            });
            return row;
        });
    }

    private void hizliDurumDegistir(Gorev g, GorevDurumu yeniDurum) {
        if (g == null) return;
        grup.gorevBilgileriniGuncelle(
                g.getGorevNo(), g.getAciklama(), g.getEkipUyesi(), g.getSorumlu(),
                g.getOncelik(), g.getTeslimTarihi(), yeniDurum
        );
        listeyiGoster(grup.getTumGorevler(), lblSayfaBaslik.getText());
        lblBilgi.setText("Görev #" + g.getGorevNo() + " durumu '" + yeniDurum + "' yapıldı.");
    }

    private Label durumRozeti(String durum) {
        Label lbl = new Label(durum);
        lbl.getStyleClass().add("badge");
        if ("Tamamlandı".equals(durum)) lbl.getStyleClass().add("badge-done");
        else if ("Devam Ediyor".equals(durum)) lbl.getStyleClass().add("badge-progress");
        else if ("Gecikti".equals(durum)) lbl.getStyleClass().add("badge-late");
        else lbl.getStyleClass().add("badge-todo");
        return lbl;
    }

    private void gorunumDegistir(boolean pano) {
        panoAktif = pano;
        gorunumAlani.getChildren().get(0).setVisible(!pano);
        gorunumAlani.getChildren().get(1).setVisible(pano);

        btnTablo.getStyleClass().setAll(pano ? "btn-secondary" : "btn-primary");
        btnPano.getStyleClass().setAll(pano ? "btn-primary" : "btn-secondary");

        if (pano) panoYenile();
    }

    private void panoYenile() {
        panoKutusu.getChildren().clear();
        panoKutusu.getChildren().addAll(
                panoSutunu("Yapılacak", "#475569"),
                panoSutunu("Devam Ediyor", "#2563EB"),
                panoSutunu("Tamamlandı", "#059669"),
                panoSutunu("Gecikti", "#DC2626")
        );
    }

    private VBox panoSutunu(String durumAdi, String renkHex) {
        VBox sutun = new VBox(8);
        sutun.getStyleClass().add("board-col");
        HBox.setHgrow(sutun, Priority.ALWAYS);
        sutun.setPrefWidth(220);

        int adet = 0;
        for (Gorev g : aktifListe) {
            if (durumAdi.equals(g.getGosterimDurumu())) adet++;
        }

        Label baslik = new Label(durumAdi);
        baslik.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: " + renkHex + ";");
        Label sayac = new Label(String.valueOf(adet));
        sayac.getStyleClass().add("badge");
        sayac.setStyle("-fx-background-color: white; -fx-text-fill: " + renkHex + ";");
        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);
        HBox ustBaslik = new HBox(6, baslik, sp, sayac);
        ustBaslik.setAlignment(Pos.CENTER_LEFT);
        sutun.getChildren().add(ustBaslik);

        for (Gorev g : aktifListe) {
            if (durumAdi.equals(g.getGosterimDurumu())) {
                VBox kart = new VBox(6);
                kart.getStyleClass().add("board-card");

                String projeAd = g.getProje() != null ? g.getProje().getProjeAdi() : "-";
                Label ust = new Label("#" + g.getGorevNo() + " • " + projeAd);
                ust.getStyleClass().add("muted-text");

                Label oncRozet = new Label(g.getOncelik() == 1 ? "Yüksek" : (g.getOncelik() == 2 ? "Orta" : "Düşük"));
                oncRozet.getStyleClass().addAll("badge",
                        g.getOncelik() == 1 ? "badge-late" : (g.getOncelik() == 2 ? "badge-warn" : "badge-todo"));

                Region bos = new Region();
                HBox.setHgrow(bos, Priority.ALWAYS);
                HBox kartUst = new HBox(6, ust, bos, oncRozet);
                kartUst.setAlignment(Pos.CENTER_LEFT);

                Label ad = new Label(g.getGorevAdi());
                ad.setStyle("-fx-font-weight: bold; -fx-text-fill: #0F172A;");
                ad.setWrapText(true);

                String uye = g.getEkipUyesi() != null ? g.getEkipUyesi().getUyeAdi() : "-";
                String sorumlu = g.getSorumlu() != null ? g.getSorumlu().getSorumluAdi() : "-";
                Label alt = new Label("Üye: " + uye + " | Sorumlu: " + sorumlu + "\nTeslim: " + g.getTeslimTarihi());
                alt.getStyleClass().add("muted-text");

                kart.getChildren().addAll(kartUst, ad, alt);
                kart.setOnMouseClicked(e -> gorevDuzenleDialog(g));
                sutun.getChildren().add(kart);
            }
        }
        return sutun;
    }

    private VBox kpiKart(String baslik, Label deger, String renkHex) {
        VBox kart = new VBox(4);
        kart.getStyleClass().add("kpi-card");
        HBox.setHgrow(kart, Priority.ALWAYS);
        Label lBaslik = new Label(baslik);
        lBaslik.getStyleClass().add("kpi-title");
        deger.getStyleClass().add("kpi-value");
        deger.setStyle("-fx-text-fill: " + renkHex + ";");
        kart.getChildren().addAll(lBaslik, deger);
        return kart;
    }

    private Label bolumEtiketi(String metin) {
        Label l = new Label(metin);
        l.getStyleClass().add("section-label");
        return l;
    }

    private Button navButon(String metin, Runnable aksiyon) {
        Button b = new Button(metin);
        b.getStyleClass().add("nav-btn");
        b.setMaxWidth(Double.MAX_VALUE);
        b.setOnAction(e -> aksiyon.run());
        return b;
    }

    private Button koyuButon(String metin, Runnable aksiyon) {
        Button b = new Button(metin);
        b.getStyleClass().add("dark-btn");
        b.setOnAction(e -> aksiyon.run());
        return b;
    }

    private Button genisKoyuButon(String metin, Runnable aksiyon) {
        Button b = koyuButon(metin, aksiyon);
        b.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(b, Priority.ALWAYS);
        return b;
    }

    private Button ikincilButon(String metin, Runnable aksiyon) {
        Button b = new Button(metin);
        b.getStyleClass().add("btn-secondary");
        b.setOnAction(e -> aksiyon.run());
        return b;
    }

    private void dialogStille(Dialog<?> dlg) {
        if (cssYolu != null) {
            dlg.getDialogPane().getStylesheets().add(cssYolu);
        }
    }

    private void comboYenile() {
        Proje sp = cmbProje.getValue();
        cmbProje.setItems(FXCollections.observableArrayList(grup.getProjeler()));
        if (sp != null) cmbProje.setValue(sp);
        else if (!cmbProje.getItems().isEmpty()) cmbProje.getSelectionModel().selectFirst();

        GrupUyesi su = cmbUye.getValue();
        cmbUye.setItems(FXCollections.observableArrayList(grup.getUyeler()));
        if (su != null) cmbUye.setValue(su);
        else if (!cmbUye.getItems().isEmpty()) cmbUye.getSelectionModel().selectFirst();

        GrupSorumlusu ss = cmbSorumlu.getValue();
        cmbSorumlu.setItems(FXCollections.observableArrayList(grup.getSorumlular()));
        if (ss != null) cmbSorumlu.setValue(ss);
        else if (!cmbSorumlu.getItems().isEmpty()) cmbSorumlu.getSelectionModel().selectFirst();
    }

    private void listeyiGoster(Gorev[] liste, String baslik) {
        aktifListe = liste;
        lblSayfaBaslik.setText(baslik);
        tablo.setItems(FXCollections.observableArrayList(liste));
        tablo.refresh();
        comboYenile();
        ozetGuncelle();
        if (panoAktif) panoYenile();
    }

    private void ozetGuncelle() {
        Proje secili = cmbProje.getValue();
        Gorev[] kaynak = (secili != null) ? grup.projeyeGoreGorevler(secili.getProjeNo()) : grup.getTumGorevler();

        if (secili != null) {
            grup.projeOzetiniGuncelle(secili);
            lblAktifProje.setText("Seçili Proje: " + secili.getProjeAdi() + " (" + secili.getProjeDurumu() + ")");
        } else {
            lblAktifProje.setText("Genel Özet");
        }

        int devam = 0, tamam = 0, geciken = 0;
        for (Gorev g : kaynak) {
            if (g.getGorevDurumu() == GorevDurumu.TAMAMLANDI) tamam++;
            else if (g.gecikmisMi()) geciken++;
            else if (g.getGorevDurumu() == GorevDurumu.DEVAM_EDIYOR) devam++;
        }

        lblToplam.setText(String.valueOf(kaynak.length));
        lblDevam.setText(String.valueOf(devam));
        lblTamam.setText(String.valueOf(tamam));
        lblGeciken.setText(String.valueOf(geciken));

        double oran = (kaynak.length == 0) ? 0.0 : ((double) tamam / kaynak.length);
        ilerleme.setProgress(oran);
        int yuzde = (int) Math.round(oran * 100);
        lblYuzde.setText("%" + yuzde);
        if (yuzde == 100) {
            if (!ilerleme.getStyleClass().contains("progress-done")) ilerleme.getStyleClass().add("progress-done");
            lblYuzde.setStyle("-fx-font-weight: bold; -fx-text-fill: #059669; -fx-font-size: 12px;");
        } else {
            ilerleme.getStyleClass().remove("progress-done");
            lblYuzde.setStyle("-fx-font-weight: bold; -fx-text-fill: #2563EB; -fx-font-size: 12px;");
        }

        if (btnUndo != null) {
            btnUndo.setText("Geri Al (" + grup.undoSayisi() + ")");
        }
        int tumGeciken = grup.gecikenGorevler().length;
        if (btnNavGeciken != null) {
            btnNavGeciken.setText(tumGeciken > 0 ? "Geciken Görevler (" + tumGeciken + ")" : "Geciken Görevler");
        }
    }

    private Optional<String> metinSor(String baslik, String etiket) {
        TextInputDialog dlg = new TextInputDialog();
        dlg.setTitle(baslik);
        dlg.setHeaderText(null);
        dlg.setContentText(etiket);
        dialogStille(dlg);
        return dlg.showAndWait().map(String::trim).filter(s -> !s.isEmpty());
    }

    private void uyari(String baslik, String mesaj) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(baslik);
        a.setHeaderText(null);
        a.setContentText(mesaj);
        dialogStille(a);
        a.showAndWait();
    }

    private void projeEkle() {
        metinSor("Yeni Proje", "Proje adı:").ifPresent(ad -> {
            Proje p = grup.projeEkle(ad);
            comboYenile();
            cmbProje.setValue(p);
            ozetGuncelle();
            lblBilgi.setText("Proje eklendi: " + p.getProjeAdi());
        });
    }

    private void uyeEkle() {
        metinSor("Yeni Ekip Üyesi", "Ekip üyesi adı:").ifPresent(ad -> {
            GrupUyesi u = grup.uyeEkle(ad);
            comboYenile();
            cmbUye.setValue(u);
            lblBilgi.setText("Ekip üyesi eklendi: " + u.getUyeAdi());
        });
    }

    private void uyeSil() {
        GrupUyesi u = cmbUye.getValue();
        if (u == null) return;
        if (!grup.uyeSil(u.getUyeNo())) {
            uyari("Üye Silinemedi", "Üzerinde görev bulunan ekip üyesi silinemez.");
        } else {
            comboYenile();
            lblBilgi.setText("Ekip üyesi silindi: " + u.getUyeAdi());
        }
    }

    private void sorumluEkle() {
        metinSor("Yeni Sorumlu", "Sorumlu adı:").ifPresent(ad -> {
            GrupSorumlusu s = grup.sorumluEkle(ad);
            comboYenile();
            cmbSorumlu.setValue(s);
            lblBilgi.setText("Sorumlu eklendi: " + s.getSorumluAdi());
        });
    }

    private void sorumluSil() {
        GrupSorumlusu s = cmbSorumlu.getValue();
        if (s == null) return;
        if (!grup.sorumluSil(s.getSorumluNo())) {
            uyari("Sorumlu Silinemedi", "Üzerinde görev bulunan sorumlu silinemez.");
        } else {
            comboYenile();
            lblBilgi.setText("Sorumlu silindi: " + s.getSorumluAdi());
        }
    }

    private void yeniGorevDialog() {
        if (grup.getProjeler().length == 0 || grup.getUyeler().length == 0 || grup.getSorumlular().length == 0) {
            uyari("Eksik Bilgi", "Görev oluşturmak için önce en az 1 Proje, 1 Ekip Üyesi ve 1 Sorumlu ekleyin.");
            return;
        }

        Dialog<ButtonType> dlg = new Dialog<>();
        dlg.setTitle("Yeni Görev Oluştur");
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialogStille(dlg);

        ComboBox<Proje> cbP = new ComboBox<>(FXCollections.observableArrayList(grup.getProjeler()));
        cbP.setValue(cmbProje.getValue());
        TextField tfAd = new TextField();
        tfAd.getStyleClass().add("modern-input");
        TextField tfAciklama = new TextField();
        tfAciklama.getStyleClass().add("modern-input");
        ComboBox<GrupUyesi> cbU = new ComboBox<>(FXCollections.observableArrayList(grup.getUyeler()));
        cbU.setValue(cmbUye.getValue());
        ComboBox<GrupSorumlusu> cbS = new ComboBox<>(FXCollections.observableArrayList(grup.getSorumlular()));
        cbS.setValue(cmbSorumlu.getValue());
        ComboBox<String> cbO = new ComboBox<>(FXCollections.observableArrayList("1 - Yüksek", "2 - Orta", "3 - Düşük"));
        cbO.getSelectionModel().selectFirst();
        DatePicker dpTarih = new DatePicker(LocalDate.now().plusDays(7));

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));
        grid.addRow(0, new Label("Proje:"), cbP);
        grid.addRow(1, new Label("Görev Adı:"), tfAd);
        grid.addRow(2, new Label("Açıklama:"), tfAciklama);
        grid.addRow(3, new Label("Ekip Üyesi:"), cbU);
        grid.addRow(4, new Label("Sorumlu:"), cbS);
        grid.addRow(5, new Label("Öncelik:"), cbO);
        grid.addRow(6, new Label("Teslim Tarihi:"), dpTarih);
        dlg.getDialogPane().setContent(grid);

        if (dlg.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            String ad = tfAd.getText().trim();
            if (ad.isEmpty() || dpTarih.getValue() == null) {
                uyari("Hata", "Görev adı ve teslim tarihi boş bırakılamaz.");
                return;
            }
            grup.gorevEkle(
                    cbP.getValue(), ad, tfAciklama.getText().trim(), dpTarih.getValue(),
                    GorevDurumu.YAPILACAK, cbO.getSelectionModel().getSelectedIndex() + 1,
                    cbU.getValue(), cbS.getValue()
            );
            aktifNavSec(btnNavTumu);
            listeyiGoster(grup.getTumGorevler(), "Tüm Görevler");
            lblBilgi.setText("Görev kaydedildi: " + ad);
        }
    }

    private void gorevDuzenleSecili() {
        Gorev g = tablo.getSelectionModel().getSelectedItem();
        if (g == null) {
            uyari("Görev Seçilmedi", "Düzenlemek için tablodan bir görev seçin veya Pano kartına tıklayın.");
            return;
        }
        gorevDuzenleDialog(g);
    }

    private void gorevDuzenleDialog(Gorev g) {
        if (g == null) return;
        Dialog<ButtonType> dlg = new Dialog<>();
        dlg.setTitle("Görev #" + g.getGorevNo() + " Düzenle");
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialogStille(dlg);

        TextField tfAciklama = new TextField(g.getAciklama());
        tfAciklama.getStyleClass().add("modern-input");
        ComboBox<GrupUyesi> cbU = new ComboBox<>(FXCollections.observableArrayList(grup.getUyeler()));
        cbU.setValue(g.getEkipUyesi());
        ComboBox<GrupSorumlusu> cbS = new ComboBox<>(FXCollections.observableArrayList(grup.getSorumlular()));
        cbS.setValue(g.getSorumlu());
        ComboBox<String> cbO = new ComboBox<>(FXCollections.observableArrayList("1 - Yüksek", "2 - Orta", "3 - Düşük"));
        cbO.getSelectionModel().select(g.getOncelik() - 1);
        DatePicker dpTarih = new DatePicker(g.getTeslimTarihi());
        ComboBox<GorevDurumu> cbD = new ComboBox<>(FXCollections.observableArrayList(GorevDurumu.values()));
        cbD.setValue(g.getGorevDurumu());

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));
        grid.addRow(0, new Label("Açıklama:"), tfAciklama);
        grid.addRow(1, new Label("Ekip Üyesi:"), cbU);
        grid.addRow(2, new Label("Sorumlu:"), cbS);
        grid.addRow(3, new Label("Öncelik:"), cbO);
        grid.addRow(4, new Label("Teslim Tarihi:"), dpTarih);
        grid.addRow(5, new Label("Durum:"), cbD);
        dlg.getDialogPane().setContent(grid);

        if (dlg.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK && dpTarih.getValue() != null) {
            grup.gorevBilgileriniGuncelle(
                    g.getGorevNo(), tfAciklama.getText().trim(),
                    cbU.getValue(), cbS.getValue(),
                    cbO.getSelectionModel().getSelectedIndex() + 1,
                    dpTarih.getValue(), cbD.getValue()
            );
            listeyiGoster(grup.getTumGorevler(), lblSayfaBaslik.getText());
            lblBilgi.setText("Görev #" + g.getGorevNo() + " güncellendi.");
        }
    }

    private void gorevSil() {
        Gorev g = tablo.getSelectionModel().getSelectedItem();
        if (g == null) {
            uyari("Görev Seçilmedi", "Silmek için tablodan bir görev seçin.");
            return;
        }
        grup.gorevSil(g.getGorevNo());
        listeyiGoster(grup.getTumGorevler(), lblSayfaBaslik.getText());
        lblBilgi.setText("Görev #" + g.getGorevNo() + " ve eski kayıtları silindi.");
    }

    private void geriAl() {
        String sonuc = grup.geriAl();
        if (sonuc == null) {
            uyari("Geri Alınacak İşlem Yok", "Geri alınabilecek görev durumu değişikliği bulunmuyor.");
            return;
        }
        listeyiGoster(grup.getTumGorevler(), lblSayfaBaslik.getText());
        lblBilgi.setText(sonuc);
    }

    private void projeyeGore() {
        Proje p = cmbProje.getValue();
        if (p == null) return;
        listeyiGoster(grup.projeyeGoreGorevler(p.getProjeNo()), "Proje: " + p.getProjeAdi());
    }

    private void noIleAra() {
        String s = txtAramaNo.getText().trim();
        if (s.isEmpty()) {
            Optional<String> girdi = metinSor("Görev Ara", "Görev numarası:");
            if (girdi.isEmpty()) return;
            s = girdi.get();
        }
        try {
            Gorev g = grup.gorevAra(Integer.parseInt(s));
            if (g != null) {
                listeyiGoster(new Gorev[]{g}, "Arama Sonucu: #" + g.getGorevNo());
            } else {
                uyari("Bulunamadı", "#" + s + " numaralı görev bulunamadı.");
            }
        } catch (NumberFormatException ex) {
            uyari("Geçersiz Giriş", "Lütfen geçerli bir sayı girin.");
        }
    }

    private void uyeyeGore() {
        GrupUyesi u = cmbUye.getValue();
        if (u == null) return;
        listeyiGoster(grup.uyeyeGoreGorevler(u.getUyeNo()), "Ekip Üyesi: " + u.getUyeAdi());
    }

    private void sorumluyaGore() {
        GrupSorumlusu s = cmbSorumlu.getValue();
        if (s == null) return;
        listeyiGoster(grup.sorumluyaGoreGorevler(s.getSorumluNo()), "Sorumlu: " + s.getSorumluAdi());
    }

    private void durumaGore() {
        GorevDurumu d = cmbDurum.getValue();
        if (d == null) return;
        listeyiGoster(grup.durumaGoreGorevler(d), "Durum: " + d);
    }
}

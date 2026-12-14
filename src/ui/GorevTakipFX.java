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

public class GorevTakipFX extends Application {

    private final Grup grup = new Grup();

    private final Label lblOzet = new Label("Proje Özeti: Seçili proje yok");
    private final Label lblBilgi = new Label("Hazır.");

    private final ComboBox<Proje> cmbProjeFiltre = new ComboBox<>();
    private final ComboBox<GrupUyesi> cmbUyeFiltre = new ComboBox<>();
    private final ComboBox<GrupSorumlusu> cmbSorumluFiltre = new ComboBox<>();
    private final ComboBox<GorevDurumu> cmbDurumFiltre = new ComboBox<>();
    private final TextField txtAraNo = new TextField();

    private final TableView<Gorev> tablo = new TableView<>();
    private final Button btnGeriAl = new Button("Geri Al (0)");

    private final ListView<Proje> lstProjeler = new ListView<>();
    private final ListView<GrupUyesi> lstUyeler = new ListView<>();
    private final ListView<GrupSorumlusu> lstSorumlular = new ListView<>();

    @Override
    public void start(Stage stage) {
        VeriDeposu depo = new VeriDeposu("vy006_veriler.txt");
        grup.veriDeposuBagla(depo);

        cmbDurumFiltre.setItems(FXCollections.observableArrayList(GorevDurumu.values()));
        cmbDurumFiltre.getSelectionModel().selectFirst();

        BorderPane kok = new BorderPane();
        kok.setTop(ustBarOlustur());

        TabPane sekmeler = new TabPane();
        sekmeler.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab tabGorevler = new Tab("Görevler", gorevlerSekmesiOlustur());
        Tab tabYonetim = new Tab("Proje, Üye ve Sorumlu Yönetimi", yonetimSekmesiOlustur());
        sekmeler.getTabs().addAll(tabGorevler, tabYonetim);

        kok.setCenter(sekmeler);

        lblBilgi.getStyleClass().add("alt-bilgi");
        kok.setBottom(lblBilgi);

        Scene sahne = new Scene(kok, 1180, 700);
        URL cssUrl = getClass().getResource("/ui/style.css");
        if (cssUrl != null) {
            sahne.getStylesheets().add(cssUrl.toExternalForm());
        } else {
            File cssDosya = new File("src/ui/style.css");
            if (cssDosya.exists()) {
                sahne.getStylesheets().add(cssDosya.toURI().toString());
            }
        }

        stage.setTitle("Öğrenci Proje ve Görev Takip Sistemi");
        stage.setMinWidth(980);
        stage.setMinHeight(600);
        stage.setScene(sahne);
        stage.setOnCloseRequest(e -> grup.verileriKaydet());
        stage.show();

        listeleriYenile();
        tabloyuGuncelle(grup.getTumGorevler());
        lblBilgi.setText("Yüklenen görev sayısı: " + grup.gorevSayisi());
    }

    private VBox ustBarOlustur() {
        VBox bar = new VBox(4);
        bar.getStyleClass().add("ust-bar");

        Label lblBaslik = new Label("Öğrenci Proje ve Görev Takip Sistemi");
        lblBaslik.getStyleClass().add("uygulama-baslik");

        lblOzet.getStyleClass().add("ozet-yazi");

        bar.getChildren().addAll(lblBaslik, lblOzet);
        return bar;
    }

    private VBox gorevlerSekmesiOlustur() {
        VBox icerik = new VBox(12);
        icerik.setPadding(new Insets(14, 18, 10, 18));

        // İşlem ve Sıralama Çubuğu
        Button btnYeni = new Button("Yeni Görev");
        btnYeni.getStyleClass().add("ana-buton");
        btnYeni.setOnAction(e -> yeniGorevAc());

        Button btnDuzenle = normalButon("Düzenle", this::gorevDuzenleSecili);

        btnGeriAl.getStyleClass().add("normal-buton");
        btnGeriAl.setOnAction(e -> geriAl());

        Button btnSil = new Button("Görevi Sil");
        btnSil.getStyleClass().add("sil-buton");
        btnSil.setOnAction(e -> gorevSil());

        Button btnOncelik = normalButon("Önceliğe Göre Sırala", () -> {
            tabloyuGuncelle(grup.onceligeGoreSirala());
            lblBilgi.setText("Görevler önceliğe göre sıralandı.");
        });

        Button btnTarih = normalButon("Tarihe Göre Sırala", () -> {
            tabloyuGuncelle(grup.teslimTarihineGoreSirala());
            lblBilgi.setText("Görevler teslim tarihine göre sıralandı.");
        });

        txtAraNo.setPromptText("Görev No");
        txtAraNo.setPrefWidth(85);
        txtAraNo.setOnAction(e -> noIleAra());
        Button btnAra = normalButon("No ile Ara", this::noIleAra);

        Region araBosluk = new Region();
        HBox.setHgrow(araBosluk, Priority.ALWAYS);

        HBox islemSatiri = new HBox(8, btnYeni, btnDuzenle, btnGeriAl, btnSil, araBosluk, btnOncelik, btnTarih, txtAraNo, btnAra);
        islemSatiri.setAlignment(Pos.CENTER_LEFT);

        // Filtreleme Çubuğu
        cmbProjeFiltre.setPrefWidth(155);
        cmbProjeFiltre.setOnAction(e -> ozetGuncelle());
        Button btnProjeF = normalButon("Projeye Göre", this::projeyeGore);

        cmbUyeFiltre.setPrefWidth(135);
        Button btnUyeF = normalButon("Üyeye Göre", this::uyeyeGore);

        cmbSorumluFiltre.setPrefWidth(135);
        Button btnSorumluF = normalButon("Sorumluya Göre", this::sorumluyaGore);

        cmbDurumFiltre.setPrefWidth(120);
        Button btnDurumF = normalButon("Duruma Göre", this::durumaGore);

        Button btnGeciken = normalButon("Gecikenler", () -> {
            tabloyuGuncelle(grup.gecikenGorevler());
            lblBilgi.setText("Geciken görevler listelendi.");
        });

        Button btnTumu = normalButon("Tümünü Göster", () -> {
            tabloyuGuncelle(grup.getTumGorevler());
            lblBilgi.setText("Tüm görevler listelendi.");
        });

        HBox filtreSatiri = new HBox(6,
                cmbProjeFiltre, btnProjeF,
                cmbUyeFiltre, btnUyeF,
                cmbSorumluFiltre, btnSorumluF,
                cmbDurumFiltre, btnDurumF,
                btnGeciken, btnTumu
        );
        filtreSatiri.setAlignment(Pos.CENTER_LEFT);

        VBox ustKutu = new VBox(10, islemSatiri, filtreSatiri);
        ustKutu.getStyleClass().add("panel-kutu");

        tabloHazirla();
        VBox.setVgrow(tablo, Priority.ALWAYS);

        icerik.getChildren().addAll(ustKutu, tablo);
        return icerik;
    }

    private HBox yonetimSekmesiOlustur() {
        HBox satir = new HBox(16);
        satir.setPadding(new Insets(16, 18, 14, 18));

        // 1. Projeler Kartı
        VBox projeKutu = new VBox(10);
        projeKutu.getStyleClass().add("panel-kutu");
        HBox.setHgrow(projeKutu, Priority.ALWAYS);

        Label lProje = new Label("Projeler");
        lProje.getStyleClass().add("bolum-baslik");
        TextField tfProje = new TextField();
        tfProje.setPromptText("Yeni proje adı...");
        Button btnProjeEkle = new Button("Proje Ekle");
        btnProjeEkle.getStyleClass().add("ana-buton");
        btnProjeEkle.setOnAction(e -> {
            String ad = tfProje.getText().trim();
            if (!ad.isEmpty()) {
                grup.projeEkle(ad);
                tfProje.clear();
                listeleriYenile();
                lblBilgi.setText("Proje eklendi: " + ad);
            }
        });
        HBox projeForm = new HBox(8, tfProje, btnProjeEkle);
        HBox.setHgrow(tfProje, Priority.ALWAYS);
        VBox.setVgrow(lstProjeler, Priority.ALWAYS);
        projeKutu.getChildren().addAll(lProje, projeForm, lstProjeler);

        // 2. Ekip Üyeleri Kartı
        VBox uyeKutu = new VBox(10);
        uyeKutu.getStyleClass().add("panel-kutu");
        HBox.setHgrow(uyeKutu, Priority.ALWAYS);

        Label lUye = new Label("Ekip Üyeleri");
        lUye.getStyleClass().add("bolum-baslik");
        TextField tfUye = new TextField();
        tfUye.setPromptText("Yeni ekip üyesi adı...");
        Button btnUyeEkle = new Button("Ekle");
        btnUyeEkle.getStyleClass().add("ana-buton");
        btnUyeEkle.setOnAction(e -> {
            String ad = tfUye.getText().trim();
            if (!ad.isEmpty()) {
                grup.uyeEkle(ad);
                tfUye.clear();
                listeleriYenile();
                lblBilgi.setText("Ekip üyesi eklendi: " + ad);
            }
        });
        Button btnUyeSil = new Button("Seçili Üyeyi Sil");
        btnUyeSil.getStyleClass().add("sil-buton");
        btnUyeSil.setMaxWidth(Double.MAX_VALUE);
        btnUyeSil.setOnAction(e -> {
            GrupUyesi secili = lstUyeler.getSelectionModel().getSelectedItem();
            if (secili == null) return;
            if (!grup.uyeSil(secili.getUyeNo())) {
                uyari("Üye Silinemedi", "Üzerinde görev bulunan ekip üyesi silinemez.");
            } else {
                listeleriYenile();
                lblBilgi.setText("Ekip üyesi silindi: " + secili.getUyeAdi());
            }
        });
        HBox uyeForm = new HBox(8, tfUye, btnUyeEkle);
        HBox.setHgrow(tfUye, Priority.ALWAYS);
        VBox.setVgrow(lstUyeler, Priority.ALWAYS);
        uyeKutu.getChildren().addAll(lUye, uyeForm, lstUyeler, btnUyeSil);

        // 3. Sorumlular Kartı
        VBox sorumluKutu = new VBox(10);
        sorumluKutu.getStyleClass().add("panel-kutu");
        HBox.setHgrow(sorumluKutu, Priority.ALWAYS);

        Label lSorumlu = new Label("Sorumlular");
        lSorumlu.getStyleClass().add("bolum-baslik");
        TextField tfSorumlu = new TextField();
        tfSorumlu.setPromptText("Yeni sorumlu adı...");
        Button btnSorumluEkle = new Button("Ekle");
        btnSorumluEkle.getStyleClass().add("ana-buton");
        btnSorumluEkle.setOnAction(e -> {
            String ad = tfSorumlu.getText().trim();
            if (!ad.isEmpty()) {
                grup.sorumluEkle(ad);
                tfSorumlu.clear();
                listeleriYenile();
                lblBilgi.setText("Sorumlu eklendi: " + ad);
            }
        });
        Button btnSorumluSil = new Button("Seçili Sorumluyu Sil");
        btnSorumluSil.getStyleClass().add("sil-buton");
        btnSorumluSil.setMaxWidth(Double.MAX_VALUE);
        btnSorumluSil.setOnAction(e -> {
            GrupSorumlusu secili = lstSorumlular.getSelectionModel().getSelectedItem();
            if (secili == null) return;
            if (!grup.sorumluSil(secili.getSorumluNo())) {
                uyari("Sorumlu Silinemedi", "Üzerinde görev bulunan sorumlu silinemez.");
            } else {
                listeleriYenile();
                lblBilgi.setText("Sorumlu silindi: " + secili.getSorumluAdi());
            }
        });
        HBox sorumluForm = new HBox(8, tfSorumlu, btnSorumluEkle);
        HBox.setHgrow(tfSorumlu, Priority.ALWAYS);
        VBox.setVgrow(lstSorumlular, Priority.ALWAYS);
        sorumluKutu.getChildren().addAll(lSorumlu, sorumluForm, lstSorumlular, btnSorumluSil);

        satir.getChildren().addAll(projeKutu, uyeKutu, sorumluKutu);
        return satir;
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
                } else {
                    setText(item);
                    if (item.startsWith("1")) setStyle("-fx-text-fill: #C62828; -fx-font-weight: bold;");
                    else if (item.startsWith("2")) setStyle("-fx-text-fill: #C06C00; -fx-font-weight: bold;");
                    else setStyle("-fx-text-fill: #546E7A;");
                }
            }
        });

        TableColumn<Gorev, String> cTarih = new TableColumn<>("Teslim Tarihi");
        cTarih.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getTeslimTarihi())));

        TableColumn<Gorev, String> cDurum = new TableColumn<>("Durum");
        cDurum.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getGosterimDurumu()));
        cDurum.setCellFactory(col -> new TableCell<Gorev, String>() {
            @Override
            protected void updateItem(String durum, boolean empty) {
                super.updateItem(durum, empty);
                if (empty || durum == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(durum);
                    if ("Tamamlandı".equals(durum)) setStyle("-fx-text-fill: #2E7D32; -fx-font-weight: bold;");
                    else if ("Devam Ediyor".equals(durum)) setStyle("-fx-text-fill: #1565C0; -fx-font-weight: bold;");
                    else if ("Gecikti".equals(durum)) setStyle("-fx-text-fill: #C62828; -fx-font-weight: bold;");
                    else setStyle("-fx-text-fill: #546E7A;");
                }
            }
        });

        tablo.getColumns().addAll(cNo, cProje, cAd, cAciklama, cUye, cSorumlu, cOncelik, cTarih, cDurum);

        tablo.setRowFactory(tv -> {
            TableRow<Gorev> row = new TableRow<>();
            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty()) {
                    gorevDuzenleAc(row.getItem());
                }
            });
            return row;
        });
    }

    private Button normalButon(String metin, Runnable aksiyon) {
        Button b = new Button(metin);
        b.getStyleClass().add("normal-buton");
        b.setOnAction(e -> aksiyon.run());
        return b;
    }

    private void listeleriYenile() {
        Proje sp = cmbProjeFiltre.getValue();
        cmbProjeFiltre.setItems(FXCollections.observableArrayList(grup.getProjeler()));
        if (sp != null) cmbProjeFiltre.setValue(sp);
        else if (!cmbProjeFiltre.getItems().isEmpty()) cmbProjeFiltre.getSelectionModel().selectFirst();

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
        ozetGuncelle();
    }

    private void tabloyuGuncelle(Gorev[] liste) {
        tablo.setItems(FXCollections.observableArrayList(liste));
        tablo.refresh();
        listeleriYenile();
    }

    private void ozetGuncelle() {
        Proje secili = cmbProjeFiltre.getValue();
        lblOzet.setText("Proje Özeti: " + grup.projeOzetiMetni(secili));
        btnGeriAl.setText("Geri Al (" + grup.undoSayisi() + ")");
    }

    private void yeniGorevAc() {
        if (grup.getProjeler().length == 0 || grup.getUyeler().length == 0 || grup.getSorumlular().length == 0) {
            uyari("Eksik Bilgi", "Görev eklemek için önce 'Proje, Üye ve Sorumlu Yönetimi' sekmesinden en az 1 Proje, 1 Ekip Üyesi ve 1 Sorumlu ekleyin.");
            return;
        }

        Dialog<ButtonType> dlg = new Dialog<>();
        dlg.setTitle("Yeni Görev Ekle");
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        ComboBox<Proje> cbP = new ComboBox<>(FXCollections.observableArrayList(grup.getProjeler()));
        cbP.setValue(cmbProjeFiltre.getValue());
        TextField tfAd = new TextField();
        TextField tfAciklama = new TextField();
        ComboBox<GrupUyesi> cbU = new ComboBox<>(FXCollections.observableArrayList(grup.getUyeler()));
        cbU.setValue(cmbUyeFiltre.getValue());
        ComboBox<GrupSorumlusu> cbS = new ComboBox<>(FXCollections.observableArrayList(grup.getSorumlular()));
        cbS.setValue(cmbSorumluFiltre.getValue());
        ComboBox<String> cbO = new ComboBox<>(FXCollections.observableArrayList("1 - Yüksek", "2 - Orta", "3 - Düşük"));
        cbO.getSelectionModel().selectFirst();
        DatePicker dpTarih = new DatePicker(LocalDate.now().plusDays(7));

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(14));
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
                uyari("Uyarı", "Görev adı ve teslim tarihi boş bırakılamaz.");
                return;
            }
            grup.gorevEkle(
                    cbP.getValue(), ad, tfAciklama.getText().trim(), dpTarih.getValue(),
                    GorevDurumu.YAPILACAK, cbO.getSelectionModel().getSelectedIndex() + 1,
                    cbU.getValue(), cbS.getValue()
            );
            tabloyuGuncelle(grup.getTumGorevler());
            lblBilgi.setText("Görev eklendi: " + ad);
        }
    }

    private void gorevDuzenleSecili() {
        Gorev secili = tablo.getSelectionModel().getSelectedItem();
        if (secili == null) {
            uyari("Uyarı", "Düzenlemek için tablodan bir görev seçin.");
            return;
        }
        gorevDuzenleAc(secili);
    }

    private void gorevDuzenleAc(Gorev g) {
        Dialog<ButtonType> dlg = new Dialog<>();
        dlg.setTitle("Görev #" + g.getGorevNo() + " Düzenle");
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField tfAciklama = new TextField(g.getAciklama());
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
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(14));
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
            tabloyuGuncelle(grup.getTumGorevler());
            lblBilgi.setText("Görev #" + g.getGorevNo() + " güncellendi.");
        }
    }

    private void gorevSil() {
        Gorev secili = tablo.getSelectionModel().getSelectedItem();
        if (secili == null) {
            uyari("Uyarı", "Silmek için tablodan bir görev seçin.");
            return;
        }
        grup.gorevSil(secili.getGorevNo());
        tabloyuGuncelle(grup.getTumGorevler());
        lblBilgi.setText("Görev #" + secili.getGorevNo() + " ve eski kayıtları silindi.");
    }

    private void geriAl() {
        String sonuc = grup.geriAl();
        if (sonuc == null) {
            uyari("Bilgi", "Geri alınacak görev durumu değişikliği bulunmuyor.");
            return;
        }
        tabloyuGuncelle(grup.getTumGorevler());
        lblBilgi.setText(sonuc);
    }

    private void noIleAra() {
        String s = txtAraNo.getText().trim();
        if (s.isEmpty()) return;
        try {
            Gorev g = grup.gorevAra(Integer.parseInt(s));
            if (g != null) {
                tabloyuGuncelle(new Gorev[]{g});
                lblBilgi.setText("Görev #" + g.getGorevNo() + " bulundu.");
            } else {
                uyari("Bulunamadı", "#" + s + " numaralı görev bulunamadı.");
            }
        } catch (NumberFormatException ex) {
            uyari("Uyarı", "Lütfen geçerli bir sayı girin.");
        }
    }

    private void projeyeGore() {
        Proje p = cmbProjeFiltre.getValue();
        if (p == null) return;
        tabloyuGuncelle(grup.projeyeGoreGorevler(p.getProjeNo()));
        lblBilgi.setText(p.getProjeAdi() + " görevleri listelendi.");
    }

    private void uyeyeGore() {
        GrupUyesi u = cmbUyeFiltre.getValue();
        if (u == null) return;
        tabloyuGuncelle(grup.uyeyeGoreGorevler(u.getUyeNo()));
        lblBilgi.setText(u.getUyeAdi() + " görevleri listelendi.");
    }

    private void sorumluyaGore() {
        GrupSorumlusu s = cmbSorumluFiltre.getValue();
        if (s == null) return;
        tabloyuGuncelle(grup.sorumluyaGoreGorevler(s.getSorumluNo()));
        lblBilgi.setText(s.getSorumluAdi() + " görevleri listelendi.");
    }

    private void durumaGore() {
        GorevDurumu d = cmbDurumFiltre.getValue();
        if (d == null) return;
        tabloyuGuncelle(grup.durumaGoreGorevler(d));
        lblBilgi.setText(d + " görevleri listelendi.");
    }

    private void uyari(String baslik, String mesaj) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(baslik);
        a.setHeaderText(null);
        a.setContentText(mesaj);
        a.showAndWait();
    }
}

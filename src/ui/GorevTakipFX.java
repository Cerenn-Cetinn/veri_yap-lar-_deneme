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
import model.ProjeDurumu;
import storage.VeriDeposu;

import java.io.File;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class GorevTakipFX extends Application {

    private final Grup grup = new Grup();
    private String cssYolu = null;
    private Proje seciliProje = null; // null ise tüm projeler

    private final ComboBox<GrupUyesi> cmbUyeFiltre = new ComboBox<>();
    private final ComboBox<GrupSorumlusu> cmbSorumluFiltre = new ComboBox<>();
    private final TextField txtAraNo = new TextField();

    // Ana Sayfa (Tüm Projeler)
    private final FlowPane projeKartAlani = new FlowPane(16, 16);
    private final Label lblAnaOzet = new Label("0 proje  •  0 görev");

    // Proje Detay / Görev Yönetimi
    private final Label lblDetayBaslik = new Label("Görev Yönetimi");
    private final Label lblKpiToplam = new Label("0");
    private final Label lblKpiDevam = new Label("0");
    private final Label lblKpiTamam = new Label("0");
    private final Label lblKpiGeciken = new Label("0");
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
    private VBox anaSayfa;
    private VBox gorevSayfasi;
    private VBox yonetimSayfasi;

    private Button btnGeriAl;
    private Button btnNavAna;
    private Button btnNavTumGorevler;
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

        anaSayfa = anaSayfaOlustur();
        gorevSayfasi = gorevSayfasiOlustur();
        yonetimSayfasi = yonetimSayfasiOlustur();
        sayfaAlani.getChildren().addAll(anaSayfa, gorevSayfasi, yonetimSayfasi);
        kok.setCenter(sayfaAlani);

        Scene sahne = new Scene(kok, 1320, 790);
        if (cssYolu != null) sahne.getStylesheets().add(cssYolu);

        stage.setTitle("Öğrenci Proje ve Görev Takip Sistemi");
        stage.setMinWidth(1080);
        stage.setMinHeight(660);
        stage.setScene(sahne);
        stage.setOnCloseRequest(e -> grup.verileriKaydet());
        stage.show();

        listeleriYenile();
        anaSayfayiAc();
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

        txtAraNo.getStyleClass().add("dark-input");
        txtAraNo.setPromptText("Görev No ile ara...");
        txtAraNo.setPrefWidth(210);
        txtAraNo.setOnAction(e -> noIleAra());

        Button btnAra = koyuButon("Ara", this::noIleAra);

        Region bosluk = new Region();
        HBox.setHgrow(bosluk, Priority.ALWAYS);

        btnGeriAl = koyuButon("Geri Al (0)", this::geriAl);

        Button btnYeni = new Button("+ Yeni Görev");
        btnYeni.getStyleClass().add("btn-amber");
        btnYeni.setOnAction(e -> yeniGorevAc());

        bar.getChildren().addAll(marka, txtAraNo, btnAra, bosluk, btnGeriAl, btnYeni);
        return bar;
    }

    private VBox solMenuOlustur() {
        VBox sol = new VBox(8);
        sol.getStyleClass().add("sidebar");
        sol.setPrefWidth(220);

        btnNavAna = navButon("Ana Sayfa", this::anaSayfayiAc);

        btnNavTumGorevler = navButon("Tüm Görevler", () -> {
            seciliProje = null;
            aktifNavSec(btnNavTumGorevler);
            sayfaDegistir(gorevSayfasi);
            lblDetayBaslik.setText("Tüm Görevler");
            tabloyuGuncelle(grup.getTumGorevler());
        });

        btnNavYonetim = navButon("Proje & Kişiler", () -> {
            aktifNavSec(btnNavYonetim);
            sayfaDegistir(yonetimSayfasi);
            listeleriYenile();
        });

        Label lFiltre = new Label("KİŞİ FİLTRELERİ");
        lFiltre.setStyle("-fx-text-fill: #64748B; -fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 16 0 4 4;");

        cmbUyeFiltre.getStyleClass().add("dark-combo");
        cmbUyeFiltre.setMaxWidth(Double.MAX_VALUE);
        cmbUyeFiltre.setPromptText("Ekip Üyesi");
        Button btnUyeF = koyuButon("Üyeye Göre", this::uyeyeGore);
        btnUyeF.setMaxWidth(Double.MAX_VALUE);

        cmbSorumluFiltre.getStyleClass().add("dark-combo");
        cmbSorumluFiltre.setMaxWidth(Double.MAX_VALUE);
        cmbSorumluFiltre.setPromptText("Sorumlu");
        Button btnSorF = koyuButon("Sorumluya Göre", this::sorumluyaGore);
        btnSorF.setMaxWidth(Double.MAX_VALUE);

        Region altBosluk = new Region();
        VBox.setVgrow(altBosluk, Priority.ALWAYS);

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("tr-TR"));
        Label lBugun = new Label("Bugün");
        lBugun.getStyleClass().add("date-label-small");
        Label lTarih = new Label(LocalDate.now().format(fmt));
        lTarih.getStyleClass().add("date-label-main");
        VBox tarihKarti = new VBox(2, lBugun, lTarih);
        tarihKarti.getStyleClass().add("date-card");

        sol.getChildren().addAll(
                btnNavAna, btnNavTumGorevler, btnNavYonetim,
                lFiltre, cmbUyeFiltre, btnUyeF, cmbSorumluFiltre, btnSorF,
                altBosluk, tarihKarti
        );
        return sol;
    }

    // --- SAYFA 1: ANA SAYFA (TÜM PROJELER KARTLARI) ---
    private VBox anaSayfaOlustur() {
        VBox ana = new VBox(16);
        ana.getStyleClass().add("main-area");

        Label lBaslik = new Label("Projelerim");
        lBaslik.getStyleClass().add("page-title");
        lblAnaOzet.getStyleClass().add("muted-text");
        VBox baslikBlok = new VBox(3, lBaslik, lblAnaOzet);

        Button btnYeniProje = new Button("+ Yeni Proje");
        btnYeniProje.getStyleClass().add("btn-amber");
        btnYeniProje.setOnAction(e -> hizliProjeEkle());

        Region bos = new Region();
        HBox.setHgrow(bos, Priority.ALWAYS);
        HBox ust = new HBox(10, baslikBlok, bos, btnYeniProje);
        ust.setAlignment(Pos.CENTER_LEFT);

        projeKartAlani.setPadding(new Insets(4, 2, 16, 2));
        ScrollPane sp = new ScrollPane(projeKartAlani);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background-color: transparent; -fx-background: #0D1114;");
        VBox.setVgrow(sp, Priority.ALWAYS);

        ana.getChildren().addAll(ust, sp);
        return ana;
    }

    private void anaSayfayiAc() {
        seciliProje = null;
        aktifNavSec(btnNavAna);
        sayfaDegistir(anaSayfa);
        projeKartlariniYenile();
    }

    private void projeKartlariniYenile() {
        projeKartAlani.getChildren().clear();
        Proje[] projeler = grup.getProjeler();
        lblAnaOzet.setText(projeler.length + " proje  •  Toplam " + grup.gorevSayisi() + " görev  (Açmak için bir projeye tıklayın)");
        if (btnGeriAl != null) btnGeriAl.setText("Geri Al (" + grup.undoSayisi() + ")");

        if (projeler.length == 0) {
            VBox bosKart = new VBox(12);
            bosKart.getStyleClass().add("dark-card");
            bosKart.setPrefWidth(420);
            bosKart.setAlignment(Pos.CENTER_LEFT);

            Label l1 = new Label("Henüz proje oluşturulmadı");
            l1.setStyle("-fx-text-fill: #F8FAFC; -fx-font-size: 16px; -fx-font-weight: bold;");
            Label l2 = new Label("Başlamak için ilk projenizi oluşturun, ardından içine görev ve ekip üyeleri ekleyin.");
            l2.getStyleClass().add("muted-text");
            l2.setWrapText(true);
            Button btn = new Button("+ İlk Projeyi Oluştur");
            btn.getStyleClass().add("btn-amber");
            btn.setOnAction(e -> hizliProjeEkle());

            bosKart.getChildren().addAll(l1, l2, btn);
            projeKartAlani.getChildren().add(bosKart);
            return;
        }

        for (Proje p : projeler) {
            projeKartAlani.getChildren().add(projeKartiOlustur(p));
        }
    }

    private VBox projeKartiOlustur(Proje p) {
        grup.projeOzetiniGuncelle(p);
        Gorev[] liste = grup.projeyeGoreGorevler(p.getProjeNo());

        int devam = 0, tamam = 0, geciken = 0;
        for (Gorev g : liste) {
            if (g.getGorevDurumu() == GorevDurumu.TAMAMLANDI) tamam++;
            else if (g.gecikmisMi()) geciken++;
            else if (g.getGorevDurumu() == GorevDurumu.DEVAM_EDIYOR) devam++;
        }

        int toplam = liste.length;
        double oran = (toplam == 0) ? 0.0 : ((double) tamam / toplam);
        int yuzde = (int) Math.round(oran * 100);

        VBox kart = new VBox(12);
        kart.getStyleClass().add("project-card");
        kart.setPrefWidth(310);

        // Üst satır: Proje adı + Durum rozeti
        Label lAd = new Label(p.getProjeAdi());
        lAd.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 16px; -fx-font-weight: bold;");
        lAd.setWrapText(true);

        Label rozet = new Label(p.getProjeDurumu().getEtiket());
        rozet.getStyleClass().add("badge");
        if (p.getProjeDurumu() == ProjeDurumu.TAMAMLANDI) rozet.getStyleClass().add("badge-done");
        else if (p.getProjeDurumu() == ProjeDurumu.DEVAM_EDIYOR) rozet.getStyleClass().add("badge-progress");
        else rozet.getStyleClass().add("badge-todo");

        Region r1 = new Region();
        HBox.setHgrow(r1, Priority.ALWAYS);
        HBox ustSatir = new HBox(8, lAd, r1, rozet);
        ustSatir.setAlignment(Pos.CENTER_LEFT);

        // Orta satır: İstatistik özeti
        Label lDetay = new Label("Toplam: " + toplam + "  •  Devam: " + devam + "  •  Tamam: " + tamam
                + (geciken > 0 ? "  •  Geciken: " + geciken : ""));
        lDetay.getStyleClass().add("muted-text");

        // İlerleme çubuğu
        ProgressBar pb = new ProgressBar(oran);
        pb.setMaxWidth(Double.MAX_VALUE);

        Label lYuzde = new Label("%" + yuzde + " tamamlandı");
        lYuzde.setStyle("-fx-text-fill: #2DD4BF; -fx-font-size: 12px; -fx-font-weight: bold;");
        Label lAc = new Label("Projeyi Aç →");
        lAc.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 12px;");
        Region r2 = new Region();
        HBox.setHgrow(r2, Priority.ALWAYS);
        HBox altSatir = new HBox(8, lYuzde, r2, lAc);
        altSatir.setAlignment(Pos.CENTER_LEFT);

        kart.getChildren().addAll(ustSatir, lDetay, pb, altSatir);
        kart.setOnMouseClicked(e -> projeyiAc(p));
        return kart;
    }

    private void projeyiAc(Proje p) {
        seciliProje = p;
        aktifNavSec(null);
        sayfaDegistir(gorevSayfasi);
        lblDetayBaslik.setText(p.getProjeAdi());
        tabloyuGuncelle(grup.projeyeGoreGorevler(p.getProjeNo()));
        lblBilgi.setText(p.getProjeAdi() + " projesi açıldı.");
    }

    private void hizliProjeEkle() {
        TextInputDialog dlg = new TextInputDialog();
        dlg.setTitle("Yeni Proje");
        dlg.setHeaderText(null);
        dlg.setContentText("Proje adı:");
        dialogStille(dlg);
        dlg.showAndWait().map(String::trim).filter(s -> !s.isEmpty()).ifPresent(ad -> {
            grup.projeEkle(ad);
            listeleriYenile();
            projeKartlariniYenile();
        });
    }

    // --- SAYFA 2: PROJE DETAY / GÖREV YÖNETİMİ ---
    private VBox gorevSayfasiOlustur() {
        VBox ana = new VBox(14);
        ana.getStyleClass().add("main-area");

        Button btnGeriDon = koyuButon("← Ana Sayfa", this::anaSayfayiAc);
        lblDetayBaslik.getStyleClass().add("page-title");
        HBox baslikSatir = new HBox(12, btnGeriDon, lblDetayBaslik);
        baslikSatir.setAlignment(Pos.CENTER_LEFT);

        // Filtre hapları + Sıralama
        Button pTumu = pillButon("Tümü", () -> tabloyuGuncelle(aktifKaynakGorevler()));
        Button pYap = pillButon("Yapılacak", () -> durumFiltrele(GorevDurumu.YAPILACAK));
        Button pDevam = pillButon("Devam Ediyor", () -> durumFiltrele(GorevDurumu.DEVAM_EDIYOR));
        Button pTamam = pillButon("Tamamlandı", () -> durumFiltrele(GorevDurumu.TAMAMLANDI));
        Button pGec = pillButon("Gecikti", this::gecikenleriFiltrele);
        aktifPillSec(pTumu);

        Button btnOncelik = koyuButon("Önceliğe Göre", () -> {
            tabloyuGuncelle(filtreliSirala(true));
            lblBilgi.setText("Önceliğe göre sıralandı.");
        });
        Button btnTarih = koyuButon("Tarihe Göre", () -> {
            tabloyuGuncelle(filtreliSirala(false));
            lblBilgi.setText("Teslim tarihine göre sıralandı.");
        });

        Region bos = new Region();
        HBox.setHgrow(bos, Priority.ALWAYS);
        HBox filtreSatiri = new HBox(8, pTumu, pYap, pDevam, pTamam, pGec, bos, btnOncelik, btnTarih);
        filtreSatiri.setAlignment(Pos.CENTER_LEFT);

        // 4 KPI Kartı (Canva tasarımındaki 4'lü üst bar)
        HBox kpiSatiri = new HBox(12,
                kpiKart("Toplam Görev", lblKpiToplam, "#FFFFFF"),
                kpiKart("Devam Ediyor", lblKpiDevam, "#38BDF8"),
                kpiKart("Tamamlandı", lblKpiTamam, "#2DD4BF"),
                kpiKart("Geciken", lblKpiGeciken, "#F87171")
        );

        // Sol Tablo Kartı + Sağ Halka Grafik Kartı
        tabloHazirla();
        lblBilgi.getStyleClass().add("muted-text");
        VBox tabloKarti = new VBox(10, tablo, lblBilgi);
        tabloKarti.getStyleClass().add("dark-card");
        VBox.setVgrow(tablo, Priority.ALWAYS);
        HBox.setHgrow(tabloKarti, Priority.ALWAYS);

        VBox grafikKarti = new VBox(14);
        grafikKarti.getStyleClass().add("dark-card");
        grafikKarti.setPrefWidth(250);
        grafikKarti.setMinWidth(235);
        grafikKarti.setAlignment(Pos.TOP_CENTER);

        Label lGrafikBas = new Label("Tamamlanma Oranı");
        lGrafikBas.getStyleClass().add("card-title");

        lblHalkaYuzde.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 24px; -fx-font-weight: bold;");
        Label lAlt = new Label("tamamlandı");
        lAlt.getStyleClass().add("muted-text");
        VBox halkaOrta = new VBox(0, lblHalkaYuzde, lAlt);
        halkaOrta.setAlignment(Pos.CENTER);
        StackPane halkaKutu = new StackPane(halkaCanvas, halkaOrta);

        VBox lejant = new VBox(8,
                lejantSatiri("#2DD4BF", lblLegTamam),
                lejantSatiri("#38BDF8", lblLegDevam),
                lejantSatiri("#94A3B8", lblLegYapilacak),
                lejantSatiri("#F87171", lblLegGeciken)
        );
        lejant.setPadding(new Insets(4, 4, 0, 4));
        grafikKarti.getChildren().addAll(lGrafikBas, halkaKutu, lejant);

        HBox ortaBolum = new HBox(14, tabloKarti, grafikKarti);
        VBox.setVgrow(ortaBolum, Priority.ALWAYS);

        ana.getChildren().addAll(baslikSatir, filtreSatiri, kpiSatiri, ortaBolum);
        return ana;
    }

    private VBox kpiKart(String baslik, Label deger, String renkHex) {
        VBox kart = new VBox(4);
        kart.getStyleClass().add("dark-card");
        HBox.setHgrow(kart, Priority.ALWAYS);
        Label l = new Label(baslik);
        l.getStyleClass().add("card-title");
        deger.getStyleClass().add("card-big-num");
        deger.setStyle("-fx-text-fill: " + renkHex + ";");
        kart.getChildren().addAll(l, deger);
        return kart;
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
        gc.setStroke(Color.web("#222D37"));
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
        lblHalkaYuzde.setText("%" + (int) Math.round((double) tamam * 100.0 / toplam));
    }

    // --- SAYFA 3: PROJE, EKİP ÜYESİ VE SORUMLU YÖNETİMİ ---
    private VBox yonetimSayfasiOlustur() {
        VBox ana = new VBox(16);
        ana.getStyleClass().add("main-area");

        Label lBaslik = new Label("Proje, Ekip Üyesi ve Sorumlu Yönetimi");
        lBaslik.getStyleClass().add("page-title");

        TextField tfP = new TextField(); tfP.getStyleClass().add("dark-input"); tfP.setPromptText("Yeni proje adı...");
        Button btnP = new Button("Ekle"); btnP.getStyleClass().add("btn-amber");
        btnP.setOnAction(e -> {
            String ad = tfP.getText().trim();
            if (!ad.isEmpty()) { grup.projeEkle(ad); tfP.clear(); listeleriYenile(); }
        });
        VBox pKart = yonetimKarti("Projeler", tfP, btnP, lstProjeler, null);

        TextField tfU = new TextField(); tfU.getStyleClass().add("dark-input"); tfU.setPromptText("Yeni ekip üyesi...");
        Button btnU = new Button("Ekle"); btnU.getStyleClass().add("btn-amber");
        btnU.setOnAction(e -> {
            String ad = tfU.getText().trim();
            if (!ad.isEmpty()) { grup.uyeEkle(ad); tfU.clear(); listeleriYenile(); }
        });
        Button btnUSil = new Button("Seçili Üyeyi Sil"); btnUSil.getStyleClass().add("btn-danger-dark"); btnUSil.setMaxWidth(Double.MAX_VALUE);
        btnUSil.setOnAction(e -> {
            GrupUyesi u = lstUyeler.getSelectionModel().getSelectedItem();
            if (u == null) return;
            if (!grup.uyeSil(u.getUyeNo())) uyari("Üye Silinemedi", "Üzerinde görev bulunan ekip üyesi silinemez.");
            else listeleriYenile();
        });
        VBox uKart = yonetimKarti("Ekip Üyeleri", tfU, btnU, lstUyeler, btnUSil);

        TextField tfS = new TextField(); tfS.getStyleClass().add("dark-input"); tfS.setPromptText("Yeni sorumlu...");
        Button btnS = new Button("Ekle"); btnS.getStyleClass().add("btn-amber");
        btnS.setOnAction(e -> {
            String ad = tfS.getText().trim();
            if (!ad.isEmpty()) { grup.sorumluEkle(ad); tfS.clear(); listeleriYenile(); }
        });
        Button btnSSil = new Button("Seçili Sorumluyu Sil"); btnSSil.getStyleClass().add("btn-danger-dark"); btnSSil.setMaxWidth(Double.MAX_VALUE);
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
        Label bos = new Label("Bu görünümde görev bulunmuyor.");
        bos.getStyleClass().add("muted-text");
        tablo.setPlaceholder(bos);

        TableColumn<Gorev, Integer> cNo = new TableColumn<>("No");
        cNo.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getGorevNo()));
        cNo.setMaxWidth(48);

        TableColumn<Gorev, String> cAd = new TableColumn<>("Görev Adı / Açıklama");
        cAd.setCellValueFactory(d -> {
            Gorev g = d.getValue();
            String metin = g.getGorevAdi() + (g.getAciklama().isEmpty() ? "" : " — " + g.getAciklama());
            return new SimpleStringProperty(metin);
        });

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
                if (empty || item == null) { setText(null); setStyle(""); }
                else if (item.startsWith("1")) { setText("● Yüksek"); setStyle("-fx-text-fill: #F87171; -fx-font-weight: bold;"); }
                else if (item.startsWith("2")) { setText("● Orta"); setStyle("-fx-text-fill: #2DD4BF; -fx-font-weight: bold;"); }
                else { setText("● Düşük"); setStyle("-fx-text-fill: #94A3B8;"); }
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
                if (empty || durum == null) { setGraphic(null); return; }
                Label rozet = new Label(durum);
                rozet.getStyleClass().add("badge");
                if ("Tamamlandı".equals(durum)) rozet.getStyleClass().add("badge-done");
                else if ("Devam Ediyor".equals(durum)) rozet.getStyleClass().add("badge-progress");
                else if ("Gecikti".equals(durum)) rozet.getStyleClass().add("badge-late");
                else rozet.getStyleClass().add("badge-todo");
                setGraphic(rozet);
            }
        });

        // Satır içi hızlı İşlemler sütunu (Düzenle / Sil)
        TableColumn<Gorev, Void> cIslemler = new TableColumn<>("İşlemler");
        cIslemler.setMinWidth(115);
        cIslemler.setMaxWidth(125);
        cIslemler.setCellFactory(col -> new TableCell<Gorev, Void>() {
            private final Button bDuz = new Button("Düzenle");
            private final Button bSil = new Button("Sil");
            private final HBox kutu = new HBox(6, bDuz, bSil);
            {
                bDuz.getStyleClass().add("row-action-btn");
                bSil.getStyleClass().add("row-delete-btn");
                kutu.setAlignment(Pos.CENTER_LEFT);
                bDuz.setOnAction(e -> gorevDuzenleAc(getTableView().getItems().get(getIndex())));
                bSil.setOnAction(e -> {
                    Gorev g = getTableView().getItems().get(getIndex());
                    grup.gorevSil(g.getGorevNo());
                    tabloyuGuncelle(aktifKaynakGorevler());
                    lblBilgi.setText("Görev #" + g.getGorevNo() + " ve eski kayıtları silindi.");
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : kutu);
            }
        });

        tablo.getColumns().addAll(cNo, cAd, cUye, cSorumlu, cOncelik, cTarih, cDurum, cIslemler);

        tablo.setRowFactory(tv -> {
            TableRow<Gorev> row = new TableRow<>();
            ContextMenu menu = new ContextMenu();
            MenuItem m1 = new MenuItem("Yapılacak Yap");
            m1.setOnAction(e -> hizliDurum(row.getItem(), GorevDurumu.YAPILACAK));
            MenuItem m2 = new MenuItem("Devam Ediyor Yap");
            m2.setOnAction(e -> hizliDurum(row.getItem(), GorevDurumu.DEVAM_EDIYOR));
            MenuItem m3 = new MenuItem("Tamamlandı Yap");
            m3.setOnAction(e -> hizliDurum(row.getItem(), GorevDurumu.TAMAMLANDI));
            menu.getItems().addAll(m1, m2, m3);

            row.emptyProperty().addListener((o, w, empty) -> row.setContextMenu(empty ? null : menu));
            row.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !row.isEmpty()) gorevDuzenleAc(row.getItem());
            });
            return row;
        });
    }

    private Gorev[] aktifKaynakGorevler() {
        return (seciliProje != null) ? grup.projeyeGoreGorevler(seciliProje.getProjeNo()) : grup.getTumGorevler();
    }

    private Gorev[] filtreliSirala(boolean onceligeGore) {
        Gorev[] tumSirali = onceligeGore ? grup.onceligeGoreSirala() : grup.teslimTarihineGoreSirala();
        if (seciliProje == null) return tumSirali;
        int sayac = 0;
        for (Gorev g : tumSirali) {
            if (g.getProje() != null && g.getProje().getProjeNo() == seciliProje.getProjeNo()) sayac++;
        }
        Gorev[] sonuc = new Gorev[sayac];
        int k = 0;
        for (Gorev g : tumSirali) {
            if (g.getProje() != null && g.getProje().getProjeNo() == seciliProje.getProjeNo()) sonuc[k++] = g;
        }
        return sonuc;
    }

    private void durumFiltrele(GorevDurumu hedef) {
        Gorev[] kaynak = aktifKaynakGorevler();
        int sayac = 0;
        for (Gorev g : kaynak) {
            if (!g.gecikmisMi() && g.getGorevDurumu() == hedef) sayac++;
        }
        Gorev[] sonuc = new Gorev[sayac];
        int k = 0;
        for (Gorev g : kaynak) {
            if (!g.gecikmisMi() && g.getGorevDurumu() == hedef) sonuc[k++] = g;
        }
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

    private void hizliDurum(Gorev g, GorevDurumu d) {
        if (g == null) return;
        grup.gorevBilgileriniGuncelle(g.getGorevNo(), g.getAciklama(), g.getEkipUyesi(), g.getSorumlu(), g.getOncelik(), g.getTeslimTarihi(), d);
        tabloyuGuncelle(aktifKaynakGorevler());
        lblBilgi.setText("Görev #" + g.getGorevNo() + " durumu '" + d + "' yapıldı.");
    }

    private void sayfaDegistir(VBox hedef) {
        anaSayfa.setVisible(hedef == anaSayfa);
        gorevSayfasi.setVisible(hedef == gorevSayfasi);
        yonetimSayfasi.setVisible(hedef == yonetimSayfasi);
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
        b.setOnAction(e -> { aktifPillSec(b); r.run(); });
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
        Gorev[] kaynak = aktifKaynakGorevler();
        if (seciliProje != null) grup.projeOzetiniGuncelle(seciliProje);

        int yap = 0, dev = 0, tam = 0, gec = 0;
        for (Gorev g : kaynak) {
            if (g.getGorevDurumu() == GorevDurumu.TAMAMLANDI) tam++;
            else if (g.gecikmisMi()) gec++;
            else if (g.getGorevDurumu() == GorevDurumu.DEVAM_EDIYOR) dev++;
            else yap++;
        }

        lblKpiToplam.setText(String.valueOf(kaynak.length));
        lblKpiDevam.setText(String.valueOf(dev));
        lblKpiTamam.setText(String.valueOf(tam));
        lblKpiGeciken.setText(String.valueOf(gec));

        lblLegTamam.setText("Tamamlandı: " + tam);
        lblLegDevam.setText("Devam Ediyor: " + dev);
        lblLegYapilacak.setText("Yapılacak: " + yap);
        lblLegGeciken.setText("Gecikti: " + gec);
        halkaCiz(tam, dev, yap, gec);

        if (btnGeriAl != null) btnGeriAl.setText("Geri Al (" + grup.undoSayisi() + ")");
    }

    private void yeniGorevAc() {
        if (grup.getProjeler().length == 0 || grup.getUyeler().length == 0 || grup.getSorumlular().length == 0) {
            uyari("Eksik Bilgi", "Görev oluşturmak için 'Proje & Kişiler' bölümünden en az 1 Proje, 1 Ekip Üyesi ve 1 Sorumlu ekleyin.");
            return;
        }

        Dialog<ButtonType> dlg = new Dialog<>();
        dlg.setTitle("Yeni Görev");
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialogStille(dlg);

        ComboBox<Proje> cbP = new ComboBox<>(FXCollections.observableArrayList(grup.getProjeler()));
        cbP.getStyleClass().add("dark-combo");
        if (seciliProje != null) cbP.setValue(seciliProje);
        else cbP.getSelectionModel().selectFirst();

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
            Proje hedefProje = cbP.getValue();
            grup.gorevEkle(hedefProje, ad, tfAcik.getText().trim(), dpT.getValue(),
                    GorevDurumu.YAPILACAK, cbO.getSelectionModel().getSelectedIndex() + 1,
                    cbU.getValue(), cbS.getValue());
            if (anaSayfa.isVisible()) projeKartlariniYenile();
            else tabloyuGuncelle(aktifKaynakGorevler());
            lblBilgi.setText("Görev eklendi: " + ad);
        }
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
            tabloyuGuncelle(aktifKaynakGorevler());
            lblBilgi.setText("Görev #" + g.getGorevNo() + " güncellendi.");
        }
    }

    private void geriAl() {
        String sonuc = grup.geriAl();
        if (sonuc == null) { uyari("Bilgi", "Geri alınacak durum değişikliği bulunmuyor."); return; }
        if (anaSayfa.isVisible()) projeKartlariniYenile();
        else tabloyuGuncelle(aktifKaynakGorevler());
        lblBilgi.setText(sonuc);
    }

    private void noIleAra() {
        String s = txtAraNo.getText().trim();
        if (s.isEmpty()) return;
        try {
            Gorev g = grup.gorevAra(Integer.parseInt(s));
            if (g != null) {
                seciliProje = null;
                sayfaDegistir(gorevSayfasi);
                lblDetayBaslik.setText("Arama Sonucu: #" + g.getGorevNo());
                tabloyuGuncelle(new Gorev[]{g});
            } else uyari("Bulunamadı", "#" + s + " numaralı görev bulunamadı.");
        } catch (NumberFormatException ex) {
            uyari("Uyarı", "Lütfen geçerli bir sayı girin.");
        }
    }

    private void uyeyeGore() {
        GrupUyesi u = cmbUyeFiltre.getValue();
        if (u == null) return;
        seciliProje = null;
        sayfaDegistir(gorevSayfasi);
        lblDetayBaslik.setText("Ekip Üyesi: " + u.getUyeAdi());
        tabloyuGuncelle(grup.uyeyeGoreGorevler(u.getUyeNo()));
    }

    private void sorumluyaGore() {
        GrupSorumlusu s = cmbSorumluFiltre.getValue();
        if (s == null) return;
        seciliProje = null;
        sayfaDegistir(gorevSayfasi);
        lblDetayBaslik.setText("Sorumlu: " + s.getSorumluAdi());
        tabloyuGuncelle(grup.sorumluyaGoreGorevler(s.getSorumluNo()));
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

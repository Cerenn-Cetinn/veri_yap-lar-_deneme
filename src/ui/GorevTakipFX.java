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
    private Proje seciliProje = null;
    private String projeFiltreModu = "TUMU";

    // Üst bar ve profil
    private final TextField txtArama = new TextField();
    private final Label lblProfilAd = new Label("Proje Yöneticisi");
    private final Label lblProfilAvatar = new Label("P");
    private Button btnUstUndo;

    // Sol menü dinamik alan
    private final VBox solUstKutu = new VBox(8);

    // Ana Sayfa (2.png) bileşenleri
    private final Label lblAnaProjeSayi = new Label("0");
    private final Label lblAnaGorevSayi = new Label("0");
    private final Label lblAnaIlerleme = new Label("0%");
    private final ProgressBar anaIlerlemeBar = new ProgressBar(0);
    private final Label lblAnaGeciken = new Label("0");
    private final FlowPane projeGrid = new FlowPane(16, 16);
    private Button pillTumProjeler;
    private Button pillAktifProjeler;
    private Button pillTamamProjeler;
    private Button pillGecikenProjeler;
    private Button aktifProjePill;

    // Proje Detay / Görev Yönetimi (1.png) bileşenleri
    private final Label lblDetayBaslik = new Label("Görev Yönetimi");
    private final Label lblDetayToplam = new Label("0");
    private final Label lblDetayDevam = new Label("0");
    private final Label lblDetayTamam = new Label("0");
    private final Label lblDetayGeciken = new Label("0");
    private final Label lblBilgi = new Label("Hazır.");

    private final Label lblArcYuzde = new Label("0%");
    private final Canvas arcCanvas = new Canvas(168, 120);
    private final Label lblLegTamam = new Label("Tamamlandı: 0");
    private final Label lblLegDevam = new Label("Devam Ediyor: 0");
    private final Label lblLegYap = new Label("Yapılacak: 0");
    private final Label lblLegGec = new Label("Geciken: 0");

    private final TableView<Gorev> tablo = new TableView<>();
    private Button btnKartUndo;
    private Button btnAltUndo;
    private Button aktifGorevPill;

    // Proje & Kişiler sayfası
    private final ListView<Proje> lstProjeler = new ListView<>();
    private final ListView<GrupUyesi> lstUyeler = new ListView<>();
    private final ListView<GrupSorumlusu> lstSorumlular = new ListView<>();

    private final StackPane sayfaAlani = new StackPane();
    private VBox anaSayfa;
    private VBox detaySayfasi;
    private VBox yonetimSayfasi;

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
        detaySayfasi = detaySayfasiOlustur();
        yonetimSayfasi = yonetimSayfasiOlustur();
        sayfaAlani.getChildren().addAll(anaSayfa, detaySayfasi, yonetimSayfasi);
        kok.setCenter(sayfaAlani);

        Scene sahne = new Scene(kok, 1340, 810);
        if (cssYolu != null) sahne.getStylesheets().add(cssYolu);

        stage.setTitle("Öğrenci Proje ve Görev Takip Sistemi");
        stage.setMinWidth(1100);
        stage.setMinHeight(680);
        stage.setScene(sahne);
        stage.setOnCloseRequest(e -> grup.verileriKaydet());
        stage.show();

        listeleriYenile();
        anaSayfayiAc();
    }

    // --- ÜST BAR ---
    private HBox ustBarOlustur() {
        HBox bar = new HBox(14);
        bar.getStyleClass().add("top-bar");
        bar.setAlignment(Pos.CENTER_LEFT);

        Region solBos = new Region();
        solBos.setPrefWidth(205);

        txtArama.getStyleClass().add("search-box");
        txtArama.setPromptText("Proje, görev no, sorumlu, durum veya geciken görev ara...");
        txtArama.setPrefWidth(430);
        txtArama.setOnAction(e -> akilliAra());

        Button btnAra = koyuButon("Ara", this::akilliAra);

        Region ortaBos = new Region();
        HBox.setHgrow(ortaBos, Priority.ALWAYS);

        btnUstUndo = koyuButon("Geri Al (0)", this::geriAl);

        Button btnYeni = new Button("+ Yeni Görev");
        btnYeni.getStyleClass().add("btn-turkuaz");
        btnYeni.setOnAction(e -> yeniGorevAc());

        // Profil kartı (tıklanarak kullanıcı adı değiştirilebilir)
        lblProfilAvatar.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 13px;");
        StackPane avatar = new StackPane(lblProfilAvatar);
        avatar.getStyleClass().add("profile-avatar");

        lblProfilAd.setStyle("-fx-text-fill: #F8FAFC; -fx-font-weight: bold; -fx-font-size: 12.5px;");
        Label lblRol = new Label("Öğrenci Grubu");
        lblRol.setStyle("-fx-text-fill: #7B8BA0; -fx-font-size: 10.5px;");
        HBox profil = new HBox(10, avatar, new VBox(1, lblProfilAd, lblRol));
        profil.getStyleClass().add("profile-chip");
        profil.setAlignment(Pos.CENTER_LEFT);
        profil.setOnMouseClicked(e -> {
            TextInputDialog dlg = new TextInputDialog(lblProfilAd.getText());
            dlg.setTitle("Profil Adı");
            dlg.setHeaderText(null);
            dlg.setContentText("Kullanıcı adı:");
            dialogStille(dlg);
            dlg.showAndWait().map(String::trim).filter(s -> !s.isEmpty()).ifPresent(ad -> {
                lblProfilAd.setText(ad);
                lblProfilAvatar.setText(ad.substring(0, 1).toUpperCase());
            });
        });

        bar.getChildren().addAll(solBos, txtArama, btnAra, ortaBos, btnUstUndo, btnYeni, profil);
        return bar;
    }

    // --- SOL MENÜ ---
    private VBox solMenuOlustur() {
        VBox sol = new VBox(10);
        sol.getStyleClass().add("sidebar");
        sol.setPrefWidth(226);

        Button btnYonetim = new Button("Proje & Kişiler");
        btnYonetim.getStyleClass().add("nav-btn");
        btnYonetim.setMaxWidth(Double.MAX_VALUE);
        btnYonetim.setOnAction(e -> yonetimSayfasiniAc());

        Button btnTumGorevler = new Button("Tüm Görevler");
        btnTumGorevler.getStyleClass().add("nav-btn");
        btnTumGorevler.setMaxWidth(Double.MAX_VALUE);
        btnTumGorevler.setOnAction(e -> {
            seciliProje = null;
            solMenuyuGuncelle(false);
            sayfaDegistir(detaySayfasi);
            lblDetayBaslik.setText("Görev Yönetimi — Tüm Projeler");
            tabloyuGuncelle(grup.getTumGorevler());
        });

        Region altBosluk = new Region();
        VBox.setVgrow(altBosluk, Priority.ALWAYS);

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("tr-TR"));
        Label lBugun = new Label("Bugün:");
        lBugun.getStyleClass().add("date-label-small");
        Label lTarih = new Label(LocalDate.now().format(fmt));
        lTarih.getStyleClass().add("date-label-main");
        VBox tarihKarti = new VBox(2, lBugun, lTarih);
        tarihKarti.getStyleClass().add("date-card");

        sol.getChildren().addAll(solUstKutu, btnTumGorevler, btnYonetim, altBosluk, tarihKarti);
        return sol;
    }

    private void solMenuyuGuncelle(boolean anaSayfada) {
        solUstKutu.getChildren().clear();
        if (anaSayfada) {
            Button btnAna = new Button("Tüm Projeler (Ana Sayfa)");
            btnAna.getStyleClass().add("sidebar-active-pill");
            btnAna.setMaxWidth(Double.MAX_VALUE);
            btnAna.setOnAction(e -> anaSayfayiAc());
            solUstKutu.getChildren().add(btnAna);
        } else {
            if (seciliProje != null) {
                Label lProje = new Label(seciliProje.getProjeAdi() + " projesi");
                lProje.getStyleClass().add("sidebar-project-title");
                lProje.setWrapText(true);
                VBox kutu = new VBox(lProje);
                kutu.getStyleClass().add("sidebar-project-box");
                solUstKutu.getChildren().add(kutu);
            }
            Button btnGeri = new Button("← Tüm Projeler (Ana Sayfa)");
            btnGeri.getStyleClass().add("nav-btn");
            btnGeri.setMaxWidth(Double.MAX_VALUE);
            btnGeri.setOnAction(e -> anaSayfayiAc());
            solUstKutu.getChildren().add(btnGeri);
        }
    }

    // --- EKRAN 1 (2.png): ANA SAYFA - PROJE VE EKİP YÖNETİM MERKEZİ ---
    private VBox anaSayfaOlustur() {
        VBox ana = new VBox(14);
        ana.getStyleClass().add("main-area");

        Label lBaslik = new Label("Proje ve Ekip Yönetim Merkezi");
        lBaslik.getStyleClass().add("page-title");
        Label lAlt = new Label("Öğrenci Proje ve Görev Takip Sistemi");
        lAlt.getStyleClass().add("muted-text");
        VBox baslikBlok = new VBox(2, lBaslik, lAlt);

        // Filtre hapları + Yeni Proje Ekle
        pillTumProjeler = projePill("Tüm Projeler (0)", "TUMU");
        pillAktifProjeler = projePill("Aktif Çalışmalar (0)", "AKTIF");
        pillTamamProjeler = projePill("Tamamlanan (0)", "TAMAM");
        pillGecikenProjeler = projePill("Geciken / Kritik (0)", "GECIKEN");
        aktifProjePillSec(pillTumProjeler);

        Button btnYeniProje = koyuButon("+ Yeni Proje Ekle", this::hizliProjeEkle);

        Region r1 = new Region();
        HBox.setHgrow(r1, Priority.ALWAYS);
        HBox filtreBar = new HBox(8, pillTumProjeler, pillAktifProjeler, pillTamamProjeler, pillGecikenProjeler, r1, btnYeniProje);
        filtreBar.setAlignment(Pos.CENTER_LEFT);

        // 4 Koyu Özet Kartı (2.png)
        VBox k1 = anaKpiKart("Toplam Proje Grubu", lblAnaProjeSayi, "#2DD4BF", null);
        VBox k2 = anaKpiKart("Toplam Görev", lblAnaGorevSayi, "#38BDF8", null);
        anaIlerlemeBar.setMaxWidth(Double.MAX_VALUE);
        VBox k3 = anaKpiKart("Genel İlerleme", lblAnaIlerleme, "#38BDF8", anaIlerlemeBar);
        VBox k4 = anaKpiKart("Geciken Proje/Görev", lblAnaGeciken, "#F87171", null);
        HBox kpiSatir = new HBox(12, k1, k2, k3, k4);

        Label lTumBaslik = new Label("TÜM PROJELER");
        lTumBaslik.getStyleClass().add("section-header");

        projeGrid.setPadding(new Insets(4, 2, 16, 2));
        ScrollPane sp = new ScrollPane(projeGrid);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background-color: transparent; -fx-background: #0D1117;");
        VBox.setVgrow(sp, Priority.ALWAYS);

        ana.getChildren().addAll(baslikBlok, filtreBar, kpiSatir, lTumBaslik, sp);
        return ana;
    }

    private VBox anaKpiKart(String baslik, Label deger, String renkHex, ProgressBar opsiyonelBar) {
        VBox kart = new VBox(6);
        kart.getStyleClass().add("kpi-dark-card");
        HBox.setHgrow(kart, Priority.ALWAYS);

        deger.getStyleClass().add("card-big-num");
        deger.setStyle("-fx-text-fill: " + renkHex + ";");
        Label l = new Label(baslik);
        l.getStyleClass().add("muted-text");

        kart.getChildren().addAll(deger, l);
        if (opsiyonelBar != null) kart.getChildren().add(opsiyonelBar);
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
        if (aktifProjePill != null) aktifProjePill.getStyleClass().remove("pill-tab-active");
        aktifProjePill = b;
        if (aktifProjePill != null && !aktifProjePill.getStyleClass().contains("pill-tab-active")) {
            aktifProjePill.getStyleClass().add("pill-tab-active");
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

        int aktifProjeSayisi = 0, tamamProjeSayisi = 0, gecikenProjeSayisi = 0;
        int toplamTamam = 0, toplamGeciken = 0;

        for (Gorev g : tumGorevler) {
            if (g.getGorevDurumu() == GorevDurumu.TAMAMLANDI) toplamTamam++;
            else if (g.gecikmisMi()) toplamGeciken++;
        }

        for (Proje p : projeler) {
            grup.projeOzetiniGuncelle(p);
            if (p.getProjeDurumu() == ProjeDurumu.TAMAMLANDI) tamamProjeSayisi++;
            else aktifProjeSayisi++;
            if (projedeGecikenVarMi(p)) gecikenProjeSayisi++;
        }

        double genelOran = (tumGorevler.length == 0) ? 0.0 : ((double) toplamTamam / tumGorevler.length);
        lblAnaProjeSayi.setText(String.valueOf(projeler.length));
        lblAnaGorevSayi.setText(String.valueOf(tumGorevler.length));
        lblAnaIlerleme.setText((int) Math.round(genelOran * 100) + "%");
        anaIlerlemeBar.setProgress(genelOran);
        lblAnaGeciken.setText(String.valueOf(toplamGeciken));

        pillTumProjeler.setText("Tüm Projeler (" + projeler.length + ")");
        pillAktifProjeler.setText("Aktif Çalışmalar (" + aktifProjeSayisi + ")");
        pillTamamProjeler.setText("Tamamlanan (" + tamamProjeSayisi + ")");
        pillGecikenProjeler.setText("Geciken / Kritik (" + gecikenProjeSayisi + ")");
        undoSayaciniGuncelle();

        projeGrid.getChildren().clear();
        int gosterilen = 0;
        for (Proje p : projeler) {
            if ("AKTIF".equals(projeFiltreModu) && p.getProjeDurumu() == ProjeDurumu.TAMAMLANDI) continue;
            if ("TAMAM".equals(projeFiltreModu) && p.getProjeDurumu() != ProjeDurumu.TAMAMLANDI) continue;
            if ("GECIKEN".equals(projeFiltreModu) && !projedeGecikenVarMi(p)) continue;
            projeGrid.getChildren().add(projeKartiOlustur(p));
            gosterilen++;
        }

        if (gosterilen == 0) {
            VBox bos = new VBox(10);
            bos.getStyleClass().add("dark-card");
            bos.setPrefWidth(420);
            Label l1 = new Label(projeler.length == 0 ? "Henüz proje eklenmedi" : "Bu filtreye uyan proje yok");
            l1.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 15px; -fx-font-weight: bold;");
            Label l2 = new Label("Yeni proje ekleyerek görev ve ekip yönetimine başlayabilirsiniz.");
            l2.getStyleClass().add("muted-text");
            Button b = new Button("+ Yeni Proje Ekle");
            b.getStyleClass().add("btn-turkuaz");
            b.setOnAction(e -> hizliProjeEkle());
            bos.getChildren().addAll(l1, l2, b);
            projeGrid.getChildren().add(bos);
        }
    }

    private boolean projedeGecikenVarMi(Proje p) {
        for (Gorev g : grup.projeyeGoreGorevler(p.getProjeNo())) {
            if (g.gecikmisMi()) return true;
        }
        return false;
    }

    private VBox projeKartiOlustur(Proje p) {
        Gorev[] liste = grup.projeyeGoreGorevler(p.getProjeNo());
        int tamam = 0;
        String ilkSorumlu = "Sorumlu atanmadı";
        for (Gorev g : liste) {
            if (g.getGorevDurumu() == GorevDurumu.TAMAMLANDI) tamam++;
            if (ilkSorumlu.equals("Sorumlu atanmadı") && g.getSorumlu() != null) {
                ilkSorumlu = g.getSorumlu().getSorumluAdi();
            }
        }
        double oran = (liste.length == 0) ? 0.0 : ((double) tamam / liste.length);
        int yuzde = (int) Math.round(oran * 100);

        VBox kart = new VBox(10);
        kart.getStyleClass().add("project-card");
        kart.setPrefWidth(320);

        Label lBaslik = new Label("P#" + p.getProjeNo() + " • " + p.getProjeAdi());
        lBaslik.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 15.5px; -fx-font-weight: bold;");
        lBaslik.setWrapText(true);

        Label lAlt = new Label(p.getProjeDurumu().getEtiket() + " • " + ilkSorumlu);
        lAlt.getStyleClass().add("muted-text");

        Label lYuzde = new Label(yuzde + "% Tamamlandı");
        lYuzde.setStyle("-fx-text-fill: #E2E8F0; -fx-font-size: 12px; -fx-font-weight: bold;");

        ProgressBar pb = new ProgressBar(oran);
        pb.setMaxWidth(Double.MAX_VALUE);
        if (yuzde == 100 && liste.length > 0) pb.getStyleClass().add("progress-green");

        Label lGorev = new Label(liste.length + " Görev");
        lGorev.getStyleClass().add("muted-text");

        kart.getChildren().addAll(lBaslik, lAlt, lYuzde, pb, lGorev);
        kart.setOnMouseClicked(e -> projeyiAc(p));
        return kart;
    }

    private void projeyiAc(Proje p) {
        seciliProje = p;
        solMenuyuGuncelle(false);
        sayfaDegistir(detaySayfasi);
        lblDetayBaslik.setText("Görev Yönetimi — " + p.getProjeAdi());
        tabloyuGuncelle(grup.projeyeGoreGorevler(p.getProjeNo()));
        lblBilgi.setText(p.getProjeAdi() + " projesi açıldı.");
    }

    // --- EKRAN 2 (1.png): PROJE DETAY / GÖREV YÖNETİMİ ---
    private VBox detaySayfasiOlustur() {
        VBox ana = new VBox(14);
        ana.getStyleClass().add("main-area");

        lblDetayBaslik.getStyleClass().add("page-title");

        // Filtre hapları + Sıralama (1.png üst şerit)
        Button pTumu = gorevPill("Tümü", () -> tabloyuGuncelle(aktifKaynakGorevler()));
        Button pYap = gorevPill("Yapılacak", () -> durumFiltrele(GorevDurumu.YAPILACAK));
        Button pDev = gorevPill("Devam Ediyor", () -> durumFiltrele(GorevDurumu.DEVAM_EDIYOR));
        Button pTam = gorevPill("Tamamlandı", () -> durumFiltrele(GorevDurumu.TAMAMLANDI));
        Button pGec = gorevPill("Gecikti", this::gecikenleriFiltrele);
        aktifGorevPillSec(pTumu);

        Button btnOnc = koyuButon("Önceliğe Göre", () -> {
            tabloyuGuncelle(filtreliSirala(true));
            lblBilgi.setText("Önceliğe göre sıralandı.");
        });
        Button btnTar = koyuButon("Tarihe Göre", () -> {
            tabloyuGuncelle(filtreliSirala(false));
            lblBilgi.setText("Teslim tarihine göre sıralandı.");
        });

        Region r1 = new Region();
        HBox.setHgrow(r1, Priority.ALWAYS);
        HBox ustFiltre = new HBox(8, pTumu, pYap, pDev, pTam, pGec, r1, btnOnc, btnTar);
        ustFiltre.setAlignment(Pos.CENTER_LEFT);

        // 4 Beyaz KPI Kartı (1.png'deki açık turkuaz şerit içinde 4 kart)
        HBox beyazKartlar = new HBox(14,
                beyazKpiKart("Toplam görev", lblDetayToplam, "#0F172A", "#E2E8F0"),
                beyazKpiKart("Devam ediyor", lblDetayDevam, "#1D4ED8", "#DBEAFE"),
                beyazKpiKart("Tamamlandı", lblDetayTamam, "#059669", "#D1FAE5"),
                beyazKpiKart("Geciken", lblDetayGeciken, "#DC2626", "#FEE2E2")
        );
        beyazKartlar.getStyleClass().add("kpi-light-strip");

        // Sol: Görev Listesi ve Durum Yönetimi Kartı (1.png)
        Label lTabloBaslik = new Label("Görev Listesi ve Durum Yönetimi");
        lTabloBaslik.setStyle("-fx-text-fill: #F8FAFC; -fx-font-size: 14.5px; -fx-font-weight: bold;");

        Button btnEkle = new Button("+ Görev Ekle");
        btnEkle.getStyleClass().add("btn-mavi");
        btnEkle.setOnAction(e -> yeniGorevAc());

        Button btnSirTar = koyuButon("Sırala: Teslim Tarihi", () -> tabloyuGuncelle(filtreliSirala(false)));
        Button btnSirOnc = koyuButon("Sırala: Öncelik", () -> tabloyuGuncelle(filtreliSirala(true)));

        btnKartUndo = koyuButon("Geri Al (0)", this::geriAl);
        Label lUndoNot = new Label("Son durum değişikliğini geri alır");
        lUndoNot.getStyleClass().add("muted-text");

        Region r2 = new Region();
        HBox.setHgrow(r2, Priority.ALWAYS);
        HBox kartUstBar = new HBox(8, btnEkle, btnSirTar, btnSirOnc, r2, btnKartUndo, lUndoNot);
        kartUstBar.setAlignment(Pos.CENTER_LEFT);

        tabloHazirla();
        VBox.setVgrow(tablo, Priority.ALWAYS);

        btnAltUndo = koyuButon("Geri Al (Undo)", this::geriAl);
        Button btnSeciliSil = new Button("Seçili Görevi Sil");
        btnSeciliSil.getStyleClass().add("btn-danger-dark");
        btnSeciliSil.setOnAction(e -> seciliGoreviSil());
        Button btnYeniKaydet = new Button("Yeni Görev Kaydet");
        btnYeniKaydet.getStyleClass().add("btn-mavi");
        btnYeniKaydet.setOnAction(e -> yeniGorevAc());

        Region r3 = new Region();
        HBox.setHgrow(r3, Priority.ALWAYS);
        lblBilgi.getStyleClass().add("muted-text");
        HBox kartAltBar = new HBox(8, btnAltUndo, lblBilgi, r3, btnSeciliSil, btnYeniKaydet);
        kartAltBar.setAlignment(Pos.CENTER_LEFT);

        VBox tabloKarti = new VBox(10, lTabloBaslik, kartUstBar, tablo, kartAltBar);
        tabloKarti.getStyleClass().add("dark-card");
        HBox.setHgrow(tabloKarti, Priority.ALWAYS);

        // Sağ: Tamamlanma Oranı Yarım Halka Grafik Kartı (1.png)
        VBox grafikKarti = new VBox(12);
        grafikKarti.getStyleClass().add("dark-card");
        grafikKarti.setPrefWidth(245);
        grafikKarti.setMinWidth(235);
        grafikKarti.setAlignment(Pos.TOP_CENTER);

        Label lG = new Label("Tamamlanma Oranı");
        lG.getStyleClass().add("card-title");

        lblArcYuzde.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 26px; -fx-font-weight: bold;");
        StackPane arcKutu = new StackPane(arcCanvas, lblArcYuzde);
        StackPane.setAlignment(lblArcYuzde, Pos.BOTTOM_CENTER);
        StackPane.setMargin(lblArcYuzde, new Insets(0, 0, 18, 0));

        VBox lejant = new VBox(8,
                lejantSatiri("#2DD4BF", lblLegTamam),
                lejantSatiri("#38BDF8", lblLegDevam),
                lejantSatiri("#94A3B8", lblLegYap),
                lejantSatiri("#F87171", lblLegGec)
        );
        lejant.setPadding(new Insets(6, 4, 0, 4));
        grafikKarti.getChildren().addAll(lG, arcKutu, lejant);

        HBox altBolum = new HBox(14, tabloKarti, grafikKarti);
        VBox.setVgrow(altBolum, Priority.ALWAYS);

        ana.getChildren().addAll(lblDetayBaslik, ustFiltre, beyazKartlar, altBolum);
        return ana;
    }

    private HBox beyazKpiKart(String etiket, Label sayi, String renkHex, String ikonBgHex) {
        HBox kart = new HBox(12);
        kart.getStyleClass().add("kpi-white-card");
        kart.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(kart, Priority.ALWAYS);

        Region nokta = new Region();
        nokta.setPrefSize(12, 12);
        nokta.setMaxSize(12, 12);
        nokta.setStyle("-fx-background-color: " + renkHex + "; -fx-background-radius: 12;");
        StackPane ikon = new StackPane(nokta);
        ikon.setPrefSize(36, 36);
        ikon.setMinSize(36, 36);
        ikon.setStyle("-fx-background-color: " + ikonBgHex + "; -fx-background-radius: 10;");

        sayi.setStyle("-fx-text-fill: #0F172A; -fx-font-size: 22px; -fx-font-weight: bold;");
        Label l = new Label(etiket);
        l.setStyle("-fx-text-fill: #64748B; -fx-font-size: 12px;");

        kart.getChildren().addAll(ikon, new VBox(1, sayi, l));
        return kart;
    }

    private HBox lejantSatiri(String renkHex, Label etiket) {
        Region nokta = new Region();
        nokta.setPrefSize(9, 9);
        nokta.setMaxSize(9, 9);
        nokta.setStyle("-fx-background-color: " + renkHex + "; -fx-background-radius: 9;");
        etiket.setStyle("-fx-text-fill: #CBD5E1; -fx-font-size: 12px;");
        HBox s = new HBox(8, nokta, etiket);
        s.setAlignment(Pos.CENTER_LEFT);
        return s;
    }

    private void yarimHalkaCiz(int yuzde) {
        GraphicsContext gc = arcCanvas.getGraphicsContext2D();
        double w = arcCanvas.getWidth();
        double h = arcCanvas.getHeight();
        gc.clearRect(0, 0, w, h);

        double pad = 18;
        double d = w - pad * 2;
        gc.setLineWidth(14);
        gc.setLineCap(StrokeLineCap.ROUND);

        // Arka plan yayı (200 derece)
        gc.setStroke(Color.web("#222F3E"));
        gc.strokeArc(pad, pad, d, d, 190, -200, ArcType.OPEN);

        if (yuzde > 0) {
            gc.setStroke(Color.web("#2DD4BF"));
            gc.strokeArc(pad, pad, d, d, 190, -(200.0 * yuzde / 100.0), ArcType.OPEN);
        }
        lblArcYuzde.setText(yuzde + "%");
    }

    // --- EKRAN 3: PROJE & KİŞİLER YÖNETİMİ ---
    private VBox yonetimSayfasiOlustur() {
        VBox ana = new VBox(16);
        ana.getStyleClass().add("main-area");

        Label lBaslik = new Label("Proje, Ekip Üyesi ve Sorumlu Yönetimi");
        lBaslik.getStyleClass().add("page-title");

        TextField tfP = new TextField(); tfP.getStyleClass().add("dark-input"); tfP.setPromptText("Yeni proje adı...");
        Button btnP = new Button("Ekle"); btnP.getStyleClass().add("btn-turkuaz");
        btnP.setOnAction(e -> {
            String ad = tfP.getText().trim();
            if (!ad.isEmpty()) { grup.projeEkle(ad); tfP.clear(); listeleriYenile(); }
        });
        VBox pKart = yonetimKarti("Projeler", tfP, btnP, lstProjeler, null);

        TextField tfU = new TextField(); tfU.getStyleClass().add("dark-input"); tfU.setPromptText("Yeni ekip üyesi...");
        Button btnU = new Button("Ekle"); btnU.getStyleClass().add("btn-turkuaz");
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
        Button btnS = new Button("Ekle"); btnS.getStyleClass().add("btn-turkuaz");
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

    private void yonetimSayfasiniAc() {
        solMenuyuGuncelle(false);
        sayfaDegistir(yonetimSayfasi);
        listeleriYenile();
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

    // --- TABLO ---
    @SuppressWarnings("unchecked")
    private void tabloHazirla() {
        tablo.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        Label bos = new Label("Bu görünümde görev bulunmuyor.");
        bos.getStyleClass().add("muted-text");
        tablo.setPlaceholder(bos);

        TableColumn<Gorev, String> cNo = new TableColumn<>("No");
        cNo.setCellValueFactory(d -> new SimpleStringProperty("G-" + d.getValue().getGorevNo()));
        cNo.setMaxWidth(62);

        TableColumn<Gorev, String> cAd = new TableColumn<>("Görev Adı / Açıklama");
        cAd.setCellValueFactory(d -> {
            Gorev g = d.getValue();
            String s = g.getGorevAdi() + (g.getAciklama().isEmpty() ? "" : " — " + g.getAciklama());
            return new SimpleStringProperty(s);
        });

        TableColumn<Gorev, String> cSorumlu = new TableColumn<>("Sorumlu");
        cSorumlu.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getSorumlu() != null ? d.getValue().getSorumlu().getSorumluAdi() : "-"));

        TableColumn<Gorev, String> cUye = new TableColumn<>("Ekip Üyesi");
        cUye.setCellValueFactory(d -> new SimpleStringProperty(
                d.getValue().getEkipUyesi() != null ? d.getValue().getEkipUyesi().getUyeAdi() : "-"));

        TableColumn<Gorev, String> cOnc = new TableColumn<>("Öncelik");
        cOnc.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getOncelikMetni()));
        cOnc.setCellFactory(col -> new TableCell<Gorev, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setGraphic(null); return; }
                Label rozet = new Label(item.startsWith("1") ? "Yüksek" : (item.startsWith("2") ? "Orta" : "Düşük"));
                rozet.getStyleClass().add("badge");
                if (item.startsWith("1")) rozet.getStyleClass().add("badge-late");
                else if (item.startsWith("2")) rozet.getStyleClass().add("badge-high");
                else rozet.getStyleClass().add("badge-todo");
                setGraphic(rozet);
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

        TableColumn<Gorev, Void> cIslem = new TableColumn<>("İşlemler");
        cIslem.setMinWidth(115);
        cIslem.setMaxWidth(125);
        cIslem.setCellFactory(col -> new TableCell<Gorev, Void>() {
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
                    lblBilgi.setText("G-" + g.getGorevNo() + " silindi.");
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : kutu);
            }
        });

        tablo.getColumns().addAll(cNo, cAd, cSorumlu, cUye, cOnc, cTarih, cDurum, cIslem);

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

    // --- YARDIMCI İŞLEMLER ---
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
        String temizNo = q.toUpperCase().startsWith("G-") ? q.substring(2).trim() : q;
        try {
            int no = Integer.parseInt(temizNo);
            Gorev bulunan = grup.gorevAra(no);
            if (bulunan != null) {
                seciliProje = bulunan.getProje();
                solMenuyuGuncelle(false);
                sayfaDegistir(detaySayfasi);
                lblDetayBaslik.setText("Arama Sonucu: G-" + no);
                tabloyuGuncelle(new Gorev[]{bulunan});
                return;
            }
        } catch (NumberFormatException ignored) {
        }

        String kucuk = q.toLowerCase(Locale.forLanguageTag("tr-TR"));
        if (kucuk.contains("gecik")) {
            seciliProje = null;
            solMenuyuGuncelle(false);
            sayfaDegistir(detaySayfasi);
            lblDetayBaslik.setText("Arama: Geciken Görevler");
            tabloyuGuncelle(grup.gecikenGorevler());
            return;
        }

        Gorev[] tumu = grup.getTumGorevler();
        int sayac = 0;
        for (Gorev g : tumu) if (gorevEslesiyorMu(g, kucuk)) sayac++;
        Gorev[] sonuc = new Gorev[sayac];
        int k = 0;
        for (Gorev g : tumu) if (gorevEslesiyorMu(g, kucuk)) sonuc[k++] = g;

        seciliProje = null;
        solMenuyuGuncelle(false);
        sayfaDegistir(detaySayfasi);
        lblDetayBaslik.setText("Arama Sonucu: \"" + q + "\"");
        tabloyuGuncelle(sonuc);
    }

    private boolean gorevEslesiyorMu(Gorev g, String q) {
        Locale tr = Locale.forLanguageTag("tr-TR");
        if (g.getGorevAdi().toLowerCase(tr).contains(q)) return true;
        if (g.getAciklama().toLowerCase(tr).contains(q)) return true;
        if (g.getProje() != null && g.getProje().getProjeAdi().toLowerCase(tr).contains(q)) return true;
        if (g.getSorumlu() != null && g.getSorumlu().getSorumluAdi().toLowerCase(tr).contains(q)) return true;
        if (g.getEkipUyesi() != null && g.getEkipUyesi().getUyeAdi().toLowerCase(tr).contains(q)) return true;
        return g.getGosterimDurumu().toLowerCase(tr).contains(q);
    }

    private void hizliDurum(Gorev g, GorevDurumu d) {
        if (g == null) return;
        grup.gorevBilgileriniGuncelle(g.getGorevNo(), g.getAciklama(), g.getEkipUyesi(), g.getSorumlu(), g.getOncelik(), g.getTeslimTarihi(), d);
        tabloyuGuncelle(aktifKaynakGorevler());
        lblBilgi.setText("G-" + g.getGorevNo() + " durumu '" + d + "' yapıldı.");
    }

    private void seciliGoreviSil() {
        Gorev g = tablo.getSelectionModel().getSelectedItem();
        if (g == null) { uyari("Uyarı", "Silmek için tablodan bir görev seçin."); return; }
        grup.gorevSil(g.getGorevNo());
        tabloyuGuncelle(aktifKaynakGorevler());
        lblBilgi.setText("G-" + g.getGorevNo() + " ve eski kayıtları silindi.");
    }

    private void geriAl() {
        String sonuc = grup.geriAl();
        if (sonuc == null) { uyari("Bilgi", "Geri alınacak görev durumu değişikliği bulunmuyor."); return; }
        if (anaSayfa.isVisible()) anaSayfayiYenile();
        else tabloyuGuncelle(aktifKaynakGorevler());
        lblBilgi.setText(sonuc);
    }

    private void hizliProjeEkle() {
        TextInputDialog dlg = new TextInputDialog();
        dlg.setTitle("Yeni Proje Ekle");
        dlg.setHeaderText(null);
        dlg.setContentText("Proje adı:");
        dialogStille(dlg);
        dlg.showAndWait().map(String::trim).filter(s -> !s.isEmpty()).ifPresent(ad -> {
            grup.projeEkle(ad);
            listeleriYenile();
            anaSayfayiYenile();
        });
    }

    private void yeniGorevAc() {
        if (grup.getProjeler().length == 0 || grup.getUyeler().length == 0 || grup.getSorumlular().length == 0) {
            uyari("Eksik Bilgi", "Görev oluşturmak için 'Proje & Kişiler' bölümünden en az 1 Proje, 1 Ekip Üyesi ve 1 Sorumlu ekleyin.");
            return;
        }

        Dialog<ButtonType> dlg = new Dialog<>();
        dlg.setTitle("Yeni Görev Ekle");
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialogStille(dlg);

        ComboBox<Proje> cbP = new ComboBox<>(FXCollections.observableArrayList(grup.getProjeler()));
        cbP.getStyleClass().add("dark-combo");
        if (seciliProje != null) cbP.setValue(seciliProje);
        else cbP.getSelectionModel().selectFirst();

        TextField tfAd = new TextField(); tfAd.getStyleClass().add("dark-input");
        TextField tfAcik = new TextField(); tfAcik.getStyleClass().add("dark-input");
        ComboBox<GrupUyesi> cbU = new ComboBox<>(FXCollections.observableArrayList(grup.getUyeler()));
        cbU.getStyleClass().add("dark-combo"); cbU.getSelectionModel().selectFirst();
        ComboBox<GrupSorumlusu> cbS = new ComboBox<>(FXCollections.observableArrayList(grup.getSorumlular()));
        cbS.getStyleClass().add("dark-combo"); cbS.getSelectionModel().selectFirst();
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
            if (anaSayfa.isVisible()) anaSayfayiYenile();
            else tabloyuGuncelle(aktifKaynakGorevler());
            lblBilgi.setText("Görev kaydedildi: " + ad);
        }
    }

    private void gorevDuzenleAc(Gorev g) {
        if (g == null) return;

        Stage modal = new Stage();
        modal.initModality(javafx.stage.Modality.APPLICATION_MODAL);
        modal.setTitle("Görevi Düzenle");
        modal.setResizable(false);

        VBox kok = new VBox(0);
        kok.getStyleClass().add("modal-root");

        // Üst başlık
        Label lBas = new Label("Görevi Düzenle");
        lBas.getStyleClass().add("modal-title");
        Label lAlt = new Label("G-" + g.getGorevNo() + " numaralı görevin kriterlerini, sorumlusunu ve üyelerini güncelleyin.");
        lAlt.getStyleClass().add("muted-text");
        VBox baslikSol = new VBox(3, lBas, lAlt);

        Button btnKapat = new Button("✕");
        btnKapat.getStyleClass().add("nav-btn");
        btnKapat.setOnAction(e -> modal.close());

        Region rUst = new Region();
        HBox.setHgrow(rUst, Priority.ALWAYS);
        HBox header = new HBox(10, baslikSol, rUst, btnKapat);
        header.getStyleClass().add("modal-header");
        header.setAlignment(Pos.TOP_LEFT);

        // Form içeriği
        VBox form = new VBox(14);
        form.setPadding(new Insets(18, 22, 18, 22));

        // 1) Görev Adı
        Label lAd = new Label("Görev Adı");
        lAd.getStyleClass().add("field-label");
        TextField tfAd = new TextField(g.getGorevAdi());
        tfAd.getStyleClass().add("dark-input");
        VBox adBlok = new VBox(6, lAd, tfAd);

        // 2) Sorumlu | Ekip Üyesi
        Label lSor = new Label("Sorumlu");
        lSor.getStyleClass().add("field-label");
        ComboBox<GrupSorumlusu> cbS = new ComboBox<>(FXCollections.observableArrayList(grup.getSorumlular()));
        cbS.getStyleClass().add("dark-combo");
        cbS.setMaxWidth(Double.MAX_VALUE);
        cbS.setValue(g.getSorumlu());
        VBox sorBlok = new VBox(6, lSor, cbS);
        HBox.setHgrow(sorBlok, Priority.ALWAYS);

        Label lUye = new Label("Ekip Üyesi");
        lUye.getStyleClass().add("field-label");
        ComboBox<GrupUyesi> cbU = new ComboBox<>(FXCollections.observableArrayList(grup.getUyeler()));
        cbU.getStyleClass().add("dark-combo");
        cbU.setMaxWidth(Double.MAX_VALUE);
        cbU.setValue(g.getEkipUyesi());
        VBox uyeBlok = new VBox(6, lUye, cbU);
        HBox.setHgrow(uyeBlok, Priority.ALWAYS);

        HBox satir2 = new HBox(14, sorBlok, uyeBlok);

        // 3) Öncelik | Teslim Tarihi | Durum
        Label lOnc = new Label("Öncelik");
        lOnc.getStyleClass().add("field-label");
        ComboBox<String> cbO = new ComboBox<>(FXCollections.observableArrayList("Yüksek", "Orta", "Düşük"));
        cbO.getStyleClass().add("dark-combo");
        cbO.setMaxWidth(Double.MAX_VALUE);
        cbO.getSelectionModel().select(Math.max(0, Math.min(2, g.getOncelik() - 1)));
        VBox oncBlok = new VBox(6, lOnc, cbO);
        HBox.setHgrow(oncBlok, Priority.ALWAYS);

        Label lTar = new Label("Teslim Tarihi");
        lTar.getStyleClass().add("field-label");
        DatePicker dpT = new DatePicker(g.getTeslimTarihi());
        dpT.setMaxWidth(Double.MAX_VALUE);
        VBox tarBlok = new VBox(6, lTar, dpT);
        HBox.setHgrow(tarBlok, Priority.ALWAYS);

        Label lDur = new Label("Durum");
        lDur.getStyleClass().add("field-label");
        ComboBox<GorevDurumu> cbD = new ComboBox<>(FXCollections.observableArrayList(GorevDurumu.values()));
        cbD.getStyleClass().add("dark-combo");
        cbD.setMaxWidth(Double.MAX_VALUE);
        cbD.setValue(g.getGorevDurumu());
        VBox durBlok = new VBox(6, lDur, cbD);
        HBox.setHgrow(durBlok, Priority.ALWAYS);

        HBox satir3 = new HBox(12, oncBlok, tarBlok, durBlok);

        // 4) Grup Üyeleri chip kutusu (+ Üye Ekle / × çıkar)
        Label lUyelerBas = new Label("Ekip Üyeleri");
        lUyelerBas.getStyleClass().add("field-label");
        FlowPane chipAlani = new FlowPane(8, 8);
        chipAlani.getStyleClass().add("chip-box");
        Runnable chipleriYenile = new Runnable() {
            @Override
            public void run() {
                chipAlani.getChildren().clear();
                for (GrupUyesi u : grup.getUyeler()) {
                    Label uAd = new Label(u.getUyeAdi());
                    uAd.setStyle("-fx-text-fill: #E2E8F0; -fx-font-size: 11.5px;");
                    Button xBtn = new Button("×");
                    xBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #94A3B8; -fx-padding: 0 0 0 4; -fx-cursor: hand;");
                    xBtn.setOnAction(ev -> {
                        if (!grup.uyeSil(u.getUyeNo())) {
                            uyari("Üye Kaldırılamadı", "Üzerinde görev bulunan ekip üyesi silinemez.");
                        } else {
                            GrupUyesi sec = cbU.getValue();
                            cbU.setItems(FXCollections.observableArrayList(grup.getUyeler()));
                            if (sec != null && sec.getUyeNo() != u.getUyeNo()) cbU.setValue(sec);
                            else if (!cbU.getItems().isEmpty()) cbU.getSelectionModel().selectFirst();
                            listeleriYenile();
                            run();
                        }
                    });
                    HBox chip = new HBox(4, uAd, xBtn);
                    chip.getStyleClass().add("member-chip");
                    chip.setAlignment(Pos.CENTER_LEFT);
                    chipAlani.getChildren().add(chip);
                }
                Button btnUyeEkle = new Button("+ Üye Ekle");
                btnUyeEkle.getStyleClass().add("btn-dashed");
                btnUyeEkle.setOnAction(ev -> {
                    TextInputDialog td = new TextInputDialog();
                    td.setTitle("Yeni Ekip Üyesi");
                    td.setHeaderText(null);
                    td.setContentText("Ekip üyesi adı:");
                    dialogStille(td);
                    td.showAndWait().map(String::trim).filter(s -> !s.isEmpty()).ifPresent(ad -> {
                        GrupUyesi yeni = grup.uyeEkle(ad);
                        cbU.setItems(FXCollections.observableArrayList(grup.getUyeler()));
                        cbU.setValue(yeni);
                        listeleriYenile();
                        run();
                    });
                });
                chipAlani.getChildren().add(btnUyeEkle);
            }
        };
        chipleriYenile.run();

        Label lUyeIpucu = new Label("Ekip üyelerini ekleyin veya görevi olmayan üyeleri çıkarın.");
        lUyeIpucu.getStyleClass().add("muted-text");
        VBox chipBlok = new VBox(6, lUyelerBas, chipAlani, lUyeIpucu);

        // 5) Açıklama / Notlar
        Label lAcik = new Label("Açıklama / Notlar");
        lAcik.getStyleClass().add("field-label");
        TextArea taAcik = new TextArea(g.getAciklama());
        taAcik.setPromptText("Görevle ilgili ek notlar...");
        taAcik.setPrefRowCount(3);
        taAcik.setWrapText(true);
        taAcik.getStyleClass().add("dark-textarea");
        VBox acikBlok = new VBox(6, lAcik, taAcik);

        // Alt butonlar
        Button btnIptal = koyuButon("İptal", modal::close);
        Button btnKaydet = new Button("Değişiklikleri Kaydet");
        btnKaydet.getStyleClass().add("btn-mavi");
        btnKaydet.setOnAction(e -> {
            String yeniAd = tfAd.getText().trim();
            if (yeniAd.isEmpty() || dpT.getValue() == null || cbU.getValue() == null || cbS.getValue() == null) {
                uyari("Uyarı", "Görev adı, ekip üyesi, sorumlu ve teslim tarihi boş bırakılamaz.");
                return;
            }
            g.setGorevAdi(yeniAd);
            grup.gorevBilgileriniGuncelle(
                    g.getGorevNo(), taAcik.getText().trim(), cbU.getValue(), cbS.getValue(),
                    cbO.getSelectionModel().getSelectedIndex() + 1, dpT.getValue(), cbD.getValue()
            );
            tabloyuGuncelle(aktifKaynakGorevler());
            lblBilgi.setText("G-" + g.getGorevNo() + " güncellendi.");
            modal.close();
        });

        HBox footer = new HBox(10, btnIptal, btnKaydet);
        footer.setAlignment(Pos.CENTER_RIGHT);
        footer.setPadding(new Insets(4, 0, 0, 0));

        form.getChildren().addAll(adBlok, satir2, satir3, chipBlok, acikBlok, footer);
        kok.getChildren().addAll(header, form);

        Scene s = new Scene(kok, 560, 560);
        if (cssYolu != null) s.getStylesheets().add(cssYolu);
        modal.setScene(s);
        modal.showAndWait();
    }

    private void sayfaDegistir(VBox hedef) {
        anaSayfa.setVisible(hedef == anaSayfa);
        detaySayfasi.setVisible(hedef == detaySayfasi);
        yonetimSayfasi.setVisible(hedef == yonetimSayfasi);
    }

    private Button gorevPill(String metin, Runnable r) {
        Button b = new Button(metin);
        b.getStyleClass().add("pill-tab");
        b.setOnAction(e -> { aktifGorevPillSec(b); r.run(); });
        return b;
    }

    private void aktifGorevPillSec(Button b) {
        if (aktifGorevPill != null) aktifGorevPill.getStyleClass().remove("pill-tab-active");
        aktifGorevPill = b;
        if (aktifGorevPill != null && !aktifGorevPill.getStyleClass().contains("pill-tab-active")) {
            aktifGorevPill.getStyleClass().add("pill-tab-active");
        }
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
        lstProjeler.setItems(FXCollections.observableArrayList(grup.getProjeler()));
        lstUyeler.setItems(FXCollections.observableArrayList(grup.getUyeler()));
        lstSorumlular.setItems(FXCollections.observableArrayList(grup.getSorumlular()));
        detayOzetGuncelle();
    }

    private void tabloyuGuncelle(Gorev[] liste) {
        tablo.setItems(FXCollections.observableArrayList(liste));
        tablo.refresh();
        detayOzetGuncelle();
    }

    private void detayOzetGuncelle() {
        Gorev[] kaynak = aktifKaynakGorevler();
        if (seciliProje != null) grup.projeOzetiniGuncelle(seciliProje);

        int yap = 0, dev = 0, tam = 0, gec = 0;
        for (Gorev g : kaynak) {
            if (g.getGorevDurumu() == GorevDurumu.TAMAMLANDI) tam++;
            else if (g.gecikmisMi()) gec++;
            else if (g.getGorevDurumu() == GorevDurumu.DEVAM_EDIYOR) dev++;
            else yap++;
        }

        lblDetayToplam.setText(String.valueOf(kaynak.length));
        lblDetayDevam.setText(String.valueOf(dev));
        lblDetayTamam.setText(String.valueOf(tam));
        lblDetayGeciken.setText(String.valueOf(gec));

        lblLegTamam.setText("Tamamlandı: " + tam);
        lblLegDevam.setText("Devam Ediyor: " + dev);
        lblLegYap.setText("Yapılacak: " + yap);
        lblLegGec.setText("Geciken: " + gec);

        int yuzde = (kaynak.length == 0) ? 0 : (int) Math.round((double) tam * 100.0 / kaynak.length);
        yarimHalkaCiz(yuzde);
        undoSayaciniGuncelle();
    }

    private void undoSayaciniGuncelle() {
        int s = grup.undoSayisi();
        if (btnUstUndo != null) btnUstUndo.setText("Geri Al (" + s + ")");
        if (btnKartUndo != null) btnKartUndo.setText("Geri Al (" + s + ")");
        if (btnAltUndo != null) btnAltUndo.setText("Geri Al (Undo - " + s + ")");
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

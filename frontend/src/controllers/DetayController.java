package frontend.src.controllers;

import java.io.File;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import backend.model.Kullanici;
import backend.model.Otel;
import backend.model.Rezervasyon;
import backend.service.OtelSistemi;
import backend.service.SistemContext;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

public class DetayController {

    private static final int GALERI_MAX = 4;
    private static final double KUCUK_RESIM_W = 116.0;
    private static final double KUCUK_RESIM_H = 72.0;
    private static final int MAX_KONAKLAMA_GECE = 30;

    private final SistemContext context = SistemContext.getInstance();
    private final OtelSistemi otelSistemi = context.getOtelSistemi();

    @FXML private StackPane resimKapsayici;
    @FXML private ImageView imgDetayOtel;
    @FXML private Button btnOncekiFoto;
    @FXML private Button btnSonrakiFoto;
    @FXML private Label lblFotoSayac;
    @FXML private HBox galeriKucukResimler;

    @FXML private Label lblDetayOtelAdi;
    @FXML private Label lblYildiz;
    @FXML private Label lblKonumVeTur;
    @FXML private Label lblPuanVeYorum;
    @FXML private Label lblBosOda;
    @FXML private Label lblUcretsizIptal;
    @FXML private Label lblDetayAciklama;
    @FXML private FlowPane flowOzellikler;
    @FXML private Label lblDetayFiyat;

    @FXML private TextField txtMusteriAdi;
    @FXML private TextField txtTelefon;
    @FXML private ComboBox<String> cmbOdaTipi;
    @FXML private ComboBox<String> cmbKisiSayisi;
    @FXML private DatePicker dpGirisTarihi;
    @FXML private DatePicker dpCikisTarihi;
    @FXML private Label lblGeceBilgi;
    @FXML private Label lblToplamTutar;
    @FXML private TextFlow hataAkisi;

    @FXML private Button rezervasyonBtn;
    @FXML private Button backToMainBtn;

    private BorderPane anaBorderPane;
    private Node oncekiEkran;
    private MainController mainController;
    private int seciliOtelId;
    private double seciliOtelFiyat;

    // Fotoğraf Galerisi Durumu
    private final Image[] galeriGorselleri = new Image[GALERI_MAX];
    private final StackPane[] galeriKartlari = new StackPane[GALERI_MAX];
    private int galeriAdet = 0;
    private int aktifGaleriIndeks = 0;

    public void setAnaEkran(BorderPane anaBorderPane, Node oncekiEkran, MainController mainController) {
        this.anaBorderPane = anaBorderPane;
        this.oncekiEkran = oncekiEkran;
        this.mainController = mainController;
    }

    public void veriYukle(String otelAdi, String aciklama, String fiyat) {
        lblDetayOtelAdi.setText(otelAdi);
        lblDetayAciklama.setText(aciklama);
        lblDetayFiyat.setText(fiyat);
    }

    public void otelYukle(Otel otel) {
        if (otel == null) return;

        this.seciliOtelId = otel.getId();
        this.seciliOtelFiyat = otel.getFiyat();
        context.setSeciliOtel(otel);

        lblDetayOtelAdi.setText(otel.getAd());
        lblDetayFiyat.setText(String.format("%,.0f ₺ / Gece", otel.getFiyat()));

        // Yıldız
        int yildiz = Math.max(1, Math.min(5, otel.getYildiz()));
        lblYildiz.setText("★".repeat(yildiz));

        // Konum ve Konaklama Türü
        String ilce = (otel.getIlce() != null && !otel.getIlce().isEmpty()) ? ", " + otel.getIlce() : "";
        String tur = (otel.getKonaklamaTuru() != null && !otel.getKonaklamaTuru().isEmpty()) ? otel.getKonaklamaTuru() : "Otel";
        lblKonumVeTur.setText(otel.getSehir() + ilce + " • " + tur);

        // Dinamik renkli Puan ve Yorum Sayısı rozeti
        lblPuanVeYorum.setText(String.format("%.1f / 10 (%d yorum)", otel.getPuan(), otel.getYorumSayisi()));
        lblPuanVeYorum.setStyle(MainController.puanRozetStili(otel.getPuan(), 13, "5px 10px"));

        // Boş Oda ve Buton Metni (0 ise FIFO Bekleme Sırası)
        int bosOda = otel.getBosOdaSayisi();
        if (bosOda > 0) {
            lblBosOda.setText("Mevcut Boş Oda: " + bosOda);
            lblBosOda.setStyle("-fx-background-color: #1e293b; -fx-text-fill: #38bdf8; -fx-font-size: 13px; -fx-font-weight: bold; -fx-padding: 5px 10px; -fx-background-radius: 6px; -fx-border-color: #334155; -fx-border-radius: 6px;");
            rezervasyonBtn.setText("Hemen Rezervasyon Yap");
            hoverEffect(rezervasyonBtn, "#0ea5e9", "#0284c7", 8);
        } else {
            lblBosOda.setText("Oda Dolu • Bekleme Sırası Açık");
            lblBosOda.setStyle("-fx-background-color: #451a03; -fx-text-fill: #fbbf24; -fx-font-size: 13px; -fx-font-weight: bold; -fx-padding: 5px 10px; -fx-background-radius: 6px; -fx-border-color: #b45309; -fx-border-radius: 6px;");
            rezervasyonBtn.setText("Bekleme Sırasına Gir");
            hoverEffect(rezervasyonBtn, "#d97706", "#b45309", 8);
        }

        // Ücretsiz İptal / Koşullu İptal
        if (otel.isUcretsizIptal()) {
            lblUcretsizIptal.setText("✓ Ücretsiz İptal");
            lblUcretsizIptal.setStyle("-fx-background-color: #14532d; -fx-text-fill: #86efac; -fx-font-size: 13px; -fx-font-weight: bold; -fx-padding: 5px 10px; -fx-background-radius: 6px;");
        } else {
            lblUcretsizIptal.setText("Koşullu İptal");
            lblUcretsizIptal.setStyle("-fx-background-color: #3f1d24; -fx-text-fill: #fca5a5; -fx-font-size: 13px; -fx-font-weight: bold; -fx-padding: 5px 10px; -fx-background-radius: 6px; -fx-border-color: #7f1d1d; -fx-border-radius: 6px;");
        }

        // Açıklama
        String aciklama = otel.getAciklama();
        if (aciklama == null || aciklama.trim().isEmpty()) {
            aciklama = otel.getSehir() + ilce + " bölgesinde konforlu konaklama imkanı sunar.";
        }
        lblDetayAciklama.setText(aciklama);

        // Özellikler (Etiketler)
        flowOzellikler.getChildren().clear();
        String[] ozellikler = otel.getOzellikDizisi();
        if (ozellikler != null && ozellikler.length > 0) {
            for (String ozellik : ozellikler) {
                if (ozellik != null && !ozellik.trim().isEmpty()) {
                    Label chip = new Label("• " + ozellik.trim());
                    chip.setStyle("-fx-background-color: #0f172a; -fx-text-fill: #e2e8f0; -fx-font-size: 12px; -fx-padding: 5px 10px; -fx-background-radius: 16px; -fx-border-color: #334155; -fx-border-radius: 16px;");
                    flowOzellikler.getChildren().add(chip);
                }
            }
        } else {
            Label yok = new Label("Standart otel olanakları");
            yok.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 12px;");
            flowOzellikler.getChildren().add(yok);
        }

        galeriyiHazirla(otel);
        toplamTutarGuncelle();
    }

    // ==================== GERÇEK OTELE ÖZEL FOTOĞRAF GALERİSİ ====================

    private void galeriyiHazirla(Otel otel) {
        galeriAdet = 0;
        aktifGaleriIndeks = 0;

        String anaGorsel = (otel.getGorsel() == null) ? "" : otel.getGorsel().trim();
        Image anaImg = tekGorselYukle(anaGorsel);
        if (anaImg != null) {
            galeriGorselleri[galeriAdet++] = anaImg;
        }

        String tabanAd = uzantiSil(anaGorsel);
        if (tabanAd.isEmpty()) {
            tabanAd = "otel_" + otel.getId();
        }
        String[] uzantilar = { ".jpg", ".jpeg", ".png" };
        for (int ekNo = 2; ekNo <= 4 && galeriAdet < GALERI_MAX; ekNo++) {
            for (String uz : uzantilar) {
                String adayAd = tabanAd + "_" + ekNo + uz;
                File adayDosya = new File("gorseller", adayAd);
                if (adayDosya.exists() && adayDosya.isFile()) {
                    Image ekImg = new Image(adayDosya.toURI().toString(), 1100, 0, true, true);
                    if (!ekImg.isError()) {
                        galeriGorselleri[galeriAdet++] = ekImg;
                        break;
                    }
                }
            }
        }

        galeriKucukResimleriOlustur();
        galeriIndeksSec(0);
    }

    private void galeriKucukResimleriOlustur() {
        if (galeriKucukResimler == null) return;
        galeriKucukResimler.getChildren().clear();

        boolean cokluMu = galeriAdet > 1;
        if (btnOncekiFoto != null) {
            btnOncekiFoto.setVisible(cokluMu);
            btnOncekiFoto.setManaged(cokluMu);
        }
        if (btnSonrakiFoto != null) {
            btnSonrakiFoto.setVisible(cokluMu);
            btnSonrakiFoto.setManaged(cokluMu);
        }
        if (lblFotoSayac != null) {
            lblFotoSayac.setVisible(cokluMu);
            lblFotoSayac.setManaged(cokluMu);
        }
        galeriKucukResimler.setVisible(cokluMu);
        galeriKucukResimler.setManaged(cokluMu);

        if (!cokluMu) return;

        for (int i = 0; i < galeriAdet; i++) {
            final int indeks = i;
            Image img = galeriGorselleri[i];

            StackPane kucukKutu = new StackPane();
            kucukKutu.setPrefSize(KUCUK_RESIM_W, KUCUK_RESIM_H);
            kucukKutu.setMinSize(KUCUK_RESIM_W, KUCUK_RESIM_H);
            kucukKutu.setMaxSize(KUCUK_RESIM_W, KUCUK_RESIM_H);
            kucukKutu.setCursor(Cursor.HAND);

            ImageView iv = new ImageView(img);
            iv.setFitWidth(KUCUK_RESIM_W - 4);
            iv.setFitHeight(KUCUK_RESIM_H - 4);
            iv.setPreserveRatio(false);
            iv.setSmooth(true);
            viewportUygula(iv, img, KUCUK_RESIM_W - 4, KUCUK_RESIM_H - 4);

            Rectangle clip = new Rectangle(KUCUK_RESIM_W - 4, KUCUK_RESIM_H - 4);
            clip.setArcWidth(14);
            clip.setArcHeight(14);
            iv.setClip(clip);

            kucukKutu.getChildren().add(iv);
            kucukKutu.setOnMouseClicked(e -> galeriIndeksSec(indeks));

            galeriKartlari[i] = kucukKutu;
            galeriKucukResimler.getChildren().add(kucukKutu);
        }
    }

    private void galeriIndeksSec(int indeks) {
        if (galeriAdet <= 0) return;
        aktifGaleriIndeks = ((indeks % galeriAdet) + galeriAdet) % galeriAdet;

        Image secilen = galeriGorselleri[aktifGaleriIndeks];
        if (secilen != null && imgDetayOtel != null) {
            imgDetayOtel.setImage(secilen);
            detayViewportGuncelle();
        }
        if (lblFotoSayac != null) {
            lblFotoSayac.setText((aktifGaleriIndeks + 1) + " / " + galeriAdet);
        }

        if (galeriAdet <= 1) return;

        for (int i = 0; i < galeriAdet; i++) {
            StackPane kart = galeriKartlari[i];
            if (kart == null) continue;
            if (i == aktifGaleriIndeks) {
                kart.setStyle("-fx-background-color: #0f172a; -fx-background-radius: 9px; -fx-border-color: #38bdf8; -fx-border-width: 2px; -fx-border-radius: 9px;");
                kart.setOpacity(1.0);
            } else {
                kart.setStyle("-fx-background-color: #0f172a; -fx-background-radius: 9px; -fx-border-color: #334155; -fx-border-width: 1px; -fx-border-radius: 9px;");
                kart.setOpacity(0.72);
            }
        }
    }

    @FXML
    private void oncekiFoto() {
        galeriIndeksSec(aktifGaleriIndeks - 1);
    }

    @FXML
    private void sonrakiFoto() {
        galeriIndeksSec(aktifGaleriIndeks + 1);
    }

    private String uzantiSil(String dosyaAdi) {
        if (dosyaAdi == null || dosyaAdi.isEmpty()) return "";
        int nokta = dosyaAdi.lastIndexOf('.');
        return (nokta > 0) ? dosyaAdi.substring(0, nokta) : dosyaAdi;
    }

    private Image dosyaGorseliYukle(String gorselAdi) {
        if (gorselAdi == null || gorselAdi.trim().isEmpty()) return null;
        String temizAd = gorselAdi.trim();
        File[] adayDosyalar = {
            new File("gorseller", temizAd),
            new File("GÖRSELLER", temizAd),
            new File(temizAd)
        };
        for (File f : adayDosyalar) {
            if (f.exists() && f.isFile()) {
                return new Image(f.toURI().toString(), 1100, 0, true, true);
            }
        }
        return null;
    }

    private Image tekGorselYukle(String gorselAdi) {
        Image yuklenen = dosyaGorseliYukle(gorselAdi);

        if (yuklenen == null && gorselAdi != null && !gorselAdi.trim().isEmpty()) {
            String temizAd = gorselAdi.trim();
            String[] kaynakYollari = {
                "../assets/oteller/" + temizAd,
                "../assets/" + temizAd
            };
            for (String yol : kaynakYollari) {
                InputStream is = getClass().getResourceAsStream(yol);
                if (is != null) {
                    yuklenen = new Image(is);
                    break;
                }
            }
        }

        if (yuklenen == null || yuklenen.isError()) {
            InputStream varsayilan = getClass().getResourceAsStream("../assets/otel.png");
            if (varsayilan != null) {
                yuklenen = new Image(varsayilan);
            }
        }
        return yuklenen;
    }

    private void viewportUygula(ImageView imageView, Image img, double hedefW, double hedefH) {
        if (imageView == null || img == null) return;
        double w = img.getWidth();
        double h = img.getHeight();
        if (w <= 0 || h <= 0 || hedefW <= 0 || hedefH <= 0) return;

        double hedefOran = hedefW / hedefH;
        double resimOran = w / h;

        if (resimOran > hedefOran) {
            double kirpW = h * hedefOran;
            double x = (w - kirpW) / 2.0;
            imageView.setViewport(new Rectangle2D(x, 0, kirpW, h));
        } else {
            double kirpH = w / hedefOran;
            double y = (h - kirpH) / 2.0;
            imageView.setViewport(new Rectangle2D(0, y, w, kirpH));
        }
    }

    private void detayViewportGuncelle() {
        if (imgDetayOtel == null || resimKapsayici == null) return;
        Image img = imgDetayOtel.getImage();
        if (img == null || img.getWidth() <= 0 || img.getHeight() <= 0) return;

        double hedefW = resimKapsayici.getWidth();
        double hedefH = resimKapsayici.getHeight();
        if (hedefW <= 0 || hedefH <= 0) {
            hedefW = 740.0;
            hedefH = 350.0;
        }
        viewportUygula(imgDetayOtel, img, hedefW, hedefH);
    }

    public int getSeciliOtelId() {
        return seciliOtelId;
    }

    @FXML
    public void initialize() {
        hoverEffect(rezervasyonBtn, "#0ea5e9", "#0284c7", 8);
        hoverEffect(backToMainBtn, "#0ea5e9", "#0284c7", 6);

        // Görseli kapsayıcıya yuvarlak köşeli ve tam dolduracak şekilde bağla
        if (resimKapsayici != null && imgDetayOtel != null) {
            resimKapsayici.setMinWidth(0);
            resimKapsayici.setMaxWidth(Double.MAX_VALUE);

            Rectangle clip = new Rectangle();
            clip.setArcWidth(26);
            clip.setArcHeight(26);
            clip.widthProperty().bind(resimKapsayici.widthProperty());
            clip.heightProperty().bind(resimKapsayici.heightProperty());
            resimKapsayici.setClip(clip);

            imgDetayOtel.setManaged(false);
            imgDetayOtel.setLayoutX(0);
            imgDetayOtel.setLayoutY(0);
            imgDetayOtel.setPreserveRatio(false);
            imgDetayOtel.setSmooth(true);
            imgDetayOtel.fitWidthProperty().bind(resimKapsayici.widthProperty());
            imgDetayOtel.fitHeightProperty().bind(resimKapsayici.heightProperty());

            resimKapsayici.widthProperty().addListener((obs, e, y) -> detayViewportGuncelle());
            resimKapsayici.heightProperty().addListener((obs, e, y) -> detayViewportGuncelle());
        }

        // ComboBox seçenekleri
        cmbOdaTipi.getItems().setAll("Standart Oda", "Deluxe Oda", "Suit Oda", "Aile Odası");
        cmbOdaTipi.setValue("Standart Oda");
        koyuComboStilUygula(cmbOdaTipi);

        cmbKisiSayisi.getItems().setAll("1 Kişi", "2 Kişi", "3 Kişi", "4 Kişi");
        cmbKisiSayisi.setValue("2 Kişi");
        koyuComboStilUygula(cmbKisiSayisi);

        // Tarih kutularına rastgele metin girişini engelle, sadece takvimden seçilsin
        dpGirisTarihi.setEditable(false);
        dpCikisTarihi.setEditable(false);

        // Varsayılan tarihler: Giriş = Yarın, Çıkış = 2 gün sonra (1 gece)
        LocalDate yarin = LocalDate.now().plusDays(1);
        dpGirisTarihi.setValue(yarin);
        dpCikisTarihi.setValue(yarin.plusDays(1));

        dpGirisTarihi.valueProperty().addListener((obs, eski, yeniGiris) -> {
            if (yeniGiris != null) {
                LocalDate mevcutCikis = dpCikisTarihi.getValue();
                if (mevcutCikis == null || !mevcutCikis.isAfter(yeniGiris)) {
                    dpCikisTarihi.setValue(yeniGiris.plusDays(1));
                }
            }
            toplamTutarGuncelle();
        });

        dpCikisTarihi.valueProperty().addListener((obs, eski, yeniCikis) -> toplamTutarGuncelle());

        Platform.runLater(() -> {
            koyuDatePickerStilUygula(dpGirisTarihi);
            koyuDatePickerStilUygula(dpCikisTarihi);
            detayViewportGuncelle();
        });

        hatayiTemizle();

        // Giriş yapan kullanıcının telefon bilgisini otomatik doldur; Ad Soyad serbestçe girilsin
        Kullanici aktif = context.getAktifKullanici();
        if (aktif != null && aktif.getTelefon() != null && !aktif.getTelefon().isEmpty()) {
            txtTelefon.setText(aktif.getTelefon());
        }
    }

    private void koyuDatePickerStilUygula(DatePicker dp) {
        if (dp == null) return;
        dp.getEditor().setStyle("-fx-background-color: #0f172a; -fx-text-fill: #f8fafc; -fx-prompt-text-fill: #94a3b8; -fx-font-size: 12px;");
        Node arrowBtn = dp.lookup(".arrow-button");
        if (arrowBtn != null) {
            arrowBtn.setStyle("-fx-background-color: #1e293b; -fx-background-radius: 0 5 5 0;");
        }
        Node arrow = dp.lookup(".arrow");
        if (arrow != null) {
            arrow.setStyle("-fx-background-color: #cbd5e1;");
        }
    }

    private void toplamTutarGuncelle() {
        LocalDate giris = dpGirisTarihi.getValue();
        LocalDate cikis = dpCikisTarihi.getValue();

        if (giris == null || cikis == null || !cikis.isAfter(giris)) {
            lblGeceBilgi.setText("Geçerli giriş/çıkış tarihi seçin");
            lblGeceBilgi.setStyle("-fx-text-fill: #f87171; -fx-font-size: 12px; -fx-font-weight: bold;");
            lblToplamTutar.setText("-");
            return;
        }

        long gece = ChronoUnit.DAYS.between(giris, cikis);
        if (gece > MAX_KONAKLAMA_GECE) {
            lblGeceBilgi.setText("En fazla " + MAX_KONAKLAMA_GECE + " gece seçilebilir");
            lblGeceBilgi.setStyle("-fx-text-fill: #f87171; -fx-font-size: 12px; -fx-font-weight: bold;");
            lblToplamTutar.setText("-");
            return;
        }

        double toplam = gece * seciliOtelFiyat;

        lblGeceBilgi.setText(gece + " Gece Konaklama");
        lblGeceBilgi.setStyle("-fx-text-fill: #e2e8f0; -fx-font-size: 13px; -fx-font-weight: bold;");
        lblToplamTutar.setText(String.format("%,.0f ₺", toplam));
    }

    private void koyuComboStilUygula(ComboBox<String> combo) {
        combo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setBackground(Background.EMPTY);
                setTextFill(Color.web("#f8fafc"));
                setText(empty || item == null ? combo.getPromptText() : item);
            }
        });
        combo.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setTextFill(Color.web("#0f172a"));
                }
            }
        });
    }

    private void hatayiTemizle() {
        hataAkisi.getChildren().clear();
        hataAkisi.setVisible(false);
        hataAkisi.setManaged(false);
    }

    private void hataGoster(String mesaj) {
        hataAkisi.getChildren().clear();
        Text metin = new Text(mesaj);
        metin.setFill(Color.web("#fca5a5"));
        metin.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");
        hataAkisi.getChildren().add(metin);
        hataAkisi.setVisible(true);
        hataAkisi.setManaged(true);
    }

    private void misafirGirisUyarisiGoster() {
        hataAkisi.getChildren().clear();

        Text on = new Text("Rezervasyon oluşturmak için önce ");
        on.setFill(Color.web("#fca5a5"));
        on.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");

        Hyperlink girisLink = new Hyperlink("giriş");
        girisLink.setStyle("-fx-text-fill: #38bdf8; -fx-font-size: 12px; -fx-font-weight: bold; -fx-underline: true; -fx-padding: 0; -fx-border-color: transparent;");
        girisLink.setCursor(Cursor.HAND);
        girisLink.setOnAction(e -> girisSayfasinaGit());

        Text arka = new Text(" yapmalısınız!");
        arka.setFill(Color.web("#fca5a5"));
        arka.setStyle("-fx-font-size: 12px; -fx-font-weight: bold;");

        hataAkisi.getChildren().addAll(on, girisLink, arka);
        hataAkisi.setVisible(true);
        hataAkisi.setManaged(true);
    }

    private void girisSayfasinaGit() {
        if (mainController != null) {
            mainController.loginPage();
            return;
        }
        try {
            context.oturumuKapat();
            Parent loginRoot = FXMLLoader.load(getClass().getResource("../view/LoginPage.fxml"));
            if (anaBorderPane != null && anaBorderPane.getScene() != null) {
                anaBorderPane.getScene().setRoot(loginRoot);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void rezervasyonOlustur() {
        hatayiTemizle();

        Kullanici aktif = context.getAktifKullanici();
        if (aktif == null) {
            misafirGirisUyarisiGoster();
            return;
        }

        String ad = txtMusteriAdi.getText() == null ? "" : txtMusteriAdi.getText().trim();
        String tel = txtTelefon.getText() == null ? "" : txtTelefon.getText().trim();
        String oda = (cmbOdaTipi.getValue() != null) ? cmbOdaTipi.getValue() : "Standart Oda";
        LocalDate giris = dpGirisTarihi.getValue();
        LocalDate cikis = dpCikisTarihi.getValue();

        if (ad.isEmpty()) {
            hataGoster("Lütfen müşteri adını ve soyadını giriniz.");
            return;
        }
        if (ad.contains(";")) {
            hataGoster("Müşteri adında noktalı virgül (;) karakteri kullanılamaz.");
            return;
        }
        if (ad.length() < 2 || ad.length() > 60) {
            hataGoster("Müşteri adı soyadı 2 ile 60 karakter arasında olmalıdır.");
            return;
        }
        if (!ad.matches("^[\\p{L} .'-]+$") || !ad.matches(".*\\p{L}.*")) {
            hataGoster("Müşteri adı soyadı yalnızca harf ve boşluk içermelidir.");
            return;
        }
        if (!tel.matches("05\\d{9}")) {
            hataGoster("Telefon numarası 05 ile başlayan 11 hane olmalıdır.");
            return;
        }
        if (giris == null || giris.isBefore(LocalDate.now())) {
            hataGoster("Lütfen bugün veya ileri bir giriş tarihi seçiniz.");
            return;
        }
        if (giris.isAfter(LocalDate.now().plusYears(1))) {
            hataGoster("Giriş tarihi en fazla 1 yıl sonrası için seçilebilir.");
            return;
        }
        if (cikis == null || !cikis.isAfter(giris)) {
            hataGoster("Çıkış tarihi, giriş tarihinden en az 1 gün sonra olmalıdır.");
            return;
        }

        long gece = ChronoUnit.DAYS.between(giris, cikis);
        if (gece > MAX_KONAKLAMA_GECE) {
            hataGoster("Tek seferde en fazla " + MAX_KONAKLAMA_GECE + " gecelik rezervasyon yapılabilir.");
            return;
        }

        double toplamTutar = gece * seciliOtelFiyat;
        String tarihAraligi = giris + " → " + cikis + " (" + gece + " gece)";

        int kisi = 1;
        if (cmbKisiSayisi.getValue() != null) {
            String rakam = cmbKisiSayisi.getValue().replaceAll("[^0-9]", "");
            if (!rakam.isEmpty()) {
                kisi = Integer.parseInt(rakam);
            }
        }

        Rezervasyon sonuc = otelSistemi.rezervasyonYap(
                seciliOtelId, ad, tel, kisi, oda, tarihAraligi, aktif.getKullaniciAdi());

        if (sonuc != null) {
            Otel guncelOtel = otelSistemi.otelBul(seciliOtelId);
            if (guncelOtel != null) {
                otelYukle(guncelOtel);
            }

            boolean sirada = sonuc.getDurum() != null && sonuc.getDurum().toUpperCase().contains("SIRA");
            String baslik = sirada ? "Bekleme Sırasına Alındı" : "Rezervasyon Onaylandı";
            String mesaj = sirada
                    ? "Otelde boş oda kalmadığı için rezervasyonunuz FIFO bekleme kuyruğuna eklendi.\nTarih: "
                            + tarihAraligi + "\nTahmini Toplam: " + String.format("%,.0f ₺", toplamTutar)
                            + "\nDurum: " + sonuc.getDurum()
                    : "Rezervasyonunuz başarıyla oluşturuldu!\nOda: " + oda
                            + "\nTarih: " + tarihAraligi
                            + "\nToplam Tutar: " + String.format("%,.0f ₺", toplamTutar)
                            + "\nDurum: " + sonuc.getDurum();

            bilgiGoster(baslik, mesaj);
        } else {
            hataGoster("Rezervasyon oluşturulamadı. Bilgileri kontrol edip tekrar deneyin.");
        }
    }

    private void bilgiGoster(String baslik, String mesaj) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(baslik);
        alert.setHeaderText(null);
        alert.setContentText(mesaj);
        alert.showAndWait();
    }

    private void hoverEffect(Button btn, String normalHex, String hoverHex, double radius) {
        if (btn == null) return;
        String baseStyle = "-fx-text-fill: #ffffff; -fx-font-size: 13px; -fx-font-weight: bold; -fx-background-radius: " + radius + "px; -fx-padding: 10px 14px;";
        btn.setStyle(baseStyle + "-fx-background-color: " + normalHex + ";");
        btn.setCursor(Cursor.HAND);
        btn.setOnMouseEntered(e -> btn.setStyle(baseStyle + "-fx-background-color: " + hoverHex + ";"));
        btn.setOnMouseExited(e -> btn.setStyle(baseStyle + "-fx-background-color: " + normalHex + ";"));
    }

    @FXML
    private void kapat() {
        if (anaBorderPane != null && oncekiEkran != null) {
            context.setSeciliOtel(null);
            if (mainController != null) {
                mainController.otelleriEkranaBas(otelSistemi.otelleriGetir());
            }
            anaBorderPane.setCenter(oncekiEkran);
        }
    }
}
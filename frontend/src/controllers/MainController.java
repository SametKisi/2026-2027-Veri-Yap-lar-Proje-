package frontend.src.controllers;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import backend.model.Islem;
import backend.model.Kullanici;
import backend.model.Otel;
import backend.model.Rezervasyon;
import backend.service.OtelSistemi;
import backend.service.SistemContext;
import backend.veriyapilari.TreeNode;
import javafx.animation.ScaleTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Background;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.stage.FileChooser;
import javafx.util.Duration;

public class MainController {

    private static final String SIRA_VARSAYILAN = "Varsayılan";
    private static final String SIRA_ARTAN = "Fiyat: Artan";
    private static final String SIRA_AZALAN = "Fiyat: Azalan";

    private static final String REZ_FILTRE_TUMU = "TUMU";
    private static final String REZ_FILTRE_ONAYLI = "ONAYLANDI";
    private static final String REZ_FILTRE_SIRADA = "SIRADA";

    private static final double KART_GENISLIK = 280.0;
    private static final double KART_RESIM_YUKSEKLIK = 165.0;
    private static final int EK_GALERI_MAX = 3;

    // Gerçekçi Alan Sınırları
    private static final double MIN_OTEL_FIYAT = 100.0;
    private static final double MAX_OTEL_FIYAT = 250000.0;
    private static final int MAX_BOS_ODA = 500;
    private static final int MAX_YORUM_SAYISI = 100000;

    private final SistemContext context = SistemContext.getInstance();
    private final OtelSistemi otelSistemi = context.getOtelSistemi();

    @FXML private StackPane kokStackPane;
    @FXML private ImageView imgArkaPlan;
    @FXML private BorderPane anaBorderPane;
    @FXML private FlowPane odaKartlariPane;
    @FXML private VBox dropdown;
    @FXML private StackPane btnProfil;
    @FXML private Button btnRezervasyonlar;
    @FXML private Button btnBstGorsel;
    @FXML private Button btnIslemGecmisi;
    @FXML private Button btnGeriAl;
    @FXML private Button btnOtelEkle;
    @FXML private Button btnKaydet;
    @FXML private Button btnFiltrele;
    @FXML private Button btnSifirla;

    @FXML private Label lblKullaniciAdi;
    @FXML private Label lblKullaniciRol;
    @FXML private Label lblSonucBilgi;
    @FXML private Button btnOturumIslem;

    @FXML private TextField txtSehir;
    @FXML private TextField txtMinFiyat;
    @FXML private TextField txtMaxFiyat;
    @FXML private ComboBox<String> cmbSiralama;

    // Çoklu Filtreleme Bileşenleri
    @FXML private Button btnGelismisFiltre;
    @FXML private HBox gelismisFiltreBar;
    @FXML private ComboBox<String> cmbYildizFiltre;
    @FXML private ComboBox<String> cmbPuanFiltre;
    @FXML private ComboBox<String> cmbOzellikFiltre;
    @FXML private CheckBox chkSadeceMusait;
    @FXML private CheckBox chkSadeceUcretsizIptal;

    // Canlı FiyatBST Görselleştirme Modal
    @FXML private StackPane bstModal;
    @FXML private Label lblBstOzet;
    @FXML private TextField txtBstMin;
    @FXML private TextField txtBstMax;
    @FXML private Label lblBstZoom;
    @FXML private ScrollPane bstScrollPane;
    @FXML private Pane bstTuval;
    @FXML private Label lblBstSeciliBaslik;
    @FXML private Label lblBstSeciliDetay;

    // Rezervasyon (FIFO) Modal
    @FXML private StackPane rezervasyonModal;
    @FXML private Label lblRezBaslik;
    @FXML private Label lblRezOzet;
    @FXML private Button btnRezTumu;
    @FXML private Button btnRezOnayli;
    @FXML private Button btnRezSirada;
    @FXML private VBox rezervasyonListeKutusu;

    // İşlem Geçmişi (LIFO) Modal
    @FXML private StackPane islemGecmisiModal;
    @FXML private Label lblYiginOzet;
    @FXML private Button btnModalGeriAl;
    @FXML private VBox islemListeKutusu;

    // 14 Alanlı Otel Ekle / Güncelle + Ek Galeri Modal
    @FXML private StackPane otelEkleModal;
    @FXML private Label lblOtelModalBaslik;
    @FXML private TextField txtYeniOtelAd;
    @FXML private TextField txtYeniOtelSehir;
    @FXML private TextField txtYeniOtelIlce;
    @FXML private ComboBox<String> cmbYeniOtelTur;
    @FXML private TextField txtYeniOtelFiyat;
    @FXML private TextField txtYeniOtelOda;
    @FXML private ComboBox<Integer> cmbYeniOtelYildiz;
    @FXML private TextField txtYeniOtelPuan;
    @FXML private TextField txtYeniOtelYorum;
    @FXML private TextField txtYeniOtelGorsel;
    @FXML private CheckBox chkYeniOtelUcretsizIptal;
    @FXML private Label lblModalGaleriBaslik;
    @FXML private Button btnEkFotoEkle;
    @FXML private HBox modalGaleriKutusu;
    @FXML private TextField txtYeniOtelOzellikler;
    @FXML private TextArea txtYeniOtelAciklama;
    @FXML private Label lblOtelEkleHata;
    @FXML private Button btnOtelKaydet;

    private Node anaListeGorunumu;
    private Image varsayilanOtelGorseli;
    private String aktifRezFiltresi = REZ_FILTRE_TUMU;
    private Integer duzenlenenOtelId = null;

    // Modal Ek Galeri Fotoğrafları (Kaydet/Güncelle'de diske yazılır)
    private final File[] modalEkGorseller = new File[EK_GALERI_MAX];
    private String duzenlenenEskiTabanAd = null;

    // BST Görselleştirme Durumu
    private double bstZoom = 1.0;
    private Double bstVurguMin = null;
    private Double bstVurguMax = null;
    private Integer bstSeciliOtelId = null;

    @FXML
    public void initialize() {
        anaListeGorunumu = anaBorderPane.getCenter();
        arkaPlanGorseliniYukle();

        hoverEffect(btnFiltrele, "#1d4ed8", "#2563eb", 8);
        hoverEffect(btnSifirla, "#334155", "#475569", 8);
        hoverEffect(btnKaydet, "#16a34a", "#22c55e", 6);

        if (btnProfil != null) {
            String profilNormal = "-fx-background-color: #1e293b; -fx-background-radius: 50; -fx-border-color: #475569; -fx-border-radius: 50; -fx-border-width: 1.5;";
            String profilHover = "-fx-background-color: #273549; -fx-background-radius: 50; -fx-border-color: #38bdf8; -fx-border-radius: 50; -fx-border-width: 1.5;";
            btnProfil.setOnMouseEntered(e -> btnProfil.setStyle(profilHover));
            btnProfil.setOnMouseExited(e -> btnProfil.setStyle(profilNormal));
        }

        try {
            InputStream is = getClass().getResourceAsStream("../assets/otel.png");
            if (is != null) {
                varsayilanOtelGorseli = new Image(is, 560, 0, true, true);
            }
        } catch (Exception ignored) {
        }

        cmbYeniOtelTur.getItems().setAll("Otel", "Butik Otel", "Tatil Köyü", "Apart", "Dağ Evi", "Pansiyon");
        cmbYeniOtelTur.setValue("Otel");
        koyuComboStilUygula(cmbYeniOtelTur, "Otel");

        cmbYeniOtelYildiz.getItems().setAll(1, 2, 3, 4, 5);
        cmbYeniOtelYildiz.setValue(4);
        koyuIntComboStilUygula(cmbYeniOtelYildiz);

        kullaniciDurumunuGuncelle();

        cmbSiralama.getItems().setAll(SIRA_VARSAYILAN, SIRA_ARTAN, SIRA_AZALAN);
        cmbSiralama.setValue(SIRA_VARSAYILAN);
        koyuComboStilUygula(cmbSiralama, SIRA_VARSAYILAN);

        cmbYildizFiltre.getItems().setAll("Tümü", "5 Yıldız", "4+ Yıldız", "3+ Yıldız", "2+ Yıldız");
        cmbYildizFiltre.setValue("Tümü");
        koyuComboStilUygula(cmbYildizFiltre, "Tümü");

        cmbPuanFiltre.getItems().setAll("Tümü", "9.0+", "8.5+", "8.0+", "7.0+");
        cmbPuanFiltre.setValue("Tümü");
        koyuComboStilUygula(cmbPuanFiltre, "Tümü");

        cmbOzellikFiltre.getItems().setAll("Tümü", "Wi-Fi", "Havuz", "Spa", "Kahvaltı", "Otopark", "Klima", "Plaj", "Fitness", "Restoran");
        cmbOzellikFiltre.setValue("Tümü");
        koyuComboStilUygula(cmbOzellikFiltre, "Tümü");

        anaBorderPane.sceneProperty().addListener((obs, eskiSahne, yeniSahne) -> {
            if (yeniSahne != null) {
                yeniSahne.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> {
                    if (!dropdown.isVisible()) return;

                    Node tiklanan = event.getPickResult().getIntersectedNode();
                    boolean ikonTiklandi = tiklanan != null && (tiklanan == btnProfil || isDescendant(btnProfil, tiklanan));
                    boolean menuIciTiklandi = tiklanan != null && (tiklanan == dropdown || isDescendant(dropdown, tiklanan));

                    if (!ikonTiklandi && !menuIciTiklandi) {
                        dropdown.setVisible(false);
                    }
                });
            }
        });

        Otel[] tumOteller = otelSistemi.otelleriGetir();
        otelleriEkranaBas(tumOteller);
        sonucBilgisiGuncelle(tumOteller.length, false, SIRA_VARSAYILAN);
        geriAlButonunuGuncelle();
    }

    private void arkaPlanGorseliniYukle() {
        if (imgArkaPlan == null || kokStackPane == null) return;

        Image arkaPlan = null;
        String[] kaynaklar = { "../assets/arkaplan.jpg", "../assets/arkaplan.png", "../assets/arkaplan.jpeg" };
        for (String yol : kaynaklar) {
            try {
                InputStream is = getClass().getResourceAsStream(yol);
                if (is != null) {
                    arkaPlan = new Image(is);
                    break;
                }
            } catch (Exception ignored) {
            }
        }

        if (arkaPlan == null || arkaPlan.isError()) {
            File[] dosyalar = {
                new File("frontend/src/assets/arkaplan.jpg"),
                new File("frontend/src/assets/arkaplan.png"),
                new File("frontend/src/assets/arkaplan.jpeg"),
                new File("gorseller/arkaplan.jpg"),
                new File("gorseller/arkaplan.png")
            };
            for (File f : dosyalar) {
                if (f.exists() && f.isFile()) {
                    arkaPlan = new Image(f.toURI().toString());
                    break;
                }
            }
        }

        if (arkaPlan == null || arkaPlan.isError()) {
            imgArkaPlan.setVisible(false);
            return;
        }

        final Image secilen = arkaPlan;
        imgArkaPlan.setImage(secilen);
        imgArkaPlan.setPreserveRatio(false);
        imgArkaPlan.setLayoutX(0);
        imgArkaPlan.setLayoutY(0);
        imgArkaPlan.fitWidthProperty().bind(kokStackPane.widthProperty());
        imgArkaPlan.fitHeightProperty().bind(kokStackPane.heightProperty());

        Runnable kirp = () -> {
            double w = kokStackPane.getWidth();
            double h = kokStackPane.getHeight();
            if (w > 0 && h > 0) {
                viewportUygula(imgArkaPlan, secilen, w, h);
            }
        };
        kokStackPane.widthProperty().addListener((obs, e, y) -> kirp.run());
        kokStackPane.heightProperty().addListener((obs, e, y) -> kirp.run());
        kirp.run();
    }

    public static String puanRozetStili(double puan, double fontPx, String paddingCss) {
        String arkaplan;
        String yaziRengi;
        if (puan > 8.5) {
            arkaplan = "#16a34a"; // Yeşil (8.6 - 10.0)
            yaziRengi = "#ffffff";
        } else if (puan > 7.0) {
            arkaplan = "#eab308"; // Sarı (7.1 - 8.5)
            yaziRengi = "#0f172a";
        } else {
            arkaplan = "#dc2626"; // Kırmızı (7.0 ve altı)
            yaziRengi = "#ffffff";
        }
        return "-fx-background-color: " + arkaplan + "; -fx-text-fill: " + yaziRengi
                + "; -fx-font-size: " + fontPx + "px; -fx-font-weight: bold; -fx-padding: "
                + paddingCss + "; -fx-background-radius: 6px;";
    }

    private void koyuComboStilUygula(ComboBox<String> combo, String varsayilanMetin) {
        combo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setBackground(Background.EMPTY);
                setTextFill(Color.web("#f8fafc"));
                setText((empty || item == null) ? varsayilanMetin : item);
            }
        });

        combo.setCellFactory(listView -> new ListCell<>() {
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

    private void koyuIntComboStilUygula(ComboBox<Integer> combo) {
        combo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                setBackground(Background.EMPTY);
                setTextFill(Color.web("#facc15"));
                setText((empty || item == null) ? "4 Yıldız" : item + " Yıldız (" + "★".repeat(item) + ")");
            }
        });

        combo.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item + " Yıldız (" + "★".repeat(item) + ")");
                    setTextFill(Color.web("#0f172a"));
                }
            }
        });
    }

    private void kullaniciDurumunuGuncelle() {
        Kullanici aktif = context.getAktifKullanici();

        if (aktif == null) {
            lblKullaniciAdi.setText("Misafir");
            lblKullaniciRol.setText("Giriş yapılmadı");
            btnOturumIslem.setText("Giriş Yap");

            gorunurlukAyarla(btnOtelEkle, false);
            gorunurlukAyarla(btnKaydet, false);
            gorunurlukAyarla(btnBstGorsel, false);
            gorunurlukAyarla(btnRezervasyonlar, false);
            gorunurlukAyarla(btnIslemGecmisi, false);
            gorunurlukAyarla(btnGeriAl, false);
        } else {
            lblKullaniciAdi.setText(aktif.getKullaniciAdi());
            boolean admin = context.adminOturumuAcikMi();
            lblKullaniciRol.setText(admin ? "Yönetici (Admin)" : "Müşteri");
            btnOturumIslem.setText("Çıkış Yap");

            gorunurlukAyarla(btnOtelEkle, admin);
            gorunurlukAyarla(btnKaydet, admin);
            gorunurlukAyarla(btnBstGorsel, admin);
            gorunurlukAyarla(btnIslemGecmisi, admin);
            gorunurlukAyarla(btnGeriAl, admin);

            btnRezervasyonlar.setText(admin ? "Rezervasyonlar (FIFO)" : "Rezervasyonlarım");
            gorunurlukAyarla(btnRezervasyonlar, true);
        }
    }

    private void gorunurlukAyarla(Node node, boolean gorunur) {
        if (node == null) return;
        node.setVisible(gorunur);
        node.setManaged(gorunur);
    }

    @FXML
    private void verileriKaydetTiklandi() {
        if (!context.adminOturumuAcikMi()) return;
        dropdown.setVisible(false);

        boolean basarili = otelSistemi.tumVerileriKaydet();
        if (basarili) {
            int otelSayisi = otelSistemi.otelleriGetir().length;
            int rezSayisi = otelSistemi.tumRezervasyonlariGetir().length;
            bilgiGoster("Veriler Kaydedildi",
                    "Bellekteki güncel veri yapıları dosyalara başarıyla kaydedildi.\n\n"
                            + "• oteller.txt: " + otelSayisi + " otel\n"
                            + "• rezervasyonlar.txt: " + rezSayisi + " rezervasyon");
        } else {
            Alert hata = new Alert(Alert.AlertType.ERROR);
            hata.setTitle("Kayıt Hatası");
            hata.setHeaderText(null);
            hata.setContentText("Veriler dosyalara yazılırken bir hata oluştu.");
            hata.showAndWait();
        }
    }

    // ==================== CANLI FİYAT BST GÖRSELLEŞTİRME ====================

    @FXML
    private void bstGorselAc() {
        if (!context.adminOturumuAcikMi()) return;
        dropdown.setVisible(false);
        TreeNode kok = otelSistemi.getFiyatBstKok();
        if (kok != null && kok.otel != null && bstSeciliOtelId == null) {
            bstSeciliOtelId = kok.otel.getId();
        }
        bstAgaciCiz();
        bstModal.setVisible(true);
    }

    @FXML
    private void bstGorselKapat() {
        bstModal.setVisible(false);
    }

    @FXML
    private void bstAralikVurgula() {
        String minStr = (txtBstMin.getText() == null) ? "" : txtBstMin.getText().trim().replace(",", ".");
        String maxStr = (txtBstMax.getText() == null) ? "" : txtBstMax.getText().trim().replace(",", ".");
        if (minStr.isEmpty() && maxStr.isEmpty()) {
            bstVurguMin = null;
            bstVurguMax = null;
            bstAgaciCiz();
            return;
        }
        try {
            double min = minStr.isEmpty() ? 0.0 : Double.parseDouble(minStr);
            double max = maxStr.isEmpty() ? Double.MAX_VALUE : Double.parseDouble(maxStr);
            if (!Double.isFinite(min) || !Double.isFinite(max) || min < 0 || max < 0 || min > max) {
                lblBstSeciliBaslik.setText("Geçersiz fiyat aralığı!");
                lblBstSeciliDetay.setText("Minimum fiyat 0'dan küçük ve maksimum fiyattan büyük olamaz.");
                return;
            }
            bstVurguMin = min;
            bstVurguMax = max;
            bstAgaciCiz();
        } catch (NumberFormatException e) {
            lblBstSeciliBaslik.setText("Lütfen Min / Max alanlarına geçerli sayı girin.");
            lblBstSeciliDetay.setText("Örnek: Min 2000, Max 6000");
        }
    }

    @FXML
    private void bstVurguTemizle() {
        txtBstMin.clear();
        txtBstMax.clear();
        bstVurguMin = null;
        bstVurguMax = null;
        bstAgaciCiz();
    }

    @FXML
    private void bstZoomArtir() {
        bstZoom = Math.min(1.6, bstZoom + 0.15);
        bstAgaciCiz();
    }

    @FXML
    private void bstZoomAzalt() {
        bstZoom = Math.max(0.55, bstZoom - 0.15);
        bstAgaciCiz();
    }

    @FXML
    private void bstZoomSifirla() {
        bstZoom = 1.0;
        bstAgaciCiz();
    }

    private void bstAgaciCiz() {
        if (bstTuval == null) return;
        bstTuval.getChildren().clear();
        lblBstZoom.setText(Math.round(bstZoom * 100) + "%");

        TreeNode kok = otelSistemi.getFiyatBstKok();
        int toplam = otelSistemi.getFiyatBstElemanSayisi();
        int yukseklik = otelSistemi.getFiyatBstYukseklik();
        Otel enUcuz = otelSistemi.enUcuz();
        Otel enPahali = otelSistemi.enPahali();

        if (kok == null) {
            lblBstOzet.setText("Ağaç boş (0 düğüm)");
            bstTuval.setPrefSize(900, 380);
            Label bos = new Label("FiyatBST içinde gösterilecek otel bulunmuyor.");
            bos.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 14px; -fx-padding: 30px;");
            bstTuval.getChildren().add(bos);
            return;
        }

        Locale tr = Locale.forLanguageTag("tr");
        String ucuzMetin = (enUcuz != null) ? String.format(tr, "%,.0f ₺", enUcuz.getFiyat()) : "-";
        String pahaliMetin = (enPahali != null) ? String.format(tr, "%,.0f ₺", enPahali.getFiyat()) : "-";
        String kokMetin = "#" + kok.otel.getId() + " (" + String.format(tr, "%,.0f ₺", kok.otel.getFiyat()) + ")";

        int vurgulananSayi = (bstVurguMin != null && bstVurguMax != null)
                ? otelSistemi.fiyataGoreAra(bstVurguMin, bstVurguMax).length : -1;

        String ozet = "Toplam Düğüm: " + toplam
                + "  •  Yükseklik: " + yukseklik
                + "  •  Kök: " + kokMetin
                + "  •  En Ucuz: " + ucuzMetin
                + "  •  En Pahalı: " + pahaliMetin;
        if (vurgulananSayi >= 0) {
            ozet += "  •  Aralıkta: " + vurgulananSayi + " otel";
        }
        lblBstOzet.setText(ozet);

        Map<TreeNode, double[]> konumlar = new HashMap<>();
        Map<TreeNode, Integer> derinlikler = new HashMap<>();
        int[] xSayac = { 0 };
        int[] maxDerinlik = { 0 };

        double hStep = 78.0 * bstZoom;
        double vStep = 76.0 * bstZoom;
        double padX = 56.0 * bstZoom;
        double padY = 48.0 * bstZoom;
        double yaricap = 27.0 * bstZoom;

        bstKonumHesapla(kok, 0, xSayac, maxDerinlik, konumlar, derinlikler, padX, padY, hStep, vStep);

        double tuvalGenislik = Math.max(1080.0, padX * 2 + xSayac[0] * hStep);
        double tuvalYukseklik = Math.max(400.0, padY * 2 + (maxDerinlik[0] + 1) * vStep);
        bstTuval.setPrefSize(tuvalGenislik, tuvalYukseklik);
        bstTuval.setMinSize(tuvalGenislik, tuvalYukseklik);

        bstKenarlariCiz(kok, konumlar);
        TreeNode[] seciliBulunan = { null };
        bstDugumleriCiz(kok, kok, konumlar, derinlikler, yaricap, seciliBulunan);

        if (seciliBulunan[0] != null) {
            bstSeciliBilgiGuncelle(seciliBulunan[0], derinlikler.getOrDefault(seciliBulunan[0], 0));
        } else {
            bstSeciliBilgiGuncelle(kok, 0);
        }
    }

    private void bstKonumHesapla(TreeNode dugum, int derinlik, int[] xSayac, int[] maxDerinlik,
            Map<TreeNode, double[]> konumlar, Map<TreeNode, Integer> derinlikler,
            double padX, double padY, double hStep, double vStep) {
        if (dugum == null) return;

        bstKonumHesapla(dugum.left, derinlik + 1, xSayac, maxDerinlik, konumlar, derinlikler, padX, padY, hStep, vStep);

        double x = padX + (xSayac[0]++) * hStep;
        double y = padY + derinlik * vStep;
        konumlar.put(dugum, new double[] { x, y });
        derinlikler.put(dugum, derinlik);
        if (derinlik > maxDerinlik[0]) {
            maxDerinlik[0] = derinlik;
        }

        bstKonumHesapla(dugum.right, derinlik + 1, xSayac, maxDerinlik, konumlar, derinlikler, padX, padY, hStep, vStep);
    }

    private void bstKenarlariCiz(TreeNode dugum, Map<TreeNode, double[]> konumlar) {
        if (dugum == null) return;
        double[] p = konumlar.get(dugum);

        if (dugum.left != null) {
            double[] l = konumlar.get(dugum.left);
            Line solDal = new Line(p[0], p[1], l[0], l[1]);
            solDal.setStroke(Color.web("#38bdf8", 0.7));
            solDal.setStrokeWidth(Math.max(1.2, 1.8 * bstZoom));
            bstTuval.getChildren().add(solDal);
            bstKenarlariCiz(dugum.left, konumlar);
        }
        if (dugum.right != null) {
            double[] r = konumlar.get(dugum.right);
            Line sagDal = new Line(p[0], p[1], r[0], r[1]);
            sagDal.setStroke(Color.web("#fb923c", 0.7));
            sagDal.setStrokeWidth(Math.max(1.2, 1.8 * bstZoom));
            bstTuval.getChildren().add(sagDal);
            bstKenarlariCiz(dugum.right, konumlar);
        }
    }

    private void bstDugumleriCiz(TreeNode dugum, TreeNode kok, Map<TreeNode, double[]> konumlar,
            Map<TreeNode, Integer> derinlikler, double yaricap, TreeNode[] seciliBulunan) {
        if (dugum == null) return;

        double[] pos = konumlar.get(dugum);
        int derinlik = derinlikler.getOrDefault(dugum, 0);
        Otel otel = dugum.otel;
        Locale tr = Locale.forLanguageTag("tr");

        boolean kokMu = (dugum == kok);
        boolean seciliMi = (bstSeciliOtelId != null && bstSeciliOtelId.equals(otel.getId()));
        if (seciliMi) {
            seciliBulunan[0] = dugum;
        }
        boolean araliktaMi = (bstVurguMin != null && bstVurguMax != null
                && otel.getFiyat() >= bstVurguMin && otel.getFiyat() <= bstVurguMax);

        Circle daire = new Circle(yaricap);
        if (araliktaMi) {
            daire.setFill(Color.web("#14532d"));
            daire.setStroke(seciliMi ? Color.web("#facc15") : Color.web("#4ade80"));
        } else if (kokMu) {
            daire.setFill(Color.web("#4c1d95"));
            daire.setStroke(seciliMi ? Color.web("#facc15") : Color.web("#c084fc"));
        } else {
            daire.setFill(Color.web("#1e293b"));
            daire.setStroke(seciliMi ? Color.web("#facc15") : Color.web("#38bdf8"));
        }
        daire.setStrokeWidth(seciliMi ? 3.2 : 1.8);

        double idFont = Math.max(8.0, 9.5 * bstZoom);
        double fiyatFont = Math.max(8.5, 10.0 * bstZoom);

        Label lblId = new Label("#" + otel.getId());
        lblId.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: " + idFont + "px; -fx-font-weight: bold;");

        Label lblFiyat = new Label(String.format(tr, "%,.0f₺", otel.getFiyat()));
        lblFiyat.setStyle("-fx-text-fill: #f8fafc; -fx-font-size: " + fiyatFont + "px; -fx-font-weight: bold;");

        VBox etiketler = new VBox(0, lblId, lblFiyat);
        etiketler.setAlignment(Pos.CENTER);

        StackPane dugumKutusu = new StackPane(daire, etiketler);
        dugumKutusu.setLayoutX(pos[0] - yaricap);
        dugumKutusu.setLayoutY(pos[1] - yaricap);
        dugumKutusu.setCursor(Cursor.HAND);

        Tooltip ipucu = new Tooltip("#" + otel.getId() + " — " + otel.getAd()
                + "\nŞehir: " + otel.getSehir()
                + "\nFiyat: " + String.format(tr, "%,.0f ₺", otel.getFiyat())
                + "\nDerinlik: " + derinlik + " | Boş Oda: " + otel.getBosOdaSayisi());
        ipucu.setShowDelay(Duration.millis(120));
        Tooltip.install(dugumKutusu, ipucu);

        dugumKutusu.setOnMouseClicked(e -> {
            bstSeciliOtelId = otel.getId();
            bstAgaciCiz();
        });

        bstTuval.getChildren().add(dugumKutusu);

        bstDugumleriCiz(dugum.left, kok, konumlar, derinlikler, yaricap, seciliBulunan);
        bstDugumleriCiz(dugum.right, kok, konumlar, derinlikler, yaricap, seciliBulunan);
    }

    private void bstSeciliBilgiGuncelle(TreeNode dugum, int derinlik) {
        if (dugum == null || dugum.otel == null) return;
        Otel o = dugum.otel;
        Locale tr = Locale.forLanguageTag("tr");
        String ilce = (o.getIlce() != null && !o.getIlce().isEmpty()) ? ", " + o.getIlce() : "";
        lblBstSeciliBaslik.setText("Seçili Düğüm: #" + o.getId() + " • " + o.getAd()
                + " (" + o.getSehir() + ilce + ")  —  "
                + String.format(tr, "%,.0f ₺ / Gece", o.getFiyat())
                + "  •  Derinlik: " + derinlik
                + "  •  Boş Oda: " + o.getBosOdaSayisi());

        String solMetin = (dugum.left != null)
                ? "#" + dugum.left.otel.getId() + " " + dugum.left.otel.getAd()
                        + " (" + String.format(tr, "%,.0f ₺", dugum.left.otel.getFiyat()) + ")"
                : "Yok (yaprak)";
        String sagMetin = (dugum.right != null)
                ? "#" + dugum.right.otel.getId() + " " + dugum.right.otel.getAd()
                        + " (" + String.format(tr, "%,.0f ₺", dugum.right.otel.getFiyat()) + ")"
                : "Yok (yaprak)";

        lblBstSeciliDetay.setText("Sol Çocuk (< Daha Ucuz): " + solMetin + "    |    Sağ Çocuk (> Daha Pahalı): " + sagMetin);
    }

    // ==================== İŞLEM YIĞINI (LIFO STACK / GERİ AL) ====================

    private void geriAlButonunuGuncelle() {
        if (btnGeriAl == null) return;
        Islem[] gecmis = otelSistemi.islemGecmisiniGetir();
        int adet = (gecmis == null) ? 0 : gecmis.length;
        boolean varMi = otelSistemi.geriAlinabilirMi();

        btnGeriAl.setText("↶ Geri Al (" + adet + ")");
        btnGeriAl.setDisable(!varMi);
        btnGeriAl.setOpacity(varMi ? 1.0 : 0.45);

        if (btnModalGeriAl != null) {
            btnModalGeriAl.setDisable(!varMi);
            btnModalGeriAl.setOpacity(varMi ? 1.0 : 0.45);
        }
    }

    @FXML
    private void islemGecmisiAc() {
        if (!context.adminOturumuAcikMi()) return;
        dropdown.setVisible(false);
        islemGecmisiniYenile();
        islemGecmisiModal.setVisible(true);
    }

    @FXML
    private void islemGecmisiKapat() {
        islemGecmisiModal.setVisible(false);
    }

    private void islemGecmisiniYenile() {
        geriAlButonunuGuncelle();
        islemListeKutusu.getChildren().clear();

        Islem[] gecmis = otelSistemi.islemGecmisiniGetir();
        Islem tepe = otelSistemi.sonIslemiGor();

        if (gecmis == null || gecmis.length == 0) {
            lblYiginOzet.setText("Yığında geri alınabilecek işlem bulunmuyor.");
            Label bos = new Label("Henüz kaydedilmiş bir işlem yok. Otel ekleme, güncelleme, silme veya rezervasyon işlemleri LIFO sırasıyla burada görünür.");
            bos.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 13px; -fx-padding: 24px;");
            bos.setWrapText(true);
            islemListeKutusu.getChildren().add(bos);
            return;
        }

        lblYiginOzet.setText("Yığında toplam " + gecmis.length + " işlem var • En üstteki (TOP) işlem ilk geri alınır");

        boolean tersGez = gecmis.length > 1 && gecmis[gecmis.length - 1] == tepe;
        int sira = 1;
        if (tersGez) {
            for (int i = gecmis.length - 1; i >= 0; i--) {
                islemListeKutusu.getChildren().add(islemSatiriOlustur(gecmis[i], sira == 1, sira));
                sira++;
            }
        } else {
            for (int i = 0; i < gecmis.length; i++) {
                islemListeKutusu.getChildren().add(islemSatiriOlustur(gecmis[i], sira == 1, sira));
                sira++;
            }
        }
    }

    private HBox islemSatiriOlustur(Islem islem, boolean tepeMi, int sira) {
        HBox satir = new HBox(12);
        satir.setAlignment(Pos.CENTER_LEFT);
        satir.setStyle(tepeMi
                ? "-fx-background-color: #2e1065; -fx-background-radius: 10px; -fx-border-color: #a855f7; -fx-border-radius: 10px; -fx-padding: 12px;"
                : "-fx-background-color: #1e293b; -fx-background-radius: 10px; -fx-border-color: #334155; -fx-border-radius: 10px; -fx-padding: 12px;");

        Label lblEtiket = new Label(tepeMi ? "TOP #" + sira : "#" + sira);
        lblEtiket.setStyle(tepeMi
                ? "-fx-background-color: #7c3aed; -fx-text-fill: white; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 4px 8px; -fx-background-radius: 6px;"
                : "-fx-background-color: #334155; -fx-text-fill: #cbd5e1; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 4px 8px; -fx-background-radius: 6px;");

        VBox bilgi = new VBox(3);
        Label lblTur = new Label(islemTuruMetni(islem));
        lblTur.setStyle("-fx-text-fill: #f8fafc; -fx-font-size: 13px; -fx-font-weight: bold;");

        Label lblDetay = new Label(islemDetayMetni(islem));
        lblDetay.setStyle("-fx-text-fill: #cbd5e1; -fx-font-size: 12px;");
        lblDetay.setWrapText(true);

        bilgi.getChildren().addAll(lblTur, lblDetay);
        HBox.setHgrow(bilgi, Priority.ALWAYS);

        satir.getChildren().addAll(lblEtiket, bilgi);
        return satir;
    }

    private String islemTuruMetni(Islem islem) {
        if (islem == null || islem.getTur() == null) return "İşlem";
        switch (islem.getTur()) {
            case OTEL_EKLE:
                return "Otel Ekleme (Geri alınırsa otel kaldırılır)";
            case OTEL_SIL:
                return "Otel Silme (Geri alınırsa otel geri yüklenir)";
            case OTEL_GUNCELLE:
                return "Otel Güncelleme (Geri alınırsa eski değerler döner)";
            case REZERVASYON_TALEP_EKLE:
                return "Rezervasyon Oluşturma (Geri alınırsa iptal edilir)";
            default:
                return islem.getTur().name();
        }
    }

    private String islemDetayMetni(Islem islem) {
        if (islem == null || islem.getVeri() == null) return "-";
        Object veri = islem.getVeri();
        if (veri instanceof Otel) {
            Otel o = (Otel) veri;
            return "Otel #" + o.getId() + " • " + o.getAd() + " (" + o.getSehir() + ") • "
                    + String.format("%,.0f ₺", o.getFiyat()) + " • Boş Oda: " + o.getBosOdaSayisi();
        }
        if (veri instanceof Rezervasyon) {
            Rezervasyon r = (Rezervasyon) veri;
            return "Rezervasyon #" + r.getId() + " • Otel #" + r.getOtelId()
                    + " • Müşteri: " + r.getMusteriAdi() + " • Durum: " + r.getDurum();
        }
        return veri.toString();
    }

    @FXML
    private void sonIslemiGeriAlTiklandi() {
        if (!context.adminOturumuAcikMi()) return;
        Islem sonIslem = otelSistemi.sonIslemiGor();
        if (sonIslem == null) {
            bilgiGoster("İşlem Yığını Boş", "Geri alınacak bir işlem bulunmuyor.");
            geriAlButonunuGuncelle();
            return;
        }

        String ozet = islemTuruMetni(sonIslem) + "\n" + islemDetayMetni(sonIslem);
        boolean basarili = otelSistemi.sonIslemiGeriAl();

        if (basarili) {
            anaEkranKartlariniTazele();
            geriAlButonunuGuncelle();
            if (islemGecmisiModal.isVisible()) {
                islemGecmisiniYenile();
            }
            if (rezervasyonModal.isVisible()) {
                rezervasyonListesiniYenile();
            }
            if (bstModal.isVisible()) {
                bstAgaciCiz();
            }
            bilgiGoster("İşlem Geri Alındı (LIFO)", "Son işlem başarıyla geri alındı:\n\n" + ozet);
        } else {
            geriAlButonunuGuncelle();
            bilgiGoster("Geri Alınamadı", "Son işlem geri alınamadı (kayıt daha önce değişmiş olabilir).");
        }
    }

    // ==================== REZERVASYON & FIFO KUYRUK PANELİ ====================

    @FXML
    private void rezervasyonlarAc() {
        if (context.getAktifKullanici() == null) return;
        dropdown.setVisible(false);
        aktifRezFiltresi = REZ_FILTRE_TUMU;
        rezervasyonSekmeStilleriniGuncelle();
        rezervasyonListesiniYenile();
        rezervasyonModal.setVisible(true);
    }

    @FXML
    private void rezervasyonlarKapat() {
        rezervasyonModal.setVisible(false);
    }

    @FXML
    private void rezFiltreTumu() {
        aktifRezFiltresi = REZ_FILTRE_TUMU;
        rezervasyonSekmeStilleriniGuncelle();
        rezervasyonListesiniYenile();
    }

    @FXML
    private void rezFiltreOnayli() {
        aktifRezFiltresi = REZ_FILTRE_ONAYLI;
        rezervasyonSekmeStilleriniGuncelle();
        rezervasyonListesiniYenile();
    }

    @FXML
    private void rezFiltreSirada() {
        aktifRezFiltresi = REZ_FILTRE_SIRADA;
        rezervasyonSekmeStilleriniGuncelle();
        rezervasyonListesiniYenile();
    }

    private void rezervasyonSekmeStilleriniGuncelle() {
        String aktifStil = "-fx-background-color: #0ea5e9; -fx-text-fill: white; -fx-font-size: 12px; -fx-font-weight: bold; -fx-background-radius: 8px; -fx-padding: 7px 14px;";
        String pasifStil = "-fx-background-color: #1e293b; -fx-text-fill: #cbd5e1; -fx-font-size: 12px; -fx-font-weight: bold; -fx-background-radius: 8px; -fx-padding: 7px 14px;";

        btnRezTumu.setStyle(REZ_FILTRE_TUMU.equals(aktifRezFiltresi) ? aktifStil : pasifStil);
        btnRezOnayli.setStyle(REZ_FILTRE_ONAYLI.equals(aktifRezFiltresi) ? aktifStil : pasifStil);
        btnRezSirada.setStyle(REZ_FILTRE_SIRADA.equals(aktifRezFiltresi) ? aktifStil : pasifStil);
    }

    private void rezervasyonListesiniYenile() {
        Kullanici aktif = context.getAktifKullanici();
        if (aktif == null) return;

        boolean admin = context.adminOturumuAcikMi();
        lblRezBaslik.setText(admin ? "Tüm Rezervasyonlar & FIFO Bekleme Kuyruğu" : "Rezervasyonlarım");

        Rezervasyon[] kaynak = admin
                ? otelSistemi.tumRezervasyonlariGetir()
                : otelSistemi.kullaniciRezervasyonlariniGetir(aktif.getKullaniciAdi());

        Rezervasyon[] tumBekleyenler = otelSistemi.bekleyenRezervasyonlariGetir();

        int onayliSayi = 0;
        int siradaSayi = 0;
        for (Rezervasyon r : kaynak) {
            if ("SIRADA".equalsIgnoreCase(r.getDurum())) {
                siradaSayi++;
            } else {
                onayliSayi++;
            }
        }
        lblRezOzet.setText("Onaylı: " + onayliSayi + "  •  Bekleme Kuyruğunda (FIFO): " + siradaSayi);

        rezervasyonListeKutusu.getChildren().clear();

        int eklenen = 0;
        for (Rezervasyon r : kaynak) {
            boolean sirada = "SIRADA".equalsIgnoreCase(r.getDurum());
            if (REZ_FILTRE_ONAYLI.equals(aktifRezFiltresi) && sirada) continue;
            if (REZ_FILTRE_SIRADA.equals(aktifRezFiltresi) && !sirada) continue;

            int siraNo = sirada ? otelKuyrukSirasiBul(tumBekleyenler, r) : 0;
            boolean kuyruktaIlk = sirada && (siraNo == 1);

            rezervasyonListeKutusu.getChildren().add(rezervasyonSatiriOlustur(r, admin, siraNo, kuyruktaIlk));
            eklenen++;
        }

        if (eklenen == 0) {
            Label bos = new Label("Bu kategoride henüz rezervasyon kaydı bulunmuyor.");
            bos.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 14px; -fx-padding: 25px;");
            rezervasyonListeKutusu.getChildren().add(bos);
        }
    }

    private int otelKuyrukSirasiBul(Rezervasyon[] bekleyenler, Rezervasyon hedef) {
        int sira = 0;
        for (Rezervasyon b : bekleyenler) {
            if (b.getOtelId() == hedef.getOtelId()) {
                sira++;
                if (b.getId() == hedef.getId()) {
                    return sira;
                }
            }
        }
        return 0;
    }

    private Rezervasyon otelIcinIlkBekleyeniBul(int otelId) {
        Rezervasyon[] bekleyenler = otelSistemi.bekleyenRezervasyonlariGetir();
        for (Rezervasyon b : bekleyenler) {
            if (b.getOtelId() == otelId) {
                return b;
            }
        }
        return null;
    }

    private HBox rezervasyonSatiriOlustur(Rezervasyon r, boolean admin, int siraNo, boolean kuyruktaIlk) {
        HBox satir = new HBox(14);
        satir.setAlignment(Pos.CENTER_LEFT);
        satir.setStyle("-fx-background-color: #1e293b; -fx-background-radius: 10px; -fx-border-color: #334155; -fx-border-radius: 10px; -fx-padding: 14px;");

        Otel otel = otelSistemi.otelBul(r.getOtelId());
        String otelBaslik = (otel != null)
                ? otel.getAd() + " (" + otel.getSehir() + ")"
                : "Otel #" + r.getOtelId();

        VBox bilgi = new VBox(5);
        HBox ust = new HBox(10);
        ust.setAlignment(Pos.CENTER_LEFT);

        Label lblOtel = new Label("#" + r.getId() + " • " + otelBaslik);
        lblOtel.setStyle("-fx-text-fill: #f8fafc; -fx-font-size: 14px; -fx-font-weight: bold;");

        boolean sirada = "SIRADA".equalsIgnoreCase(r.getDurum());
        Label lblDurum = new Label(sirada ? "SIRADA (FIFO #" + siraNo + ")" : "ONAYLANDI");
        lblDurum.setStyle(sirada
                ? "-fx-background-color: #451a03; -fx-text-fill: #fbbf24; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 3px 8px; -fx-background-radius: 6px; -fx-border-color: #b45309; -fx-border-radius: 6px;"
                : "-fx-background-color: #14532d; -fx-text-fill: #86efac; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 3px 8px; -fx-background-radius: 6px;");

        ust.getChildren().addAll(lblOtel, lblDurum);

        String telMetin = (r.getTelefon() != null && !r.getTelefon().isEmpty()) ? r.getTelefon() : "-";
        String tarihMetin = (r.getGirisTarihi() != null && !r.getGirisTarihi().isEmpty()) ? r.getGirisTarihi() : "-";
        Label lblAlt = new Label("Müşteri: " + r.getMusteriAdi()
                + "  |  Tel: " + telMetin
                + "  |  " + r.getOda()
                + " (" + r.getKisiSayisi() + " kişi)"
                + "  |  Tarih: " + tarihMetin);
        lblAlt.setStyle("-fx-text-fill: #cbd5e1; -fx-font-size: 12px;");
        lblAlt.setWrapText(true);

        bilgi.getChildren().addAll(ust, lblAlt);
        HBox.setHgrow(bilgi, Priority.ALWAYS);

        HBox aksiyonlar = new HBox(8);
        aksiyonlar.setAlignment(Pos.CENTER_RIGHT);

        if (admin && kuyruktaIlk) {
            Button btnOnayla = new Button("Sıradakini Onayla");
            hoverEffect(btnOnayla, "#15803d", "#16a34a", 6);
            btnOnayla.setOnAction(e -> siradakiniManuelOnayla(r));
            aksiyonlar.getChildren().add(btnOnayla);
        }

        Button btnIptal = new Button("İptal Et");
        hoverEffect(btnIptal, "#991b1b", "#dc2626", 6);
        btnIptal.setOnAction(e -> rezervasyonIptalOnayla(r));
        aksiyonlar.getChildren().add(btnIptal);

        satir.getChildren().addAll(bilgi, aksiyonlar);
        return satir;
    }

    private void siradakiniManuelOnayla(Rezervasyon r) {
        Rezervasyon onaylanan = otelSistemi.otelIcinSiradakiniOnayla(r.getOtelId());
        if (onaylanan != null) {
            rezervasyonListesiniYenile();
            anaEkranKartlariniTazele();
            bilgiGoster("FIFO Onaylandı", "#" + onaylanan.getId() + " numaralı (" + onaylanan.getMusteriAdi()
                    + ") rezervasyon bekleme kuyruğundan çıkarılarak ONAYLANDI durumuna alındı.");
        }
    }

    private void rezervasyonIptalOnayla(Rezervasyon r) {
        Alert onay = new Alert(Alert.AlertType.CONFIRMATION);
        onay.setTitle("Rezervasyon İptali");
        onay.setHeaderText("#" + r.getId() + " numaralı rezervasyon iptal edilsin mi?");
        onay.setContentText("Müşteri: " + r.getMusteriAdi() + " | Durum: " + r.getDurum());

        Optional<ButtonType> karar = onay.showAndWait();
        if (karar.isEmpty() || karar.get() != ButtonType.OK) return;

        boolean onayliydi = !"SIRADA".equalsIgnoreCase(r.getDurum());
        Rezervasyon oncekiIlkBekleyen = onayliydi ? otelIcinIlkBekleyeniBul(r.getOtelId()) : null;

        boolean silindi = otelSistemi.rezervasyonIptalEt(r.getId());
        if (silindi) {
            rezervasyonListesiniYenile();
            anaEkranKartlariniTazele();

            if (onayliydi && oncekiIlkBekleyen != null) {
                bilgiGoster("İptal & Otomatik FIFO Onayı",
                        "Rezervasyon iptal edildi.\nBoşalan odaya bekleme kuyruğundaki ilk kişi (#"
                                + oncekiIlkBekleyen.getId() + " - " + oncekiIlkBekleyen.getMusteriAdi()
                                + ") otomatik olarak ONAYLANDI!");
            } else if (onayliydi) {
                bilgiGoster("Rezervasyon İptal Edildi",
                        "Rezervasyon iptal edildi ve otelin boş oda sayısı 1 artırıldı.");
            } else {
                bilgiGoster("Kuyruktan Çıkarıldı",
                        "Bekleme sırasındaki rezervasyon talebi iptal edildi.");
            }
        }
    }

    private void anaEkranKartlariniTazele() {
        filtreleTiklandi();
    }

    private void bilgiGoster(String baslik, String mesaj) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(baslik);
        alert.setHeaderText(null);
        alert.setContentText(mesaj);
        alert.showAndWait();
    }

    // ==================== ÇOKLU FİLTRELEME & FİYAT BST ====================

    @FXML
    private void gelismisFiltreAcKapat() {
        boolean acik = !gelismisFiltreBar.isVisible();
        gelismisFiltreBar.setVisible(acik);
        gelismisFiltreBar.setManaged(acik);
        btnGelismisFiltre.setText(acik ? "Gelişmiş ▴" : "Gelişmiş ▾");
    }

    private boolean gelismisFiltreAktifMi() {
        return (cmbYildizFiltre != null && !"Tümü".equals(cmbYildizFiltre.getValue()))
                || (cmbPuanFiltre != null && !"Tümü".equals(cmbPuanFiltre.getValue()))
                || (cmbOzellikFiltre != null && !"Tümü".equals(cmbOzellikFiltre.getValue()))
                || (chkSadeceMusait != null && chkSadeceMusait.isSelected())
                || (chkSadeceUcretsizIptal != null && chkSadeceUcretsizIptal.isSelected());
    }

    private Otel[] gelismisFiltreleriUygula(Otel[] kaynak) {
        if (kaynak == null || kaynak.length == 0 || !gelismisFiltreAktifMi()) {
            return kaynak;
        }

        int minYildiz = 0;
        String y = cmbYildizFiltre.getValue();
        if ("5 Yıldız".equals(y)) minYildiz = 5;
        else if ("4+ Yıldız".equals(y)) minYildiz = 4;
        else if ("3+ Yıldız".equals(y)) minYildiz = 3;
        else if ("2+ Yıldız".equals(y)) minYildiz = 2;

        double minPuan = 0.0;
        String p = cmbPuanFiltre.getValue();
        if ("9.0+".equals(p)) minPuan = 9.0;
        else if ("8.5+".equals(p)) minPuan = 8.5;
        else if ("8.0+".equals(p)) minPuan = 8.0;
        else if ("7.0+".equals(p)) minPuan = 7.0;

        Locale tr = Locale.forLanguageTag("tr");
        String ozellik = "Tümü".equals(cmbOzellikFiltre.getValue()) ? "" : cmbOzellikFiltre.getValue().toLowerCase(tr);
        boolean sadeceMusait = chkSadeceMusait.isSelected();
        boolean sadeceUcretsiz = chkSadeceUcretsizIptal.isSelected();

        Otel[] gecici = new Otel[kaynak.length];
        int adet = 0;
        for (Otel o : kaynak) {
            if (minYildiz > 0 && o.getYildiz() < minYildiz) continue;
            if (minPuan > 0.0 && o.getPuan() < minPuan) continue;
            if (sadeceMusait && o.getBosOdaSayisi() <= 0) continue;
            if (sadeceUcretsiz && !o.isUcretsizIptal()) continue;
            if (!ozellik.isEmpty()) {
                String otelOz = (o.getOzellikler() == null) ? "" : o.getOzellikler().toLowerCase(tr);
                if (!otelOz.contains(ozellik)) continue;
            }
            gecici[adet++] = o;
        }

        Otel[] sonuc = new Otel[adet];
        System.arraycopy(gecici, 0, sonuc, 0, adet);
        return sonuc;
    }

    @FXML
    private void anaSayfayaDon() {
        if (anaBorderPane != null && anaListeGorunumu != null) {
            context.setSeciliOtel(null);
            anaBorderPane.setCenter(anaListeGorunumu);
        }
        filtreSifirla();
    }

    @FXML
    private void filtreSifirla() {
        if (anaBorderPane != null && anaListeGorunumu != null) {
            context.setSeciliOtel(null);
            anaBorderPane.setCenter(anaListeGorunumu);
        }
        txtSehir.clear();
        txtMinFiyat.clear();
        txtMaxFiyat.clear();
        cmbSiralama.setValue(SIRA_VARSAYILAN);
        cmbYildizFiltre.setValue("Tümü");
        cmbPuanFiltre.setValue("Tümü");
        cmbOzellikFiltre.setValue("Tümü");
        chkSadeceMusait.setSelected(false);
        chkSadeceUcretsizIptal.setSelected(false);

        Otel[] tumOteller = otelSistemi.otelleriGetir();
        otelleriEkranaBas(tumOteller);
        sonucBilgisiGuncelle(tumOteller.length, false, SIRA_VARSAYILAN);
    }

    @FXML
    private void filtreleTiklandi() {
        if (anaBorderPane != null && anaListeGorunumu != null && anaBorderPane.getCenter() != anaListeGorunumu) {
            context.setSeciliOtel(null);
            anaBorderPane.setCenter(anaListeGorunumu);
        }

        String aranan = (txtSehir.getText() == null) ? "" : txtSehir.getText().trim();
        String minStr = (txtMinFiyat.getText() == null) ? "" : txtMinFiyat.getText().trim().replace(",", ".");
        String maxStr = (txtMaxFiyat.getText() == null) ? "" : txtMaxFiyat.getText().trim().replace(",", ".");
        String siralama = (cmbSiralama.getValue() == null) ? SIRA_VARSAYILAN : cmbSiralama.getValue();

        boolean fiyatAraligiVar = !minStr.isEmpty() || !maxStr.isEmpty();
        double minFiyat = 0;
        double maxFiyat = Double.MAX_VALUE;

        if (fiyatAraligiVar) {
            try {
                if (!minStr.isEmpty()) minFiyat = Double.parseDouble(minStr);
                if (!maxStr.isEmpty()) maxFiyat = Double.parseDouble(maxStr);
                if (!Double.isFinite(minFiyat) || !Double.isFinite(maxFiyat)) {
                    lblSonucBilgi.setStyle("-fx-text-fill: #f87171; -fx-font-size: 13px; -fx-font-weight: bold;");
                    lblSonucBilgi.setText("Lütfen Min / Max fiyat alanlarına geçerli sayı giriniz.");
                    return;
                }
                if (minFiyat < 0 || maxFiyat < 0) {
                    lblSonucBilgi.setStyle("-fx-text-fill: #f87171; -fx-font-size: 13px; -fx-font-weight: bold;");
                    lblSonucBilgi.setText("Fiyat değerleri negatif olamaz!");
                    return;
                }
                if (minFiyat > maxFiyat) {
                    lblSonucBilgi.setStyle("-fx-text-fill: #f87171; -fx-font-size: 13px; -fx-font-weight: bold;");
                    lblSonucBilgi.setText("Minimum fiyat, maksimum fiyattan büyük olamaz!");
                    return;
                }
            } catch (NumberFormatException e) {
                lblSonucBilgi.setStyle("-fx-text-fill: #f87171; -fx-font-size: 13px; -fx-font-weight: bold;");
                lblSonucBilgi.setText("Lütfen Min / Max fiyat alanlarına geçerli sayı giriniz.");
                return;
            }
        }

        Otel[] sonuclar;
        if (fiyatAraligiVar) {
            sonuclar = otelSistemi.fiyataGoreAra(minFiyat, maxFiyat);
            if (SIRA_AZALAN.equals(siralama)) {
                diziyiTersCevir(sonuclar);
            }
            if (!aranan.isEmpty()) {
                sonuclar = kesisimAl(sonuclar, otelSistemi.otelleriAra(aranan));
            }
        } else if (SIRA_ARTAN.equals(siralama)) {
            sonuclar = otelSistemi.fiyataGoreSirala();
            if (!aranan.isEmpty()) {
                sonuclar = kesisimAl(sonuclar, otelSistemi.otelleriAra(aranan));
            }
        } else if (SIRA_AZALAN.equals(siralama)) {
            sonuclar = otelSistemi.fiyataGoreAzalanSirala();
            if (!aranan.isEmpty()) {
                sonuclar = kesisimAl(sonuclar, otelSistemi.otelleriAra(aranan));
            }
        } else {
            sonuclar = aranan.isEmpty() ? otelSistemi.otelleriGetir() : otelSistemi.otelleriAra(aranan);
        }

        sonuclar = gelismisFiltreleriUygula(sonuclar);
        otelleriEkranaBas(sonuclar);
        boolean filtreAktif = !aranan.isEmpty() || fiyatAraligiVar
                || !SIRA_VARSAYILAN.equals(siralama) || gelismisFiltreAktifMi();
        sonucBilgisiGuncelle(sonuclar.length, filtreAktif, siralama);
    }

    private void diziyiTersCevir(Otel[] dizi) {
        if (dizi == null) return;
        int sol = 0;
        int sag = dizi.length - 1;
        while (sol < sag) {
            Otel gecici = dizi[sol];
            dizi[sol] = dizi[sag];
            dizi[sag] = gecici;
            sol++;
            sag--;
        }
    }

    private Otel[] kesisimAl(Otel[] siraliKaynak, Otel[] arananEslesmeler) {
        if (siraliKaynak == null || arananEslesmeler == null) return new Otel[0];
        Otel[] gecici = new Otel[siraliKaynak.length];
        int adet = 0;
        for (Otel o1 : siraliKaynak) {
            for (Otel o2 : arananEslesmeler) {
                if (o1.getId() == o2.getId()) {
                    gecici[adet++] = o1;
                    break;
                }
            }
        }
        Otel[] sonuc = new Otel[adet];
        System.arraycopy(gecici, 0, sonuc, 0, adet);
        return sonuc;
    }

    private void sonucBilgisiGuncelle(int adet, boolean filtreAktif, String siralama) {
        lblSonucBilgi.setStyle("-fx-text-fill: #e2e8f0; -fx-font-size: 13px; -fx-font-weight: bold;");
        if (!filtreAktif) {
            lblSonucBilgi.setText("Toplam " + adet + " otel listeleniyor");
        } else {
            lblSonucBilgi.setText(adet + " otel bulundu • Sıralama: " + siralama);
        }
    }

    // ==================== OTEL KARTLARI ====================

    public void otelleriEkranaBas(Otel[] oteller) {
        odaKartlariPane.getChildren().clear();
        geriAlButonunuGuncelle();

        if (oteller == null || oteller.length == 0) {
            Label bos = new Label("Arama kriterlerine uygun otel bulunamadı.");
            bos.setStyle("-fx-text-fill: #e2e8f0; -fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 30px;");
            odaKartlariPane.getChildren().add(bos);
            return;
        }

        for (Otel otel : oteller) {
            VBox kart = otelKartiOlustur(otel);
            odaKartlariPane.getChildren().add(kart);
        }
    }

    private Image kartGorseliYukle(String gorselAdi) {
        if (gorselAdi != null && !gorselAdi.trim().isEmpty()) {
            String temizAd = gorselAdi.trim();
            File[] adayDosyalar = {
                new File("gorseller", temizAd),
                new File("GÖRSELLER", temizAd),
                new File(temizAd)
            };
            for (File f : adayDosyalar) {
                if (f.exists() && f.isFile()) {
                    return new Image(f.toURI().toString(), KART_GENISLIK * 2, 0, true, true, true);
                }
            }
        }
        return varsayilanOtelGorseli;
    }

    private void orantiliKirpVeBagla(ImageView imageView, Image img, double hedefW, double hedefH) {
        imageView.setFitWidth(hedefW);
        imageView.setFitHeight(hedefH);
        imageView.setPreserveRatio(false);
        imageView.setSmooth(true);

        if (img == null) return;
        imageView.setImage(img);

        Runnable uygula = () -> {
            if (img.isError()) {
                if (varsayilanOtelGorseli != null) {
                    imageView.setImage(varsayilanOtelGorseli);
                    viewportUygula(imageView, varsayilanOtelGorseli, hedefW, hedefH);
                }
                return;
            }
            viewportUygula(imageView, img, hedefW, hedefH);
        };

        if (img.getWidth() > 0 && img.getHeight() > 0) {
            uygula.run();
        } else {
            img.progressProperty().addListener((obs, eski, yeni) -> {
                if (yeni.doubleValue() >= 1.0) {
                    uygula.run();
                }
            });
            img.errorProperty().addListener((obs, eski, hatali) -> {
                if (hatali) {
                    uygula.run();
                }
            });
        }
    }

    private void viewportUygula(ImageView imageView, Image img, double hedefW, double hedefH) {
        double w = img.getWidth();
        double h = img.getHeight();
        if (w <= 0 || h <= 0) return;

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

    private VBox otelKartiOlustur(Otel otel) {
        VBox kart = new VBox(8);
        kart.setPrefWidth(KART_GENISLIK);
        kart.setStyle("-fx-background-color: rgba(30, 41, 59, 0.94); -fx-background-radius: 12px; -fx-padding: 0 0 12px 0;");

        StackPane resimKutu = new StackPane();
        resimKutu.setPrefSize(KART_GENISLIK, KART_RESIM_YUKSEKLIK);
        resimKutu.setMinSize(KART_GENISLIK, KART_RESIM_YUKSEKLIK);
        resimKutu.setMaxSize(KART_GENISLIK, KART_RESIM_YUKSEKLIK);
        resimKutu.setCursor(Cursor.HAND);

        ImageView imageView = new ImageView();
        Image img = kartGorseliYukle(otel.getGorsel());
        orantiliKirpVeBagla(imageView, img, KART_GENISLIK, KART_RESIM_YUKSEKLIK);

        Rectangle clip = new Rectangle(KART_GENISLIK, KART_RESIM_YUKSEKLIK);
        clip.setArcWidth(22);
        clip.setArcHeight(22);
        resimKutu.setClip(clip);

        String tur = (otel.getKonaklamaTuru() != null && !otel.getKonaklamaTuru().isEmpty()) ? otel.getKonaklamaTuru() : "Otel";
        Label lblTur = new Label(tur);
        lblTur.setStyle("-fx-background-color: rgba(15, 23, 42, 0.85); -fx-text-fill: #f1f5f9; -fx-font-size: 11px; -fx-font-weight: bold; -fx-padding: 3px 8px; -fx-background-radius: 6px;");
        StackPane.setAlignment(lblTur, Pos.TOP_LEFT);
        StackPane.setMargin(lblTur, new Insets(8, 0, 0, 8));

        Label lblPuan = new Label(String.format("%.1f", otel.getPuan()));
        lblPuan.setStyle(puanRozetStili(otel.getPuan(), 12, "3px 8px"));
        StackPane.setAlignment(lblPuan, Pos.TOP_RIGHT);
        StackPane.setMargin(lblPuan, new Insets(8, 8, 0, 0));

        resimKutu.getChildren().addAll(imageView, lblTur, lblPuan);
        resimKutu.setOnMouseClicked(e -> detayAc(otel));

        VBox bilgiKutusu = new VBox(5);
        bilgiKutusu.setPadding(new Insets(2, 12, 0, 12));

        Label lblAd = new Label(otel.getAd());
        lblAd.setMaxWidth(KART_GENISLIK - 24);
        lblAd.setStyle("-fx-text-fill: #f8fafc; -fx-font-size: 14px; -fx-font-weight: bold;");

        HBox konumSatiri = new HBox(6);
        konumSatiri.setAlignment(Pos.CENTER_LEFT);
        String ilce = (otel.getIlce() != null && !otel.getIlce().isEmpty()) ? ", " + otel.getIlce() : "";
        Label lblKonum = new Label(otel.getSehir() + ilce);
        lblKonum.setStyle("-fx-text-fill: #cbd5e1; -fx-font-size: 12px;");

        Region rKonum = new Region();
        HBox.setHgrow(rKonum, Priority.ALWAYS);

        int yildizSayisi = Math.max(1, Math.min(5, otel.getYildiz()));
        Label lblYildiz = new Label("★".repeat(yildizSayisi));
        lblYildiz.setStyle("-fx-text-fill: #facc15; -fx-font-size: 13px;");
        konumSatiri.getChildren().addAll(lblKonum, rKonum, lblYildiz);

        HBox durumSatiri = new HBox(8);
        durumSatiri.setAlignment(Pos.CENTER_LEFT);

        Label lblOda;
        if (otel.getBosOdaSayisi() > 0) {
            lblOda = new Label("Boş Oda: " + otel.getBosOdaSayisi());
            lblOda.setStyle("-fx-text-fill: #38bdf8; -fx-font-size: 11px; -fx-font-weight: bold;");
        } else {
            lblOda = new Label("Dolu • Bekleme Sırası");
            lblOda.setStyle("-fx-text-fill: #fbbf24; -fx-font-size: 11px; -fx-font-weight: bold;");
        }
        durumSatiri.getChildren().add(lblOda);

        if (otel.isUcretsizIptal()) {
            Label lblIptal = new Label("• Ücretsiz İptal");
            lblIptal.setStyle("-fx-text-fill: #4ade80; -fx-font-size: 11px; -fx-font-weight: bold;");
            durumSatiri.getChildren().add(lblIptal);
        } else {
            Label lblIptal = new Label("• Koşullu İptal");
            lblIptal.setStyle("-fx-text-fill: #fca5a5; -fx-font-size: 11px; -fx-font-weight: bold;");
            durumSatiri.getChildren().add(lblIptal);
        }

        bilgiKutusu.getChildren().addAll(lblAd, konumSatiri, durumSatiri);

        HBox altSatir = new HBox();
        altSatir.setAlignment(Pos.CENTER_LEFT);
        altSatir.setPadding(new Insets(4, 12, 0, 12));

        Label lblFiyat = new Label(String.format("%,.0f ₺ / Gece", otel.getFiyat()));
        lblFiyat.setStyle("-fx-text-fill: #38bdf8; -fx-font-size: 14px; -fx-font-weight: bold;");

        Region bosluk = new Region();
        HBox.setHgrow(bosluk, Priority.ALWAYS);

        Button btnDetay = new Button("İncele");
        hoverEffect(btnDetay, "#0ea5e9", "#0284c7", 6);
        btnDetay.setOnAction(e -> detayAc(otel));

        altSatir.getChildren().addAll(lblFiyat, bosluk, btnDetay);
        kart.getChildren().addAll(resimKutu, bilgiKutusu, altSatir);

        if (context.adminOturumuAcikMi()) {
            HBox adminSatir = new HBox(8);
            adminSatir.setAlignment(Pos.CENTER_RIGHT);
            adminSatir.setPadding(new Insets(4, 12, 0, 12));

            Button btnDuzenle = new Button("Düzenle");
            hoverEffect(btnDuzenle, "#334155", "#475569", 6);
            btnDuzenle.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(btnDuzenle, Priority.ALWAYS);
            btnDuzenle.setOnAction(e -> otelDuzenleAc(otel));

            Button btnSil = new Button("Sil");
            hoverEffect(btnSil, "#7f1d1d", "#dc2626", 6);
            btnSil.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(btnSil, Priority.ALWAYS);
            btnSil.setOnAction(e -> otelSilOnayla(otel));

            adminSatir.getChildren().addAll(btnDuzenle, btnSil);
            kart.getChildren().add(adminSatir);
        }

        kartHoverEkle(kart, imageView);

        return kart;
    }

    private void hoverEffect(Button btn, String normalHex, String hoverHex, double radius) {
        if (btn == null) return;
        String baseStyle = "-fx-text-fill: #ffffff; -fx-font-size: 12px; -fx-font-weight: bold; -fx-background-radius: " + radius + "px; -fx-padding: 7px 11px;";
        btn.setStyle(baseStyle + "-fx-background-color: " + normalHex + ";");
        btn.setCursor(Cursor.HAND);
        btn.setOnMouseEntered(e -> btn.setStyle(baseStyle + "-fx-background-color: " + hoverHex + ";"));
        btn.setOnMouseExited(e -> btn.setStyle(baseStyle + "-fx-background-color: " + normalHex + ";"));
    }

    @FXML
    private void dropdownAcKapat(MouseEvent event) {
        dropdown.setVisible(!dropdown.isVisible());
        event.consume();
    }

    private void detayAc(Otel secilenOtel) {
        try {
            context.setSeciliOtel(secilenOtel);

            FXMLLoader loader = new FXMLLoader(getClass().getResource("../view/OtelDetay.fxml"));
            Parent detayRoot = loader.load();

            DetayController controller = loader.getController();
            controller.otelYukle(secilenOtel);
            controller.setAnaEkran(anaBorderPane, anaListeGorunumu, this);

            anaBorderPane.setCenter(detayRoot);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void kartHoverEkle(VBox kart, Node gorsel) {
        Border normalBorder = new Border(new BorderStroke(Color.web("#334155"), BorderStrokeStyle.SOLID, new CornerRadii(12), new BorderWidths(1)));
        Border hoverBorder = new Border(new BorderStroke(Color.web("#38bdf8"), BorderStrokeStyle.SOLID, new CornerRadii(12), new BorderWidths(1)));

        String normalBg = "-fx-background-color: rgba(30, 41, 59, 0.94); -fx-background-radius: 12px; -fx-padding: 0 0 12px 0;";
        String hoverBg = "-fx-background-color: rgba(36, 50, 71, 0.98); -fx-background-radius: 12px; -fx-padding: 0 0 12px 0;";

        ScaleTransition buyut = new ScaleTransition(Duration.millis(220), gorsel);
        buyut.setToX(1.05);
        buyut.setToY(1.05);

        ScaleTransition kucult = new ScaleTransition(Duration.millis(220), gorsel);
        kucult.setToX(1.0);
        kucult.setToY(1.0);

        kart.setBorder(normalBorder);
        kart.setStyle(normalBg);
        kart.setCursor(Cursor.HAND);

        kart.setOnMouseEntered(e -> {
            kart.setBorder(hoverBorder);
            kart.setStyle(hoverBg);
            kucult.stop();
            buyut.playFromStart();
        });

        kart.setOnMouseExited(e -> {
            kart.setBorder(normalBorder);
            kart.setStyle(normalBg);
            buyut.stop();
            kucult.playFromStart();
        });
    }

    @FXML
    public void loginPage() {
        try {
            dropdown.setVisible(false);
            context.oturumuKapat();

            FXMLLoader loader = new FXMLLoader(getClass().getResource("../view/LoginPage.fxml"));
            Parent loginRoot = loader.load();

            anaBorderPane.getScene().setRoot(loginRoot);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ==================== ADMİN: 14 ALANLI OTEL EKLE / DÜZENLE / SİL & EK GALERİ ====================

    private void modalGaleriTemizle() {
        for (int i = 0; i < EK_GALERI_MAX; i++) {
            modalEkGorseller[i] = null;
        }
        duzenlenenEskiTabanAd = null;
        modalGaleriOnizlemeYenile();
    }

    private void mevcutEkGaleriyiYukle(Otel otel) {
        for (int i = 0; i < EK_GALERI_MAX; i++) {
            modalEkGorseller[i] = null;
        }
        duzenlenenEskiTabanAd = tabanAdBul(otel.getGorsel(), otel.getId());

        String[] uzantilar = { ".jpg", ".jpeg", ".png" };
        int indeks = 0;
        for (int ekNo = 2; ekNo <= 4 && indeks < EK_GALERI_MAX; ekNo++) {
            for (String uz : uzantilar) {
                File aday = new File("gorseller", duzenlenenEskiTabanAd + "_" + ekNo + uz);
                if (aday.exists() && aday.isFile()) {
                    modalEkGorseller[indeks++] = aday;
                    break;
                }
            }
        }
        modalGaleriOnizlemeYenile();
    }

    private int modalGaleriAdet() {
        int adet = 0;
        for (int i = 0; i < EK_GALERI_MAX; i++) {
            if (modalEkGorseller[i] != null) adet++;
        }
        return adet;
    }

    private void modalGaleriOnizlemeYenile() {
        if (modalGaleriKutusu == null) return;
        modalGaleriKutusu.getChildren().clear();

        int adet = modalGaleriAdet();
        if (lblModalGaleriBaslik != null) {
            lblModalGaleriBaslik.setText("Ek Galeri Fotoğrafları (" + adet + " / " + EK_GALERI_MAX + ")");
        }
        if (btnEkFotoEkle != null) {
            boolean dolu = adet >= EK_GALERI_MAX;
            btnEkFotoEkle.setDisable(dolu);
            btnEkFotoEkle.setOpacity(dolu ? 0.5 : 1.0);
        }

        if (adet == 0) {
            Label bos = new Label("Bu otele henüz ek fotoğraf eklenmedi. Eklediğiniz fotoğraflar detay sayfasındaki galeride görünür.");
            bos.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 11.5px;");
            bos.setWrapText(true);
            modalGaleriKutusu.getChildren().add(bos);
            return;
        }

        for (int i = 0; i < adet; i++) {
            final int slot = i;
            File dosya = modalEkGorseller[i];
            if (dosya == null) continue;

            StackPane kutu = new StackPane();
            kutu.setPrefSize(116, 72);
            kutu.setMinSize(116, 72);
            kutu.setMaxSize(116, 72);
            kutu.setStyle("-fx-background-color: #1e293b; -fx-background-radius: 8px; -fx-border-color: #475569; -fx-border-radius: 8px;");

            ImageView iv = new ImageView();
            iv.setFitWidth(112);
            iv.setFitHeight(68);
            iv.setPreserveRatio(false);
            iv.setSmooth(true);
            try (InputStream is = Files.newInputStream(dosya.toPath())) {
                Image img = new Image(is, 240, 0, true, true);
                if (!img.isError()) {
                    iv.setImage(img);
                    viewportUygula(iv, img, 112, 68);
                }
            } catch (Exception ignored) {
            }

            Rectangle clip = new Rectangle(112, 68);
            clip.setArcWidth(12);
            clip.setArcHeight(12);
            iv.setClip(clip);

            Label lblNo = new Label("#" + (i + 2));
            lblNo.setStyle("-fx-background-color: rgba(15, 23, 42, 0.85); -fx-text-fill: #f8fafc; -fx-font-size: 10px; -fx-font-weight: bold; -fx-padding: 2px 6px; -fx-background-radius: 5px;");
            StackPane.setAlignment(lblNo, Pos.BOTTOM_LEFT);
            StackPane.setMargin(lblNo, new Insets(0, 0, 4, 4));

            Button btnKaldir = new Button("✕");
            btnKaldir.setCursor(Cursor.HAND);
            btnKaldir.setStyle("-fx-background-color: rgba(185, 28, 28, 0.92); -fx-text-fill: white; -fx-font-size: 10px; -fx-font-weight: bold; -fx-background-radius: 50; -fx-min-width: 20px; -fx-min-height: 20px; -fx-padding: 0;");
            btnKaldir.setOnAction(e -> ekGaleriGorselKaldir(slot));
            StackPane.setAlignment(btnKaldir, Pos.TOP_RIGHT);
            StackPane.setMargin(btnKaldir, new Insets(4, 4, 0, 0));

            kutu.getChildren().addAll(iv, lblNo, btnKaldir);
            Tooltip.install(kutu, new Tooltip(dosya.getName()));
            modalGaleriKutusu.getChildren().add(kutu);
        }
    }

    @FXML
    private void ekGaleriGorselSec() {
        if (!context.adminOturumuAcikMi()) return;

        int mevcutAdet = modalGaleriAdet();
        if (mevcutAdet >= EK_GALERI_MAX) {
            lblOtelEkleHata.setText("Bir otele en fazla " + EK_GALERI_MAX + " ek galeri fotoğrafı ekleyebilirsiniz.");
            return;
        }

        FileChooser secici = new FileChooser();
        secici.setTitle("Ek Galeri Fotoğrafı Seç (En fazla " + (EK_GALERI_MAX - mevcutAdet) + " adet)");
        secici.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Görsel Dosyaları (*.jpg, *.jpeg, *.png)", "*.jpg", "*.jpeg", "*.png")
        );

        List<File> secilenler = secici.showOpenMultipleDialog(anaBorderPane.getScene().getWindow());
        if (secilenler == null || secilenler.isEmpty()) return;

        int sira = mevcutAdet;
        for (File f : secilenler) {
            if (sira >= EK_GALERI_MAX) break;
            if (f != null && f.exists() && f.isFile()) {
                modalEkGorseller[sira++] = f;
            }
        }

        lblOtelEkleHata.setText("");
        modalGaleriOnizlemeYenile();
    }

    private void ekGaleriGorselKaldir(int indeks) {
        if (indeks < 0 || indeks >= EK_GALERI_MAX) return;
        for (int i = indeks; i < EK_GALERI_MAX - 1; i++) {
            modalEkGorseller[i] = modalEkGorseller[i + 1];
        }
        modalEkGorseller[EK_GALERI_MAX - 1] = null;
        modalGaleriOnizlemeYenile();
    }

    private String tabanAdBul(String gorselAdi, int otelId) {
        if (gorselAdi != null && !gorselAdi.trim().isEmpty()) {
            String temiz = gorselAdi.trim();
            int nokta = temiz.lastIndexOf('.');
            String taban = (nokta > 0) ? temiz.substring(0, nokta) : temiz;
            if (!taban.isEmpty()) return taban;
        }
        return "otel_" + otelId;
    }

    private String dosyaUzantisiGetir(String dosyaAdi) {
        if (dosyaAdi != null) {
            String kucuk = dosyaAdi.toLowerCase(Locale.ROOT);
            if (kucuk.endsWith(".png")) return ".png";
            if (kucuk.endsWith(".jpeg")) return ".jpeg";
        }
        return ".jpg";
    }

    private boolean baskaOtelTabaniKullaniyorMu(String tabanAd, int haricOtelId) {
        Otel[] tumOteller = otelSistemi.otelleriGetir();
        if (tumOteller == null) return false;
        for (Otel o : tumOteller) {
            if (o == null || o.getId() == haricOtelId) continue;
            if (tabanAd.equalsIgnoreCase(tabanAdBul(o.getGorsel(), o.getId()))) {
                return true;
            }
        }
        return false;
    }

    private void tabanEkDosyalariniSil(File klasor, String tabanAd) {
        if (tabanAd == null || tabanAd.isEmpty()) return;
        String[] uzantilar = { ".jpg", ".jpeg", ".png" };
        for (int ekNo = 2; ekNo <= 4; ekNo++) {
            for (String uz : uzantilar) {
                File f = new File(klasor, tabanAd + "_" + ekNo + uz);
                try {
                    Files.deleteIfExists(f.toPath());
                } catch (IOException ignored) {
                }
            }
        }
    }

    private void ekGaleriDosyalariniKaydet(int otelId, String yeniGorselAdi) {
        try {
            File hedefKlasor = new File("gorseller");
            if (!hedefKlasor.exists()) {
                hedefKlasor.mkdirs();
            }

            byte[][] icerikler = new byte[EK_GALERI_MAX][];
            String[] uzantilar = new String[EK_GALERI_MAX];
            int adet = 0;
            for (int i = 0; i < EK_GALERI_MAX; i++) {
                File f = modalEkGorseller[i];
                if (f != null && f.exists() && f.isFile()) {
                    icerikler[adet] = Files.readAllBytes(f.toPath());
                    uzantilar[adet] = dosyaUzantisiGetir(f.getName());
                    adet++;
                }
            }

            String hedefTaban = tabanAdBul(yeniGorselAdi, otelId);
            tabanEkDosyalariniSil(hedefKlasor, hedefTaban);

            if (duzenlenenEskiTabanAd != null
                    && !duzenlenenEskiTabanAd.equalsIgnoreCase(hedefTaban)
                    && !baskaOtelTabaniKullaniyorMu(duzenlenenEskiTabanAd, otelId)) {
                tabanEkDosyalariniSil(hedefKlasor, duzenlenenEskiTabanAd);
            }

            for (int i = 0; i < adet; i++) {
                Path hedef = hedefKlasor.toPath().resolve(hedefTaban + "_" + (i + 2) + uzantilar[i]);
                Files.write(hedef, icerikler[i]);
            }
        } catch (IOException e) {
            bilgiGoster("Galeri Kayıt Uyarısı", "Otel kaydedildi ancak ek galeri fotoğrafları yazılırken hata oluştu: " + e.getMessage());
        }
    }

    @FXML
    private void otelEkleAc() {
        if (!context.adminOturumuAcikMi()) return;
        dropdown.setVisible(false);
        duzenlenenOtelId = null;

        lblOtelModalBaslik.setText("Yeni Otel Ekle");
        btnOtelKaydet.setText("Otel Ekle");

        txtYeniOtelAd.clear();
        txtYeniOtelSehir.clear();
        txtYeniOtelIlce.setText("Merkez");
        cmbYeniOtelTur.setValue("Otel");
        txtYeniOtelFiyat.clear();
        txtYeniOtelOda.setText("5");
        cmbYeniOtelYildiz.setValue(4);
        txtYeniOtelPuan.setText("8.5");
        txtYeniOtelYorum.setText("0");
        txtYeniOtelGorsel.clear();
        chkYeniOtelUcretsizIptal.setSelected(true);
        txtYeniOtelOzellikler.setText("Wi-Fi,Klima,Kahvaltı");
        txtYeniOtelAciklama.clear();
        lblOtelEkleHata.setText("");
        modalGaleriTemizle();

        otelEkleModal.setVisible(true);
    }

    private void otelDuzenleAc(Otel otel) {
        if (!context.adminOturumuAcikMi() || otel == null) return;
        dropdown.setVisible(false);
        duzenlenenOtelId = otel.getId();

        lblOtelModalBaslik.setText("Otel Düzenle (#" + otel.getId() + ")");
        btnOtelKaydet.setText("Güncelle");

        txtYeniOtelAd.setText(otel.getAd() == null ? "" : otel.getAd());
        txtYeniOtelSehir.setText(otel.getSehir() == null ? "" : otel.getSehir());
        txtYeniOtelIlce.setText(otel.getIlce() == null ? "" : otel.getIlce());

        String tur = (otel.getKonaklamaTuru() != null && !otel.getKonaklamaTuru().isEmpty())
                ? otel.getKonaklamaTuru() : "Otel";
        if (!cmbYeniOtelTur.getItems().contains(tur)) {
            cmbYeniOtelTur.getItems().add(tur);
        }
        cmbYeniOtelTur.setValue(tur);

        txtYeniOtelFiyat.setText(String.valueOf(otel.getFiyat()));
        txtYeniOtelOda.setText(String.valueOf(otel.getBosOdaSayisi()));
        cmbYeniOtelYildiz.setValue(Math.max(1, Math.min(5, otel.getYildiz())));
        txtYeniOtelPuan.setText(String.valueOf(otel.getPuan()));
        txtYeniOtelYorum.setText(String.valueOf(otel.getYorumSayisi()));
        txtYeniOtelGorsel.setText(otel.getGorsel() == null ? "" : otel.getGorsel());
        chkYeniOtelUcretsizIptal.setSelected(otel.isUcretsizIptal());
        txtYeniOtelOzellikler.setText(otel.getOzellikler() == null ? "" : otel.getOzellikler());
        txtYeniOtelAciklama.setText(otel.getAciklama() == null ? "" : otel.getAciklama());
        lblOtelEkleHata.setText("");
        mevcutEkGaleriyiYukle(otel);

        otelEkleModal.setVisible(true);
    }

    private void otelSilOnayla(Otel otel) {
        if (!context.adminOturumuAcikMi() || otel == null) return;

        if (otelSistemi.otelinAktifRezervasyonuVarMi(otel.getId())) {
            Alert uyari = new Alert(Alert.AlertType.WARNING);
            uyari.setTitle("Silme Engellendi");
            uyari.setHeaderText(otel.getAd() + " silinemiyor!");
            uyari.setContentText("Bu otele ait onaylı veya bekleme kuyruğunda aktif rezervasyon bulunuyor.\nÖnce 'Rezervasyonlar (FIFO)' ekranından ilgili rezervasyonları iptal etmelisiniz.");
            uyari.showAndWait();
            return;
        }

        Alert onay = new Alert(Alert.AlertType.CONFIRMATION);
        onay.setTitle("Otel Sil");
        onay.setHeaderText(otel.getAd() + " otelini silmek istediğinize emin misiniz?");
        onay.setContentText("Silinen oteli isterseniz üst çubuktaki '↶ Geri Al' (LIFO) butonuyla anında geri yükleyebilirsiniz.");

        Optional<ButtonType> karar = onay.showAndWait();
        if (karar.isEmpty() || karar.get() != ButtonType.OK) return;

        Otel silinen = otelSistemi.otelSil(otel.getId());
        if (silinen != null) {
            anaEkranKartlariniTazele();
            geriAlButonunuGuncelle();
            if (bstModal.isVisible()) {
                bstAgaciCiz();
            }
            bilgiGoster("Otel Silindi", silinen.getAd() + " silindi.\nİşlem LIFO yığınına kaydedildi (Geri Al ile kurtarılabilir).");
        } else {
            bilgiGoster("Silinemedi", "Otel silinemedi (aktif rezervasyonu olabilir).");
        }
    }

    @FXML
    private void gorselSec() {
        if (!context.adminOturumuAcikMi()) return;

        FileChooser secici = new FileChooser();
        secici.setTitle("Otel Kapak Fotoğrafı Seç");
        secici.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Görsel Dosyaları (*.jpg, *.jpeg, *.png)", "*.jpg", "*.jpeg", "*.png")
        );

        File secilen = secici.showOpenDialog(anaBorderPane.getScene().getWindow());
        if (secilen == null) return;

        try {
            File hedefKlasor = new File("gorseller");
            if (!hedefKlasor.exists()) {
                hedefKlasor.mkdirs();
            }

            String hamAd = secilen.getName().replace(";", "_").replaceAll("\\s+", "_");
            Path hedefYol = hedefKlasor.toPath().resolve(hamAd);

            if (!secilen.toPath().toAbsolutePath().normalize().equals(hedefYol.toAbsolutePath().normalize())) {
                Files.copy(secilen.toPath(), hedefYol, StandardCopyOption.REPLACE_EXISTING);
            }

            txtYeniOtelGorsel.setText(hamAd);
            lblOtelEkleHata.setText("");
        } catch (IOException e) {
            lblOtelEkleHata.setText("Görsel kopyalanamadı: " + e.getMessage());
        }
    }

    @FXML
    private void otelEkleKapat() {
        duzenlenenOtelId = null;
        modalGaleriTemizle();
        otelEkleModal.setVisible(false);
    }

    @FXML
    private void otelKaydet() {
        if (!context.adminOturumuAcikMi()) return;

        String ad = txtYeniOtelAd.getText().trim();
        String sehir = txtYeniOtelSehir.getText().trim();
        String ilce = txtYeniOtelIlce.getText().trim();
        String tur = (cmbYeniOtelTur.getValue() == null) ? "Otel" : cmbYeniOtelTur.getValue().trim();
        String fiyatStr = txtYeniOtelFiyat.getText().trim().replace(",", ".");
        String odaStr = txtYeniOtelOda.getText().trim();
        Integer yildizObj = cmbYeniOtelYildiz.getValue();
        int yildiz = (yildizObj == null) ? 3 : yildizObj;
        String puanStr = txtYeniOtelPuan.getText().trim().replace(",", ".");
        String yorumStr = txtYeniOtelYorum.getText().trim();
        String gorsel = txtYeniOtelGorsel.getText().trim();
        boolean ucretsizIptal = chkYeniOtelUcretsizIptal.isSelected();
        String ozellikler = txtYeniOtelOzellikler.getText().trim();
        String aciklama = (txtYeniOtelAciklama.getText() == null) ? ""
                : txtYeniOtelAciklama.getText().replace("\r", " ").replace("\n", " ").trim();

        if (ad.isEmpty() || sehir.isEmpty() || fiyatStr.isEmpty() || odaStr.isEmpty()) {
            lblOtelEkleHata.setText("Otel adı, şehir, fiyat ve boş oda alanları zorunludur!");
            return;
        }
        if (ad.contains(";") || sehir.contains(";") || ilce.contains(";") || tur.contains(";")
                || ozellikler.contains(";") || aciklama.contains(";") || gorsel.contains(";")) {
            lblOtelEkleHata.setText("Metin alanlarında noktalı virgül (;) karakteri kullanılamaz!");
            return;
        }
        if (ilce.isEmpty()) {
            ilce = "Merkez";
        }
        if (ad.length() < 2 || ad.length() > 80) {
            lblOtelEkleHata.setText("Otel adı 2 ile 80 karakter arasında olmalıdır!");
            return;
        }
        if (sehir.length() < 2 || sehir.length() > 40 || sehir.matches(".*\\d.*")) {
            lblOtelEkleHata.setText("Şehir adı 2-40 karakter olmalı ve rakam içermemelidir!");
            return;
        }
        if (ilce.length() < 2 || ilce.length() > 40 || ilce.matches(".*\\d.*")) {
            lblOtelEkleHata.setText("İlçe adı 2-40 karakter olmalı ve rakam içermemelidir!");
            return;
        }
        if (ozellikler.length() > 250) {
            lblOtelEkleHata.setText("Özellikler alanı en fazla 250 karakter olabilir!");
            return;
        }
        if (aciklama.length() > 500) {
            lblOtelEkleHata.setText("Açıklama alanı en fazla 500 karakter olabilir!");
            return;
        }

        try {
            double fiyat = Double.parseDouble(fiyatStr);
            int odaSayisi = Integer.parseInt(odaStr);
            double puan = puanStr.isEmpty() ? 8.0 : Double.parseDouble(puanStr);
            int yorumSayisi = yorumStr.isEmpty() ? 0 : Integer.parseInt(yorumStr);

            if (!Double.isFinite(fiyat) || fiyat < MIN_OTEL_FIYAT || fiyat > MAX_OTEL_FIYAT) {
                lblOtelEkleHata.setText("Gecelik fiyat 100 ₺ ile 250.000 ₺ arasında olmalıdır!");
                return;
            }
            if (odaSayisi < 0 || odaSayisi > MAX_BOS_ODA) {
                lblOtelEkleHata.setText("Boş oda sayısı 0 ile " + MAX_BOS_ODA + " arasında olmalıdır!");
                return;
            }
            if (!Double.isFinite(puan) || puan < 0.0 || puan > 10.0) {
                lblOtelEkleHata.setText("Müşteri puanı 0.0 ile 10.0 arasında olmalıdır!");
                return;
            }
            if (yorumSayisi < 0 || yorumSayisi > MAX_YORUM_SAYISI) {
                lblOtelEkleHata.setText("Yorum sayısı 0 ile 100.000 arasında olmalıdır!");
                return;
            }

            if (ayniOtelVarMi(ad, sehir, ilce, duzenlenenOtelId)) {
                lblOtelEkleHata.setText("Bu isimde, şehirde ve ilçede bir otel zaten kayıtlı!");
                Alert uyari = new Alert(Alert.AlertType.WARNING);
                uyari.setTitle("Mükerrer Otel Kaydı Engellendi");
                uyari.setHeaderText("Bu otel sistemde zaten kayıtlı!");
                uyari.setContentText("\"" + ad + "\" (" + sehir + ", " + ilce + ") için mevcut bir kayıt bulunuyor.\nLütfen farklı bir otel adı veya konum giriniz.");
                uyari.showAndWait();
                return;
            }

            boolean guncellemeMi = (duzenlenenOtelId != null);
            Integer hedefOtelId = duzenlenenOtelId;
            boolean basarili;

            if (!guncellemeMi) {
                Otel eklenen = otelSistemi.otelEkle(ad, sehir, ilce, fiyat, odaSayisi, yildiz,
                        puan, yorumSayisi, tur, ucretsizIptal, ozellikler, aciklama, gorsel);
                basarili = (eklenen != null);
                if (basarili) {
                    hedefOtelId = eklenen.getId();
                }
            } else {
                basarili = otelSistemi.otelGuncelle(duzenlenenOtelId, ad, sehir, ilce, fiyat, odaSayisi,
                        yildiz, puan, yorumSayisi, tur, ucretsizIptal, ozellikler, aciklama, gorsel);
            }

            if (basarili) {
                if (hedefOtelId != null) {
                    ekGaleriDosyalariniKaydet(hedefOtelId, gorsel);
                }
                duzenlenenOtelId = null;
                modalGaleriTemizle();
                otelEkleModal.setVisible(false);
                filtreSifirla();
                geriAlButonunuGuncelle();
                if (bstModal.isVisible()) {
                    bstAgaciCiz();
                }
                bilgiGoster(guncellemeMi ? "Otel Güncellendi" : "Otel Eklendi",
                        ad + (guncellemeMi ? " başarıyla güncellendi." : " sisteme eklendi.")
                                + "\nİşlem LIFO yığınına kaydedildi.");
            } else {
                lblOtelEkleHata.setText("İşlem tamamlanamadı, lütfen girdiğiniz değerleri kontrol edin.");
            }
        } catch (NumberFormatException e) {
            lblOtelEkleHata.setText("Fiyat, oda sayısı, puan ve yorum alanlarına geçerli sayı giriniz!");
        }
    }

    private boolean ayniOtelVarMi(String ad, String sehir, String ilce, Integer haricOtelId) {
        Otel[] mevcutlar = otelSistemi.otelleriGetir();
        if (mevcutlar == null) return false;
        Locale tr = Locale.forLanguageTag("tr");
        String hedefAd = ad.trim().toLowerCase(tr);
        String hedefSehir = sehir.trim().toLowerCase(tr);
        String hedefIlce = ilce.trim().toLowerCase(tr);

        for (Otel o : mevcutlar) {
            if (o == null) continue;
            if (haricOtelId != null && o.getId() == haricOtelId) continue;

            String oAd = (o.getAd() == null) ? "" : o.getAd().trim().toLowerCase(tr);
            String oSehir = (o.getSehir() == null) ? "" : o.getSehir().trim().toLowerCase(tr);
            String oIlce = (o.getIlce() == null || o.getIlce().trim().isEmpty())
                    ? "merkez" : o.getIlce().trim().toLowerCase(tr);

            if (oAd.equals(hedefAd) && oSehir.equals(hedefSehir) && oIlce.equals(hedefIlce)) {
                return true;
            }
        }
        return false;
    }

    private boolean isDescendant(Parent parent, Node node) {
        Node current = node;
        while (current != null) {
            if (current == parent) return true;
            current = current.getParent();
        }
        return false;
    }
}
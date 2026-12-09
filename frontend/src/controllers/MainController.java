package frontend.src.controllers;

import backend.model.Kullanici;
import backend.model.Otel;
import backend.service.OtelSistemi;
import backend.service.SistemContext;
import javafx.animation.ScaleTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TextField;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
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
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

public class MainController {

    private final SistemContext context = SistemContext.getInstance();
    private final OtelSistemi otelSistemi = context.getOtelSistemi();

    @FXML
    private BorderPane anaBorderPane;

    @FXML
    private FlowPane odaKartlariPane;

    @FXML
    private VBox dropdown;

    @FXML
    private ImageView btnProfil;

    @FXML
    private Button btnOtelEkle;
    @FXML
    private Button btnFiltrele;

    @FXML
    private Label lblKullaniciAdi;

    @FXML
    private Label lblKullaniciRol;

    @FXML
    private Button btnOturumIslem;

    @FXML
    private TextField txtSehir;

    @FXML
    private DatePicker txtFiltreTarih;

    @FXML
    private ComboBox<String> cmbFiltreKisi;

    @FXML 
    private StackPane otelEkleModal;
    @FXML 
    private TextField txtYeniOtelAd;
    @FXML 
    private TextField txtYeniOtelSehir;
    @FXML 
    private TextField txtYeniOtelFiyat;
    @FXML 
    private TextField txtYeniOtelOda;
    @FXML
    private Label lblOtelEkleHata;

    private Node anaListeGorunumu;

    @FXML
    public void initialize() {
        anaListeGorunumu = anaBorderPane.getCenter();
        hoverEffect(btnFiltrele, "#1d4ed8", "#2563eb", 8);

        kullaniciDurumunuGuncelle();

        cmbFiltreKisi.getItems().setAll("1 Kişi", "2 Kişi", "3 Kişi", "4+ Kişi");

        Platform.runLater(() -> {
            txtFiltreTarih.getEditor().setStyle("-fx-background-color: transparent; -fx-padding: 2px 0 0 0; -fx-font-weight: bold; -fx-text-fill: #f8fafc; -fx-prompt-text-fill: #64748b;");
            Node dpArrowBtn = txtFiltreTarih.lookup(".arrow-button");
            if (dpArrowBtn != null) dpArrowBtn.setStyle("-fx-background-color: transparent;");
            Node dpArrow = txtFiltreTarih.lookup(".arrow");
            if (dpArrow != null) dpArrow.setStyle("-fx-background-color: #94a3b8;");
        });

        anaBorderPane.sceneProperty().addListener((obs, eskiSahne, yeniSahne) -> {
            if (yeniSahne != null) {
                yeniSahne.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> {
                    if (!dropdown.isVisible()) return;

                    Node tiklanan = event.getPickResult().getIntersectedNode();
                    boolean ikonTiklandi = tiklanan == btnProfil;
                    boolean menuIciTiklandi = tiklanan != null && (tiklanan == dropdown || isDescendant(dropdown, tiklanan));

                    if (!ikonTiklandi && !menuIciTiklandi) {
                        dropdown.setVisible(false);
                    }
                });
            }
        });

        cmbFiltreKisi.setButtonCell(new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setBackground(Background.EMPTY);
                setTextFill(Color.web("#f8fafc"));
                if (empty || item == null) {
                    setText(cmbFiltreKisi.getPromptText());
                } else {
                    setText(item);
                }
            }
        });

        cmbFiltreKisi.setCellFactory(listView -> new ListCell<String>() {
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

        otelleriEkranaBas(otelSistemi.otelleriGetir());
    }

    private void kullaniciDurumunuGuncelle() {
        Kullanici aktif = context.getAktifKullanici();

        if (aktif == null) {
            lblKullaniciAdi.setText("Misafir");
            lblKullaniciRol.setText("Giriş yapılmadı");
            btnOturumIslem.setText("Giriş Yap");
            btnOtelEkle.setVisible(false);
            btnOtelEkle.setManaged(false);
        } else {
            lblKullaniciAdi.setText(aktif.getKullaniciAdi());
            boolean admin = context.adminOturumuAcikMi();
            lblKullaniciRol.setText(admin ? "Yönetici (Admin)" : "Müşteri");
            btnOturumIslem.setText("Çıkış Yap");

            btnOtelEkle.setVisible(admin);
            btnOtelEkle.setManaged(admin);
        }
    }

    @FXML
    private void filtreleTiklandi() {
        String aranan = txtSehir.getText();
        Otel[] sonuclar;

        if (aranan == null || aranan.trim().isEmpty()) {
            sonuclar = otelSistemi.otelleriGetir();
        } else {
            sonuclar = otelSistemi.otelleriAra(aranan.trim());
        }

        otelleriEkranaBas(sonuclar);
    }

    public void otelleriEkranaBas(Otel[] oteller) {
        odaKartlariPane.getChildren().clear();
        if (oteller == null) return;

        for (Otel otel : oteller) {
            VBox kart = otelKartiOlustur(otel);
            odaKartlariPane.getChildren().add(kart);
        }
    }

    private VBox otelKartiOlustur(Otel otel) {
        VBox kart = new VBox(10);
        kart.setPrefWidth(260);
        kart.setStyle("-fx-background-color: #1e293b; -fx-background-radius: 12px; -fx-padding: 0 0 12px 0;");

        StackPane resimKutu = new StackPane();
        resimKutu.setPrefSize(260, 150);
        resimKutu.setMinSize(260, 150);
        resimKutu.setMaxSize(260, 150);
        resimKutu.setCursor(Cursor.HAND);

        ImageView imageView = new ImageView();
        try {
            Image img = new Image(getClass().getResourceAsStream("../assets/otel.png"));
            imageView.setImage(img);
        } catch (Exception ignored) {
        }
        imageView.setFitWidth(260);
        imageView.setFitHeight(150);
        imageView.setPreserveRatio(false);

        Rectangle clip = new Rectangle(260, 150);
        clip.setArcWidth(24);
        clip.setArcHeight(24);
        resimKutu.setClip(clip);
        resimKutu.getChildren().add(imageView);
        resimKutu.setOnMouseClicked(e -> detayAc(otel));

        VBox bilgiKutusu = new VBox(4);
        bilgiKutusu.setPadding(new Insets(0, 12, 0, 12));

        Label lblAd = new Label(otel.getAd());
        lblAd.setStyle("-fx-text-fill: #f8fafc; -fx-font-size: 15px; -fx-font-weight: bold;");

        Label lblSehir = new Label(otel.getSehir() + " • Boş Oda: " + otel.getBosOdaSayisi());
        lblSehir.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 12px;");

        bilgiKutusu.getChildren().addAll(lblAd, lblSehir);

        HBox altSatir = new HBox();
        altSatir.setAlignment(Pos.CENTER_LEFT);
        altSatir.setPadding(new Insets(4, 12, 0, 12));

        Label lblFiyat = new Label(String.format("%.0f ₺ / Gece", otel.getFiyat()));
        lblFiyat.setStyle("-fx-text-fill: #38bdf8; -fx-font-size: 14px; -fx-font-weight: bold;");

        Region bosluk = new Region();
        HBox.setHgrow(bosluk, Priority.ALWAYS);

        Button btnDetay = new Button("İncele");
        hoverEffect(btnDetay, "#0ea5e9", "#0e4ce9", 5);
        btnDetay.setOnAction(e -> detayAc(otel));

        altSatir.getChildren().addAll(lblFiyat, bosluk, btnDetay);
        kart.getChildren().addAll(resimKutu, bilgiKutusu, altSatir);

        kartHoverEkle(kart, imageView);

        return kart;
    }

    private void hoverEffect(Button btn, String normalHex, String hoverHex, double radius) {
        if (btn == null) return;
        String baseStyle = "-fx-text-fill: #ffffff; -fx-font-size: 12px; -fx-font-weight: bold; -fx-background-radius: " + radius + "px; -fx-padding: 7px 12px;";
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
        Border normalBorder = new Border(new BorderStroke(Color.web("#2d3240"), BorderStrokeStyle.SOLID, new CornerRadii(12), new BorderWidths(1)));
        Border hoverBorder = new Border(new BorderStroke(Color.web("#0ea5e9"), BorderStrokeStyle.SOLID, new CornerRadii(12), new BorderWidths(1)));

        DropShadow normalShadow = new DropShadow(BlurType.THREE_PASS_BOX, Color.rgb(0, 0, 0, 0.35), 10, 0, 0, 4);
        DropShadow hoverShadow = new DropShadow(BlurType.THREE_PASS_BOX, Color.rgb(14, 165, 233, 0.25), 14, 0, 0, 5);

        ScaleTransition buyut = new ScaleTransition(Duration.millis(250), gorsel);
        buyut.setToX(1.08);
        buyut.setToY(1.08);

        ScaleTransition kucult = new ScaleTransition(Duration.millis(250), gorsel);
        kucult.setToX(1.0);
        kucult.setToY(1.0);

        kart.setBorder(normalBorder);
        kart.setEffect(normalShadow);
        kart.setCursor(Cursor.HAND);

        kart.setOnMouseEntered(e -> {
            kart.setBorder(hoverBorder);
            kart.setEffect(hoverShadow);
            kucult.stop();
            buyut.playFromStart();
        });

        kart.setOnMouseExited(e -> {
            kart.setBorder(normalBorder);
            kart.setEffect(normalShadow);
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

    @FXML
    private void otelEkleAc() {
        if (!context.adminOturumuAcikMi()) return;
        txtYeniOtelAd.clear();
        txtYeniOtelSehir.clear();
        txtYeniOtelFiyat.clear();
        txtYeniOtelOda.clear();
        lblOtelEkleHata.setText("");
        otelEkleModal.setVisible(true);
    }

    @FXML
    private void otelEkleKapat() {
        otelEkleModal.setVisible(false);
    }

    @FXML
    private void otelKaydet() {
        if (!context.adminOturumuAcikMi()) return;

        String ad = txtYeniOtelAd.getText().trim();
        String sehir = txtYeniOtelSehir.getText().trim();
        String fiyatStr = txtYeniOtelFiyat.getText().trim();
        String odaStr = txtYeniOtelOda.getText().trim();

        if (ad.isEmpty() || sehir.isEmpty() || fiyatStr.isEmpty() || odaStr.isEmpty()) {
            lblOtelEkleHata.setText("Lütfen tüm alanları doldurun!");
            return;
        }

        try {
            double fiyat = Double.parseDouble(fiyatStr);
            int odaSayisi = Integer.parseInt(odaStr);

            if (fiyat <= 0 || odaSayisi <= 0) {
                lblOtelEkleHata.setText("Fiyat ve oda sayısı 0'dan büyük olmalıdır!");
                return;
            }

            Otel eklenen = otelSistemi.otelEkle(ad, sehir, fiyat, odaSayisi);
            if (eklenen != null) {
                otelEkleModal.setVisible(false);
                otelleriEkranaBas(otelSistemi.otelleriGetir());
            } else {
                lblOtelEkleHata.setText("Otel eklenemedi (bilgileri kontrol edin).");
            }
        } catch (NumberFormatException e) {
            lblOtelEkleHata.setText("Fiyat ve oda sayısı geçerli bir sayı olmalıdır!");
        }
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
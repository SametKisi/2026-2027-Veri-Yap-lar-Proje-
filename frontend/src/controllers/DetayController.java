package frontend.src.controllers;

import backend.model.Kullanici;
import backend.model.Otel;
import backend.model.Rezervasyon;
import backend.service.OtelSistemi;
import backend.service.SistemContext;
import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;

public class DetayController {

    private final SistemContext context = SistemContext.getInstance();
    private final OtelSistemi otelSistemi = context.getOtelSistemi();

    @FXML
    private Label lblDetayOtelAdi;

    @FXML
    private Label lblDetayAciklama;

    @FXML
    private Button rezervasyonBtn;
    @FXML
    private Button backToMainBtn;

    @FXML
    private Label lblDetayFiyat;

    @FXML
    private TextField txtMusteriAdi;

    @FXML
    private TextField txtTelefon;

    @FXML
    private ComboBox<String> cmbOdaTipi;

    @FXML
    private ComboBox<String> cmbKisiSayisi;

    @FXML
    private DatePicker dpGirisTarihi;

    private BorderPane anaBorderPane;
    private Node oncekiEkran;
    private MainController mainController;
    private int seciliOtelId;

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
        this.seciliOtelId = otel.getId();
        context.setSeciliOtel(otel);
        lblDetayOtelAdi.setText(otel.getAd());
        lblDetayAciklama.setText("Şehir: " + otel.getSehir() + " | Mevcut Boş Oda: " + otel.getBosOdaSayisi());
        lblDetayFiyat.setText(String.format("%.0f ₺ / Gece", otel.getFiyat()));
    }

    public int getSeciliOtelId() {
        return seciliOtelId;
    }

    @FXML
    public void initialize() {
        hoverEffect(rezervasyonBtn,  "#0ea5e9", "#0e4ce9", 5);
        hoverEffect(backToMainBtn,  "#0ea5e9", "#0e4ce9", 5);

        Kullanici aktif = context.getAktifKullanici();
        if (aktif != null) {
            if (txtMusteriAdi != null && (txtMusteriAdi.getText() == null || txtMusteriAdi.getText().isEmpty())) {
                txtMusteriAdi.setText(aktif.getKullaniciAdi());
            }
            if (txtTelefon != null && aktif.getTelefon() != null && !aktif.getTelefon().isEmpty()) {
                txtTelefon.setText(aktif.getTelefon());
            }
        }
    }

    @FXML
    private void rezervasyonOlustur() {
        String ad = (txtMusteriAdi != null) ? txtMusteriAdi.getText() : "";
        String tel = (txtTelefon != null) ? txtTelefon.getText() : "";
        String oda = (cmbOdaTipi != null && cmbOdaTipi.getValue() != null) ? cmbOdaTipi.getValue() : "Standart";
        String tarih = (dpGirisTarihi != null && dpGirisTarihi.getValue() != null) ? dpGirisTarihi.getValue().toString() : "";

        int kisi = 1;
        if (cmbKisiSayisi != null && cmbKisiSayisi.getValue() != null) {
            String secim = cmbKisiSayisi.getValue().replaceAll("[^0-9]", "");
            if (!secim.isEmpty()) {
                kisi = Integer.parseInt(secim);
            }
        }

        Rezervasyon sonuc = otelSistemi.rezervasyonYap(seciliOtelId, ad, tel, kisi, oda, tarih);

        if (sonuc != null) {
            Otel guncelOtel = otelSistemi.otelBul(seciliOtelId);
            if (guncelOtel != null) {
                otelYukle(guncelOtel);
            }
            bilgiGoster("Rezervasyon Durumu", "Rezervasyonunuz oluşturuldu. Durum: " + sonuc.getDurum());
        } else {
            bilgiGoster("Hata", "Lütfen adınızı ve geçerli bilgileri eksiksiz giriniz.");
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
        String baseStyle = "-fx-text-fill: #ffffff; -fx-font-size: 12px; -fx-font-weight: bold; -fx-background-radius: " + radius + "px; -fx-padding: 7px 12px;";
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
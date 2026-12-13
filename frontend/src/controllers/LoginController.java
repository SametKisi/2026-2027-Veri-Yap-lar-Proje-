package frontend.src.controllers;

import java.io.IOException;

import backend.model.Kullanici;
import backend.service.KullaniciSistemi;
import backend.service.SistemContext;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.stage.Stage;

public class LoginController {

    private final SistemContext context = SistemContext.getInstance();
    private final KullaniciSistemi kullaniciSistemi = context.getKullaniciSistemi();

    @FXML private TextField kullaniciAdiField;
    @FXML private TextField Eposta;
    @FXML private TextField telefonField;
    @FXML private TextField dogrulamaKoduField;
    @FXML private PasswordField sifreField;
    @FXML private PasswordField sifreTekrariField;
    @FXML private Label hataLabel;

    private String bekleyenKullaniciAdi;
    private String bekleyenSifre;

    @FXML
    public void initialize() {
        if (hataLabel != null) {
            hataLabel.setText("");
        }
        // Kayıt ekranında kullanıcı adına boşluk girilmesini anlık engelle (büyük/küçük harf serbest)
        if (Eposta != null && kullaniciAdiField != null) {
            kullaniciAdiField.setTextFormatter(new TextFormatter<>(change -> {
                String metin = change.getText();
                if (metin != null && !metin.isEmpty()) {
                    change.setText(metin.replace(" ", ""));
                }
                return change;
            }));
        }
    }

    @FXML
    private void loginGuest() {
        try {
            context.oturumuKapat();
            Stage stage = (Stage) kullaniciAdiField.getScene().getWindow();
            anaEkranaGec(stage);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void registerPage() {
        try {
            bekleyenBilgileriTemizle();
            ekranDegistir("../view/RegisterPage.fxml");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void loginPage() {
        try {
            bekleyenBilgileriTemizle();
            ekranDegistir("../view/LoginPage.fxml");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void girisYap(ActionEvent event) throws IOException {
        String kAdiVeyaEposta = kullaniciAdiField.getText();
        String sifre = sifreField.getText();

        if (kAdiVeyaEposta == null || kAdiVeyaEposta.trim().isEmpty() || sifre == null || sifre.isEmpty()) {
            hataLabel.setText("Lütfen kullanıcı adı/e-posta ve şifre girin!");
            return;
        }

        Kullanici girisYapan = kullaniciSistemi.girisYap(kAdiVeyaEposta, sifre);

        if (girisYapan != null) {
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            anaEkranaGec(stage);
        } else {
            hataLabel.setText("Hatalı kullanıcı adı veya şifre!");
        }
    }

    @FXML
    private void kayitOl(ActionEvent event) {
        String kAdi = kullaniciAdiField.getText();
        String eposta = Eposta.getText();
        String telefon = (telefonField != null) ? telefonField.getText() : "";
        String sifre = sifreField.getText();
        String sifreTekrar = sifreTekrariField.getText();

        if (sifre == null || !sifre.equals(sifreTekrar)) {
            hataLabel.setText("Şifreler birbiriyle eşleşmiyor!");
            return;
        }

        String uretilenKod = kullaniciSistemi.kayitKoduOlustur(kAdi, sifre, eposta, telefon);

        if (uretilenKod == null) {
            hataLabel.setText(kullaniciSistemi.getSonHataMesaji());
            return;
        }

        bekleyenKullaniciAdi = kAdi.trim();
        bekleyenSifre = sifre;
        hataLabel.setText("");

        Alert bilgi = new Alert(Alert.AlertType.INFORMATION);
        bilgi.setTitle("Doğrulama Kodu");
        bilgi.setHeaderText("Kayıt işlemini tamamlamak için kodu girin (2 dakika geçerli)");
        bilgi.setContentText("Doğrulama Kodunuz: " + uretilenKod);
        bilgi.showAndWait();
    }

    @FXML
    private void koduDogrulaVeTamamla(ActionEvent event) throws IOException {
        String girilenKod = dogrulamaKoduField.getText();
        String hata = kullaniciSistemi.kayitKoduDogrulaVeTamamla(girilenKod);

        if (hata != null) {
            hataLabel.setText(hata);
            return;
        }

        String girisAd = (bekleyenKullaniciAdi != null) ? bekleyenKullaniciAdi : kullaniciAdiField.getText();
        String girisSifre = (bekleyenSifre != null) ? bekleyenSifre : sifreField.getText();
        bekleyenKullaniciAdi = null;
        bekleyenSifre = null;

        kullaniciSistemi.girisYap(girisAd, girisSifre);

        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        anaEkranaGec(stage);
    }

    private void bekleyenBilgileriTemizle() {
        kullaniciSistemi.bekleyenKaydiIptalEt();
        bekleyenKullaniciAdi = null;
        bekleyenSifre = null;
    }

    private void anaEkranaGec(Stage stage) throws IOException {
        Parent anaEkran = FXMLLoader.load(getClass().getResource("../view/MainScreen.fxml"));
        stage.setScene(new Scene(anaEkran));
        stage.centerOnScreen();
        stage.show();
    }

    private void ekranDegistir(String fxmlYolu) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlYolu));
        Parent root = loader.load();
        kullaniciAdiField.getScene().setRoot(root);
    }
}
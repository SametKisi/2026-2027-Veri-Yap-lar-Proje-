package frontend.src.controllers;

import java.io.IOException;

import backend.model.Kullanici;
import backend.service.KullaniciSistemi;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {

    public static KullaniciSistemi kullaniciSistemi = new KullaniciSistemi();

    @FXML
    private TextField kullaniciAdiField;

    @FXML
    private TextField Eposta;

    @FXML
    private PasswordField sifreField;
    @FXML
    private PasswordField sifreTekrariField;

    @FXML
    private Label hataLabel;

    @FXML
    public void initialize() {
        hataLabel.setText("");
    }

    @FXML
    private void loginGuest(){
        try{
            kullaniciSistemi.cikisYap();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("../view/MainScreen.fxml"));
            Parent loginRoot = loader.load();
            kullaniciAdiField.getScene().setRoot(loginRoot);
        }
        catch(IOException e)
        {
            e.printStackTrace();
        }
    }
    @FXML 
    private void registerPage(){
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("../view/RegisterPage.fxml"));
            Parent loginRoot = loader.load();
            kullaniciAdiField.getScene().setRoot(loginRoot);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML 
    private void loginPage(){
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("../view/LoginPage.fxml"));
            Parent loginRoot = loader.load();
            kullaniciAdiField.getScene().setRoot(loginRoot);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void girisYap(ActionEvent event) throws IOException {
        String kAdi = kullaniciAdiField.getText();
        String sifre = sifreField.getText();

        if (kAdi == null || kAdi.trim().isEmpty() || sifre == null || sifre.isEmpty()) {
            hataLabel.setText("Lütfen kullanıcı adı ve şifre girin!");
            return;
        }

        Kullanici girisYapan = kullaniciSistemi.girisYap(kAdi, sifre);

        if (girisYapan != null) {
            Parent anaEkran = FXMLLoader.load(getClass().getResource("../view/MainScreen.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(anaEkran));
            stage.show();
        } else {
            hataLabel.setText("Hatalı kullanıcı adı veya şifre!");
        }
    }

    @FXML
    private void kayitOl(ActionEvent event) throws IOException {
        String kAdi = kullaniciAdiField.getText();
        String sifre = sifreField.getText();

        if (kAdi == null || kAdi.trim().isEmpty() || sifre == null || sifre.isEmpty()) {
            hataLabel.setText("Lütfen kullanıcı adı ve şifre girin!");
            return;
        }

        Kullanici girisYapan = kullaniciSistemi.girisYap(kAdi, sifre);

        if (girisYapan != null) {
            Parent anaEkran = FXMLLoader.load(getClass().getResource("../view/MainScreen.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(anaEkran));
            stage.show();
        } else {
            hataLabel.setText("Hatalı kullanıcı adı veya şifre!");
        }
    }
}
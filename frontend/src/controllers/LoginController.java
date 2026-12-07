package frontend.src.controllers;

import java.io.IOException;
import java.util.Random;

import javafx.animation.Animation;
import javafx.animation.TranslateTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.util.Duration;

public class LoginController {

    @FXML
    private Pane arkaplanPane;

    @FXML
    private TextField kullaniciAdiField;

    @FXML
    private PasswordField sifreField;

    @FXML
    private Label hataLabel;

    @FXML
    public void initialize() {
        hareketliArkaplanOlustur();
    }

    private void hareketliArkaplanOlustur() {
        Random random = new Random();
        Color[] renkler = {
            Color.web("#4f46e5", 0.45),
            Color.web("#7c3aed", 0.40),
            Color.web("#2563eb", 0.35)
        };

        for (int i = 0; i < 8; i++) {
            double yaricap = 60 + random.nextInt(90);
            Circle daire = new Circle(yaricap, renkler[i % renkler.length]);
            daire.setCenterX(random.nextInt(900));
            daire.setCenterY(random.nextInt(600));
            daire.setEffect(new GaussianBlur(35));

            arkaplanPane.getChildren().add(daire);

            TranslateTransition animasyon = new TranslateTransition(
                Duration.seconds(6 + random.nextInt(6)), daire
            );
            animasyon.setByX((random.nextBoolean() ? 1 : -1) * (80 + random.nextInt(120)));
            animasyon.setByY((random.nextBoolean() ? 1 : -1) * (80 + random.nextInt(120)));
            animasyon.setAutoReverse(true);
            animasyon.setCycleCount(Animation.INDEFINITE);
            animasyon.play();
        }
    }

    @FXML
    private void girisYap(ActionEvent event) throws IOException {
        String kAdi = kullaniciAdiField.getText();
        String sifre = sifreField.getText();

        if (kAdi.equals("admin") && sifre.equals("1234")) {
            Parent anaEkran = FXMLLoader.load(getClass().getResource("MainScreen.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(anaEkran));
            stage.show();
        } else {
            hataLabel.setText("Hatalı kullanıcı adı veya şifre!");
        }
    }
}
package backend;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class GeriAlEkrani extends Application {

    private final OtelSistemi otelSistemi = new OtelSistemi();

    @Override
    public void start(Stage stage) {
        TextField adAlan = new TextField();
        adAlan.setPromptText("Otel adı");

        TextField sehirAlan = new TextField();
        sehirAlan.setPromptText("Şehir");

        TextField fiyatAlan = new TextField();
        fiyatAlan.setPromptText("Fiyat");

        Button kaydetBtn = new Button("Kaydet");
        Button geriAlBtn = new Button("Geri Al");
        Label sonIslemLbl = new Label("Son işlem: Yok");
        Label durumLbl = new Label("");

        Runnable arayuzuGuncelle = () -> {
            geriAlBtn.setDisable(!otelSistemi.geriAlinabilirMi());

            Islem sonIslem = otelSistemi.sonIslemiGor();
            if (sonIslem != null) {
                sonIslemLbl.setText("Son işlem: " + sonIslem.toString());
            } else {
                sonIslemLbl.setText("Son işlem: Yok");
            }
        };

        // İlk açılışta işlem olmadığı için Geri Al butonu pasif başlar
        arayuzuGuncelle.run();

        kaydetBtn.setOnAction(e -> {
            try {
                String ad = adAlan.getText();
                String sehir = sehirAlan.getText();
                double fiyat = Double.parseDouble(fiyatAlan.getText().trim());

                Otel eklenen = otelSistemi.otelEkle(ad, sehir, fiyat);
                if (eklenen != null) {
                    durumLbl.setText("Eklendi: " + eklenen.getId());
                    adAlan.clear();
                    sehirAlan.clear();
                    fiyatAlan.clear();
                } else {
                    durumLbl.setText("Geçersiz otel bilgileri.");
                }
            } catch (NumberFormatException ex) {
                durumLbl.setText("Fiyat sayısal olmalı.");
            }
            arayuzuGuncelle.run();
        });

        geriAlBtn.setOnAction(e -> {
            boolean geriAlindi = otelSistemi.sonIslemiGeriAl();
            durumLbl.setText(geriAlindi ? "Son işlem geri alındı." : "Geri alınacak işlem yok.");
            arayuzuGuncelle.run();
        });

        HBox butonlar = new HBox(10, kaydetBtn, geriAlBtn);
        VBox kok = new VBox(10, adAlan, sehirAlan, fiyatAlan, butonlar, sonIslemLbl, durumLbl);
        kok.setPadding(new Insets(16));

        stage.setTitle("İşlem Kaydet / Geri Al");
        stage.setScene(new Scene(kok, 360, 250));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
package frontend.src.controllers;

import backend.model.Otel;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;

public class DetayController {

    @FXML
    private Label lblDetayOtelAdi;

    @FXML
    private Label lblDetayAciklama;

    @FXML
    private Label lblDetayFiyat;

    private BorderPane anaBorderPane;
    private Node oncekiEkran;
    private int seciliOtelId;

    public void setAnaEkran(BorderPane anaBorderPane, Node oncekiEkran) {
        this.anaBorderPane = anaBorderPane;
        this.oncekiEkran = oncekiEkran;
    }

    public void veriYukle(String otelAdi, String aciklama, String fiyat) {
        lblDetayOtelAdi.setText(otelAdi);
        lblDetayAciklama.setText(aciklama);
        lblDetayFiyat.setText(fiyat);
    }

    public void otelYukle(Otel otel) {
        this.seciliOtelId = otel.getId();
        lblDetayOtelAdi.setText(otel.getAd());
        lblDetayAciklama.setText("Şehir: " + otel.getSehir());
        lblDetayFiyat.setText(otel.getFiyat() + " ₺ / Gece");
    }

    public int getSeciliOtelId() {
        return seciliOtelId;
    }

    @FXML
    private void kapat() {
        if (anaBorderPane != null && oncekiEkran != null) {
            anaBorderPane.setCenter(oncekiEkran);
        }
    }
}
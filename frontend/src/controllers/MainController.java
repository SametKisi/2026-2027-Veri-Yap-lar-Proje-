package frontend.src.controllers;

import backend.Otel;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;

public class MainController {

    @FXML
    private BorderPane anaBorderPane;

    @FXML
    private FlowPane odaKartlariPane;

    @FXML
    private ComboBox<String> cmbKisiSayisi;

    @FXML
    private DatePicker txtTarih;

    @FXML
    private TextField txtSehir;

    @FXML
    private DatePicker txtFiltreTarih;

    @FXML
    private ComboBox<String> cmbFiltreKisi;

    private Node anaListeGorunumu;

    @FXML
    public void initialize() {
        anaListeGorunumu = anaBorderPane.getCenter();
    }

    @FXML
    private void detayAc() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("../view/OtelDetay.fxml"));
            Parent detayRoot = loader.load();

            DetayController controller = loader.getController();
            controller.veriYukle(
                "ATAŞEHİR OTEL",
                "İstanbul Ataşehir merkezde, metroya 5 dakika yürüme mesafesinde, kahvaltı dahil konaklama imkanı.",
                "2.450 ₺ / Gece"
            );
            controller.setAnaEkran(anaBorderPane, anaListeGorunumu);

            anaBorderPane.setCenter(detayRoot);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void detayAc(Otel secilenOtel) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("OtelDetay.fxml"));
            Parent detayRoot = loader.load();

            DetayController controller = loader.getController();
            controller.otelYukle(secilenOtel);
            controller.setAnaEkran(anaBorderPane, anaListeGorunumu);

            anaBorderPane.setCenter(detayRoot);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
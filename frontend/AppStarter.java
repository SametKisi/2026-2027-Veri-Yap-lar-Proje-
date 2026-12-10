package frontend;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class AppStarter extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("./src/view/MainScreen.fxml"));
        Scene scene = new Scene(root, 1280, 720);
        primaryStage.setTitle("Otel Konaklama");
        primaryStage.setMinWidth(1000);
        primaryStage.setMinHeight(650);
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
        primaryStage.show();
    }

    public static void main(String[] args) {
        // Koyu temada Windows alt piksel bulanıklığını kapatıp pürüzsüz font çizimi sağlar
        System.setProperty("prism.lcdtext", "false");
        launch(args);
    }
}
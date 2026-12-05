package frontend;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class AppStarter extends Application {
    @Override
    public void start(Stage primarysStage) throws Exception{
        Parent root = FXMLLoader.load(getClass().getResource("./src/view/MainScreen.fxml"));
        Scene scene = new Scene(root, 1280, 720);
        primarysStage.setTitle("Otel Konaklama");
        primarysStage.setScene(scene);
        primarysStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }

}

package cl.duoc.textilsur;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Launcher extends Application {

    @Override
    public void start(Stage primaryStage) throws IOException {
        FXMLLoader fxmloader = new FXMLLoader(Launcher.class.getResource("/cl/duoc/textilsur/views/main-view.fxml"));

        Scene scene = new Scene(fxmloader.load(), 1240, 760);
        scene.getStylesheets().add(getClass().getResource("/cl/duoc/textilsur/styles/styles.css").toExternalForm());
        primaryStage.setTitle("TextilSur - Gestión de solicitudes");
        primaryStage.setScene(scene);
        primaryStage.show();

    }
    public static void main(String[] args) {
        launch();
    }

}

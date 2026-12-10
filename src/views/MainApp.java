package views;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** Lance la fenêtre du jeu. */
public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("main-view.fxml"));
        stage.setScene(new Scene(loader.load(), 1100, 700));
        stage.setTitle("Village du Père Noël");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
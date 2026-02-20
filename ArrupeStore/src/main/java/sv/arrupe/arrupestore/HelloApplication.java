package sv.arrupe.arrupestore;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader fxmlLoader = new FXMLLoader(
                HelloApplication.class.getResource("/sv/arrupe/arrupestore/view/tienda.fxml")
        );

        Scene scene = new Scene(fxmlLoader.load(), 700, 600);
        stage.setTitle("Tienda con JavaFX + JDBC");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}


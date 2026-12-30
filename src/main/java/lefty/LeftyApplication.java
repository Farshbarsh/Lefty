package lefty;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class LeftyApplication extends Application {
    private static Scene mainScene;

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(LeftyApplication.class.getResource("/fxml/MainView.fxml"));
        Parent root = loader.load();
        mainScene = new Scene(root, 1200, 750);
        mainScene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());

        MainController controller = loader.getController();
        controller.setNavigationTarget(stage, mainScene);

        stage.setTitle("Lefty");
        stage.setScene(mainScene);
        stage.show();
    }

    public static void setRoot(String fxmlPath) throws IOException {
        mainScene.setRoot(loadFXML(fxmlPath));
    }

    private static Parent loadFXML(String fxmlPath) throws IOException {
        return new FXMLLoader(LeftyApplication.class.getResource(fxmlPath)).load();
    }
}
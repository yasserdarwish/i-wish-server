package com.iwish;

import com.iwish.Database.Database;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import static java.net.InetAddress.getLoopbackAddress;
import java.net.ServerSocket;
import javafx.application.Platform;
import javafx.scene.control.Alert;

/**
 * JavaFX App
 */
public class App extends Application {

    private static ServerSocket instanceLock;
    private static Scene scene;

    @Override
    public void start(Stage stage) throws IOException {
        Database.initSchema();
        try {
            instanceLock = new java.net.ServerSocket(
                    5006, 1, getLoopbackAddress());
        } catch (java.io.IOException e) {
            new Alert(
                    Alert.AlertType.WARNING,
                    "The server app is already open.").showAndWait();
          Platform.exit();
            return;    
        }
        scene = new Scene(loadFXML("fxml/ItemCatalog"), 1280, 800);
        stage.setScene(scene);
        stage.show();
    }

    static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

    public static void main(String[] args) {
        launch();
    }

}

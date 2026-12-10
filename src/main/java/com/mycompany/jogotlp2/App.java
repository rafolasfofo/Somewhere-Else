
package com.mycompany.jogotlp2;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    private static Scene scene;

    @Override
    public void start(Stage stage) throws IOException {

        scene = new Scene(loadFXML("primary"), 1366, 768);

        stage.setTitle("Somewhere Else");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setScene(scene);
        stage.show();

        scene.getRoot().requestFocus();
    }

  public static void setRoot(String fxml) throws IOException {
    scene.setRoot(loadFXML(fxml));
    scene.getRoot().requestFocus();
}

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader loader = new FXMLLoader(
            App.class.getResource(fxml + ".fxml")
        );

        return loader.load();
    }

    public static void main(String[] args) {
        launch(args);
    }
    
 
}

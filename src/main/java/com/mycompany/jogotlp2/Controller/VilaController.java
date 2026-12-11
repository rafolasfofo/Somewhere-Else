package com.mycompany.jogotlp2.Controller;

import com.mycompany.jogotlp2.App;
import java.io.IOException;
import javafx.fxml.FXML;

public class VilaController {

    @FXML
    private void voltarAoMenu() throws IOException {
        App.setRoot("primary");
    }
}

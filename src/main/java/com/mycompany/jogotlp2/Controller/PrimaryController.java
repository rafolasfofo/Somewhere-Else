package com.mycompany.jogotlp2.Controller;

import com.mycompany.jogotlp2.App;
import java.io.IOException;
import javafx.fxml.FXML;

public class PrimaryController {

    @FXML
    private void switchToSecondary() throws IOException {
        App.setRoot("secondary");
    }
}

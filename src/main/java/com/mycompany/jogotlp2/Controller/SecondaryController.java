package com.mycompany.jogotlp2.Controller;

import com.mycompany.jogotlp2.App;
import java.io.IOException;
import javafx.fxml.FXML;

public class SecondaryController {

    @FXML
    private void switchToPrimary() throws IOException {
        App.setRoot("primary");
    }
}
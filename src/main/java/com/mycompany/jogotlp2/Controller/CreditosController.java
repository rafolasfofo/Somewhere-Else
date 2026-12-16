package com.mycompany.jogotlp2.Controller;

import com.mycompany.jogotlp2.App;
import java.io.IOException;
import javafx.fxml.FXML;

public class CreditosController {

    @FXML
    private void voltar() throws IOException {

        App.setRoot("primary");
    }
}

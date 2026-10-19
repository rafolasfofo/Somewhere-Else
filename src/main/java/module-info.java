module com.mycompany.jogotlp2 {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.mycompany.jogotlp2 to javafx.fxml;
    exports com.mycompany.jogotlp2;
}

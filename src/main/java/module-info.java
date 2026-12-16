module com.mycompany.jogotlp2 {

    requires javafx.controls;
    requires javafx.fxml;

    requires java.sql;
    requires org.postgresql.jdbc;

    opens com.mycompany.jogotlp2 to javafx.fxml;

    exports com.mycompany.jogotlp2;

    opens com.mycompany.jogotlp2.Controller
            to javafx.fxml;

    exports com.mycompany.jogotlp2.Controller;
}
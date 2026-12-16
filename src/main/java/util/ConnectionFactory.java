package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConnectionFactory {

    private ConnectionFactory() {
    }

    public static Connection abrir()
            throws SQLException {

        String url = System.getenv().getOrDefault(

                "SE_URL",

                "jdbc:postgresql://localhost:5432/somewhere_else"
        );

        String usuario = System.getenv().getOrDefault(

                "SE_USUARIO",

                "postgres"
        );

        String senha = System.getenv("SE_SENHA");

        return DriverManager.getConnection(
                url,
                usuario,
                senha
        );
    }
}

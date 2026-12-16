package Database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Centraliza a abertura de conexões JDBC com o PostgreSQL. */
public final class DatabaseConnection {
    private static final String DEFAULT_URL = "jdbc:postgresql://localhost:5432/somewhere_else";
    private DatabaseConnection() { }

    public static Connection getConnection() throws SQLException {
        String url = valueOrDefault("SOMEWHERE_ELSE_DB_URL", DEFAULT_URL);
        String user = valueOrDefault("SOMEWHERE_ELSE_DB_USER", "postgres");
        String password = System.getenv("SOMEWHERE_ELSE_DB_PASSWORD");
        if (password == null) password = "";

        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException ex) {
            throw new SQLException(
                "Não foi possível conectar ao PostgreSQL. Verifique se o serviço está ativo, "
                + "se o banco 'somewhere_else' existe e se SOMEWHERE_ELSE_DB_USER/PASSWORD estão corretos. "
                + "Detalhe: " + ex.getMessage(), ex
            );
        }
    }

    private static String valueOrDefault(String key, String fallback) {
        String value = System.getenv(key);
        return value == null || value.isBlank() ? fallback : value;
    }
}

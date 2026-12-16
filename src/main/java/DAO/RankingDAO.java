package DAO;

import util.ConnectionFactory;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RankingDAO {

    public static List<String[]> listar() throws SQLException {

        List<String[]> linhas = new ArrayList<>();

        String sql = "SELECT nome, recorde FROM ranking ORDER BY recorde DESC, nome, id LIMIT 10";

        try (Connection c = ConnectionFactory.abrir();
             PreparedStatement p = c.prepareStatement(sql);
             ResultSet r = p.executeQuery()) {

            while (r.next()) {

                linhas.add(new String[]{
                    String.valueOf(linhas.size() + 1),
                    r.getString("nome"),
                    r.getString("recorde")
                });
            }
        }

        return linhas;
    }
}
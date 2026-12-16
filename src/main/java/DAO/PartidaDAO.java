package DAO;

import util.ConnectionFactory;
import java.sql.*;
import java.util.UUID;

public class PartidaDAO {

    public static boolean finalizar(
            String nome,
            UUID codigo,
            int pontos
    ) throws SQLException {

        long id = new JogadorDAO()
                .cadastrarOuBuscar(nome).id;

        String sql = "WITH nova AS ("
                + "INSERT INTO partidas "
                + "(jogador_id, pontuacao, codigo) "
                + "VALUES (?, ?, ?) "
                + "ON CONFLICT (codigo) DO NOTHING "
                + "RETURNING jogador_id, pontuacao) "
                + "UPDATE jogadores j "
                + "SET pontos = j.pontos + n.pontuacao "
                + "FROM nova n "
                + "WHERE j.id = n.jogador_id";

        try (Connection c = ConnectionFactory.abrir();
             PreparedStatement ps =
                     c.prepareStatement(sql)) {

            ps.setLong(1, id);
            ps.setInt(2, pontos);
            ps.setObject(3, codigo);

            return ps.executeUpdate() == 1;
        }
    }
}

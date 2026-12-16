package DAO;

import java.sql.*;
import java.util.*;
import util.ConnectionFactory;

public class UpgradeDAO {

    // LISTAR MELHORIAS

    public static Map<String, Integer> listar(long id)
            throws SQLException {

        Map<String, Integer> itens = new LinkedHashMap<>();

        String sql = "SELECT u.nome, CASE WHEN j.jogador_id IS NULL "
                + "THEN u.custo ELSE 0 END FROM upgrades u "
                + "LEFT JOIN upgrades_jogador j ON j.upgrade_id=u.id "
                + "AND j.jogador_id=? ORDER BY u.custo";

        try (Connection c = ConnectionFactory.abrir();

             PreparedStatement p = c.prepareStatement(sql)) {

            p.setLong(1, id);

            try (ResultSet r = p.executeQuery()) {

                while (r.next()) {

                    itens.put(
                            r.getString(1),
                            r.getInt(2)
                    );
                }
            }
        }

        return itens;
    }

    // COMPRAR MELHORIA PERMANENTE

    public static boolean comprar(long id, String nome)
            throws SQLException {

        String inserir =
                "INSERT INTO upgrades_jogador(jogador_id,upgrade_id) "
                + "SELECT ?,id FROM upgrades WHERE nome=? "
                + "ON CONFLICT DO NOTHING";

        String pagar =
                "UPDATE jogadores j SET pontos=j.pontos-u.custo "
                + "FROM upgrades u WHERE j.id=? "
                + "AND u.nome=? AND j.pontos>=u.custo";

        try (Connection c = ConnectionFactory.abrir()) {

            c.setAutoCommit(false);

            try {

                for (String sql : new String[]{inserir, pagar}) {

                    try (PreparedStatement p =
                            c.prepareStatement(sql)) {

                        p.setLong(1, id);

                        p.setString(2, nome);

                        if (p.executeUpdate() != 1) {

                            c.rollback();

                            return false;
                        }
                    }
                }

                c.commit();

                return true;

            } catch (SQLException e) {

                c.rollback();

                throw e;
            }
        }
    }
}

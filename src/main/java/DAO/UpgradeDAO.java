package DAO;

import Database.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class UpgradeDAO {
    public void registrarCompra(long jogadorId, String codigo, int nivel, int custo) throws SQLException {
        if (jogadorId <= 0 || codigo == null || codigo.isBlank() || nivel < 1 || custo < 0)
            throw new IllegalArgumentException("Dados de upgrade inválidos.");
        String sql = "INSERT INTO jogador_upgrades (jogador_id, codigo_upgrade, nivel, custo_total) VALUES (?, ?, ?, ?) "
                   + "ON CONFLICT (jogador_id, codigo_upgrade) DO UPDATE SET nivel = EXCLUDED.nivel, custo_total = jogador_upgrades.custo_total + EXCLUDED.custo_total, atualizado_em = CURRENT_TIMESTAMP";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, jogadorId); ps.setString(2, codigo); ps.setInt(3, nivel); ps.setInt(4, custo); ps.executeUpdate();
        }
    }
}

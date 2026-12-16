package DAO;

import Database.DatabaseConnection;
import Model.Run;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.sql.SQLException;

public class RunDAO {
    public Run salvar(Run run) throws SQLException {
        String sql = "INSERT INTO partidas (jogador_id, dias_sobrevividos, pontuacao, moedas_obtidas, pontos_upgrade_obtidos, resultado) VALUES (?, ?, ?, ?, ?, ?) RETURNING id, iniciada_em, finalizada_em";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, run.getJogadorId()); ps.setInt(2, run.getDiasSobrevividos());
            ps.setInt(3, run.getPontuacao()); ps.setInt(4, run.getMoedasObtidas());
            ps.setInt(5, run.getPontosUpgradeObtidos()); ps.setString(6, run.getResultado());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    run.setId(rs.getLong("id"));
                    run.setIniciadaEm(rs.getTimestamp("iniciada_em").toLocalDateTime());
                    Timestamp fim = rs.getTimestamp("finalizada_em");
                    if (fim != null) run.setFinalizadaEm(fim.toLocalDateTime());
                }
            }
        }
        return run;
    }
}

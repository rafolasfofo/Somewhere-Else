package DAO;

import Database.DatabaseConnection;
import Model.Jogador;
import java.sql.*;
import java.util.Optional;

public class JogadorDAO {
    public Jogador salvar(Jogador jogador) throws SQLException {
        String sql = "INSERT INTO jogadores (nome, pontos_upgrade, nivel, melhor_pontuacao) VALUES (?, ?, ?, ?) RETURNING id";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, jogador.getNome());
            ps.setInt(2, jogador.getPontosUpgrade());
            ps.setInt(3, jogador.getNivel());
            ps.setInt(4, jogador.getMelhorPontuacao());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) jogador.setId(rs.getLong("id"));
            }
        }
        return jogador;
    }

    public Optional<Jogador> buscarPorId(long id) throws SQLException {
        String sql = "SELECT id, nome, pontos_upgrade, nivel, melhor_pontuacao FROM jogadores WHERE id = ?";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();
                return Optional.of(new Jogador(rs.getLong("id"), rs.getString("nome"),
                    rs.getInt("pontos_upgrade"), rs.getInt("nivel"), rs.getInt("melhor_pontuacao")));
            }
        }
    }

    public void atualizarProgressao(Jogador jogador) throws SQLException {
        String sql = "UPDATE jogadores SET pontos_upgrade = ?, nivel = ?, melhor_pontuacao = GREATEST(melhor_pontuacao, ?) WHERE id = ?";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, jogador.getPontosUpgrade()); ps.setInt(2, jogador.getNivel());
            ps.setInt(3, jogador.getMelhorPontuacao()); ps.setLong(4, jogador.getId());
            if (ps.executeUpdate() != 1) throw new SQLException("Jogador não encontrado para atualização: " + jogador.getId());
        }
    }
}

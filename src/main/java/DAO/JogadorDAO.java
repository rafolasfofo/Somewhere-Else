package DAO;

import Model.Jogador;
import util.ConnectionFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class JogadorDAO {

    // CADASTRAR OU BUSCAR JOGADOR

    public Jogador cadastrarOuBuscar(String nome)
            throws SQLException {

        nome = nome.strip();

        if (nome.isEmpty() || nome.length() > 40) {

            throw new IllegalArgumentException(
                    "Use de 1 a 40 caracteres."
            );
        }

        String inserirSQL =

                "INSERT INTO jogadores(nome) "

                + "VALUES (?) "

                + "ON CONFLICT (nome) DO NOTHING";

        String buscarSQL =

                "SELECT id, nome, pontos "

                + "FROM jogadores "

                + "WHERE nome = ?";

        try (

                Connection c =
                        ConnectionFactory.abrir();

                PreparedStatement criar =
                        c.prepareStatement(inserirSQL);

                PreparedStatement buscar =
                        c.prepareStatement(buscarSQL)

        ) {

            criar.setString(1, nome);

            criar.executeUpdate();

            buscar.setString(1, nome);

            try (ResultSet r = buscar.executeQuery()) {

                if (!r.next()) {

                    throw new SQLException(
                            "Jogador não encontrado."
                    );
                }

                return new Jogador(

                        r.getLong("id"),

                        r.getString("nome"),

                        r.getInt("pontos")
                );
            }
        }
    }

    // TESTE DE CONEXÃO E CADASTRO

    public static void main(String[] args)
            throws SQLException {

        JogadorDAO dao = new JogadorDAO();

        Jogador a = dao.cadastrarOuBuscar(
                "Teste Fazenda"
        );

        Jogador b = dao.cadastrarOuBuscar(
                "Teste Fazenda"
        );

        if (a.id != b.id) {

            throw new IllegalStateException(
                    "Cadastro duplicado."
            );
        }

        System.out.println(
                "Conexão realizada com sucesso!"
        );

        System.out.println(
                "Jogador: " + b.nome
        );

        System.out.println(
                "ID: " + b.id
        );

        System.out.println(
                "Pontos: " + b.pontos
        );
    }
}
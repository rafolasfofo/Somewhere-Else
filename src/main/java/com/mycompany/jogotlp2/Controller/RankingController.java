package com.mycompany.jogotlp2.Controller;

import DAO.RankingDAO;
import com.mycompany.jogotlp2.App;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.beans.property.SimpleStringProperty;
import javafx.concurrent.Task;

import java.io.*;
import java.nio.file.Files;
import java.util.List;

public class RankingController {

    @FXML
    private TableView<String[]> tabela;

    @FXML
    private Label status;

    @FXML
    private Button exportar;

    // INICIALIZAR RANKING

    @FXML
    private void initialize() {

        String[] titulos = {
            "Posição",
            "Jogador",
            "Recorde"
        };

        for (int i = 0; i < 3; i++) {

            int indice = i;

            TableColumn<String[], String> coluna =
                    new TableColumn<>(titulos[i]);

            coluna.setCellValueFactory(
                    d -> new SimpleStringProperty(
                            d.getValue()[indice]
                    )
            );

            coluna.setPrefWidth(i == 1 ? 340 : 110);

            coluna.setSortable(false);

            tabela.getColumns().add(coluna);
        }

        tabela.setPlaceholder(
                new Label("Sem resultados")
        );

        carregarRanking();
    }

    // BUSCAR JOGADORES NO BANCO

    private void carregarRanking() {

        Task<List<String[]>> busca = new Task<>() {

            @Override
            protected List<String[]> call()
                    throws Exception {

                return RankingDAO.listar();
            }
        };

        busca.setOnSucceeded(e -> {

            tabela.getItems().setAll(
                    busca.getValue()
            );

            boolean vazio = tabela.getItems().isEmpty();

            exportar.setDisable(vazio);

            if (vazio) {

                status.setText(
                    "Finalize uma partida para entrar no ranking."
                );

            } else {

                status.setText(
                    "Top 10 • Melhor partida de cada jogador"
                );
            }
        });

        busca.setOnFailed(e -> {

            status.setText(
                "Erro ao consultar o ranking. Confira o PostgreSQL."
            );

            busca.getException().printStackTrace();
        });

        Thread t = new Thread(busca);

        t.setDaemon(true);

        t.start();
    }

    // GERAR CONTEÚDO DO CSV

    private String csv(List<String[]> linhas) {

        StringBuilder texto = new StringBuilder(
                "\uFEFFPosição;Jogador;Recorde\r\n"
        );

        for (String[] linha : linhas) {

            String nome = linha[1]
                    .strip()
                    .replace("\"", "\"\"");

            if (!nome.isEmpty()
                    && "=+-@".indexOf(nome.charAt(0)) >= 0) {

                nome = "'" + nome;
            }

            texto.append(linha[0])
                    .append(";\"")
                    .append(nome)
                    .append("\";")
                    .append(linha[2])
                    .append("\r\n");
        }

        return texto.toString();
    }

    // EXPORTAR RANKING

    @FXML
    private void salvar() {

        FileChooser janela = new FileChooser();

        janela.setTitle("Salvar ranking");

        janela.setInitialFileName("ranking.csv");

        janela.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "Arquivo CSV",
                        "*.csv"
                )
        );

        File arquivo = janela.showSaveDialog(
                tabela.getScene().getWindow()
        );

        if (arquivo == null) {

            return;
        }

        try {

            Files.writeString(
                    arquivo.toPath(),
                    csv(tabela.getItems())
            );

            status.setText(
                    "Ranking exportado com sucesso!"
            );

        } catch (IOException ex) {

            status.setText(
                    "Erro ao salvar. Escolha outra pasta."
            );
        }
    }

    // VOLTAR AO MENU PRINCIPAL

    @FXML
    private void voltar() throws IOException {

        App.setRoot("primary");
    }
}

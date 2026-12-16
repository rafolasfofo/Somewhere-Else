package com.mycompany.jogotlp2.Controller;

import DAO.JogadorDAO;
import DAO.UpgradeDAO;

import Model.*;
import Model.Inventario.Item;

import com.mycompany.jogotlp2.App;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.Map;

public class UpgradesController {

    @FXML
    private TextField nome;

    @FXML
    private Label saldo;

    @FXML
    private Label aviso;

    @FXML
    private VBox lista;

    @FXML
    private Button jogar;

    private Jogador perfil;

    private Map<String, Integer> itens;

    // BENEFÍCIOS DAS MELHORIAS

    private static final Map<String, String> bonus = Map.of(

        "Sementes extras", "+5 sementes",

        "Despensa abastecida", "+5 alimentos",

        "Herança familiar", "+100 moedas",

        "Reserva de materiais", "+10 materiais"
    );

    // CARREGAR PERFIL

    @FXML
    private void carregar() {

        String n = nome.getText().strip();

        if (n.isEmpty() || n.length() > 40) {

            aviso.setText(
                "Digite de 1 a 40 caracteres."
            );

            return;
        }

        lista.getChildren().clear();

        jogar.setDisable(true);

        try {

            perfil = new JogadorDAO()
                    .cadastrarOuBuscar(n);

            itens = UpgradeDAO.listar(perfil.id);

            nome.setEditable(false);

            saldo.setText(
                    perfil.nome
                    + " • "
                    + perfil.pontos
                    + " pontos"
            );

            // CRIAR BOTÕES DAS MELHORIAS

            itens.forEach((titulo, custo) -> {

                if (!bonus.containsKey(titulo)) {
                    return;
                }

                String preco = custo == 0
                        ? "Adquirido"
                        : custo + " pts";

                Button b = new Button(

                        titulo
                        + "  •  "
                        + bonus.get(titulo)
                        + "  •  "
                        + preco
                );

                b.setPrefWidth(480);

                b.setStyle(
                    "-fx-background-color: #493658;"
                    + "-fx-text-fill: #f5d28b;"
                    + "-fx-font-size: 16px;"
                    + "-fx-padding: 12;"
                    + "-fx-cursor: hand;"
                );

                b.setDisable(
                        custo == 0
                        || custo > perfil.pontos
                );

                b.setOnAction(e -> comprar(titulo));

                lista.getChildren().add(b);
            });

            jogar.setDisable(false);

            aviso.setText(
                "Os bônus valem em cada nova partida."
            );

        } catch (Exception e) {

            aviso.setText(
                "Erro ao carregar o perfil. Confira o banco."
            );

            e.printStackTrace();
        }
    }

    // REALIZAR COMPRA

    private void comprar(String titulo) {

        try {

            boolean ok = UpgradeDAO.comprar(
                    perfil.id,
                    titulo
            );

            carregar();

            if (!jogar.isDisabled()) {

                aviso.setText(
                    ok
                    ? "Compra concluída!"
                    : "Compra indisponível."
                );
            }

        } catch (Exception e) {

            aviso.setText(
                "Confira o saldo antes de tentar de novo."
            );

            e.printStackTrace();
        }
    }

    // APLICAR MELHORIAS ADQUIRIDAS

    private void aplicar(
            String titulo,
            Item item,
            int qtd
    ) {

        if (itens.getOrDefault(titulo, -1) == 0) {

            Inventario.adicionar(item, qtd);
        }
    }

    // INICIAR NOVA PARTIDA

    @FXML
    private void iniciar() throws IOException {

        Inventario.novoJogo();

        Fazenda.novoJogo();

        Tempo.novoJogo();

        Comercio.novoJogo();

        Partida.novoJogo();

        Partida.jogador = perfil.nome;

        // BÔNUS PERMANENTES

        aplicar(
            "Sementes extras",
            Item.SEMENTE,
            5
        );

        aplicar(
            "Despensa abastecida",
            Item.ALIMENTO,
            5
        );

        aplicar(
            "Herança familiar",
            Item.MOEDA,
            100
        );

        aplicar(
            "Reserva de materiais",
            Item.MATERIAL,
            10
        );

        App.setRoot("vila");
    }

    // VOLTAR AO MENU

    @FXML
    private void voltar() throws IOException {

        App.setRoot("primary");
    }
}

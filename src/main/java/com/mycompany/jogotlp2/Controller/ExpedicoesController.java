package com.mycompany.jogotlp2.Controller;

import com.mycompany.jogotlp2.Model.Inventario;
import java.util.concurrent.ThreadLocalRandom;
import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class ExpedicoesController {
    private enum Missao {
        FLORESTA("A floresta silenciosa", "Floresta de Brumavale",
            "Investigue o desaparecimento de um viajante.", "30 moedas e 1 material", 30,
            "Até os pássaros se calam quando a neblina desce.",
            "Você encontra o viajante abrigado perto do riacho e mostra o caminho de volta."),
        RUINAS("Ruínas esquecidas", "Ruínas de Pedra Velha",
            "Recupere um artefato nas ruínas.", "45 moedas e 1 artefato", 45,
            "Alguns lugares deveriam permanecer esquecidos…",
            "Você encontra um relicário intacto sob uma pedra marcada.");

        final String titulo, regiao, objetivo, recompensa, frase, conclusao;
        final int moedas;

        Missao(String titulo, String regiao, String objetivo, String recompensa, int moedas,
               String frase, String conclusao) {
            this.titulo = titulo;
            this.regiao = regiao;
            this.objetivo = objetivo;
            this.recompensa = recompensa;
            this.moedas = moedas;
            this.frase = frase;
            this.conclusao = conclusao;
        }
    }

    @FXML private StackPane expedicoes;
    @FXML private Label titulo, texto, inventario;
    @FXML private VBox escolhas, equipamento;
    @FXML private CheckBox lanterna, corda;
    @FXML private StackPane paisagem;
    @FXML private Button acao, retorno;

    private enum Etapa { GUIA, QUADRO, PREPARACAO, CHEGADA, EXPLORACAO, CONCLUSAO }
    private Etapa etapa;
    private Missao missao;
    private FadeTransition transicao;
    private boolean caminhoEncerrado;
    private boolean neblina;

    boolean isAberto() {
        return expedicoes.isVisible();
    }

    void abrirGuia() {
        mostrar(Etapa.GUIA, "Iara · Guia de expedições",
            "O quadro tem dois trabalhos. Na floresta, procure um viajante desaparecido. "
            + "Nas ruínas, procure um relicário. As recompensas estão nos avisos. "
            + "Dizem que a neblina apaga as pegadas na floresta e que as pedras das ruínas mudam de lugar.", "");
    }

    void abrirQuadro() {
        mostrar(Etapa.QUADRO, "Quadro de expedições", "Escolha um aviso para preparar a partida.", "");
    }

    @FXML private void escolherFloresta() {
        preparar(Missao.FLORESTA);
    }

    @FXML private void escolherRuinas() {
        preparar(Missao.RUINAS);
    }

    private void preparar(Missao escolhida) {
        missao = escolhida;
        lanterna.setSelected(false);
        corda.setSelected(false);
        mostrar(Etapa.PREPARACAO, missao.titulo,
            missao.regiao + "\n" + missao.objetivo + "\nRecompensa: " + missao.recompensa,
            "Confirmar partida");
    }

    @FXML private void avancar() {
        switch (etapa) {
            case PREPARACAO:
                iniciarViagem();
                break;
            case CHEGADA:
                mostrar(Etapa.EXPLORACAO, missao.regiao, missao.objetivo, "Seguir pela trilha");
                break;
            case EXPLORACAO:
                explorar();
                break;
            default:
                break;
        }
    }

    private void iniciarViagem() {
        neblina = ThreadLocalRandom.current().nextBoolean();
        caminhoEncerrado = false;
        mostrar(Etapa.CHEGADA, missao.regiao, missao.frase, "Começar exploração");
        transicao = new FadeTransition(Duration.millis(750), paisagem);
        transicao.setFromValue(0);
        transicao.setToValue(1);
        transicao.play();
    }

    private void explorar() {
        if (!caminhoEncerrado) {
            caminhoEncerrado = true;
            String evento;
            if (neblina) {
                evento = lanterna.isSelected()
                    ? "A lanterna revela marcas na trilha quando a neblina encobre o chão."
                    : "A neblina encobre a trilha. Você contorna a encosta até encontrar as marcas.";
            } else {
                evento = corda.isSelected()
                    ? "Você prende a corda e desce pela passagem onde as pedras cederam."
                    : "As pedras bloqueiam a passagem. Você segue pelo caminho mais longo.";
            }
            mostrar(Etapa.EXPLORACAO, missao.regiao, evento, "Investigar");
            return;
        }

        // RECOMPENSA COMPARTILHADA

if (missao == Missao.FLORESTA) {

    Inventario.recompensar(
            missao.moedas,
            Inventario.Item.MATERIAL
    );

} else {

    Inventario.recompensar(
            missao.moedas,
            Inventario.Item.ARTEFATO
    );
}
        mostrar(Etapa.CONCLUSAO, "Missão concluída",
            missao.conclusao + "\nVocê recebeu " + missao.recompensa + ".", "");
    }

    @FXML void voltar() {
        if (transicao != null) {
            transicao.stop();
            paisagem.setOpacity(1);
            transicao = null;
        }
        if (etapa == Etapa.PREPARACAO) {
            abrirQuadro();
            return;
        }
        expedicoes.setVisible(false);
        expedicoes.getParent().requestFocus();
    }

    private void mostrar(Etapa nova, String cabecalho, String descricao, String rotuloAcao) {
        etapa = nova;
        titulo.setText(cabecalho);
        texto.setText(descricao);
        inventario.setText(Inventario.resumo());
        escolhas.setVisible(nova == Etapa.QUADRO);
        equipamento.setVisible(nova == Etapa.PREPARACAO);
        paisagem.setVisible(nova == Etapa.CHEGADA || nova == Etapa.EXPLORACAO);
        if (paisagem.isVisible()) {
            paisagem.getChildren().get(0).setVisible(missao == Missao.FLORESTA);
            paisagem.getChildren().get(1).setVisible(missao == Missao.RUINAS);
        }
        acao.setText(rotuloAcao);
        acao.setVisible(!rotuloAcao.isEmpty());
        retorno.setText(nova == Etapa.PREPARACAO ? "Voltar ao quadro"
            : nova == Etapa.CHEGADA || nova == Etapa.EXPLORACAO ? "Abandonar expedição"
            : "Voltar à vila");
        expedicoes.setVisible(true);
        (acao.isVisible() ? acao : retorno).requestFocus();
    }
}
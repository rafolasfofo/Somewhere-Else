
package com.mycompany.jogotlp2.Controller;

import Model.Partida;
import Model.Salvamento;
import Model.Comercio;
import Model.Tempo;
import Model.Fazenda;
import Model.Inventario;
import javafx.animation.AnimationTimer;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Alert;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import com.mycompany.jogotlp2.App;
import java.io.IOException;
import java.util.Random;

public class PrimaryController {

    @FXML
    private StackPane root;

    private PixelButton[] botoes;
    private int selecionado = 0;

    private Canvas neblina;
    private AnimationTimer animacaoNeblina;

    private final Random random = new Random();
    private final int QUANTIDADE_PARTICULAS = 32;

    private double[] particulaX = new double[QUANTIDADE_PARTICULAS];
    private double[] particulaY = new double[QUANTIDADE_PARTICULAS];
    private double[] velocidade = new double[QUANTIDADE_PARTICULAS];
    private double[] tamanho = new double[QUANTIDADE_PARTICULAS];
    private double[] opacidade = new double[QUANTIDADE_PARTICULAS];

    @FXML private void abrirVila() {
    try {

        Inventario.novoJogo();
Fazenda.novoJogo();
Tempo.novoJogo();
Comercio.novoJogo();
Partida.novoJogo();

        App.setRoot("vila");
    } catch (IOException e) {
       e.printStackTrace();
       Throwable causa = e;
while (causa.getCause() != null) {
    causa = causa.getCause();
}
var detalhes = new javafx.scene.control.TextArea(
    causa.toString() + "\n\n" + e.getMessage()
);
detalhes.setEditable(false);
detalhes.setWrapText(true);
detalhes.setPrefSize(700, 240);

var aviso = new javafx.scene.control.Alert(
    javafx.scene.control.Alert.AlertType.ERROR
);
aviso.setTitle("Erro ao abrir a vila");
aviso.setHeaderText(null);
aviso.getDialogPane().setContent(detalhes);
aviso.showAndWait();
    }
    
}
    public void initialize() {

        var recurso = getClass().getResource("/images/menu-bg.png");

        if (recurso == null) {
            throw new IllegalStateException(
                "Imagem menu-bg.png não encontrada!"
            );
        }

        Image imagem = new Image(recurso.toExternalForm());

        ImageView fundo = new ImageView(imagem);
        fundo.setPreserveRatio(false);
        fundo.setSmooth(false);
        fundo.fitWidthProperty().bind(root.widthProperty());
        fundo.fitHeightProperty().bind(root.heightProperty());

        criarParticulas();

        neblina = new Canvas();
        neblina.widthProperty().bind(root.widthProperty());
        neblina.heightProperty().bind(root.heightProperty());

        neblina.widthProperty().addListener(
            (obs, oldValue, newValue) -> desenharNeblina()
        );

        neblina.heightProperty().addListener(
            (obs, oldValue, newValue) -> desenharNeblina()
        );

        PixelButton novoJogo = new PixelButton("NOVO JOGO");
        PixelButton continuar = new PixelButton("CONTINUAR");
        PixelButton configuracoes = new PixelButton("RANKING");
        PixelButton creditos = new PixelButton("CRÉDITOS");
        PixelButton sair = new PixelButton("SAIR");

        botoes = new PixelButton[]{
    novoJogo,
    continuar,
    configuracoes,
    creditos,
    sair
};

        continuar.definirDesativado(
        !Salvamento.existe()
);

        novoJogo.setAction(() -> {

    try {

        App.setRoot("upgrades");

    } catch (IOException e) {

        e.printStackTrace();

        mostrarAviso(
            "Erro",
            "Não foi possível abrir os upgrades."
        );
    }
});

       continuar.setAction(this::continuarJogo);

        configuracoes.setAction(() -> {

    try {

        App.setRoot("ranking");

    } catch (IOException e) {

        e.printStackTrace();

        mostrarAviso(
                "Erro",
                "Não foi possível abrir o ranking."
        );
    }
});

        creditos.setAction(() -> {

    try {

        App.setRoot("creditos");

    } catch (IOException e) {

        e.printStackTrace();

        mostrarAviso(
                "Erro",
                "Não foi possível abrir os créditos."
        );
    }
});
        
        sair.setAction(() ->
            javafx.application.Platform.exit()
        );

        // MENU PRINCIPAL

VBox menu = new VBox(8);

menu.getChildren().addAll(botoes);

menu.setAlignment(Pos.CENTER);

menu.setMaxSize(
        VBox.USE_PREF_SIZE,
        VBox.USE_PREF_SIZE
);

StackPane.setAlignment(menu, Pos.CENTER);

// POSIÇÃO HORIZONTAL

menu.translateXProperty().bind(
        root.widthProperty().multiply(0.275)
);

// POSIÇÃO VERTICAL

menu.translateYProperty().bind(
        root.heightProperty().multiply(0.25)
);

// AJUSTE AUTOMÁTICO DO TAMANHO

var escala = javafx.beans.binding.Bindings.min(
        1.0,
        root.heightProperty()
            .multiply(0.40)
            .divide(menu.prefHeight(-1))
);

menu.scaleXProperty().bind(escala);
menu.scaleYProperty().bind(escala);

        // Ordem das camadas: imagem, neblina e botões
        root.getChildren().setAll(fundo, neblina, menu);

        botoes[0].setSelected(true);

        root.setFocusTraversable(true);

        root.setOnKeyPressed(event -> {

            if (event.getCode() == KeyCode.DOWN
                    || event.getCode() == KeyCode.S) {

                moverSelecao(1);

            } else if (event.getCode() == KeyCode.UP
                    || event.getCode() == KeyCode.W) {

                moverSelecao(-1);

            } else if (event.getCode() == KeyCode.ENTER
                    || event.getCode() == KeyCode.SPACE) {

                botoes[selecionado].ativar();
            }
        });

        iniciarAnimacaoNeblina();

        root.sceneProperty().addListener((obs, cenaAnterior, cenaAtual) -> {
    if (cenaAtual == null) {
        animacaoNeblina.stop();
    }
});
        
        root.requestFocus();
    }

    private void criarParticulas() {

        for (int i = 0; i < QUANTIDADE_PARTICULAS; i++) {

            particulaX[i] = random.nextDouble() * 1366;
            particulaY[i] = random.nextDouble() * 768;

            velocidade[i] = 0.15 + random.nextDouble() * 0.35;
            tamanho[i] = 35 + random.nextDouble() * 75;
            opacidade[i] = 0.025 + random.nextDouble() * 0.045;
        }
    }

    private void iniciarAnimacaoNeblina() {

        animacaoNeblina = new AnimationTimer() {

            @Override
            public void handle(long agora) {

                double largura = neblina.getWidth();
                double altura = neblina.getHeight();

                for (int i = 0; i < QUANTIDADE_PARTICULAS; i++) {

                    particulaX[i] += velocidade[i];
                    particulaY[i] += Math.sin(
                        agora / 1_000_000_000.0 + i
                    ) * 0.12;

                    if (particulaX[i] > largura + tamanho[i]) {
                        particulaX[i] = -tamanho[i];
                        particulaY[i] = random.nextDouble() * altura;
                    }
                }

                desenharNeblina();
            }
        };

        animacaoNeblina.start();
    }

    private void desenharNeblina() {

        if (neblina == null) {
            return;
        }

        double largura = neblina.getWidth();
        double altura = neblina.getHeight();

        if (largura <= 0 || altura <= 0) {
            return;
        }

        GraphicsContext gc = neblina.getGraphicsContext2D();

        gc.clearRect(0, 0, largura, altura);

        for (int i = 0; i < QUANTIDADE_PARTICULAS; i++) {

            double raio = tamanho[i];

            RadialGradient gradiente = new RadialGradient(
                0,
                0,
                particulaX[i],
                particulaY[i],
                raio,
                false,
                CycleMethod.NO_CYCLE,
                new Stop(0, Color.rgb(210, 205, 230, opacidade[i])),
                new Stop(0.55, Color.rgb(190, 190, 220, opacidade[i] * 0.45)),
                new Stop(1, Color.TRANSPARENT)
            );

            gc.setFill(gradiente);

            gc.fillOval(
                particulaX[i] - raio,
                particulaY[i] - raio,
                raio * 2,
                raio * 2
            );
        }
    }

    private void moverSelecao(int direcao) {

        int anterior = selecionado;

        do {
            selecionado =
                (selecionado + direcao + botoes.length)
                % botoes.length;

        } while (botoes[selecionado].estaDesativado()
                && selecionado != anterior);

        for (int i = 0; i < botoes.length; i++) {
            botoes[i].setSelected(i == selecionado);
        }
    }
    
    // CONTINUAR PARTIDA

private void continuarJogo() {

    if (!Salvamento.existe()) {

        mostrarAviso(
                "Continuar",
                "Nenhuma partida salva foi encontrada."
        );

        return;
    }

    try {

        Salvamento.carregar();

        App.setRoot("fazenda");

    } catch (IOException | IllegalArgumentException e) {

        e.printStackTrace();

        mostrarAviso(
                "Erro ao carregar",
                "Não foi possível carregar a partida."
        );
    }
}

    private void mostrarAviso(String titulo, String mensagem) {

        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensagem);
        alerta.showAndWait();

        root.requestFocus();
    }

    private class PixelButton extends Canvas {

        private final String texto;
        private Runnable acao;

        private boolean selected = false;
        private boolean disabled = false;

        PixelButton(String texto) {

            super(250, 52);

            this.texto = texto;

            setCursor(javafx.scene.Cursor.HAND);

            setOnMouseEntered(event -> {

                if (!disabled) {

                    for (int i = 0; i < botoes.length; i++) {

                        botoes[i].setSelected(botoes[i] == this);

                        if (botoes[i] == this) {
                            selecionado = i;
                        }
                    }
                }
            });

            setOnMouseClicked(event -> ativar());

            desenhar();
        }

        void setAction(Runnable acao) {
            this.acao = acao;
        }

        void definirDesativado(boolean desativado) {

            this.disabled = desativado;

            setCursor(desativado
                ? javafx.scene.Cursor.DEFAULT
                : javafx.scene.Cursor.HAND
            );

            desenhar();
        }

        boolean estaDesativado() {
            return disabled;
        }

        void setSelected(boolean selected) {
            this.selected = selected;
            desenhar();
        }

        void ativar() {

            if (!disabled && acao != null) {
                acao.run();
            }
        }

        private void desenhar() {

            GraphicsContext gc = getGraphicsContext2D();

            gc.clearRect(0, 0, 250, 52);

            Color fundo;
            Color borda;

            if (disabled) {
                fundo = Color.rgb(48, 49, 65);
                borda = Color.GRAY;

            } else if (selected) {
                fundo = Color.rgb(112, 91, 155);
                borda = Color.rgb(255, 231, 174);

            } else {
                fundo = Color.rgb(48, 48, 76);
                borda = Color.rgb(156, 139, 193);
            }

            // Sombra
            gc.setFill(Color.rgb(0, 0, 0, 0.55));
            gc.fillRect(6, 6, 240, 42);

            // Corpo
            gc.setFill(fundo);
            gc.fillRect(2, 2, 244, 42);

            // Borda externa
            gc.setStroke(Color.rgb(25, 22, 48));
            gc.setLineWidth(4);
            gc.strokeRect(2, 2, 244, 42);

            // Borda interna
            gc.setStroke(borda);
            gc.setLineWidth(2);
            gc.strokeRect(6, 6, 236, 34);

            // Detalhes pixelados
            gc.setFill(borda);
            gc.fillRect(2, 12, 4, 7);
            gc.fillRect(244, 27, 4, 7);

            // Texto
            gc.setFill(disabled
                ? Color.GRAY
                : Color.rgb(255, 243, 216));

            gc.setFont(Font.font(
                "Monospaced",
                FontWeight.BOLD,
                15
            ));

            gc.setTextAlign(TextAlignment.CENTER);
            gc.setTextBaseline(VPos.CENTER);
            gc.fillText(texto, 125, 23);

            // Indicador de seleção
            if (selected && !disabled) {
                gc.setFill(Color.rgb(255, 236, 178));
                gc.fillRect(13, 21, 4, 4);
            }
        }
    }
}

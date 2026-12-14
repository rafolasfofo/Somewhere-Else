package com.mycompany.jogotlp2.Controller;

import com.mycompany.jogotlp2.App;
import java.io.IOException;
import java.util.EnumSet;
import javafx.animation.AnimationTimer;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;

public class VilaController {

    private static final double LARGURA = 836;
    private static final double ALTURA = 470.5;
    private static final double VELOCIDADE = 105;
    private static final double RAIO = 5;
    private static final double ALCANCE_CONVERSA = 30;
    private static final double MORADOR_X = 567;
    private static final double MORADOR_Y = 397;
    private static final double QUADRO_X = 561;
    private static final double QUADRO_Y = 331;
    private static final double GUIA_X = 609;
    private static final double GUIA_Y = 312;
    private static final String SAUDACAO =
        "Então você é o novo explorador? Faz algum tempo que ninguém chega por estas terras… "
        + "Procure o responsável pelas expedições antes de sair da vila.";

    // Margens da estrada na mesma escala em que a imagem é desenhada.
    private final Polygon estrada = new Polygon(
        407, 470.5, 447, 443, 481, 421, 510, 407, 526, 395,
        503, 375, 469, 363, 459, 347, 484, 330, 522, 315,
        565, 301, 594, 286, 607, 272, 590, 262, 554, 248,
        542, 239, 553, 228, 590, 220, 613, 215, 630, 220,
        597, 228, 572, 237, 599, 248, 637, 257, 660, 271,
        669, 285, 658, 301, 625, 317, 587, 332, 555, 347,
        552, 361, 579, 379, 611, 396, 619, 414, 609, 433,
        589, 451, 566, 470.5
    );

    private final EnumSet<KeyCode> teclas = EnumSet.noneOf(KeyCode.class);
    private final EnumSet<KeyCode> movimento = EnumSet.of(
        KeyCode.W, KeyCode.A, KeyCode.S, KeyCode.D,
        KeyCode.UP, KeyCode.LEFT, KeyCode.DOWN, KeyCode.RIGHT
    );

    @FXML private StackPane vila;
    @FXML private Canvas mapa;
    @FXML private VBox chegada;
    @FXML private Label convite;
    @FXML private VBox dialogo;
    @FXML private Label fala;
    @FXML private Button perguntaLocal;
        @FXML private ExpedicoesController expedicoesController;

    private Image paisagem;
    private double jogadorX = 520;
    private double jogadorY = 441;
    private long quadroAnterior;
    private double tempoChegada;
    private boolean caminhando;

    private final AnimationTimer animacao = new AnimationTimer() {
        @Override
        public void handle(long agora) {
            if (quadroAnterior == 0) {
                quadroAnterior = agora;
            }
            double segundos = Math.min((agora - quadroAnterior) / 1_000_000_000.0, 0.05);
            quadroAnterior = agora;
            tempoChegada += segundos;
            atualizar(segundos);
            desenharMapa(agora);
        }
    };

    @FXML
    private void initialize() {
        paisagem = new Image(getClass().getResource("/images/vila.png").toExternalForm());
        mapa.widthProperty().bind(vila.widthProperty());
        mapa.heightProperty().bind(vila.heightProperty());
        vila.addEventFilter(KeyEvent.KEY_PRESSED, this::pressionar);
        vila.addEventFilter(KeyEvent.KEY_RELEASED, evento -> teclas.remove(evento.getCode()));
        vila.sceneProperty().addListener((obs, anterior, atual) -> {
            if (atual == null) {
                animacao.stop();
                teclas.clear();
                quadroAnterior = 0;
            } else {
                animacao.start();
            }
        });
    }

        private void pressionar(KeyEvent evento) {
        KeyCode tecla = evento.getCode();

        if (expedicoesController.isAberto()) {
            if (tecla == KeyCode.ESCAPE) {
                expedicoesController.voltar();
                evento.consume();
            }
            return;
        }

        if (tecla == KeyCode.E && !dialogo.isVisible()) {
            switch (alvoProximo()) {
                case "quadro":
                    teclas.clear();
                    expedicoesController.abrirQuadro();
                    break;
                case "guia":
                    teclas.clear();
                    expedicoesController.abrirGuia();
                    break;
                case "morador":
                    abrirDialogo();
                    break;
                default:
                    return;
            }
        } else if (movimento.contains(tecla)) {
            if (!dialogo.isVisible()) {
                teclas.add(tecla);
            }
        } else if (dialogo.isVisible()) {
            switch (tecla) {
                case DIGIT1:
                case NUMPAD1:
                    responderLocal();
                    break;
                case DIGIT2:
                case NUMPAD2:
                    responderHistoria();
                    break;
                case ESCAPE:
                    fecharDialogo();
                    break;
                default:
                    return;
            }
        } else {
            return;
        }

        evento.consume();
    }

    private void atualizar(double segundos) {
        chegada.setOpacity(Math.max(0, Math.min(1, (3 - tempoChegada) / 0.6)));
        chegada.setVisible(tempoChegada < 3);

        var janela = vila.getScene().getWindow();
        if (janela == null || !janela.isFocused()) {
            teclas.clear();
        }

        int dx = eixo(KeyCode.D, KeyCode.RIGHT) - eixo(KeyCode.A, KeyCode.LEFT);
        int dy = eixo(KeyCode.S, KeyCode.DOWN) - eixo(KeyCode.W, KeyCode.UP);
        caminhando = false;

        if (dx != 0 || dy != 0) {
            double passo = VELOCIDADE * segundos / Math.hypot(dx, dy);
            double novoX = jogadorX + dx * passo;
            double novoY = jogadorY + dy * passo;
            if (dx != 0 && podeAndar(novoX, jogadorY)) {
                jogadorX = novoX;
                caminhando = true;
            }
            if (dy != 0 && podeAndar(jogadorX, novoY)) {
                jogadorY = novoY;
                caminhando = true;
            }
        }

                String alvo = alvoProximo();
        convite.setText(alvo.equals("quadro") ? "E · Consultar quadro de expedições"
            : alvo.equals("guia") ? "E · Conversar com a guia"
            : "E · Conversar com o morador");
        convite.setVisible(!alvo.isEmpty() && !dialogo.isVisible() && !expedicoesController.isAberto());
    }

    private int eixo(KeyCode letra, KeyCode seta) {
        return teclas.contains(letra) || teclas.contains(seta) ? 1 : 0;
    }

        private boolean podeAndar(double x, double y) {
        return estrada.contains(x, y)
            && estrada.contains(x - RAIO, y) && estrada.contains(x + RAIO, y)
            && estrada.contains(x, y - RAIO) && estrada.contains(x, y + RAIO)
            && distancia(x, y, MORADOR_X, MORADOR_Y) >= RAIO * 2
            && distancia(x, y, GUIA_X, GUIA_Y) >= RAIO * 2
            && distancia(x, y, QUADRO_X, QUADRO_Y) >= RAIO * 2;
    }

    private static double distancia(double x, double y, double alvoX, double alvoY) {
        return Math.hypot(x - alvoX, y - alvoY);
    }

    private String alvoProximo() {
        double quadro = distancia(jogadorX, jogadorY, QUADRO_X, QUADRO_Y);
        double guia = distancia(jogadorX, jogadorY, GUIA_X, GUIA_Y);
        double morador = distancia(jogadorX, jogadorY, MORADOR_X, MORADOR_Y);
        double maisPerto = Math.min(quadro, Math.min(guia, morador));

        if (maisPerto > ALCANCE_CONVERSA) {
            return "";
        }
        if (maisPerto == quadro) {
            return "quadro";
        }
        return maisPerto == guia ? "guia" : "morador";
    }

    private void desenharMapa(long agora) {
        double largura = mapa.getWidth();
        double altura = mapa.getHeight();
        double escala = Math.min(largura / LARGURA, altura / ALTURA);
        double transicao = Math.max(0, 1 - tempoChegada / 2.4);
        double zoom = 1 + 0.13 * transicao * transicao;
        GraphicsContext pincel = mapa.getGraphicsContext2D();

        pincel.clearRect(0, 0, largura, altura);
        pincel.save();
        pincel.translate((largura - LARGURA * escala) / 2, (altura - ALTURA * escala) / 2);
        pincel.scale(escala, escala);
        pincel.beginPath();
        pincel.rect(0, 0, LARGURA, ALTURA);
        pincel.clip();
        pincel.translate(520 * (1 - zoom), 426 * (1 - zoom));
        pincel.scale(zoom, zoom);
        pincel.drawImage(paisagem, 0, 0, LARGURA, ALTURA);
        desenharQuadro(pincel);
        desenharPessoa(pincel, GUIA_X, GUIA_Y, Color.web("#437d71"), Color.web("#332536"), 0);
        
        if (jogadorY < MORADOR_Y) {
            desenharJogador(pincel, agora);
        }

        desenharPessoa(pincel, MORADOR_X, MORADOR_Y, Color.web("#8e6446"), Color.web("#d5c5ae"), 0);
        pincel.setFill(Color.web("#f4cf87"));
        pincel.fillPolygon(
            new double[]{MORADOR_X - 3, MORADOR_X + 3, MORADOR_X},
            new double[]{MORADOR_Y - 28, MORADOR_Y - 28, MORADOR_Y - 24}, 3
        );

        if (jogadorY >= MORADOR_Y) {
            desenharJogador(pincel, agora);
        }

        pincel.restore();
    }
    
        private void desenharQuadro(GraphicsContext pincel) {
        pincel.setFill(Color.web("#4c2c27"));
        pincel.fillRect(QUADRO_X - 9, QUADRO_Y - 17, 3, 17);
        pincel.fillRect(QUADRO_X + 6, QUADRO_Y - 17, 3, 17);
        pincel.fillRect(QUADRO_X - 11, QUADRO_Y - 22, 22, 14);
        pincel.setFill(Color.web("#ead4a5"));
        pincel.fillRect(QUADRO_X - 7, QUADRO_Y - 19, 6, 8);
        pincel.fillRect(QUADRO_X + 1, QUADRO_Y - 19, 6, 7);
    }

    private void desenharJogador(GraphicsContext pincel, long agora) {
        int passo = caminhando ? (int) ((agora / 120_000_000L) % 2) : 0;
        desenharPessoa(pincel, jogadorX, jogadorY, Color.web("#6863a6"), Color.web("#443145"), passo);
    }

    private void desenharPessoa(GraphicsContext pincel, double x, double y, Color roupa,
                                Color cabelo, int passo) {
        x = Math.round(x);
        y = Math.round(y);
        pincel.setFill(Color.rgb(13, 11, 23, 0.68));
        pincel.fillOval(x - 7, y - 3, 14, 5);
        pincel.setFill(Color.web("#221a2b"));
        pincel.fillRect(x - 6, y - 21, 12, 17);
        pincel.fillRect(x - 5, y - 7, 4, 7 - passo);
        pincel.fillRect(x + 1, y - 7, 4, 6 + passo);
        pincel.setFill(roupa);
        pincel.fillRect(x - 5, y - 12, 10, 7);
        pincel.setFill(Color.web("#deb08c"));
        pincel.fillRect(x - 4, y - 19, 8, 6);
        pincel.setFill(cabelo);
        pincel.fillRect(x - 5, y - 22, 10, 4);
        pincel.fillRect(x - 5, y - 18, 2, 3);
    }

    private void abrirDialogo() {
        teclas.clear();
        fala.setText(SAUDACAO);
        dialogo.setVisible(true);
        perguntaLocal.requestFocus();
    }

       @FXML
    private void responderLocal() {
        fala.setText("Siga a estrada até a primeira curva. A guia fica perto do quadro de expedições, "
            + "onde você pode consultar os trabalhos da vila.");
    }

    @FXML
    private void responderHistoria() {
        fala.setText("A neblina desceu das montanhas há três invernos. Desde então, algumas "
            + "trilhas somem ao anoitecer. É por isso que a vila começou a organizar expedições.");
    }

    @FXML
    private void fecharDialogo() {
        dialogo.setVisible(false);
        vila.requestFocus();
    }

    
    
    @FXML
    private void voltarAoMenu() throws IOException {
        App.setRoot("primary");
    }
    
    @FXML
private void irFazenda() throws IOException {
    App.setRoot("fazenda");
}
    
   
}

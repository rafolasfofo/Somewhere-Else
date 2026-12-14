package com.mycompany.jogotlp2.Controller;

import com.mycompany.jogotlp2.Model.Inventario;
import com.mycompany.jogotlp2.App;
import java.io.IOException;
import java.util.EnumSet;
import java.util.Random;
import javafx.animation.AnimationTimer;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.control.Label;

public class FazendaController {

    @FXML
    private StackPane fazenda;

    @FXML
    private Canvas mapa;
    
    // SISTEMA DE INTERAÇÃO

@FXML
private Label avisoInteracao;

@FXML
private StackPane painelInteracao;

@FXML
private Label tituloInteracao;

@FXML
private Label descricaoInteracao;

private static final double ALCANCE_INTERACAO = 35;

private boolean interacaoAberta = false;

private boolean ePressionado = false;

    // CONFIGURAÇÕES DO MAPA

    private static final int TILE = 40;
    private static final double VELOCIDADE = 135;
    private static final double RAIO = 6;

    // LEGENDA (porque os cara nao é de ferro, se nao tiver nenhum dos dois boco lembra oque cada coisa é
    // # = Árvore
    // . = Grama
    // = = Caminho
    // C = Casa
    // O = Oficina
    // B = Celeiro
    // P = Plantação
    // W = Poço
    // F = Cerca

    private final String[] terreno = {
        "####################",
        "#..##...........##.#",
        "#..CCC.......OOO...#",
        "#..CCC.......OOO...#",
        "#...============...#",
        "#..PPP....=..W.....#",
        "#..PPP....====..#..#",
        "#.........=..BBB...#",
        "#..FF.FF..=..BBB...#",
        "#..F...F..=====....#",
        "#..FFFFF..=.....##.#",
        "##########=#########"
    };

    private final int larguraMapa = terreno[0].length() * TILE;
    private final int alturaMapa = terreno.length * TILE;

    // JOGADOR

    private double jogadorX = 420;
    private double jogadorY = 380;

    private boolean caminhando = false;

    private long quadroAnterior;

    private final EnumSet<KeyCode> teclas =
            EnumSet.noneOf(KeyCode.class);

    private final AnimationTimer animacao = new AnimationTimer() {

        @Override
        public void handle(long agora) {

            if (quadroAnterior == 0) {
                quadroAnterior = agora;
            }

            double segundos = Math.min(
                    (agora - quadroAnterior) / 1_000_000_000.0,
                    0.05
            );

            quadroAnterior = agora;

            atualizar(segundos);
atualizarAviso();
desenharMapa(agora);
        }
    };

    // INICIALIZAÇÃO

    @FXML
    private void initialize() {

        mapa.widthProperty().bind(fazenda.widthProperty());
        mapa.heightProperty().bind(fazenda.heightProperty());

        fazenda.addEventFilter(
                KeyEvent.KEY_PRESSED,
        this::pressionarTecla
);

        fazenda.addEventFilter(
               KeyEvent.KEY_RELEASED,
        evento -> {

            teclas.remove(evento.getCode());

            if (evento.getCode() == KeyCode.E) {
                ePressionado = false;
            }
        }
);

        fazenda.sceneProperty().addListener(
                (obs, anterior, atual) -> {

                    if (atual == null) {

                        animacao.stop();
                        teclas.clear();
                        quadroAnterior = 0;

                    } else {

                        animacao.start();
                    }
                }
        );
    }
    
    private void pressionarTecla(KeyEvent evento) {

    KeyCode tecla = evento.getCode();

    // Fechar janela de interação

    if (interacaoAberta) {

        if (tecla == KeyCode.ESCAPE) {

            fecharInteracao();
            evento.consume();

        } else if (ehMovimento(tecla)
                || tecla == KeyCode.E) {

            evento.consume();
        }

        return;
    }

    // ABRIR INVENTÁRIO

if (tecla == KeyCode.I) {

    abrirInventario();

    evento.consume();
    return;
}
    
    // Interagir com objetos

    if (tecla == KeyCode.E) {

        if (!ePressionado) {

            ePressionado = true;

            char local = localProximo();

            if (local != ' ') {
                abrirInteracao(local);
            }
        }

        evento.consume();
        return;
    }

    // Movimentação normal

    if (ehMovimento(tecla)) {

        teclas.add(tecla);
        evento.consume();
    }
}

    private boolean ehMovimento(KeyCode tecla) {

        return tecla == KeyCode.W
                || tecla == KeyCode.A
                || tecla == KeyCode.S
                || tecla == KeyCode.D
                || tecla == KeyCode.UP
                || tecla == KeyCode.DOWN
                || tecla == KeyCode.LEFT
                || tecla == KeyCode.RIGHT;
    }

    // MOVIMENTAÇÃO

   private void atualizar(double segundos) {

    var janela = fazenda.getScene().getWindow();

    if (janela == null || !janela.isFocused()) {

        teclas.clear();
        ePressionado = false;
    }

    if (interacaoAberta) {

        caminhando = false;
        return;
    }

        int dx = eixo(KeyCode.D, KeyCode.RIGHT)
                - eixo(KeyCode.A, KeyCode.LEFT);

        int dy = eixo(KeyCode.S, KeyCode.DOWN)
                - eixo(KeyCode.W, KeyCode.UP);

        caminhando = false;

        if (dx != 0 || dy != 0) {

            double passo = VELOCIDADE * segundos
                    / Math.hypot(dx, dy);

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
    }

    private int eixo(KeyCode letra, KeyCode seta) {

        return teclas.contains(letra)
                || teclas.contains(seta) ? 1 : 0;
    }

    // COLISÕES

    private boolean podeAndar(double x, double y) {

        return livre(x - RAIO, y - RAIO)
                && livre(x + RAIO, y - RAIO)
                && livre(x - RAIO, y + RAIO)
                && livre(x + RAIO, y + RAIO);
    }

    private boolean livre(double x, double y) {

        if (x < 0 || y < 0
                || x >= larguraMapa
                || y >= alturaMapa) {

            return false;
        }

        int coluna = (int) (x / TILE);
        int linha = (int) (y / TILE);

        char bloco = terreno[linha].charAt(coluna);

        return bloco == '.' || bloco == '=';
    }

    // DESENHO DO MAPA

    private void desenharMapa(long agora) {

        GraphicsContext g = mapa.getGraphicsContext2D();

        double largura = mapa.getWidth();
        double altura = mapa.getHeight();

        if (largura <= 0 || altura <= 130) {
            return;
        }

        g.setFill(Color.web("#100e1c"));
        g.fillRect(0, 0, largura, altura);

        double escala = Math.min(
                largura / larguraMapa,
                (altura - 130) / alturaMapa
        );

        double deslocamentoX =
                (largura - larguraMapa * escala) / 2;

        double deslocamentoY =
                130 + (altura - 130 - alturaMapa * escala) / 2;

        g.save();

        g.translate(deslocamentoX, deslocamentoY);
        g.scale(escala, escala);

        // Desenha o terreno

        for (int linha = 0; linha < terreno.length; linha++) {

            for (int coluna = 0;
                    coluna < terreno[linha].length();
                    coluna++) {

                int x = coluna * TILE;
                int y = linha * TILE;

                char bloco = terreno[linha].charAt(coluna);

                desenharGrama(g, x, y);

                switch (bloco) {

                    case '#':
                        desenharArvore(g, x, y);
                        break;

                    case '=':
                        desenharCaminho(g, x, y);
                        break;

                    case 'P':
                        desenharPlantacao(g, x, y);
                        break;

                    case 'W':
                        desenharPoco(g, x, y);
                        break;

                    case 'F':
                        desenharCerca(g, x, y);
                        break;
                }
            }
        }

        // Construções

        desenharConstrucao(
                g, 120, 80,
                "#79513b", "#493342", "Casa"
        );

        desenharConstrucao(
                g, 520, 80,
                "#73604b", "#37434d", "Oficina"
        );

        desenharConstrucao(
                g, 520, 280,
                "#93483b", "#493543", "Celeiro"
        );

        desenharJogador(g, agora);

        g.restore();
    }

    // GRAMA E VEGETAÇÃO

    private void desenharGrama(GraphicsContext g, int x, int y) {

        Random random = new Random(x * 937L + y * 331L);

        g.setFill(Color.web("#48613d"));
        g.fillRect(x, y, TILE, TILE);

        for (int i = 0; i < 12; i++) {

            int px = x + random.nextInt(36);
            int py = y + random.nextInt(36);

            g.setFill(random.nextBoolean()
                    ? Color.web("#5b7547")
                    : Color.web("#384f34"));

            g.fillRect(px, py, 2, 4);
            g.fillRect(px + 2, py + 2, 2, 2);
        }
    }

    // CAMINHOS

    private void desenharCaminho(GraphicsContext g, int x, int y) {

        Random random = new Random(x * 53L + y * 17L);

        g.setFill(Color.web("#96764e"));
        g.fillRect(x, y, TILE, TILE);

        g.setFill(Color.web("#796042"));

        for (int i = 0; i < 8; i++) {

            g.fillRect(
                    x + random.nextInt(36),
                    y + random.nextInt(36),
                    3, 2
            );
        }
    }

    // ÁRVORES

    private void desenharArvore(GraphicsContext g, int x, int y) {

        g.setFill(Color.web("#26382b"));
        g.fillOval(x + 2, y + 27, 36, 12);

        g.setFill(Color.web("#513624"));
        g.fillRect(x + 16, y + 22, 8, 16);

        g.setFill(Color.web("#173b2d"));
        g.fillRect(x + 2, y + 13, 36, 17);

        g.setFill(Color.web("#24513a"));
        g.fillRect(x + 6, y + 6, 28, 19);

        g.setFill(Color.web("#356b44"));
        g.fillRect(x + 11, y + 1, 18, 15);

        g.setFill(Color.web("#548250"));
        g.fillRect(x + 13, y + 3, 8, 5);
    }

    // CASA, OFICINA E CELEIRO

    private void desenharConstrucao(
            GraphicsContext g,
            int x,
            int y,
            String parede,
            String telhado,
            String nome) {

        // Sombra

        g.setFill(Color.rgb(15, 20, 22, 0.45));
        g.fillRect(x + 4, y + 5, 120, 80);

        // Paredes

        g.setFill(Color.web(parede));
        g.fillRect(x + 5, y + 30, 110, 50);

        // Tábuas de madeira

        g.setFill(Color.rgb(30, 20, 20, 0.25));

        for (int i = 10; i < 115; i += 10) {

            g.fillRect(x + i, y + 30, 2, 50);
        }

        // Telhado

        g.setFill(Color.web(telhado));
        g.fillRect(x, y + 15, 120, 25);
        g.fillRect(x + 10, y + 7, 100, 12);
        g.fillRect(x + 20, y, 80, 10);

        // Detalhes do telhado

        g.setFill(Color.rgb(255, 255, 255, 0.10));
        g.fillRect(x + 10, y + 8, 100, 3);
        g.fillRect(x, y + 20, 120, 3);

        // Porta

        g.setFill(Color.web("#302323"));
        g.fillRect(x + 47, y + 48, 26, 32);

        g.setFill(Color.web("#624431"));
        g.fillRect(x + 50, y + 51, 20, 29);

        g.setFill(Color.web("#d8ae60"));
        g.fillRect(x + 65, y + 65, 3, 3);

        // Janelas

        for (int janela : new int[]{15, 85}) {

            g.setFill(Color.web("#332938"));
            g.fillRect(x + janela, y + 48, 20, 18);

            g.setFill(Color.web("#786651"));
            g.fillRect(x + janela + 3, y + 51, 14, 12);

            g.setFill(Color.web("#382c28"));
            g.fillRect(x + janela + 9, y + 48, 2, 18);
            g.fillRect(x + janela, y + 56, 20, 2);
        }

        // Vegetação sobre a construção abandonada

        g.setFill(Color.web("#304c32"));
        g.fillRect(x + 4, y + 15, 13, 20);
        g.fillRect(x + 9, y + 30, 5, 19);
        g.fillRect(x + 95, y + 9, 10, 16);

        // Nome

        g.setFill(Color.web("#f5d497"));
        g.fillText(nome, x + 38, y + 32);
    }

    // PLANTAÇÃO ABANDONADA

    private void desenharPlantacao(
            GraphicsContext g,
            int x,
            int y) {

        g.setFill(Color.web("#6b4932"));
        g.fillRect(x, y, TILE, TILE);

        g.setFill(Color.web("#896044"));

        for (int i = 3; i < TILE; i += 8) {

            g.fillRect(x + 2, y + i, 36, 4);
        }

        g.setFill(Color.web("#405b32"));
        g.fillRect(x + 14, y + 10, 3, 12);
        g.fillRect(x + 10, y + 13, 5, 5);
        g.fillRect(x + 16, y + 16, 6, 4);
    }

    // POÇO

    private void desenharPoco(GraphicsContext g, int x, int y) {

        g.setFill(Color.web("#555356"));
        g.fillOval(x + 2, y + 10, 36, 28);

        g.setFill(Color.web("#94918b"));
        g.fillOval(x + 2, y + 5, 36, 26);

        g.setFill(Color.web("#203847"));
        g.fillOval(x + 8, y + 10, 24, 16);

        g.setFill(Color.web("#467183"));
        g.fillOval(x + 12, y + 12, 12, 6);

        g.setFill(Color.web("#593c2b"));
        g.fillRect(x + 4, y + 2, 4, 20);
        g.fillRect(x + 32, y + 2, 4, 20);
        g.fillRect(x + 4, y + 2, 32, 4);
    }

    // CERCAS

    private void desenharCerca(GraphicsContext g, int x, int y) {

        g.setFill(Color.web("#523b29"));

        g.fillRect(x, y + 10, 40, 5);
        g.fillRect(x, y + 25, 40, 5);

        g.setFill(Color.web("#8a6341"));

        g.fillRect(x + 3, y + 5, 6, 30);
        g.fillRect(x + 31, y + 5, 6, 30);

        g.setFill(Color.web("#ad8456"));

        g.fillRect(x + 3, y + 5, 6, 3);
        g.fillRect(x + 31, y + 5, 6, 3);
    }

    // PERSONAGEM

    private void desenharJogador(
            GraphicsContext g,
            long agora) {

        double x = Math.round(jogadorX);
        double y = Math.round(jogadorY);

        int passo = caminhando
                ? (int) ((agora / 120_000_000L) % 2)
                : 0;

        // Sombra

        g.setFill(Color.rgb(13, 11, 23, 0.60));
        g.fillOval(x - 9, y - 3, 18, 6);

        // Corpo

        g.setFill(Color.web("#221a2b"));
        g.fillRect(x - 7, y - 25, 14, 21);

        // Pernas

        g.fillRect(x - 6, y - 8, 5, 8 - passo * 2);
        g.fillRect(x + 1, y - 8, 5, 6 + passo * 2);

        // Roupa

        g.setFill(Color.web("#6863a6"));
        g.fillRect(x - 6, y - 15, 12, 10);

        // Rosto

        g.setFill(Color.web("#deb08c"));
        g.fillRect(x - 5, y - 23, 10, 8);

        // Cabelo

        g.setFill(Color.web("#443145"));
        g.fillRect(x - 6, y - 27, 12, 6);
        g.fillRect(x - 6, y - 22, 3, 4);

        // Olhos

        g.setFill(Color.web("#221a2b"));
        g.fillRect(x - 3, y - 20, 2, 2);
        g.fillRect(x + 2, y - 20, 2, 2);
    }

    
    // DETECÇÃO DE LOCAIS PRÓXIMOS

private char localProximo() {

    char maisProximo = ' ';

    double menorDistancia = ALCANCE_INTERACAO;

    for (int linha = 0; linha < terreno.length; linha++) {

        for (int coluna = 0;
                coluna < terreno[linha].length();
                coluna++) {

            char bloco = terreno[linha].charAt(coluna);

            if ("COBPWF".indexOf(bloco) == -1) {
                continue;
            }

            double x = coluna * TILE;
            double y = linha * TILE;

            // Ponto mais próximo dentro do bloco

            double pontoX = Math.max(
                    x,
                    Math.min(jogadorX, x + TILE)
            );

            double pontoY = Math.max(
                    y,
                    Math.min(jogadorY, y + TILE)
            );

            double distancia = Math.hypot(
                    jogadorX - pontoX,
                    jogadorY - pontoY
            );

            if (distancia < menorDistancia) {

                menorDistancia = distancia;
                maisProximo = bloco;
            }
        }
    }

    return maisProximo;
}

// AVISOS DE INTERAÇÃO

private void atualizarAviso() {

    if (interacaoAberta) {

        avisoInteracao.setVisible(false);
        return;
    }

    char local = localProximo();

    String mensagem;

    switch (local) {

        case 'C':
            mensagem = "E · Examinar a casa";
            break;

        case 'O':
            mensagem = "E · Examinar a oficina";
            break;

        case 'B':
            mensagem = "E · Examinar o celeiro";
            break;

        case 'P':
            mensagem = "E · Examinar a plantação";
            break;

        case 'W':
            mensagem = "E · Examinar o poço";
            break;

        case 'F':
            mensagem = "E · Examinar o cercado";
            break;

        default:
            avisoInteracao.setVisible(false);
            return;
    }

    avisoInteracao.setText(mensagem);
    avisoInteracao.setVisible(true);
}

// ABRIR INTERAÇÃO

private void abrirInteracao(char local) {

    teclas.clear();
    caminhando = false;

    switch (local) {

        case 'C':

            tituloInteracao.setText("Casa herdada");

            descricaoInteracao.setText(
                    "A madeira está desgastada e as janelas "
                    + "estão cobertas de poeira.\n\n"
                    + "Há móveis antigos e alguns pertences "
                    + "que parecem ter sido deixados às pressas.\n\n"
                    + "Talvez este lugar ainda possa voltar "
                    + "a ser um lar."
            );

            break;

        case 'P':

            tituloInteracao.setText("Plantação abandonada");

            descricaoInteracao.setText(
                    "A terra está seca e tomada por ervas daninhas."
                    + "\n\n"
                    + "Apesar do abandono, o solo parece fértil."
                    + "\n\n"
                    + "Será necessário limpar o terreno antes "
                    + "de plantar alguma coisa."
            );

            break;

        case 'W':

            tituloInteracao.setText("Poço antigo");

            descricaoInteracao.setText(
                    "A corda está desgastada, mas o poço "
                    + "ainda possui água.\n\n"
                    + "Você observa o fundo por alguns instantes."
                    + "\n\n"
                    + "Algo parece se mover na escuridão..."
            );

            break;

        case 'B':

            tituloInteracao.setText("Celeiro abandonado");

            descricaoInteracao.setText(
                    "O cheiro de madeira úmida domina o ambiente."
                    + "\n\n"
                    + "Existem algumas ferramentas enferrujadas "
                    + "e sacos de ração vazios.\n\n"
                    + "Com alguns reparos, será possível "
                    + "criar animais novamente."
            );

            break;

        case 'O':

            tituloInteracao.setText("Oficina antiga");

            descricaoInteracao.setText(
                    "Uma bancada de trabalho ocupa o centro "
                    + "da pequena construção.\n\n"
                    + "Algumas ferramentas ainda parecem utilizáveis."
                    + "\n\n"
                    + "Existem símbolos estranhos gravados "
                    + "na superfície da madeira."
            );

            break;

        case 'F':

            tituloInteracao.setText("Cercado");

            descricaoInteracao.setText(
                    "As cercas estão envelhecidas e algumas "
                    + "tábuas precisam ser substituídas.\n\n"
                    + "A vegetação cresceu livremente por anos."
                    + "\n\n"
                    + "Este espaço poderá abrigar animais "
                    + "depois de restaurado."
            );

            break;

        default:
            return;
    }

    interacaoAberta = true;

    avisoInteracao.setVisible(false);
    painelInteracao.setVisible(true);
}

// ABRIR INVENTÁRIO

private void abrirInventario() {

    teclas.clear();

    caminhando = false;

    interacaoAberta = true;

    avisoInteracao.setVisible(false);

    tituloInteracao.setText("Inventário");

    descricaoInteracao.setText(
            Inventario.descricao()
    );

    painelInteracao.setVisible(true);
}


// FECHAR INTERAÇÃO

@FXML
private void fecharInteracao() {

    painelInteracao.setVisible(false);

    interacaoAberta = false;

    teclas.clear();

    fazenda.requestFocus();
}

    // RETORNAR À VILA

    @FXML
    private void voltarVila() throws IOException {

        App.setRoot("vila");
    }
}
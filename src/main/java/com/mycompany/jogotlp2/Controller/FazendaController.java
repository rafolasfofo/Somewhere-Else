package com.mycompany.jogotlp2.Controller;

import com.mycompany.jogotlp2.Model.Fazenda.Estrutura;
import javafx.scene.control.Button;
import com.mycompany.jogotlp2.Model.Fazenda;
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
private Label estadoFazenda;

@FXML
private Label progressoFazenda;
    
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

@FXML
private Button botaoAcao;

@FXML
private Label mensagemResultado;

// LOCAL QUE ESTÁ SENDO GERENCIADO

private char localInteracao = ' ';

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
    // M = Mato alto
// G = Galhos
// R = Rocha
// T = Tronco

   // MAPA COMPARTILHADO DA FAZENDA

private final String[] terreno = Fazenda.getTerreno();

// POSIÇÃO DO OBJETO INTERATIVO

private int linhaAlvo = -1;
private int colunaAlvo = -1;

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
        
         atualizarProgressoFazenda();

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
                        
                        case 'M':
    desenharMato(g, x, y);
    break;

case 'G':
    desenharGalhos(g, x, y);
    break;

case 'R':
    desenharRocha(g, x, y);
    break;

case 'T':
    desenharTronco(g, x, y);
    break;
                }
            }
        }

        // Construções

       // CONSTRUÇÕES DINÂMICAS

desenharConstrucao(
        g, 120, 80,
        Estrutura.CASA
);

desenharConstrucao(
        g, 520, 80,
        Estrutura.OFICINA
);

desenharConstrucao(
        g, 520, 280,
        Estrutura.CELEIRO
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

   // CONSTRUÇÕES DA FAZENDA

private void desenharConstrucao(
        GraphicsContext g,
        int x,
        int y,
        Estrutura estrutura) {

    boolean restaurada =
            Fazenda.estaRestaurada(estrutura);

    String parede = "#79513b";
    String telhado = "#493342";

    // CORES DAS CONSTRUÇÕES

    switch (estrutura) {

        case CASA:

            parede = restaurada
                    ? "#b98250"
                    : "#79513b";

            telhado = restaurada
                    ? "#913f36"
                    : "#493342";

            break;

        case OFICINA:

            parede = restaurada
                    ? "#a68157"
                    : "#73604b";

            telhado = restaurada
                    ? "#416780"
                    : "#37434d";

            break;

        case CELEIRO:

            parede = restaurada
                    ? "#bc4938"
                    : "#93483b";

            telhado = restaurada
                    ? "#525675"
                    : "#493543";

            break;

        default:
            break;
    }

    g.save();

    // SOMBRA

    g.setFill(Color.rgb(15, 20, 22, 0.45));
    g.fillRect(x + 4, y + 5, 120, 80);

    // PAREDES

    g.setFill(Color.web(parede));
    g.fillRect(x + 5, y + 30, 110, 50);

    // TÁBUAS

    g.setFill(Color.rgb(30, 20, 20, 0.25));

    for (int i = 10; i < 115; i += 10) {

        g.fillRect(x + i, y + 30, 2, 50);
    }

    // FUNDAÇÃO

    g.setFill(Color.web(
            restaurada ? "#877461" : "#493c36"
    ));

    g.fillRect(x + 5, y + 75, 110, 5);

    // TELHADO

    g.setFill(Color.web(telhado));

    g.fillRect(x, y + 15, 120, 25);
    g.fillRect(x + 10, y + 7, 100, 12);
    g.fillRect(x + 20, y, 80, 10);

    // DETALHES DO TELHADO

    g.setFill(Color.rgb(255, 255, 255, 0.13));

    g.fillRect(x + 20, y + 2, 80, 3);
    g.fillRect(x + 10, y + 10, 100, 3);
    g.fillRect(x, y + 19, 120, 3);

    g.setFill(Color.rgb(0, 0, 0, 0.20));
    g.fillRect(x, y + 36, 120, 4);

    // PORTA

    g.setFill(Color.web("#302323"));
    g.fillRect(x + 47, y + 48, 26, 32);

    g.setFill(Color.web(
            restaurada ? "#915e37" : "#624431"
    ));

    g.fillRect(x + 50, y + 51, 20, 29);

    g.setFill(Color.web("#4d3325"));
    g.fillRect(x + 59, y + 51, 2, 29);

    // MAÇANETA

    g.setFill(Color.web("#e5bd6b"));
    g.fillRect(x + 65, y + 65, 3, 3);

    // JANELAS

    for (int janela : new int[]{15, 85}) {

        g.setFill(Color.web("#332938"));
        g.fillRect(x + janela, y + 48, 20, 18);

        g.setFill(Color.web(
                restaurada ? "#ffd77a" : "#786651"
        ));

        g.fillRect(x + janela + 3, y + 51, 14, 12);

        g.setFill(Color.web("#382c28"));

        g.fillRect(x + janela + 9, y + 48, 2, 18);
        g.fillRect(x + janela, y + 56, 20, 2);

        if (restaurada) {

            // BRILHO DAS JANELAS

            g.setFill(Color.rgb(255, 210, 100, 0.16));

            g.fillRect(
                    x + janela - 3,
                    y + 45,
                    26, 24
            );
        }
    }

    // ESTADO DA CONSTRUÇÃO

    if (!restaurada) {

        // VEGETAÇÃO ABANDONADA

        g.setFill(Color.web("#304c32"));

        g.fillRect(x + 4, y + 15, 13, 20);
        g.fillRect(x + 9, y + 30, 5, 19);
        g.fillRect(x + 95, y + 9, 10, 16);

        g.setFill(Color.web("#456337"));

        g.fillRect(x + 6, y + 20, 5, 6);
        g.fillRect(x + 98, y + 20, 5, 8);

        // TÁBUAS DANIFICADAS

        g.setFill(Color.web("#473327"));

        g.fillRect(x + 13, y + 69, 18, 3);
        g.fillRect(x + 89, y + 70, 15, 3);

    } else {

        // ACABAMENTO RENOVADO

        g.setFill(Color.web("#d4ad76"));

        g.fillRect(x + 5, y + 40, 4, 35);
        g.fillRect(x + 111, y + 40, 4, 35);

        g.fillRect(x + 5, y + 40, 110, 3);

        // DEGRAU DA PORTA

        g.setFill(Color.web("#998677"));

        g.fillRect(x + 43, y + 77, 34, 4);

        // DETALHES EXCLUSIVOS

        desenharDetalhesEstrutura(
                g, x, y, estrutura
        );
    }

    // NOME DA CONSTRUÇÃO

    g.setFill(Color.web("#fff0be"));

    g.setTextAlign(
            javafx.scene.text.TextAlignment.CENTER
    );

    g.fillText(
            estrutura.getNome(),
            x + 60,
            y + 32
    );

    g.restore();
}

// DETALHES DAS CONSTRUÇÕES RESTAURADAS

private void desenharDetalhesEstrutura(
        GraphicsContext g,
        int x,
        int y,
        Estrutura estrutura) {

    switch (estrutura) {

        case CASA:

            // CHAMINÉ

            g.setFill(Color.web("#65463b"));
            g.fillRect(x + 89, y - 6, 10, 20);

            g.setFill(Color.web("#987466"));
            g.fillRect(x + 87, y - 8, 14, 5);

            // FLORES NAS JANELAS

            for (int janela : new int[]{15, 85}) {

                g.setFill(Color.web("#784326"));
                g.fillRect(x + janela, y + 66, 20, 5);

                g.setFill(Color.web("#48733b"));

                g.fillRect(
                        x + janela + 2,
                        y + 63,
                        16, 4
                );

                g.setFill(Color.web("#e88c97"));

                g.fillRect(x + janela + 3, y + 61, 4, 4);
                g.fillRect(x + janela + 12, y + 61, 4, 4);
            }

            break;

        case OFICINA:

            // PLACA DA OFICINA

            g.setFill(Color.web("#513b2d"));
            g.fillRect(x + 48, y + 41, 24, 7);

            // DETALHES METÁLICOS

            g.setFill(Color.web("#b8b7ac"));

            g.fillRect(x + 50, y + 43, 4, 3);
            g.fillRect(x + 66, y + 43, 4, 3);

            // CAIXOTE DE MATERIAIS

            g.setFill(Color.web("#694528"));
            g.fillRect(x + 91, y + 66, 16, 12);

            g.setFill(Color.web("#bb8959"));
            g.fillRect(x + 93, y + 68, 12, 8);

            g.setFill(Color.web("#694528"));
            g.fillRect(x + 98, y + 68, 2, 8);

            break;

        case CELEIRO:

            // ACABAMENTO BRANCO

            g.setFill(Color.web("#e6d6b5"));

            g.fillRect(x + 44, y + 46, 3, 32);
            g.fillRect(x + 73, y + 46, 3, 32);
            g.fillRect(x + 44, y + 46, 32, 3);

            // PORTA CRUZADA

            g.setStroke(Color.web("#e6d6b5"));
            g.setLineWidth(2);

            g.strokeLine(
                    x + 49, y + 51,
                    x + 71, y + 76
            );

            g.strokeLine(
                    x + 71, y + 51,
                    x + 49, y + 76
            );

            g.setLineWidth(1);

            break;

        default:
            break;
    }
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

  // CERCADO DINÂMICO

private void desenharCerca(
        GraphicsContext g,
        int x,
        int y) {

    boolean restaurada = Fazenda.estaRestaurada(
            Estrutura.CERCADO
    );

    int coluna = x / TILE;
    int linha = y / TILE;

    String madeira = restaurada
            ? "#ac7541"
            : "#65442c";

    String detalhe = restaurada
            ? "#ddb174"
            : "#896343";

    String sombra = restaurada
            ? "#704326"
            : "#493322";

    // IDENTIFICAR CERCAS VIZINHAS

    boolean esquerda = coluna > 0
            && terreno[linha].charAt(coluna - 1) == 'F';

    boolean direita = coluna < terreno[linha].length() - 1
            && terreno[linha].charAt(coluna + 1) == 'F';

    boolean cima = linha > 0
            && terreno[linha - 1].charAt(coluna) == 'F';

    boolean baixo = linha < terreno.length - 1
            && terreno[linha + 1].charAt(coluna) == 'F';

    // SOMBRA DO POSTE

    g.setFill(Color.rgb(20, 25, 15, 0.35));
    g.fillOval(x + 10, y + 27, 21, 9);

    // TRAVESSAS HORIZONTAIS

    g.setFill(Color.web(sombra));

    if (esquerda) {

        g.fillRect(x, y + 12, 20, 5);
        g.fillRect(x, y + 24, 20, 5);
    }

    if (direita) {

        g.fillRect(x + 20, y + 12, 20, 5);
        g.fillRect(x + 20, y + 24, 20, 5);
    }

    // TRAVESSAS VERTICAIS

    if (cima) {

        g.fillRect(x + 13, y, 5, 20);
        g.fillRect(x + 23, y, 5, 20);
    }

    if (baixo) {

        g.fillRect(x + 13, y + 20, 5, 20);
        g.fillRect(x + 23, y + 20, 5, 20);
    }

    // POSTE CENTRAL

    g.setFill(Color.web(madeira));
    g.fillRect(x + 15, y + 6, 10, 28);

    g.setFill(Color.web(detalhe));
    g.fillRect(x + 15, y + 6, 10, 5);

    g.setFill(Color.web(sombra));
    g.fillRect(x + 22, y + 11, 3, 23);

    if (!restaurada) {

        // MATO AO REDOR DA CERCA VELHA

        g.setFill(Color.web("#374f2f"));

        g.fillRect(x + 8, y + 26, 3, 10);
        g.fillRect(x + 12, y + 23, 3, 12);
        g.fillRect(x + 26, y + 28, 3, 8);

    } else {

        // PREGOS DA CERCA RENOVADA

        g.setFill(Color.web("#d3c9af"));

        g.fillRect(x + 18, y + 14, 3, 3);
        g.fillRect(x + 18, y + 26, 3, 3);
    }
}

    // MATO ALTO

private void desenharMato(GraphicsContext g, int x, int y) {

    Random random = new Random(x * 71L + y * 37L);

    g.setFill(Color.web("#2b442a"));
    g.fillOval(x + 2, y + 23, 36, 14);

    for (int i = 0; i < 14; i++) {

        int px = x + 4 + random.nextInt(29);
        int altura = 10 + random.nextInt(18);

        g.setFill(Color.web("#304e29"));

        g.fillRect(
                px,
                y + 34 - altura,
                4,
                altura
        );

        g.setFill(Color.web("#729348"));

        g.fillRect(
                px,
                y + 34 - altura,
                2,
                altura - 4
        );

        g.fillRect(
                px - 2,
                y + 36 - altura,
                3,
                4
        );
    }
}

// GALHOS CAÍDOS

private void desenharGalhos(GraphicsContext g, int x, int y) {

    g.setFill(Color.web("#30452e"));
    g.fillOval(x + 2, y + 24, 36, 10);

    g.setStroke(Color.web("#483122"));
    g.setLineWidth(5);

    g.strokeLine(x + 6, y + 29, x + 33, y + 12);
    g.strokeLine(x + 8, y + 13, x + 30, y + 30);

    g.setStroke(Color.web("#9a7047"));
    g.setLineWidth(2);

    g.strokeLine(x + 6, y + 27, x + 33, y + 10);
    g.strokeLine(x + 8, y + 11, x + 30, y + 28);

    g.setLineWidth(1);
}

// ROCHAS

private void desenharRocha(GraphicsContext g, int x, int y) {

    g.setFill(Color.web("#293a2b"));
    g.fillOval(x + 1, y + 24, 38, 13);

    g.setFill(Color.web("#44454a"));
    g.fillRect(x + 5, y + 15, 30, 19);
    g.fillRect(x + 10, y + 8, 20, 10);

    g.setFill(Color.web("#77787a"));
    g.fillRect(x + 7, y + 14, 24, 14);
    g.fillRect(x + 12, y + 8, 16, 10);

    g.setFill(Color.web("#a3a39d"));
    g.fillRect(x + 13, y + 9, 12, 4);
    g.fillRect(x + 9, y + 15, 5, 7);

    g.setFill(Color.web("#55565b"));
    g.fillRect(x + 24, y + 19, 6, 8);
}

// TRONCOS CAÍDOS

private void desenharTronco(GraphicsContext g, int x, int y) {

    g.setFill(Color.web("#293c2a"));
    g.fillOval(x + 1, y + 24, 38, 12);

    g.setFill(Color.web("#493021"));
    g.fillRect(x + 4, y + 12, 30, 19);

    g.setFill(Color.web("#765033"));
    g.fillRect(x + 4, y + 10, 29, 15);

    g.setFill(Color.web("#9b7047"));
    g.fillRect(x + 5, y + 12, 27, 4);

    g.setFill(Color.web("#4a3020"));
    g.fillOval(x + 24, y + 10, 14, 21);

    g.setFill(Color.web("#c2925f"));
    g.fillOval(x + 26, y + 12, 10, 17);

    g.setFill(Color.web("#89603c"));
    g.fillOval(x + 29, y + 16, 5, 9);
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

    linhaAlvo = -1;
    colunaAlvo = -1;

    for (int linha = 0; linha < terreno.length; linha++) {

        for (int coluna = 0;
                coluna < terreno[linha].length();
                coluna++) {

            char bloco = terreno[linha].charAt(coluna);

            if ("COBPWFMGRT".indexOf(bloco) == -1) {
                continue;
            }

            double x = coluna * TILE;
            double y = linha * TILE;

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

                linhaAlvo = linha;
                colunaAlvo = coluna;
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
            
            case 'M':
    mensagem = "E · Limpar mato alto";
    break;

case 'G':
    mensagem = "E · Recolher galhos (+1 material)";
    break;

case 'R':
    mensagem = "E · Remover pedra (+2 materiais)";
    break;

case 'T':
    mensagem = "E · Remover tronco (+3 materiais)";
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

    limparAcoes();

    localInteracao = local;

    // LIMPEZA E COLETA DE RECURSOS

    if (Fazenda.ehObstaculo(local)) {

        int materiais = Fazenda.removerObstaculo(
                linhaAlvo,
                colunaAlvo
        );

        if (materiais >= 0) {

            avisoInteracao.setVisible(false);

            linhaAlvo = -1;
            colunaAlvo = -1;
        }

        return;
    }

    // INTERAÇÃO COM O POÇO

    if (local == 'W') {

        atualizarPoco();

    } else {

        // INTERAÇÃO COM CONSTRUÇÕES

        Estrutura estrutura = identificarEstrutura(local);

        if (estrutura == null) {
            return;
        }

        atualizarEstrutura(estrutura);
    }

    interacaoAberta = true;

    avisoInteracao.setVisible(false);

    painelInteracao.setVisible(true);
}
      

// ABRIR INVENTÁRIO

private void abrirInventario() {

    teclas.clear();

    caminhando = false;

    limparAcoes();

    interacaoAberta = true;

    avisoInteracao.setVisible(false);

    tituloInteracao.setText("Inventário");

    descricaoInteracao.setText(

        Inventario.descricao()

        + "\n\n-------------------------"

        + "\n\nEstruturas restauradas"

        + "\n"

        + Fazenda.quantidadeRestauradas()

        + " / "

        + Estrutura.values().length
);

    painelInteracao.setVisible(true);
}

// PREPARAR BOTÃO DE AÇÃO

private void configurarAcao(String texto) {

    botaoAcao.setText(texto);

    botaoAcao.setVisible(true);
    botaoAcao.setManaged(true);

    botaoAcao.setDisable(false);
}

// LIMPAR AÇÕES ANTERIORES

private void limparAcoes() {

    localInteracao = ' ';

    botaoAcao.setVisible(false);
    botaoAcao.setManaged(false);
    botaoAcao.setDisable(false);

    mensagemResultado.setText("");
    mensagemResultado.setVisible(false);
    mensagemResultado.setManaged(false);
}

// MOSTRAR RESULTADO DA AÇÃO

private void mostrarResultado(
        String mensagem,
        boolean sucesso) {

    mensagemResultado.setText(mensagem);

    mensagemResultado.setVisible(true);
    mensagemResultado.setManaged(true);

    if (sucesso) {

        mensagemResultado.setStyle(
                "-fx-font-size: 15px;"
                + "-fx-text-fill: #a8da87;"
        );

    } else {

        mensagemResultado.setStyle(
                "-fx-font-size: 15px;"
                + "-fx-text-fill: #e58d8d;"
        );
    }
}

// IDENTIFICAR ESTRUTURA

private Estrutura identificarEstrutura(char local) {

    switch (local) {

        case 'C':
            return Estrutura.CASA;

        case 'P':
            return Estrutura.PLANTACAO;

        case 'F':
            return Estrutura.CERCADO;

        case 'O':
            return Estrutura.OFICINA;

        case 'B':
            return Estrutura.CELEIRO;

        default:
            return null;
    }
}

// DESCRIÇÃO DAS ESTRUTURAS ABANDONADAS

private String descricaoAbandonada(Estrutura estrutura) {

    switch (estrutura) {

        case CASA:

            return "A madeira está desgastada e as janelas "
                    + "estão cobertas de poeira.\n"
                    + "Este lugar ainda pode voltar a ser um lar.";

        case PLANTACAO:

            return "A terra está seca e tomada por ervas daninhas.\n"
                    + "O terreno precisa ser preparado "
                    + "antes do primeiro cultivo.";

        case CERCADO:

            return "As cercas estão envelhecidas e algumas "
                    + "tábuas precisam ser substituídas.";

        case OFICINA:

            return "A bancada está danificada e as ferramentas "
                    + "estão enferrujadas.\n"
                    + "Ainda existem símbolos estranhos na madeira.";

        case CELEIRO:

            return "O celeiro precisa de reparos antes "
                    + "de receber animais novamente.";

        default:

            return "";
    }
}

// DESCRIÇÃO DAS ESTRUTURAS RESTAURADAS

private String descricaoRestaurada(Estrutura estrutura) {

    switch (estrutura) {

        case CASA:

            return "A casa voltou a ser um lugar acolhedor.\n\n"
                    + "As janelas foram reparadas e os móveis "
                    + "estão novamente organizados.";

        case PLANTACAO:

            return "O terreno está limpo e preparado.\n\n"
                    + "A terra está pronta para receber sementes.";

        case CERCADO:

            return "As cercas foram reconstruídas.\n\n"
                    + "O espaço está preparado para receber animais.";

        case OFICINA:

            return "A bancada foi recuperada.\n\n"
                    + "As ferramentas estão organizadas "
                    + "e prontas para utilização.";

        case CELEIRO:

            return "O celeiro foi restaurado.\n\n"
                    + "Agora existe espaço adequado "
                    + "para abrigar animais.";

        default:

            return "";
    }
}

// INTERFACE DE RESTAURAÇÃO

private void atualizarEstrutura(Estrutura estrutura) {

    // ESTRUTURA JÁ RESTAURADA

    if (Fazenda.estaRestaurada(estrutura)) {

        tituloInteracao.setText(
                estrutura.getNome() + " · Restaurada"
        );

        descricaoInteracao.setText(
                descricaoRestaurada(estrutura)
        );

        botaoAcao.setVisible(false);
        botaoAcao.setManaged(false);

        return;
    }

    // ESTRUTURA ABANDONADA

    tituloInteracao.setText(
            estrutura.getNome() + " · Abandonada"
    );

    int materiais = Inventario.quantidade(
            Inventario.Item.MATERIAL
    );

    int moedas = Inventario.quantidade(
            Inventario.Item.MOEDA
    );

    String descricao = descricaoAbandonada(estrutura);

    descricao += "\n\nRecursos necessários";

    descricao += "\n\nMateriais: "
            + materiais
            + " / "
            + estrutura.getMateriais();

    if (estrutura.getMoedas() > 0) {

        descricao += "\nMoedas: "
                + moedas
                + " / "
                + estrutura.getMoedas();
    }

    descricaoInteracao.setText(descricao);

    configurarAcao(
            "Restaurar " + estrutura.getNome()
    );

    if (!Fazenda.podeRestaurar(estrutura)) {

        botaoAcao.setDisable(true);

        mostrarResultado(
                "Recursos insuficientes.",
                false
        );
    }
}

// EXECUTAR RESTAURAÇÃO

private void restaurarEstrutura(Estrutura estrutura) {

    if (Fazenda.estaRestaurada(estrutura)) {

        mostrarResultado(
                "Esta estrutura já foi restaurada.",
                false
        );

        return;
    }

    if (Fazenda.restaurar(estrutura)) {

        atualizarEstrutura(estrutura);
         atualizarProgressoFazenda();

        mostrarResultado(
                "Restauração concluída com sucesso!",
                true
        );

    } else {

        mostrarResultado(
                "Você não possui recursos suficientes.",
                false
        );
    }
}

// INTERFACE DO POÇO

private void atualizarPoco() {

    tituloInteracao.setText("Poço antigo");

    descricaoInteracao.setText(

            "Apesar dos anos de abandono, "
            + "o poço ainda possui água limpa."
            + "\n\n"
            + "A água poderá ser utilizada "
            + "para irrigar a plantação."
            + "\n\n"
            + "Água no balde"
            + "\n"
            + Fazenda.getAgua()
            + " / "
            + Fazenda.getCapacidadeBalde()
    );

    configurarAcao("Coletar água");

    if (Fazenda.baldeCheio()) {

        botaoAcao.setText("Balde cheio");
        botaoAcao.setDisable(true);
    }
}

// COLETAR ÁGUA DO POÇO

private void coletarAgua() {

    if (Fazenda.coletarAgua()) {

        atualizarPoco();

        if (Fazenda.baldeCheio()) {

            mostrarResultado(
                    "Você encheu o balde!",
                    true
            );

        } else {

            mostrarResultado(
                    "+1 unidade de água",
                    true
            );
        }

    } else {

        mostrarResultado(
                "Seu balde já está cheio.",
                false
        );
    }
}

// EXECUTAR AÇÃO DA ESTRUTURA

@FXML
private void executarAcao() {

    switch (localInteracao) {

        // POÇO

        case 'W':

            coletarAgua();
            break;

        // CONSTRUÇÕES DA FAZENDA

        case 'C':
        case 'P':
        case 'F':
        case 'O':
        case 'B':

            Estrutura estrutura =
                    identificarEstrutura(localInteracao);

            if (estrutura != null) {

                restaurarEstrutura(estrutura);
            }

            break;

        default:

            break;
    }
}

// FECHAR INTERAÇÃO

@FXML
private void fecharInteracao() {

    painelInteracao.setVisible(false);

    limparAcoes();

    interacaoAberta = false;

    teclas.clear();

    fazenda.requestFocus();
}

// ATUALIZAR PROGRESSO DA FAZENDA

private void atualizarProgressoFazenda() {

    int quantidade = Fazenda.quantidadeRestauradas();

    int total = Estrutura.values().length;

    progressoFazenda.setText(
            "Restauração: " + quantidade + " / " + total
    );

    switch (quantidade) {

        case 0:

            estadoFazenda.setText(
                    "O tempo não foi gentil com este lugar..."
            );

            break;

        case 1:

            estadoFazenda.setText(
                    "Os primeiros sinais de vida começam a surgir."
            );

            break;

        case 2:

            estadoFazenda.setText(
                    "A propriedade começa a recuperar sua beleza."
            );

            break;

        case 3:

            estadoFazenda.setText(
                    "O trabalho começa a dar frutos."
            );

            break;

        case 4:

            estadoFazenda.setText(
                    "Falta pouco para recuperar este lugar."
            );

            break;

        case 5:

            estadoFazenda.setText(
                    "A antiga fazenda voltou à vida."
            );

            break;
    }
}

// RETORNAR À VILA

@FXML
private void voltarVila() throws IOException {

    App.setRoot("vila");
}
}
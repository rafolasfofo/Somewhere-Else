package com.mycompany.jogotlp2.Controller;

import Model.Partida;
import DAO.PartidaDAO;
import javafx.scene.control.TextInputDialog;
import javafx.stage.Stage;
import javafx.stage.Modality;
import Model.Casa;
import Model.Salvamento;
import Model.Celeiro;
import javafx.scene.control.ChoiceDialog;
import java.util.Arrays;
import java.util.List;
import Model.Comercio;
import javafx.scene.layout.VBox;
import Model.Tempo;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.util.Duration;
import javafx.scene.control.ComboBox;
import Model.Canteiro;
import Model.Cultivo;
import Model.Fazenda.Estrutura;
import javafx.scene.control.Button;
import Model.Fazenda;
import Model.Inventario;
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
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.geometry.Insets;
import javafx.geometry.Pos;

public class FazendaController {

    @FXML
    private StackPane fazenda;

    @FXML
private Label estadoFazenda;

@FXML
private Label progressoFazenda;

// SISTEMA DE TEMPO

@FXML
private Label diaAtualLabel;

@FXML
private Button botaoDormir;

@FXML
private StackPane telaTransicao;

@FXML
private Label textoNovoDia;

@FXML
private Label mensagemNovoDia;

private boolean emTransicao = false;
    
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

// SELEÇÃO DE CULTIVOS

@FXML
private ComboBox<Cultivo> seletorCultivo;

@FXML
private Label infoCultivo;

// LOCAL QUE ESTÁ SENDO GERENCIADO

private char localInteracao = ' ';

// CANTEIRO SELECIONADO

private int canteiroSelecionado = -1;

// SISTEMA DE VENDAS

@FXML
private VBox painelVendas;

@FXML
private Label quantidadeVendaLabel;

@FXML
private Label valorVendaLabel;

@FXML
private Button botaoDiminuir;

@FXML
private Button botaoAumentar;

@FXML
private Button botaoSelecionarTudo;

private int quantidadeVenda = 1;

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
         atualizarDia();
         
         // CONFIGURAR MENU DA CASA

botaoDormir.setText("Gerenciar casa");

botaoDormir.setOnAction(
        evento -> gerenciarCasa()
);
         
         // CONFIGURAR SELEÇÃO DE CULTIVOS

seletorCultivo.getItems().setAll(
        Cultivo.values()
);

seletorCultivo.getSelectionModel().selectFirst();

seletorCultivo.valueProperty().addListener(
        (obs, anterior, atual) -> {

            atualizarInformacoesCultivo();
        }
);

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

        if (emTransicao) {

    evento.consume();

    return;
}
        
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
    
    // IRRIGAÇÃO COLETIVA

if (tecla == KeyCode.R) {

    irrigarPlantacao();

    evento.consume();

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

   if (interacaoAberta || emTransicao) {

    caminhando = false;

    teclas.clear();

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

        if (largura <= 0 || altura <= 150) {
            return;
        }

        g.setFill(Color.web("#100e1c"));
        g.fillRect(0, 0, largura, altura);

      double escala = Math.min(
        largura / larguraMapa,
        (altura - 150) / alturaMapa
);

        double deslocamentoX =
                (largura - larguraMapa * escala) / 2;

        double deslocamentoY =
        120 + (altura - 150 - alturaMapa * escala) / 2;

        g.save();

        g.translate(deslocamentoX, deslocamentoY);
        g.scale(escala, escala);
        paisagem(g);

        // Desenha o terreno

        for (int linha = 0; linha < terreno.length; linha++) {

            for (int coluna = 0;
                    coluna < terreno[linha].length();
                    coluna++) {

                int x = coluna * TILE;
                int y = linha * TILE;

                char bloco = terreno[linha].charAt(coluna);

                switch (bloco) {

                  case 'P':

    desenharPlantacao(g, x, y);

    desenharCultivo(
            g,
            x,
            y,
            linha,
            coluna
    );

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
    
    case 'V':

    desenharCaixaVendas(g, x, y);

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

desenharAnimais(g, agora);

      desenharJogador(g, agora);

folhas(g, agora);

g.restore();

barras(g, largura, altura);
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

    
 // DESENHAR CULTIVOS E ESTÁGIOS DE CRESCIMENTO

private void desenharCultivo(
        GraphicsContext g,
        int x,
        int y,
        int linha,
        int coluna) {

    if (!Fazenda.estaRestaurada(
            Estrutura.PLANTACAO)) {

        return;
    }

    int indice = Fazenda.identificarCanteiro(
            linha,
            coluna
    );

    Canteiro canteiro = Fazenda.getCanteiro(
            indice
    );

    if (canteiro == null || canteiro.estaVazio()) {

        return;
    }

    g.save();

    // DESENHAR SOLO IRRIGADO

    if (canteiro.estaRegado()) {

        desenharSoloUmido(g, x, y);
    }

    int estagio = canteiro.getEstagio();

    Cultivo cultivo = canteiro.getCultivo();

    // QUATRO PLANTAS POR CANTEIRO

    for (int i = 0; i < 2; i++) {

        for (int j = 0; j < 2; j++) {

            int px = x + 11 + i * 18;

            int py = y + 18 + j * 19;

            switch (estagio) {

                case 1:

                    desenharSemente(g, px, py);

                    break;

                case 2:

                    desenharBroto(g, px, py);

                    break;

                case 3:

                    desenharPlantaJovem(
                            g, px, py, cultivo
                    );

                    break;

                case 4:

                    desenharPlantaMadura(
                            g, px, py, cultivo
                    );

                    break;

                default:

                    break;
            }
        }
    }

    // INDICADOR DE COLHEITA

    if (canteiro.prontoParaColher()) {

        desenharIndicadorColheita(
                g, x, y
        );
    }

    g.restore();
}

// ESTÁGIO 1 - SEMENTES

private void desenharSemente(
        GraphicsContext g,
        int x,
        int y) {

    // COVA NA TERRA

    g.setFill(Color.web("#493021"));

    g.fillOval(
            x - 5,
            y - 7,
            10,
            6
    );

    // SEMENTE

    g.setFill(Color.web("#c29954"));

    g.fillRect(
            x - 3,
            y - 8,
            6,
            4
    );

    // DETALHE CLARO

    g.setFill(Color.web("#f1d598"));

    g.fillRect(
            x - 2,
            y - 8,
            3,
            2
    );
}

// ESTÁGIO 2 - BROTO

private void desenharBroto(
        GraphicsContext g,
        int x,
        int y) {

    // SOMBRA

    g.setFill(Color.rgb(31, 32, 18, 0.45));
    g.fillOval(x - 5, y - 3, 10, 4);

    // CAULE

    g.setFill(Color.web("#365a28"));
    g.fillRect(x - 1, y - 9, 3, 8);

    // FOLHA ESQUERDA

    g.setFill(Color.web("#4d8136"));

    g.fillRect(x - 6, y - 11, 5, 4);
    g.fillRect(x - 4, y - 8, 4, 3);

    // FOLHA DIREITA

    g.setFill(Color.web("#76a743"));

    g.fillRect(x + 1, y - 10, 5, 4);
    g.fillRect(x, y - 7, 4, 3);

    // BRILHO DAS FOLHAS

    g.setFill(Color.web("#a4c95d"));

    g.fillRect(x - 5, y - 11, 3, 2);
    g.fillRect(x + 3, y - 10, 2, 2);
}

// ESTÁGIO 3 - PLANTA JOVEM

private void desenharPlantaJovem(
        GraphicsContext g,
        int x,
        int y,
        Cultivo cultivo) {

    // SOMBRA

    g.setFill(Color.rgb(25, 30, 16, 0.45));

    g.fillOval(x - 7, y - 4, 14, 5);

    // CAULE PRINCIPAL

    g.setFill(Color.web("#315426"));

    g.fillRect(x - 1, y - 14, 3, 13);

    // FOLHAS INFERIORES

    g.setFill(Color.web("#416d2e"));

    g.fillRect(x - 7, y - 9, 6, 5);
    g.fillRect(x + 1, y - 10, 6, 5);

    // FOLHAS SUPERIORES

    g.setFill(Color.web("#659437"));

    g.fillRect(x - 5, y - 14, 5, 6);
    g.fillRect(x + 1, y - 15, 5, 6);

    // DETALHES CLAROS

    g.setFill(Color.web("#99bd51"));

    g.fillRect(x - 5, y - 14, 3, 2);
    g.fillRect(x + 2, y - 15, 3, 2);

    // DIFERENÇAS ENTRE CULTIVOS

    switch (cultivo) {

        case MILHO:

            g.setFill(Color.web("#83a43c"));

            g.fillRect(x - 1, y - 18, 3, 8);
            g.fillRect(x + 2, y - 16, 3, 3);

            break;

        case BATATA:

            g.setFill(Color.web("#c7a8df"));

            g.fillRect(x - 5, y - 12, 3, 3);
            g.fillRect(x + 3, y - 9, 3, 3);

            break;

        case ABOBORA:

            g.setFill(Color.web("#d7aa42"));

            g.fillRect(x - 4, y - 7, 4, 3);
            g.fillRect(x + 2, y - 6, 4, 3);

            break;

        case CENOURA:

            g.setFill(Color.web("#7ab343"));

            g.fillRect(x - 2, y - 17, 3, 5);

            break;
    }
}

// ESTÁGIO 4 - CULTIVO MADURO

private void desenharPlantaMadura(
        GraphicsContext g,
        int x,
        int y,
        Cultivo cultivo) {

    // SOMBRA

    g.setFill(Color.rgb(20, 25, 15, 0.50));

    g.fillOval(
            x - 8,
            y - 4,
            16,
            5
    );

    switch (cultivo) {

        case CENOURA:

            desenharCenoura(g, x, y);

            break;

        case MILHO:

            desenharMilho(g, x, y);

            break;

        case BATATA:

            desenharBatata(g, x, y);

            break;

        case ABOBORA:

            desenharAbobora(g, x, y);

            break;
    }
}

// CENOURA MADURA

private void desenharCenoura(
        GraphicsContext g,
        int x,
        int y) {

    // FOLHAS ESCURAS

    g.setFill(Color.web("#315c27"));

    g.fillRect(x - 2, y - 17, 4, 10);
    g.fillRect(x - 6, y - 14, 4, 7);
    g.fillRect(x + 2, y - 14, 4, 7);

    // FOLHAS CLARAS

    g.setFill(Color.web("#76ad3e"));

    g.fillRect(x - 1, y - 18, 2, 8);
    g.fillRect(x - 6, y - 15, 3, 5);
    g.fillRect(x + 3, y - 15, 3, 5);

    // RAIZ

    g.setFill(Color.web("#b84d20"));

    g.fillRect(x - 5, y - 9, 10, 5);
    g.fillRect(x - 3, y - 4, 6, 3);

    // PARTE LARANJA

    g.setFill(Color.web("#ee792c"));

    g.fillRect(x - 4, y - 9, 8, 4);
    g.fillRect(x - 2, y - 5, 4, 3);

    // BRILHO

    g.setFill(Color.web("#ffb352"));

    g.fillRect(x - 3, y - 9, 3, 2);
}

// MILHO MADURO

private void desenharMilho(
        GraphicsContext g,
        int x,
        int y) {

    // CAULE

    g.setFill(Color.web("#3f682c"));

    g.fillRect(x - 1, y - 18, 3, 17);

    // FOLHAS

    g.setFill(Color.web("#588737"));

    g.fillRect(x - 7, y - 10, 6, 4);
    g.fillRect(x + 1, y - 8, 6, 4);

    g.fillRect(x - 5, y - 14, 4, 5);
    g.fillRect(x + 2, y - 15, 4, 5);

    // ESPIGA

    g.setFill(Color.web("#b68729"));

    g.fillRect(x - 4, y - 16, 8, 10);

    g.setFill(Color.web("#edc542"));

    g.fillRect(x - 3, y - 16, 6, 9);

    // GRÃOS

    g.setFill(Color.web("#ffe57c"));

    g.fillRect(x - 2, y - 15, 2, 2);
    g.fillRect(x + 1, y - 12, 2, 2);
    g.fillRect(x - 2, y - 9, 2, 2);

    // TOPO

    g.setFill(Color.web("#d7ab45"));

    g.fillRect(x - 1, y - 18, 3, 3);

    // FOLHA CLARA

    g.setFill(Color.web("#8db449"));

    g.fillRect(x - 6, y - 10, 4, 2);
}

// BATATA MADURA

private void desenharBatata(
        GraphicsContext g,
        int x,
        int y) {

    // FOLHAGEM

    g.setFill(Color.web("#34592d"));

    g.fillRect(x - 6, y - 12, 12, 8);
    g.fillRect(x - 3, y - 16, 7, 8);

    g.setFill(Color.web("#608c3b"));

    g.fillRect(x - 7, y - 13, 6, 5);
    g.fillRect(x + 1, y - 14, 6, 5);

    g.setFill(Color.web("#8ab34d"));

    g.fillRect(x - 5, y - 14, 4, 3);
    g.fillRect(x + 2, y - 15, 3, 3);

    // FLORES

    g.setFill(Color.web("#d5b2e5"));

    g.fillRect(x - 4, y - 16, 3, 3);
    g.fillRect(x + 3, y - 12, 3, 3);

    // BATATAS

    g.setFill(Color.web("#886037"));

    g.fillOval(x - 7, y - 7, 8, 6);
    g.fillOval(x, y - 8, 7, 6);

    g.setFill(Color.web("#c89a5e"));

    g.fillOval(x - 6, y - 7, 6, 5);
    g.fillOval(x + 1, y - 8, 5, 5);

    // DETALHES

    g.setFill(Color.web("#e2bd81"));

    g.fillRect(x - 5, y - 6, 2, 1);
    g.fillRect(x + 2, y - 7, 2, 1);
}

// ABÓBORA MADURA

private void desenharAbobora(
        GraphicsContext g,
        int x,
        int y) {

    // RAMAS

    g.setFill(Color.web("#345828"));

    g.fillRect(x - 8, y - 7, 16, 4);
    g.fillRect(x - 6, y - 12, 5, 5);
    g.fillRect(x + 3, y - 12, 5, 5);

    // FOLHAS

    g.setFill(Color.web("#668f39"));

    g.fillRect(x - 7, y - 14, 5, 5);
    g.fillRect(x + 3, y - 15, 4, 5);

    // CONTORNO DA ABÓBORA

    g.setFill(Color.web("#9f401c"));

    g.fillRect(x - 7, y - 10, 14, 8);
    g.fillRect(x - 5, y - 12, 10, 11);

    // FRUTO

    g.setFill(Color.web("#e56c23"));

    g.fillRect(x - 6, y - 10, 12, 7);
    g.fillRect(x - 4, y - 11, 8, 9);

    // GOMOS

    g.setFill(Color.web("#bd4e1c"));

    g.fillRect(x - 3, y - 10, 1, 7);
    g.fillRect(x + 3, y - 10, 1, 7);

    // BRILHO

    g.setFill(Color.web("#ff9c3c"));

    g.fillRect(x - 5, y - 9, 2, 4);
    g.fillRect(x - 1, y - 10, 3, 3);

    // CABO

    g.setFill(Color.web("#617333"));

    g.fillRect(x - 1, y - 15, 3, 5);
}

// INDICADOR DE COLHEITA DISPONÍVEL

private void desenharIndicadorColheita(
        GraphicsContext g,
        int x,
        int y) {

    double tempo = System.nanoTime()
            / 1_000_000_000.0;

    double movimento = Math.sin(tempo * 3) * 2;

    double brilho = 0.75
            + Math.sin(tempo * 4) * 0.25;

    double centroX = x + 20;

    double centroY = y + 8 + movimento;

    g.save();

    g.setGlobalAlpha(brilho);

    // SOMBRA DO INDICADOR

    g.setFill(Color.web("#6e481d"));

    g.fillRect(
            centroX - 2,
            centroY - 5,
            4,
            12
    );

    g.fillRect(
            centroX - 5,
            centroY - 2,
            10,
            5
    );

    // ESTRELA DOURADA

    g.setFill(Color.web("#ffd85c"));

    g.fillRect(
            centroX - 1,
            centroY - 5,
            2,
            10
    );

    g.fillRect(
            centroX - 4,
            centroY - 1,
            8,
            2
    );

    // CENTRO ILUMINADO

    g.setFill(Color.web("#fff5bd"));

    g.fillRect(
            centroX - 1,
            centroY - 1,
            3,
            3
    );

    g.restore();
}

// DESENHAR SOLO ÚMIDO

private void desenharSoloUmido(
        GraphicsContext g,
        int x,
        int y) {

    // TERRA ESCURA

    g.setFill(Color.web("#402c24"));

    g.fillRect(
            x,
            y,
            TILE,
            TILE
    );

    // FILEIRAS DE TERRA MOLHADA

    for (int i = 3; i < TILE; i += 10) {

        g.setFill(Color.web("#63402d"));

        g.fillRect(
                x + 2,
                y + i,
                TILE - 4,
                7
        );

        g.setFill(Color.web("#805339"));

        g.fillRect(
                x + 2,
                y + i,
                TILE - 4,
                2
        );

        g.setFill(Color.web("#35241e"));

        g.fillRect(
                x + 2,
                y + i + 6,
                TILE - 4,
                1
        );
    }

    // PEQUENOS REFLEXOS DE UMIDADE

    g.setFill(Color.rgb(132, 174, 184, 0.65));

    g.fillRect(x + 5, y + 5, 3, 2);

    g.fillRect(x + 22, y + 15, 4, 2);

    g.fillRect(x + 12, y + 25, 3, 2);

    g.fillRect(x + 29, y + 35, 4, 2);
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

// CAIXA DE VENDAS

private void desenharCaixaVendas(
        GraphicsContext g,
        int x,
        int y) {

    g.save();

    // SOMBRA

    g.setFill(Color.rgb(20, 25, 15, 0.45));

    g.fillOval(
            x + 2,
            y + 28,
            36,
            11
    );

    // CONTORNO

    g.setFill(Color.web("#39251c"));

    g.fillRect(x + 3, y + 10, 34, 26);

    // CORPO DA CAIXA

    g.setFill(Color.web("#956039"));

    g.fillRect(x + 5, y + 13, 30, 21);

    // TÁBUAS

    g.setFill(Color.web("#684326"));

    for (int i = 0; i < 3; i++) {

        g.fillRect(
                x + 6,
                y + 17 + i * 6,
                28,
                2
        );
    }

    // TAMPA

    g.setFill(Color.web("#50301e"));

    g.fillRect(x + 2, y + 7, 36, 9);

    g.setFill(Color.web("#bc854e"));

    g.fillRect(x + 4, y + 8, 32, 5);

    // ABERTURA SUPERIOR

    g.setFill(Color.web("#35231e"));

    g.fillRect(x + 10, y + 9, 20, 3);

    // REFORÇOS METÁLICOS

    g.setFill(Color.web("#676769"));

    g.fillRect(x + 6, y + 13, 4, 21);
    g.fillRect(x + 30, y + 13, 4, 21);

    g.setFill(Color.web("#b0a99b"));

    g.fillRect(x + 7, y + 16, 2, 2);
    g.fillRect(x + 31, y + 16, 2, 2);

    g.fillRect(x + 7, y + 29, 2, 2);
    g.fillRect(x + 31, y + 29, 2, 2);

    // MOEDA DECORATIVA

    g.setFill(Color.web("#85591e"));

    g.fillOval(x + 13, y + 17, 14, 14);

    g.setFill(Color.web("#e6ad39"));

    g.fillOval(x + 14, y + 18, 12, 12);

    g.setFill(Color.web("#ffdc72"));

    g.fillOval(x + 16, y + 19, 7, 7);

    g.setFill(Color.web("#a87624"));

    g.fillRect(x + 19, y + 20, 2, 8);

    g.restore();
}

// DESENHAR ANIMAIS NO CERCADO

private void desenharAnimais(
        GraphicsContext g,
        long agora) {

    double tempo = agora / 1_000_000_000.0;

    for (int i = 0; i < Celeiro.total(); i++) {

        int tipo = Celeiro.tipo(i);

        double x = 179 + (i % 3) * 39
                + Math.sin(tempo + i * 2) * 6;

        double y = 371 + (i / 3) * 19
                + Math.cos(tempo + i) * 3;

        x = Math.round(x);
        y = Math.round(y);

        g.save();

        // SOMBRA

        g.setFill(Color.rgb(20, 20, 20, 0.35));

        g.fillOval(x - 8, y - 2, 17, 5);

        // PATAS

        g.setFill(Color.web("#513a2c"));

        g.fillRect(x - 5, y - 5, 3, 6);
        g.fillRect(x + 3, y - 5, 3, 6);

        switch (tipo) {

            // GALINHA

            case 0:

                g.setFill(Color.web("#f5e9cf"));

                g.fillRect(x - 6, y - 10, 12, 7);
                g.fillRect(x + 2, y - 14, 6, 7);

                g.setFill(Color.web("#d44035"));

                g.fillRect(x + 3, y - 16, 4, 3);

                g.setFill(Color.web("#edac39"));

                g.fillRect(x + 8, y - 11, 3, 2);

                g.setFill(Color.BLACK);

                g.fillRect(x + 5, y - 12, 2, 2);

                break;

            // VACA

            case 1:

                g.setFill(Color.web("#eee5d7"));

                g.fillRect(x - 10, y - 14, 19, 11);
                g.fillRect(x + 5, y - 15, 9, 9);

                g.setFill(Color.web("#30282b"));

                g.fillRect(x - 8, y - 13, 6, 5);
                g.fillRect(x, y - 10, 5, 6);
                g.fillRect(x + 9, y - 13, 2, 2);

                g.setFill(Color.web("#df9c93"));

                g.fillRect(x + 7, y - 9, 8, 4);

                g.setFill(Color.web("#bb985e"));

                g.fillRect(x + 6, y - 17, 2, 3);
                g.fillRect(x + 12, y - 17, 2, 3);

                break;

            // OVELHA

            case 2:

                g.setFill(Color.web("#d8d3c5"));

                g.fillRect(x - 9, y - 12, 18, 9);

                g.setFill(Color.web("#fff5dc"));

                g.fillRect(x - 7, y - 15, 13, 10);
                g.fillRect(x - 10, y - 11, 19, 6);

                g.setFill(Color.web("#514744"));

                g.fillRect(x + 5, y - 13, 8, 8);

                g.setFill(Color.WHITE);

                g.fillRect(x + 9, y - 11, 2, 2);

                break;
        }

        g.restore();
    }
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

 if ("COBPWFMGRTV".indexOf(bloco) == -1) {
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

  if (interacaoAberta || emTransicao) {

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

    if (!Fazenda.estaRestaurada(
            Estrutura.PLANTACAO)) {

        mensagem = "E · Examinar a plantação";

        break;
    }

    int indice = Fazenda.identificarCanteiro(
            linhaAlvo,
            colunaAlvo
    );

    Canteiro canteiro = Fazenda.getCanteiro(
            indice
    );

    if (canteiro == null) {

        avisoInteracao.setVisible(false);

        return;
    }

    if (canteiro.estaVazio()) {

        mensagem = "E · Plantar no canteiro "
                + (indice + 1);

    } else if (canteiro.prontoParaColher()) {

        mensagem = "E · Examinar cultivo maduro";

    } else if (canteiro.estaRegado()) {

        mensagem = "E · Examinar "
                + canteiro.getCultivo().getNome()
                + " · Solo úmido";

    } else {

        mensagem = "E · Regar "
                + canteiro.getCultivo().getNome();
    }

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
    
    case 'V':

    mensagem = "E · Acessar caixa de vendas";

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

    // INTERAÇÃO COM A CAIXA DE VENDAS

if (local == 'V') {

    abrirCaixaVendas();

// INTERAÇÃO COM O POÇO

} else if (local == 'W') {

    atualizarPoco();

// INTERAÇÃO COM OS CANTEIROS

} else if (local == 'P'
        && Fazenda.estaRestaurada(
                Estrutura.PLANTACAO)) {

    canteiroSelecionado = Fazenda.identificarCanteiro(
            linhaAlvo,
            colunaAlvo
    );

    if (canteiroSelecionado == -1) {

        return;
    }

    atualizarCanteiro();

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
    interacaoAberta = true;
    avisoInteracao.setVisible(false);

    Stage janela = new Stage();

    janela.setTitle("Somewhere Else - Inventário");
    janela.initOwner(fazenda.getScene().getWindow());
    janela.initModality(Modality.WINDOW_MODAL);
    janela.setResizable(false);

    Label titulo = new Label("Inventário");

    titulo.setStyle(
        "-fx-text-fill: #f5d28b;"
        + "-fx-font-size: 28px;"
        + "-fx-font-family: Georgia;"
        + "-fx-font-weight: bold;"
    );

    Label itens = new Label(Inventario.descricao());

    itens.setStyle(
        "-fx-text-fill: #eeeeee;"
        + "-fx-font-size: 16px;"
    );

    itens.setWrapText(true);

    Label estatisticas = new Label(
            "Dia: " + Tempo.getDiaAtual()
+ " / " + Partida.DIAS

+ "\n\nPontuação: "
+ Partida.pontos()

+ "\n\n"
+
        "Estruturas restauradas: "
        + Fazenda.quantidadeRestauradas()
        + " / " + Estrutura.values().length
        + "\n\nCanteiros prontos: "
        + Fazenda.getCanteirosProntos()
        + "\n\nTotal de colheitas: "
        + Fazenda.getTotalColheitas()
        + "\n\nAlimentos produzidos: "
        + Fazenda.getAlimentosProduzidos()
    );

    estatisticas.setStyle(
        "-fx-text-fill: #d8c5a2;"
        + "-fx-font-size: 15px;"
    );

    VBox conteudo = new VBox(20);

    conteudo.setPadding(new Insets(15));

    conteudo.setStyle(
        "-fx-background-color: #211c30;"
    );

    conteudo.getChildren().addAll(
        itens,
        estatisticas
    );

    ScrollPane rolagem = new ScrollPane(conteudo);

    rolagem.setFitToWidth(true);
    rolagem.setPrefHeight(350);

    rolagem.setStyle(
        "-fx-background: #211c30;"
        + "-fx-background-color: #211c30;"
        + "-fx-border-color: #806695;"
    );

    Button fechar = new Button("Fechar");

    fechar.setStyle(
        "-fx-background-color: #493658;"
        + "-fx-text-fill: #f5d28b;"
        + "-fx-font-size: 16px;"
        + "-fx-padding: 10 35 10 35;"
        + "-fx-cursor: hand;"
    );

    fechar.setOnAction(e -> janela.close());

    VBox raiz = new VBox(20);

    raiz.setAlignment(Pos.CENTER);
    raiz.setPadding(new Insets(25));

    raiz.setStyle(
        "-fx-background-color: #171323;"
        + "-fx-border-color: #a58abb;"
        + "-fx-border-width: 2;"
    );

    raiz.getChildren().addAll(
        titulo,
        rolagem,
        fechar
    );

    Scene cena = new Scene(raiz, 420, 530);

    cena.setOnKeyPressed(e -> {

        if (e.getCode() == KeyCode.ESCAPE
                || e.getCode() == KeyCode.I) {

            janela.close();
        }
    });

    janela.setScene(cena);

    try {
        janela.showAndWait();

    } finally {

        interacaoAberta = false;
        teclas.clear();
        fazenda.requestFocus();
    }
}

// PREPARAR BOTÃO DE AÇÃO

private void configurarAcao(String texto) {

    botaoAcao.setText(texto);

    botaoAcao.setVisible(true);
    botaoAcao.setManaged(true);

    botaoAcao.setDisable(false);
}

// LIMPAR AÇÕES ANTERIORES

// LIMPAR AÇÕES ANTERIORES

private void limparAcoes() {

    localInteracao = ' ';

    canteiroSelecionado = -1;
    
    // LIMPAR INTERFACE DE VENDAS

quantidadeVenda = 1;

painelVendas.setVisible(false);
painelVendas.setManaged(false);
    
    // ESCONDER BOTÃO DE DESCANSO

botaoDormir.setVisible(false);
botaoDormir.setManaged(false);

    // BOTÃO DE AÇÃO

    botaoAcao.setVisible(false);
    botaoAcao.setManaged(false);
    botaoAcao.setDisable(false);

    // MENSAGEM DE RESULTADO

    mensagemResultado.setText("");
    mensagemResultado.setVisible(false);
    mensagemResultado.setManaged(false);

    // SELEÇÃO DE CULTIVOS

    seletorCultivo.hide();

    seletorCultivo.setVisible(false);
    seletorCultivo.setManaged(false);

    // INFORMAÇÕES DO CULTIVO

    infoCultivo.setVisible(false);
    infoCultivo.setManaged(false);

    infoCultivo.setText("");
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

    // PERMITIR DESCANSO NA CASA

boolean ehCasa = estrutura == Estrutura.CASA;

botaoDormir.setVisible(ehCasa);
botaoDormir.setManaged(ehCasa);

// OFICINA RESTAURADA

if (estrutura == Estrutura.OFICINA
        && Fazenda.estaRestaurada(Estrutura.OFICINA)) {

    atualizarPainelOficina();

    return;
}

// CELEIRO RESTAURADO

if (estrutura == Estrutura.CELEIRO
        && Fazenda.estaRestaurada(Estrutura.CELEIRO)) {

    atualizarPainelCeleiro();

    return;
}
    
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

// INFORMAÇÕES DO CULTIVO SELECIONADO

private void atualizarInformacoesCultivo() {

    Cultivo cultivo = seletorCultivo.getValue();

    if (cultivo == null) {

        infoCultivo.setText("");

        return;
    }

    infoCultivo.setText(

            "Tempo de crescimento: "

            + cultivo.getDiasCrescimento()

            + " dias"

            + "\nProdução esperada: "

            + cultivo.getProducao()

            + " alimentos"

            + "\nCusto: 1 semente"
    );
}

// INTERFACE DOS CANTEIROS

private void atualizarCanteiro() {

    Canteiro canteiro = Fazenda.getCanteiro(
            canteiroSelecionado
    );

    if (canteiro == null) {

        return;
    }

    tituloInteracao.setText(
            "Canteiro " + (canteiroSelecionado + 1)
    );

    // ESCONDER COMPONENTES ANTERIORES

    botaoAcao.setVisible(false);
    botaoAcao.setManaged(false);

    seletorCultivo.setVisible(false);
    seletorCultivo.setManaged(false);

    infoCultivo.setVisible(false);
    infoCultivo.setManaged(false);

    mensagemResultado.setVisible(false);
    mensagemResultado.setManaged(false);

    // CANTEIRO VAZIO

    if (canteiro.estaVazio()) {

        int sementes = Inventario.quantidade(
                Inventario.Item.SEMENTE
        );

        descricaoInteracao.setText(

                "O solo está preparado para o cultivo."

                + "\n\nSementes disponíveis: "

                + sementes

                + "\nÁgua disponível: "

                + Fazenda.getAgua()

                + "\n\nEscolha o que deseja plantar."
        );

        seletorCultivo.setVisible(true);
        seletorCultivo.setManaged(true);

        infoCultivo.setVisible(true);
        infoCultivo.setManaged(true);

        atualizarInformacoesCultivo();

        configurarAcao("Plantar");

        if (sementes <= 0) {

            botaoAcao.setDisable(true);

            mostrarResultado(
                    "Você não possui sementes.",
                    false
            );
        }

        return;
    }

        // CANTEIRO OCUPADO

    Cultivo cultivo = canteiro.getCultivo();

    String estadoSolo;

    if (canteiro.prontoParaColher()) {

        descricaoInteracao.setText(

        cultivo.getNome()

        + " · +"

        + cultivo.getProducao()

        + " alimentos"
);
        
    configurarAcao("Colher");

    mostrarResultado(
            "Cultivo pronto para colher!",
            true
    );

    return;
} else if (canteiro.estaRegado()) {

        estadoSolo = "Solo úmido";

    } else {

        estadoSolo = "Solo seco";
    }

    descricaoInteracao.setText(

            "Cultivo: " + cultivo.getNome()

            + "\n\nCrescimento: "

            + canteiro.getDiasCrescidos()

            + " / "

            + cultivo.getDiasCrescimento()

            + " dias"

            + "\nDias restantes: "

            + canteiro.getDiasRestantes()

            + "\n\nEstado: "

            + estadoSolo

            + "\nÁgua disponível: "

            + Fazenda.getAgua()

            + " / "

            + Fazenda.getCapacidadeBalde()

            + "\n\nProdução esperada: "

            + cultivo.getProducao()

            + " alimentos"
    );

    // PLANTA PRONTA PARA COLHER

    if (canteiro.prontoParaColher()) {

        mostrarResultado(
                "Este cultivo já está maduro.",
                true
        );

        return;
    }

    // CONFIGURAR IRRIGAÇÃO

    configurarAcao("Regar");

    // CANTEIRO JÁ REGADO

    if (canteiro.estaRegado()) {

        botaoAcao.setText("Já regado");
        botaoAcao.setDisable(true);

        mostrarResultado(
                "O solo está úmido.",
                true
        );

        return;
    }

    // VERIFICAR ÁGUA DISPONÍVEL

    if (Fazenda.getAgua() <= 0) {

        botaoAcao.setDisable(true);

        mostrarResultado(
                "Balde vazio. Busque água no poço.",
                false
        );
    }
}

// PLANTAR CULTIVO

private void plantarCultivo() {

    Canteiro canteiro = Fazenda.getCanteiro(
            canteiroSelecionado
    );

    if (canteiro == null) {

        return;
    }

    if (!canteiro.estaVazio()) {

        mostrarResultado(
                "Este canteiro já possui uma planta.",
                false
        );

        return;
    }

    Cultivo cultivo = seletorCultivo.getValue();

    if (cultivo == null) {

        mostrarResultado(
                "Selecione um cultivo.",
                false
        );

        return;
    }

    if (canteiro.plantar(cultivo)) {

        atualizarCanteiro();

        mostrarResultado(

                cultivo.getNome()

                + " plantado(a) com sucesso!",

                true
        );

    } else {

        mostrarResultado(
                "Não foi possível plantar. Verifique suas sementes.",
                false
        );
    }
}

// REGAR CANTEIRO

private void regarCanteiro() {

    Canteiro canteiro = Fazenda.getCanteiro(
            canteiroSelecionado
    );

    if (canteiro == null) {

        return;
    }

    // VERIFICAR SE EXISTE UMA PLANTA

    if (canteiro.estaVazio()) {

        mostrarResultado(
                "Não existe nenhuma planta neste canteiro.",
                false
        );

        return;
    }

    // VERIFICAR SE A PLANTA ESTÁ MADURA

    if (canteiro.prontoParaColher()) {

        mostrarResultado(
                "Esta planta já está pronta para colher.",
                false
        );

        return;
    }

    // IMPEDIR IRRIGAÇÃO DUPLICADA

    if (canteiro.estaRegado()) {

        mostrarResultado(
                "Este canteiro já foi regado hoje.",
                false
        );

        return;
    }

    // VERIFICAR SE POSSUI ÁGUA

    if (Fazenda.getAgua() <= 0) {

        mostrarResultado(
                "Seu balde está vazio.",
                false
        );

        return;
    }

    // EXECUTAR IRRIGAÇÃO

    if (canteiro.regar()) {

        atualizarCanteiro();

        mostrarResultado(
                "Canteiro regado com sucesso! (-1 água)",
                true
        );

    } else {

        mostrarResultado(
                "Não foi possível regar o canteiro.",
                false
        );
    }
}

// ABRIR CAIXA DE VENDAS

private void abrirCaixaVendas() {

    quantidadeVenda = Math.min(
            1,
            Comercio.getAlimentosDisponiveis()
    );

    painelVendas.setVisible(true);
    painelVendas.setManaged(true);

    atualizarVendas();
}

// ATUALIZAR INTERFACE COMERCIAL

private void atualizarVendas() {

    int disponiveis =
            Comercio.getAlimentosDisponiveis();

    quantidadeVenda = Math.min(
            quantidadeVenda,
            disponiveis
    );

    if (disponiveis > 0) {

        quantidadeVenda = Math.max(
                1,
                quantidadeVenda
        );

    } else {

        quantidadeVenda = 0;
    }

    tituloInteracao.setText(
            "Caixa de vendas"
    );

    descricaoInteracao.setText(

            "Alimentos disponíveis: "

            + disponiveis

            + "\nValor unitário: "

            + Comercio.getPrecoAlimento()

            + " moedas"

            + "\n\nSaldo atual: "

            + Inventario.quantidade(
                    Inventario.Item.MOEDA
            )

            + " moedas"
    );

    quantidadeVendaLabel.setText(
            String.valueOf(quantidadeVenda)
    );

    valorVendaLabel.setText(

            "Total: "

            + Comercio.calcularVenda(
                    quantidadeVenda
            )

            + " moedas"
    );

    configurarAcao("Vender");

    // CONTROLAR BOTÕES

    botaoDiminuir.setDisable(
            quantidadeVenda <= 1
    );

    botaoAumentar.setDisable(
            quantidadeVenda >= disponiveis
    );

    botaoSelecionarTudo.setDisable(
            disponiveis == 0
            || quantidadeVenda == disponiveis
    );

    botaoAcao.setDisable(
            disponiveis == 0
    );

    if (disponiveis == 0) {

        mostrarResultado(
                "Você não possui alimentos para vender.",
                false
        );
    }
}

// AUMENTAR QUANTIDADE

@FXML
private void aumentarQuantidade() {

    if (quantidadeVenda
            < Comercio.getAlimentosDisponiveis()) {

        quantidadeVenda++;

        mensagemResultado.setVisible(false);
        mensagemResultado.setManaged(false);

        atualizarVendas();
    }
}

// DIMINUIR QUANTIDADE

@FXML
private void diminuirQuantidade() {

    if (quantidadeVenda > 1) {

        quantidadeVenda--;

        mensagemResultado.setVisible(false);
        mensagemResultado.setManaged(false);

        atualizarVendas();
    }
}

// SELECIONAR TODOS OS ALIMENTOS

@FXML
private void selecionarTudo() {

    quantidadeVenda =
            Comercio.getAlimentosDisponiveis();

    mensagemResultado.setVisible(false);
    mensagemResultado.setManaged(false);

    atualizarVendas();
}

// REALIZAR VENDA

private void venderAlimentos() {

    if (quantidadeVenda <= 0) {

        mostrarResultado(
                "Selecione uma quantidade válida.",
                false
        );

        return;
    }

    int quantidadeVendida = quantidadeVenda;

    int valorRecebido = Comercio.venderAlimentos(
            quantidadeVendida
    );

    if (valorRecebido > 0) {

        quantidadeVenda = Math.min(
                1,
                Comercio.getAlimentosDisponiveis()
        );

        atualizarVendas();

        mostrarResultado(

                "Venda realizada com sucesso!"

                + "\nAlimentos vendidos: "

                + quantidadeVendida

                + "\n+"

                + valorRecebido

                + " moedas",

                true
        );

    } else {

        atualizarVendas();

        mostrarResultado(
                "Alimentos insuficientes.",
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

        // CAIXA DE VENDAS

case 'V':

    venderAlimentos();

    break;
        
        // POÇO

        case 'W':

            coletarAgua();

            break;

        // PLANTAÇÃO

       case 'P':

    if (!Fazenda.estaRestaurada(Estrutura.PLANTACAO)) {

        restaurarEstrutura(Estrutura.PLANTACAO);
        break;
    }

    Canteiro canteiro = Fazenda.getCanteiro(
            canteiroSelecionado
    );

    if (canteiro == null) {
        break;
    }

    if (canteiro.estaVazio()) {

        plantarCultivo();

    } else if (canteiro.prontoParaColher()) {

        int quantidade = canteiro.colher();

        atualizarCanteiro();

        mostrarResultado(
                "Colheita realizada! +"
                + quantidade + " alimentos.",
                true
        );

    } else {

        regarCanteiro();
    }

    break;

        // OUTRAS CONSTRUÇÕES

        case 'B':

    if (Fazenda.estaRestaurada(
            Estrutura.CELEIRO)) {

        gerenciarCeleiro();

    } else {

        restaurarEstrutura(
                Estrutura.CELEIRO
        );
    }

    break;

// OFICINA

case 'O':

    if (Fazenda.estaRestaurada(Estrutura.OFICINA)) {

        gerenciarOficina();

    } else {

        restaurarEstrutura(Estrutura.OFICINA);
    }

    break;

// OUTRAS CONSTRUÇÕES

case 'C':
case 'F':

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

// ATUALIZAR INDICADOR DE DIA

private void atualizarDia() {

    diaAtualLabel.setText(
            "Dia " + Tempo.getDiaAtual()
    );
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

// GERENCIAMENTO DA CASA

private void gerenciarCasa() {

    List<String> opcoes = Arrays.asList(

            "Dormir até amanhã",

            "Abrir diário",

            "Acessar baú",

            "Salvar partida"
    );

    ChoiceDialog<String> janela =
            new ChoiceDialog<>(
                    opcoes.get(0),
                    opcoes
            );

    janela.initOwner(
            fazenda.getScene().getWindow()
    );

    janela.setTitle("Casa herdada");

    janela.setHeaderText(

            "Dia " + Tempo.getDiaAtual()

            + "\n\nO que deseja fazer?"
    );

    janela.setContentText("Escolha uma ação:");

    janela.showAndWait().ifPresent(opcao -> {

        switch (opcoes.indexOf(opcao)) {

            case 0:

                confirmarDescanso();

                break;

            case 1:

                abrirDiario();

                break;

            case 2:

                abrirBau();

                break;

            case 3:

                salvarManualmente();

                break;
        }
    });
}

// DIÁRIO DO PROTAGONISTA

private void abrirDiario() {

    Alert janela = new Alert(
            Alert.AlertType.INFORMATION
    );

    janela.initOwner(
            fazenda.getScene().getWindow()
    );

    janela.setTitle("Diário do protagonista");

    janela.setHeaderText(
            "Dia " + Tempo.getDiaAtual()
    );

    janela.setContentText(

            "PROGRESSO DA FAZENDA"

            + "\n\nEstruturas restauradas: "

            + Fazenda.quantidadeRestauradas()

            + " / "

            + Estrutura.values().length

            + "\nColheitas realizadas: "

            + Fazenda.getTotalColheitas()

            + "\nAlimentos produzidos: "

            + Fazenda.getAlimentosProduzidos()

            + "\nAnimais: "

            + Celeiro.total()

            + "\nFaturamento agrícola: "

            + Comercio.getFaturamentoTotal()

            + " moedas"

            + "\n\nÚLTIMOS ACONTECIMENTOS\n\n"

            + Casa.ler()
    );

    janela.getDialogPane().setPrefWidth(500);

    janela.showAndWait();
}

// BAÚ DA CASA

private void abrirBau() {

    List<String> opcoes = Arrays.asList(

            "Guardar alimento",
            "Guardar semente",
            "Guardar material",
            "Guardar artefato",

            "Retirar alimento",
            "Retirar semente",
            "Retirar material",
            "Retirar artefato"
    );

    String resultado = "";

    while (true) {

        ChoiceDialog<String> janela =
                new ChoiceDialog<>(
                        opcoes.get(0),
                        opcoes
                );

        janela.initOwner(
                fazenda.getScene().getWindow()
        );

        janela.setTitle("Baú da casa");

        janela.setHeaderText(

                Casa.estoque()

                + "\n"

                + resultado
        );

        janela.setContentText("Escolha uma ação:");

        String escolha = janela.showAndWait()
                .orElse(null);

        if (escolha == null) {

            break;
        }

        int indice = opcoes.indexOf(escolha);

        boolean guardar = indice < 4;

        resultado = Casa.mover(
                indice % 4,
                guardar
        );
    }
}

// SALVAMENTO MANUAL

private void salvarManualmente() {

    try {

        Salvamento.salvar();

        mostrarResultado(
                "Partida salva com sucesso!",
                true
        );

    } catch (IOException e) {

        e.printStackTrace();

        mostrarResultado(
                "Não foi possível salvar a partida.",
                false
        );
    }
}

// CONFIRMAR DESCANSO

@FXML
private void confirmarDescanso() {

    if (emTransicao || localInteracao != 'C') {

        return;
    }
    
    if (Tempo.getDiaAtual() >= Partida.DIAS) {

    finalizarPartida();

    return;
}

    Alert alerta = new Alert(
            Alert.AlertType.CONFIRMATION
    );

    alerta.initOwner(
            fazenda.getScene().getWindow()
    );

    alerta.setTitle("Descansar");

    alerta.setHeaderText(
            "Deseja dormir até amanhã?"
    );

    alerta.setContentText(

            "Dia atual: " + Tempo.getDiaAtual()

            + "\n\nAs plantas regadas irão crescer."

            + "\nAs plantas sem água não crescerão."

            + "\n\nDeseja encerrar o dia?"
    );

    ButtonType dormir = new ButtonType("Dormir");

    ButtonType cancelar = ButtonType.CANCEL;

    alerta.getButtonTypes().setAll(
            dormir,
            cancelar
    );

    if (alerta.showAndWait().orElse(cancelar) == dormir) {

        iniciarDescanso();
    }
}

// INICIAR DESCANSO

private void iniciarDescanso() {

    if (emTransicao) {

        return;
    }

    emTransicao = true;

    teclas.clear();

    caminhando = false;

    fecharInteracao();

    telaTransicao.setVisible(true);

    telaTransicao.setOpacity(0);

    textoNovoDia.setText("");

    mensagemNovoDia.setText("");

    // ESCURECER A TELA

    FadeTransition escurecer = new FadeTransition(
            Duration.seconds(1.2),
            telaTransicao
    );

    escurecer.setFromValue(0);

    escurecer.setToValue(1);

    escurecer.setOnFinished(evento -> {

        // AVANÇAR O DIA

        Tempo.avancarDia();

        atualizarDia();
        
        // ACONTECIMENTO DA NOITE

String acontecimento = Casa.amanhecer();
        
        // SALVAMENTO AUTOMÁTICO

boolean salvou = true;

try {

    Salvamento.salvar();

    System.out.println("Partida salva com sucesso!");

} catch (IOException e) {

    salvou = false;

    e.printStackTrace();
}

        // MOSTRAR O NOVO DIA

        mensagemNovoDia.setText(

        acontecimento

        + (salvou
                ? "\nPartida salva."
                : "\nErro ao salvar a partida.")
);


        // AGUARDAR ANTES DE RETORNAR

        PauseTransition pausa = new PauseTransition(
                Duration.seconds(2)
        );

        pausa.setOnFinished(e -> {

            finalizarDescanso();
        });

        pausa.play();
    });

    escurecer.play();
}

// FINALIZAR DESCANSO

private void finalizarDescanso() {

    FadeTransition clarear = new FadeTransition(
            Duration.seconds(1.2),
            telaTransicao
    );

    clarear.setFromValue(1);

    clarear.setToValue(0);

    clarear.setOnFinished(evento -> {

        telaTransicao.setVisible(false);

        emTransicao = false;

        teclas.clear();

        ePressionado = false;

        quadroAnterior = 0;

        fazenda.requestFocus();
    });

    clarear.play();
}

// MENSAGENS DE AMANHECER

private String obterMensagemNovoDia() {

    String[] mensagens = {

        "Um novo dia começa em Eldervale.",

        "A névoa cobre os campos pela manhã.",

        "O vento trouxe o cheiro da floresta.",

        "A propriedade parece um pouco mais viva.",

        "Você sonhou com um lugar que não conhece.",

        "Durante a noite, algo caminhou perto da casa.",

        "Os pássaros estão estranhamente silenciosos.",

        "Você acordou antes do amanhecer.",

        "Por um instante, tudo parece normal.",

        "Há pegadas próximas à janela."

    };

    Random random = new Random();

    return mensagens[
            random.nextInt(mensagens.length)
    ];
}

// GERENCIAMENTO DA OFICINA

private void gerenciarOficina() {

    List<String> opcoes = Arrays.asList(

            "Melhorar balde - 3 materiais e 20 moedas",

            "Fabricar regador - 5 materiais e 40 moedas"
    );

    ChoiceDialog<String> janela =
            new ChoiceDialog<>(
                    opcoes.get(0),
                    opcoes
            );

    janela.initOwner(
            fazenda.getScene().getWindow()
    );

    janela.setTitle("Oficina");

    janela.setHeaderText(

            "Recursos disponíveis"

            + "\n\nMateriais: "

            + Inventario.quantidade(
                    Inventario.Item.MATERIAL
            )

            + "\nMoedas: "

            + Inventario.quantidade(
                    Inventario.Item.MOEDA
            )

            + "\n\nCapacidade do balde: "

            + Fazenda.getCapacidadeBalde()

            + "\nRegador aprimorado: "

            + (Fazenda.possuiRegador() ? "Sim" : "Não")
    );

    janela.setContentText("Escolha uma melhoria:");

    janela.showAndWait().ifPresent(opcao -> {

        int indice = opcoes.indexOf(opcao);

        boolean sucesso;

        String mensagem;

        if (indice == 0) {

            if (Fazenda.getCapacidadeBalde() >= 10) {

                mostrarResultado(
                        "Seu balde já está melhorado.",
                        false
                );

                return;
            }

            sucesso = Fazenda.melhorarBalde();

            mensagem = "Balde melhorado para 10 unidades!";

        } else {

            if (Fazenda.possuiRegador()) {

                mostrarResultado(
                        "Você já possui o regador aprimorado.",
                        false
                );

                return;
            }

            sucesso = Fazenda.fabricarRegador();

            mensagem = "Regador fabricado com sucesso!";
        }

        atualizarPainelOficina();

        if (sucesso) {

            mostrarResultado(mensagem, true);

        } else {

            mostrarResultado(
                    "Recursos insuficientes.",
                    false
            );
        }
    });
}

// INTERFACE DA OFICINA

private void atualizarPainelOficina() {

    tituloInteracao.setText("Oficina");

    descricaoInteracao.setText(

            "A bancada está pronta para utilização."

            + "\n\nCapacidade do balde: "

            + Fazenda.getCapacidadeBalde()

            + "\nRegador aprimorado: "

            + (Fazenda.possuiRegador() ? "Sim" : "Não")

            + "\n\nMelhore suas ferramentas para facilitar "
            + "o trabalho na propriedade."

            + (Fazenda.possuiRegador()
                    ? "\n\nPressione R para irrigar os canteiros."
                    : "")
    );

    configurarAcao("Fabricar ferramentas");
}

// GERENCIAMENTO DO CELEIRO

private void gerenciarCeleiro() {

    List<String> opcoes = Arrays.asList(

            "Comprar galinha - 20 moedas",

            "Comprar vaca - 50 moedas",

            "Comprar ovelha - 40 moedas",

            "Alimentar animais",

            "Vender todos os produtos",

            "Ampliar celeiro - 60 moedas"
    );

    ChoiceDialog<String> janela =
            new ChoiceDialog<>(
                    opcoes.get(0),
                    opcoes
            );

    janela.initOwner(
            fazenda.getScene().getWindow()
    );

    janela.setTitle("Gerenciar animais");

    janela.setHeaderText(

            Celeiro.resumo()

            + "\n\nMoedas: "

            + Inventario.quantidade(
                    Inventario.Item.MOEDA
            )

            + "\nAlimentos: "

            + Inventario.quantidade(
                    Inventario.Item.ALIMENTO
            )
    );

    janela.setContentText("Escolha uma ação:");

    janela.showAndWait().ifPresent(opcao -> {

        int indice = opcoes.indexOf(opcao);

        String resultado = Celeiro.acao(indice);

        atualizarPainelCeleiro();

        mensagemResultado.setText(resultado);

        mensagemResultado.setVisible(true);
        mensagemResultado.setManaged(true);

        mensagemResultado.setStyle(
                "-fx-text-fill: #f5d497;"
                + "-fx-font-size: 15px;"
        );
    });
}

// ATUALIZAR INTERFACE DO CELEIRO

private void atualizarPainelCeleiro() {

    tituloInteracao.setText("Celeiro");

    descricaoInteracao.setText(

            Celeiro.resumo()

            + "\n\nCada animal consome "
            + "1 alimento por dia."

            + "\nAlimente os animais antes de dormir."
    );

    configurarAcao("Gerenciar animais");
}

// UTILIZAR REGADOR APRIMORADO

private void irrigarPlantacao() {

    teclas.clear();

    caminhando = false;

    limparAcoes();

    interacaoAberta = true;

    avisoInteracao.setVisible(false);

    tituloInteracao.setText("Irrigação coletiva");

    if (!Fazenda.possuiRegador()) {

        descricaoInteracao.setText(
                "Você precisa fabricar o regador "
                + "aprimorado na oficina."
        );

    } else if (Fazenda.getAgua() <= 0) {

        descricaoInteracao.setText(
                "Seu balde está vazio.\n\n"
                + "Busque água no poço."
        );

    } else {

        int quantidade = Fazenda.regarTodos();

        if (quantidade > 0) {

            descricaoInteracao.setText(

                    "Canteiros irrigados: "

                    + quantidade

                    + "\n\nÁgua restante: "

                    + Fazenda.getAgua()

                    + " / "

                    + Fazenda.getCapacidadeBalde()
            );

        } else {

            descricaoInteracao.setText(
                    "Nenhum canteiro precisa de água."
            );
        }
    }

    painelInteracao.setVisible(true);
}

// FUNDO PERMANENTE DA FAZENDA

private javafx.scene.image.Image fundo;

// PAISAGEM DA FAZENDA

private void paisagem(GraphicsContext g) {

    if (fundo == null) {

        Canvas base = new Canvas(
                larguraMapa,
                alturaMapa
        );

        GraphicsContext p =
                base.getGraphicsContext2D();

        Random r = new Random(42);

        // GRAMA

        p.setFill(Color.web("#466743"));

        p.fillRect(
                0, 0,
                larguraMapa,
                alturaMapa
        );

        // TEXTURA DO GRAMADO

        for (int i = 0; i < 4200; i++) {

            int x = r.nextInt(larguraMapa);
            int y = r.nextInt(alturaMapa);

            p.setFill(

                    i % 2 == 0

                    ? Color.web("#547848")

                    : Color.web("#385a3c")
            );

            p.fillRect(x, y, 3, 2);

            if (i % 5 == 0) {

                p.fillRect(
                        x + 3,
                        y - 3,
                        2, 4
                );
            }
        }

        // DECORAÇÃO DO MAPA

        for (int l = 0; l < terreno.length; l++) {

            for (int c = 0;
                    c < terreno[l].length();
                    c++) {

                int x = c * TILE;
                int y = l * TILE;

                char b = terreno[l].charAt(c);

                // CAMINHOS

                if (b == '=') {

                    desenharCaminho(p, x, y);
                }

                // PINHEIROS

                if (b == '#') {

                    int h = 25 + r.nextInt(10);

                    // SOMBRA

                    p.setFill(Color.web("#284532"));

                    p.fillOval(
                            x + 2,
                            y + 29,
                            36, 11
                    );

                    // TRONCO

                    p.setFill(Color.web("#583c2c"));

                    p.fillRect(
                            x + 17,
                            y + 28,
                            6, 10
                    );

                    // CAMADAS DE FOLHAS

                    for (int k = 0; k < 3; k++) {

                        int a = 17 - 4 * k;

                        int t = y + 32
                                - k * (h / 4);

                        p.setFill(
                                Color.web("#153e32")
                        );

                        p.fillRect(
                                x + 20 - a,
                                t - 7,
                                2 * a,
                                7
                        );

                        p.setFill(

                                k == 2

                                ? Color.web("#518552")

                                : Color.web("#286343")
                        );

                        p.fillRect(
                                x + 23 - a,
                                t - 11,
                                2 * a - 6,
                                7
                        );

                        p.fillRect(
                                x + 26 - a,
                                t - 15,
                                2 * a - 12,
                                5
                        );
                    }
                }

                // FLORES DECORATIVAS

                if (b == '.' && r.nextInt(4) == 0) {

                    for (int j = 0; j < 4; j++) {

                        int u = x + 6 + r.nextInt(28);

                        int v = y + 5 + r.nextInt(26);

                        p.setFill(

                                j == 0

                                ? Color.PINK

                                : Color.CORNSILK
                        );

                        p.fillRect(u - 3, v - 1, 6, 2);

                        p.fillRect(u - 1, v - 3, 2, 6);

                        p.setFill(Color.ORANGE);

                        p.fillRect(u - 1, v - 1, 2, 2);
                    }
                }
            }
        }

        fundo = base.snapshot(null, null);
    }

    g.setImageSmoothing(false);

    g.drawImage(fundo, 0, 0);
}

// FOLHAS TRANSPORTADAS PELO VENTO

private void folhas(GraphicsContext g, long agora) {

    double t = agora / 1e9;

    g.setFill(Color.web("#f4ca68", 0.72));

    for (int i = 0; i < 16; i++) {

        double x = (

                t * 17

                + i * 137

                + 8 * Math.sin(t + i)

        ) % larguraMapa;

        double y = (

                t * 11

                + i * 83

        ) % alturaMapa;

        g.fillRect(
                (int) x,
                (int) y,
                4, 2
        );
    }
}

// BARRAS DE INFORMAÇÕES

private void barras(
        GraphicsContext g,
        double w,
        double h) {

    g.save();

    g.setTextAlign(
            javafx.scene.text.TextAlignment.CENTER
    );

    g.setFont(
            javafx.scene.text.Font.font("System", 14)
    );

    // RECURSOS

    g.setFill(Color.web("#ffdb94"));

    g.fillText(

            "Moedas  "

            + Inventario.quantidade(
                    Inventario.Item.MOEDA
            )

            + "     •     Materiais  "

            + Inventario.quantidade(
                    Inventario.Item.MATERIAL
            )

            + "     •     Alimentos  "

            + Inventario.quantidade(
                    Inventario.Item.ALIMENTO
            )

            + "     •     Sementes  "

            + Inventario.quantidade(
                    Inventario.Item.SEMENTE
            )

            + "     •     Água  "

            + Fazenda.getAgua()

            + "/"

            + Fazenda.getCapacidadeBalde(),

            w / 2,
            109,
            w - 370
    );

    // COMANDOS

    g.setFill(Color.web("#ded5ec"));

    g.fillText(

            "WASD ou setas · Andar      "

            + "E · Interagir      "

            + "I · Inventário      "

            + "R · Regar      "

            + "Esc · Fechar",

            w / 2,
            h - 10,
            w - 20
    );

    g.restore();
}

// RETORNAR À VILA

@FXML
private void voltarVila() throws IOException {

    App.setRoot("vila");
}

// FINALIZAR PARTIDA

private void finalizarPartida() {

    teclas.clear();

    caminhando = false;

    TextInputDialog janela =
        new TextInputDialog(Partida.jogador);

if (!Partida.jogador.isEmpty()) {

    janela.getEditor().setEditable(false);
}

    janela.initOwner(
            fazenda.getScene().getWindow()
    );

    janela.setTitle("Fim da partida");

    janela.setHeaderText(
            "Uma semana na fazenda chegou ao fim!"
    );

    janela.setContentText(
            Partida.resumo()
           + "\n\nJogador:"
    );

    String nome = janela.showAndWait()
            .orElse("")
            .trim();

    if (nome.isEmpty()) {

        return;
    }

    if (nome.length() > 40) {

        new Alert(
                Alert.AlertType.WARNING,
                "Utilize um nome com até 40 caracteres."
        ).showAndWait();

        return;
    }

    try {

        Salvamento.salvar();

        boolean registrado = PartidaDAO.finalizar(
                nome,
                Partida.codigo,
                Partida.pontos()
        );

        Alert resultado = new Alert(
                Alert.AlertType.INFORMATION
        );

        resultado.setTitle("Resultado");

        resultado.setHeaderText(
                "Partida finalizada!"
        );

        if (registrado) {

            resultado.setContentText(
                    "Jogador: " + nome
                    + "\n\n"
                    + Partida.resumo()
                    + "\n\nResultado salvo com sucesso!"
            );

        } else {

            resultado.setContentText(
                    "Esta partida já foi registrada."
            );
        }

        Salvamento.arquivarFinalizada();

resultado.showAndWait();

App.setRoot("primary");

    } catch (Exception e) {

        e.printStackTrace();

        Alert erro = new Alert(
                Alert.AlertType.ERROR
        );

        erro.setTitle("Erro");

        erro.setHeaderText(
                "Não foi possível finalizar a partida."
        );

        erro.setContentText(e.getMessage());

        erro.showAndWait();
    }
}

}
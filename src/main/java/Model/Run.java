package Model;

import java.time.LocalDateTime;

/** Resultado de uma execução/ciclo de jogo. */
public class Run {
    private long id;
    private long jogadorId;
    private int diasSobrevividos;
    private int pontuacao;
    private int moedasObtidas;
    private int pontosUpgradeObtidos;
    private String resultado;
    private LocalDateTime iniciadaEm;
    private LocalDateTime finalizadaEm;

    public Run(long jogadorId, int diasSobrevividos, int pontuacao,
               int moedasObtidas, int pontosUpgradeObtidos, String resultado) {
        if (jogadorId <= 0 || diasSobrevividos < 0 || pontuacao < 0
                || moedasObtidas < 0 || pontosUpgradeObtidos < 0) {
            throw new IllegalArgumentException("Dados da run inválidos.");
        }
        this.jogadorId = jogadorId;
        this.diasSobrevividos = diasSobrevividos;
        this.pontuacao = pontuacao;
        this.moedasObtidas = moedasObtidas;
        this.pontosUpgradeObtidos = pontosUpgradeObtidos;
        this.resultado = resultado == null ? "CONCLUIDA" : resultado;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getJogadorId() { return jogadorId; }
    public int getDiasSobrevividos() { return diasSobrevividos; }
    public int getPontuacao() { return pontuacao; }
    public int getMoedasObtidas() { return moedasObtidas; }
    public int getPontosUpgradeObtidos() { return pontosUpgradeObtidos; }
    public String getResultado() { return resultado; }
    public LocalDateTime getIniciadaEm() { return iniciadaEm; }
    public void setIniciadaEm(LocalDateTime iniciadaEm) { this.iniciadaEm = iniciadaEm; }
    public LocalDateTime getFinalizadaEm() { return finalizadaEm; }
    public void setFinalizadaEm(LocalDateTime finalizadaEm) { this.finalizadaEm = finalizadaEm; }
}

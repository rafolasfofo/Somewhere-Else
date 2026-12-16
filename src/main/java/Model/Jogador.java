package Model;

/** Entidade persistida que representa a pessoa jogando Somewhere Else. */
public class Jogador {
    private long id;
    private String nome;
    private int pontosUpgrade;
    private int nivel;
    private int melhorPontuacao;

    public Jogador(String nome) { this(0, nome, 0, 1, 0); }

    public Jogador(long id, String nome, int pontosUpgrade, int nivel, int melhorPontuacao) {
        if (nome == null || nome.isBlank()) throw new IllegalArgumentException("O nome do jogador é obrigatório.");
        if (pontosUpgrade < 0 || nivel < 1 || melhorPontuacao < 0) throw new IllegalArgumentException("Os atributos do jogador não podem ser negativos.");
        this.id = id;
        this.nome = nome.trim();
        this.pontosUpgrade = pontosUpgrade;
        this.nivel = nivel;
        this.melhorPontuacao = melhorPontuacao;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) throw new IllegalArgumentException("O nome do jogador é obrigatório.");
        this.nome = nome.trim();
    }
    public int getPontosUpgrade() { return pontosUpgrade; }
    public void setPontosUpgrade(int pontosUpgrade) {
        if (pontosUpgrade < 0) throw new IllegalArgumentException("Pontos de upgrade inválidos.");
        this.pontosUpgrade = pontosUpgrade;
    }
    public int getNivel() { return nivel; }
    public void setNivel(int nivel) {
        if (nivel < 1) throw new IllegalArgumentException("O nível mínimo é 1.");
        this.nivel = nivel;
    }
    public int getMelhorPontuacao() { return melhorPontuacao; }
    public void setMelhorPontuacao(int melhorPontuacao) {
        if (melhorPontuacao < 0) throw new IllegalArgumentException("Pontuação inválida.");
        this.melhorPontuacao = melhorPontuacao;
    }
}

package Model;

public enum Cultivo {

    CENOURA("Cenoura", 2, 2, "#ef8837"),

    MILHO("Milho", 3, 3, "#e6c84c"),

    BATATA("Batata", 4, 5, "#bc925e"),

    ABOBORA("Abóbora", 5, 7, "#e56c28");

    private final String nome;

    private final int diasCrescimento;

    private final int producao;

    private final String cor;

    Cultivo(
            String nome,
            int diasCrescimento,
            int producao,
            String cor) {

        this.nome = nome;

        this.diasCrescimento = diasCrescimento;

        this.producao = producao;

        this.cor = cor;
    }

    public String getNome() {

        return nome;
    }

    public int getDiasCrescimento() {

        return diasCrescimento;
    }

    public int getProducao() {

        return producao;
    }

    public String getCor() {

        return cor;
    }

    @Override
    public String toString() {

        return nome;
    }
}

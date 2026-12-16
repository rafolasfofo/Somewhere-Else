package Model;

public class Jogador {

    public final long id;

    public final String nome;

    public final int pontos;

    public Jogador(
            long id,
            String nome,
            int pontos) {

        this.id = id;

        this.nome = nome;

        this.pontos = pontos;
    }

    public long getId() {

        return id;
    }

    public String getNome() {

        return nome;
    }

    public int getPontos() {

        return pontos;
    }
}

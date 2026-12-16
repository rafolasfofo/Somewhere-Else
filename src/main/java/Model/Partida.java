package Model;

import java.util.UUID;

public class Partida {

    public static final int DIAS = 15;
    public static String jogador = "";

    public static UUID codigo = UUID.randomUUID();

    public static int pontos() {

        return Fazenda.getTotalColheitas() * 20
                + Fazenda.quantidadeRestauradas() * 50
                + Celeiro.total() * 30
                + Comercio.getAlimentosVendidos() * 5;
    }

   public static void novoJogo() {

    codigo = UUID.randomUUID();

    jogador = "";
}

    public static String resumo() {

        return "Dias: " + Tempo.getDiaAtual()
                + " / " + DIAS

                + "\n\nColheitas: "
                + Fazenda.getTotalColheitas()

                + "\nEstruturas restauradas: "
                + Fazenda.quantidadeRestauradas()

                + "\nAnimais: "
                + Celeiro.total()

                + "\nAlimentos vendidos: "
                + Comercio.getAlimentosVendidos()

                + "\n\nPontuação total: "
                + pontos();
    }
}

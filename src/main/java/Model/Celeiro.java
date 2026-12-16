package Model;

import java.util.ArrayList;
import java.util.List;

public final class Celeiro {

    private static final int[] preco = {20, 50, 40};

    private static final List<Integer> tipos =
            new ArrayList<>();

    private static int limite;
    private static int alimentados;
    private static int felicidade;

    private static int ovos;
    private static int leite;
    private static int la;

    static {
        novoJogo();
    }

    private Celeiro() {
    }

    public static void novoJogo() {

        tipos.clear();

        limite = 3;
        felicidade = 50;

        alimentados = 0;
        ovos = 0;
        leite = 0;
        la = 0;
    }

    public static int total() {
        return tipos.size();
    }

    public static int tipo(int i) {
        return tipos.get(i);
    }

    public static String resumo() {

        return "Animais: " + total() + " / " + limite

                + "\nFelicidade: " + felicidade + "%"

                + "\nAlimentados hoje: "
                + alimentados + " / " + total()

                + "\n\nOvos: " + ovos

                + "\nLeite: " + leite

                + "\nLã: " + la;
    }

    public static String acao(int op) {

        // COMPRA DE ANIMAIS

        if (op >= 0 && op < 3) {

            if (total() >= limite) {
                return "Celeiro cheio.";
            }

            if (!Inventario.remover(
                    Inventario.Item.MOEDA,
                    preco[op])) {

                return "Moedas insuficientes.";
            }

            tipos.add(op);

            return "Animal comprado com sucesso!";
        }

        // ALIMENTAR ANIMAIS

        if (op == 3) {

            int faltam = total() - alimentados;

            if (faltam == 0) {

                return "Nenhum animal precisa de alimento.";
            }

            if (!Inventario.remover(
                    Inventario.Item.ALIMENTO,
                    faltam)) {

                return "Você precisa de "
                        + faltam + " alimento(s).";
            }

            alimentados = total();

            return "Animais alimentados!";
        }

        // VENDER PRODUÇÃO

        if (op == 4) {

            int valor = ovos * 8
                    + leite * 15
                    + la * 12;

            if (valor == 0) {

                return "Sem produtos para vender.";
            }

            Inventario.adicionar(
                    Inventario.Item.MOEDA,
                    valor
            );

            ovos = 0;
            leite = 0;
            la = 0;

            return "Venda concluída! +"
                    + valor + " moedas.";
        }

        // AMPLIAR CELEIRO

        if (op != 5 || limite == 6) {

            return "Ampliação indisponível.";
        }

        if (!Inventario.remover(
                Inventario.Item.MOEDA, 60)) {

            return "Moedas insuficientes.";
        }

        limite = 6;

        return "Celeiro ampliado para 6 animais!";
    }

    // PRODUÇÃO DIÁRIA

    public static void amanhecer() {

        if (total() == 0) {
            return;
        }

        felicidade = Math.max(
                0,
                Math.min(
                        100,
                        felicidade
                        + (alimentados == total() ? 10 : -10)
                )
        );

        int unidades = felicidade >= 80 ? 2 : 1;

        for (int i = 0; i < alimentados; i++) {

            switch (tipo(i)) {

                case 0:
                    ovos += unidades;
                    break;

                case 1:
                    leite += unidades;
                    break;

                case 2:
                    la += unidades;
                    break;
            }
        }

        alimentados = 0;
    }
}

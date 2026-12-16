package Model;

import java.util.List;
import java.util.Random;

public final class Casa {

    public static final List<Inventario.Item> itens = List.of(

        Inventario.Item.ALIMENTO,
        Inventario.Item.SEMENTE,
        Inventario.Item.MATERIAL,
        Inventario.Item.ARTEFATO
    );

    static int[] bau = new int[4];

    static String diario = "";

    private Casa() {
    }

    // REINICIAR CASA

    public static void novoJogo() {

        bau = new int[4];

        diario = "";
    }

    // GUARDAR OU RETIRAR ITENS

    public static String mover(int i, boolean guardar) {

        Inventario.Item item = itens.get(i);

        if (guardar) {

            if (!Inventario.remover(item, 1)) {

                return "Sem esse item na mochila.";
            }

            bau[i]++;

            return "Item guardado.";
        }

        if (bau[i] == 0) {

            return "Esse item acabou no baú.";
        }

        bau[i]--;

        Inventario.adicionar(item, 1);

        return "Item retirado.";
    }

    // EVENTOS MISTERIOSOS

    public static String amanhecer() {

        String texto;

        switch (new Random().nextInt(3)) {

            case 0:

                bau[1]++;

                texto = "Pegadas levam ao baú. "
                        + "Há uma semente nova lá dentro.";

                break;

            case 1:

                bau[2]++;

                texto = "A oficina bateu três vezes. "
                        + "Surgiu um material no baú.";

                break;

            default:

                texto = "A sombra do poço apontou para "
                        + "o norte até o sol nascer.";
        }

        String linha = "Dia "
                + Tempo.getDiaAtual()
                + " — "
                + texto;

        diario = String.join(
                "\n",
                (linha + "\n" + diario)
                        .lines()
                        .limit(5)
                        .toArray(String[]::new)
        );

        return texto;
    }

    // CONSULTAR DIÁRIO

    public static String ler() {

        return diario.isEmpty()
                ? "Nenhum registro ainda."
                : diario;
    }

    // CONSULTAR BAÚ

    public static String estoque() {

        String texto = "Mochila / Baú\n";

        for (int i = 0; i < itens.size(); i++) {

            Inventario.Item item = itens.get(i);

            texto += item
                    + "  "
                    + Inventario.quantidade(item)
                    + " / "
                    + bau[i]
                    + "\n";
        }

        return texto;
    }
}

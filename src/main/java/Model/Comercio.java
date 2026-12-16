package Model;

public final class Comercio {

    private static final int PRECO_ALIMENTO = 5;

    private static int alimentosVendidos = 0;

    private static int faturamentoTotal = 0;

    private Comercio() {
    }

    // CONSULTAR PREÇO UNITÁRIO

    public static int getPrecoAlimento() {

        return PRECO_ALIMENTO;
    }

    // CONSULTAR ALIMENTOS DISPONÍVEIS

    public static int getAlimentosDisponiveis() {

        return Inventario.quantidade(
                Inventario.Item.ALIMENTO
        );
    }

    // CALCULAR VALOR DA VENDA

    public static int calcularVenda(int quantidade) {

        if (quantidade <= 0) {

            return 0;
        }

        return quantidade * PRECO_ALIMENTO;
    }

    // REALIZAR VENDA

    public static int venderAlimentos(int quantidade) {

        if (quantidade <= 0
                || quantidade > getAlimentosDisponiveis()) {

            return 0;
        }

        int valor = calcularVenda(quantidade);

        boolean removeu = Inventario.remover(
                Inventario.Item.ALIMENTO,
                quantidade
        );

        if (!removeu) {

            return 0;
        }

        Inventario.adicionar(
                Inventario.Item.MOEDA,
                valor
        );

        alimentosVendidos += quantidade;

        faturamentoTotal += valor;

        return valor;
    }

    // CONSULTAR ALIMENTOS VENDIDOS

    public static int getAlimentosVendidos() {

        return alimentosVendidos;
    }

    // CONSULTAR FATURAMENTO

    public static int getFaturamentoTotal() {

        return faturamentoTotal;
    }

    // REINICIAR COMÉRCIO

    public static void novoJogo() {

        alimentosVendidos = 0;

        faturamentoTotal = 0;
    }
}

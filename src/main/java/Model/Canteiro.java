package Model;

public class Canteiro {

    Cultivo cultivo;

    int diasCrescidos;

    boolean regado;

    // INICIALIZAÇÃO

    public Canteiro() {

        limpar();
    }

    // CONSULTAR CULTIVO

    public Cultivo getCultivo() {

        return cultivo;
    }

    // VERIFICAR SE ESTÁ VAZIO

    public boolean estaVazio() {

        return cultivo == null;
    }

    // CONSULTAR IRRIGAÇÃO

    public boolean estaRegado() {

        return regado;
    }

    // CONSULTAR CRESCIMENTO

    public int getDiasCrescidos() {

        return diasCrescidos;
    }

    // CONSULTAR DIAS RESTANTES

    public int getDiasRestantes() {

        if (estaVazio()) {

            return 0;
        }

        return Math.max(
                0,
                cultivo.getDiasCrescimento()
                - diasCrescidos
        );
    }

    // VERIFICAR SE PODE COLHER

    public boolean prontoParaColher() {

        return !estaVazio()
                && diasCrescidos
                >= cultivo.getDiasCrescimento();
    }

    // PLANTAR

    public boolean plantar(Cultivo novoCultivo) {

        if (!estaVazio() || novoCultivo == null) {

            return false;
        }

        if (!Fazenda.estaRestaurada(
                Fazenda.Estrutura.PLANTACAO)) {

            return false;
        }

        boolean possuiSemente = Inventario.remover(
                Inventario.Item.SEMENTE,
                1
        );

        if (!possuiSemente) {

            return false;
        }

        cultivo = novoCultivo;

        diasCrescidos = 0;

        regado = false;

        return true;
    }

    // REGAR

    public boolean regar() {

        if (estaVazio()
                || regado
                || prontoParaColher()) {

            return false;
        }

        if (!Fazenda.usarAgua()) {

            return false;
        }

        regado = true;

        return true;
    }

    // AVANÇAR UM DIA

    public void avancarDia() {

        if (estaVazio()) {

            return;
        }

        if (regado && !prontoParaColher()) {

            diasCrescidos++;
        }

        regado = false;
    }

    // COLHER

    public int colher() {

    if (!prontoParaColher()) {
        return 0;
    }

    int quantidade = cultivo.getProducao();

    Inventario.adicionar(
            Inventario.Item.ALIMENTO,
            quantidade
    );

    int sementes = (
            cultivo == Cultivo.BATATA
            || cultivo == Cultivo.ABOBORA
    ) ? 2 : 1;

    Inventario.adicionar(
            Inventario.Item.SEMENTE,
            sementes
    );

    Fazenda.registrarColheita(quantidade);

    limpar();

    return quantidade;
}

    // ESTÁGIO VISUAL DA PLANTA

    public int getEstagio() {

        if (estaVazio()) {

            return 0;
        }

        if (prontoParaColher()) {

            return 4;
        }

        if (diasCrescidos == 0) {

            return 1;
        }

        double progresso =
                (double) diasCrescidos
                / cultivo.getDiasCrescimento();

        if (progresso < 0.6) {

            return 2;
        }

        return 3;
    }

    // LIMPAR CANTEIRO

    private void limpar() {

        cultivo = null;

        diasCrescidos = 0;

        regado = false;
    }
}

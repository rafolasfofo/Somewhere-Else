package Model;

public final class Tempo {

    static int diaAtual = 1;

    private Tempo() {
    }

    // CONSULTAR DIA ATUAL

    public static int getDiaAtual() {

        return diaAtual;
    }

    // AVANÇAR PARA O PRÓXIMO DIA

    public static void avancarDia() {

        diaAtual++;

        // CRESCIMENTO DOS CULTIVOS

        Fazenda.avancarCultivos();
        
        Celeiro.amanhecer();

        // FUTURAMENTE:
        // Recuperação de energia
        // Recuperação de sanidade
        // Produção dos animais
        // Eventos aleatórios
        // Alterações climáticas
    }

    // INICIAR NOVA PARTIDA

    public static void novoJogo() {

        diaAtual = 1;
    }
}

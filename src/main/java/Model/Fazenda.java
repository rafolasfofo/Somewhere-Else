package com.mycompany.jogotlp2.Model;

import java.util.EnumSet;

public final class Fazenda {

    private Fazenda() {
    }

    // MAPA ORIGINAL DA FAZENDA

    private static final String[] MAPA_INICIAL = {

        "####################",
        "#..##..M.G..M...##.#",
        "#..CCC..M.T..OOO...#",
        "#G.CCC.M...M.OOO.R.#",
        "#...============...#",
        "#M.PPP..G.=..W..M..#",
        "#..PPP.M..====..#..#",
        "#G....R...=..BBB.M.#",
        "#..FF.FF..=..BBB...#",
        "#M.F...F..=====..G.#",
        "#..FFFFF..=..M..##.#",
        "##########=#########"

    };

    private static String[] terreno = MAPA_INICIAL.clone();

    // SISTEMA DE ÁGUA

private static int capacidadeBalde = 5;
   
// ESTRUTURAS DA FAZENDA

public enum Estrutura {

    PLANTACAO("Plantação", 2, 0),
    CERCADO("Cercado", 3, 0),
    OFICINA("Oficina", 4, 30),
    CELEIRO("Celeiro", 5, 50),
    CASA("Casa", 8, 100);

    private final String nome;
    private final int materiais;
    private final int moedas;

    Estrutura(String nome, int materiais, int moedas) {

        this.nome = nome;
        this.materiais = materiais;
        this.moedas = moedas;
    }

    public String getNome() {
        return nome;
    }

    public int getMateriais() {
        return materiais;
    }

    public int getMoedas() {
        return moedas;
    }
}

// ESTRUTURAS RESTAURADAS

private static final EnumSet<Estrutura> restauradas =
        EnumSet.noneOf(Estrutura.class);

    // CONSULTAR MAPA

    public static String[] getTerreno() {

        return terreno;
    }

    // IDENTIFICAR OBSTÁCULOS

    public static boolean ehObstaculo(char bloco) {

        return bloco == 'M'
                || bloco == 'G'
                || bloco == 'R'
                || bloco == 'T';
    }

    // REMOVER OBSTÁCULOS

    public static int removerObstaculo(int linha, int coluna) {

        if (linha < 0 || linha >= terreno.length
                || coluna < 0
                || coluna >= terreno[linha].length()) {

            return -1;
        }

        char bloco = terreno[linha].charAt(coluna);

        if (!ehObstaculo(bloco)) {
            return -1;
        }

        int materiais = 0;

        switch (bloco) {

            case 'M':
                materiais = 0;
                break;

            case 'G':
                materiais = 1;
                break;

            case 'R':
                materiais = 2;
                break;

            case 'T':
                materiais = 3;
                break;
        }

        StringBuilder novaLinha =
                new StringBuilder(terreno[linha]);

        novaLinha.setCharAt(coluna, '.');

        terreno[linha] = novaLinha.toString();

        if (materiais > 0) {

            Inventario.adicionar(
                    Inventario.Item.MATERIAL,
                    materiais
            );
        }

        return materiais;
    }

    // CONSULTAR CAPACIDADE DO BALDE

public static int getCapacidadeBalde() {

    return capacidadeBalde;
}

// CONSULTAR QUANTIDADE DE ÁGUA

public static int getAgua() {

    return Inventario.quantidade(
            Inventario.Item.AGUA
    );
}

// VERIFICAR SE O BALDE ESTÁ CHEIO

public static boolean baldeCheio() {

    return getAgua() >= capacidadeBalde;
}

// COLETAR ÁGUA

public static boolean coletarAgua() {

    if (baldeCheio()) {
        return false;
    }

    Inventario.adicionar(
            Inventario.Item.AGUA,
            1
    );

    return true;
}

// UTILIZAR ÁGUA

public static boolean usarAgua() {

    return Inventario.remover(
            Inventario.Item.AGUA,
            1
    );
}

// VERIFICAR SE A ESTRUTURA FOI RESTAURADA

public static boolean estaRestaurada(Estrutura estrutura) {

    return restauradas.contains(estrutura);
}

// VERIFICAR RECURSOS PARA RESTAURAÇÃO

public static boolean podeRestaurar(Estrutura estrutura) {

    if (estrutura == null || estaRestaurada(estrutura)) {
        return false;
    }

    int materiais = Inventario.quantidade(
            Inventario.Item.MATERIAL
    );

    int moedas = Inventario.quantidade(
            Inventario.Item.MOEDA
    );

    return materiais >= estrutura.getMateriais()
            && moedas >= estrutura.getMoedas();
}

// RESTAURAR ESTRUTURA

public static boolean restaurar(Estrutura estrutura) {

    if (!podeRestaurar(estrutura)) {
        return false;
    }

    if (estrutura.getMateriais() > 0) {

        Inventario.remover(
                Inventario.Item.MATERIAL,
                estrutura.getMateriais()
        );
    }

    if (estrutura.getMoedas() > 0) {

        Inventario.remover(
                Inventario.Item.MOEDA,
                estrutura.getMoedas()
        );
    }

    restauradas.add(estrutura);

    return true;
}

// QUANTIDADE DE ESTRUTURAS RESTAURADAS

public static int quantidadeRestauradas() {

    return restauradas.size();
}

    
    // REINICIAR A FAZENDA

   public static void novoJogo() {

    terreno = MAPA_INICIAL.clone();

    capacidadeBalde = 5;

    restauradas.clear();
}
}

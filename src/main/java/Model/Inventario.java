package com.mycompany.jogotlp2.Model;

import java.util.EnumMap;

public final class Inventario {

    // TIPOS DE ITENS

    public enum Item {

        MOEDA,
        MATERIAL,
        ARTEFATO,
        ALIMENTO,
        SEMENTE,
        AGUA
    }

    // INVENTÁRIO COMPARTILHADO

    private static final EnumMap<Item, Integer> itens =
            new EnumMap<>(Item.class);

    private Inventario() {
    }

    // CONSULTAR QUANTIDADE

    public static int quantidade(Item item) {

        return itens.getOrDefault(item, 0);
    }

    // ADICIONAR ITENS

    public static void adicionar(Item item, int quantidade) {

        if (quantidade <= 0) {
            return;
        }

        itens.merge(item, quantidade, Integer::sum);
    }

    // VERIFICAR SE POSSUI ITENS

    public static boolean possui(Item item, int quantidade) {

        return quantidade > 0
                && quantidade(item) >= quantidade;
    }

    // REMOVER ITENS

    public static boolean remover(Item item, int quantidade) {

        if (!possui(item, quantidade)) {
            return false;
        }

        int restante = quantidade(item) - quantidade;

        itens.put(item, restante);

        return true;
    }

    // RECOMPENSAS DAS EXPEDIÇÕES

    public static void recompensar(int moedas, Item item) {

        adicionar(Item.MOEDA, moedas);
        adicionar(item, 1);
    }

    // RESUMO PARA AS EXPEDIÇÕES

    public static String resumo() {

        return "Moedas: " + quantidade(Item.MOEDA)
                + "  ·  Materiais: " + quantidade(Item.MATERIAL)
                + "  ·  Artefatos: " + quantidade(Item.ARTEFATO)
                + "  ·  Alimentos: " + quantidade(Item.ALIMENTO);
    }

    // INVENTÁRIO COMPLETO

    public static String descricao() {

        return "Moedas: " + quantidade(Item.MOEDA)
                + "\n\nMateriais: " + quantidade(Item.MATERIAL)
                + "\n\nArtefatos: " + quantidade(Item.ARTEFATO)
                + "\n\nAlimentos: " + quantidade(Item.ALIMENTO)
                + "\n\nSementes: " + quantidade(Item.SEMENTE)
                + "\n\nÁgua: " + quantidade(Item.AGUA);
    }

    // LIMPAR INVENTÁRIO

    public static void limpar() {

        itens.clear();
    }

    // RECURSOS INICIAIS

    public static void novoJogo() {

        limpar();

        adicionar(Item.SEMENTE, 5);
        adicionar(Item.ALIMENTO, 3);
    }
}

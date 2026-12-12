package com.mycompany.jogo.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Lista ÚNICA de receitas do jogo (antes estava copiada no GameplayController
 * e no ReceitasController). Para criar ou mudar uma bebida, mexa só aqui.
 *
 * Formato: nome da bebida -> (ingrediente -> quantidade).
 * Os nomes dos ingredientes precisam ser iguais aos do GameState.stock.
 */
public final class Receitas {

    private static final Map<String, Map<String, Integer>> TODAS = new LinkedHashMap<>();

    static {
        add("Expresso",        "Café", 1);
        add("Café com Leite",  "Café", 1, "Leite", 1);
        add("Café Doce",       "Café", 1, "Açúcar", 1);
        add("Cappuccino",      "Café", 1, "Leite", 1, "Chantilly", 1);
        add("Mocha",           "Café", 1, "Leite", 1, "Chocolate", 1);
        add("Café Canela",     "Café", 1, "Canela", 1);
        add("Latte Especial",  "Café", 1, "Leite", 2, "Açúcar", 1);
    }

    private Receitas() { }

    private static void add(String nome, Object... pares) {
        Map<String, Integer> ingredientes = new LinkedHashMap<>();
        for (int i = 0; i < pares.length; i += 2) {
            ingredientes.put((String) pares[i], (Integer) pares[i + 1]);
        }
        TODAS.put(nome, Collections.unmodifiableMap(ingredientes));
    }

    /** Todas as receitas, na ordem em que foram cadastradas (somente leitura). */
    public static Map<String, Map<String, Integer>> todas() {
        return Collections.unmodifiableMap(TODAS);
    }

    /** Texto pronto para mostrar na tela, ex.: "Café x1  •  Leite x1". */
    public static String descricao(String nome) {
        Map<String, Integer> ing = TODAS.get(nome);
        if (ing == null) return "";
        StringBuilder sb = new StringBuilder();
        ing.forEach((k, v) -> {
            if (sb.length() > 0) sb.append("  •  ");
            sb.append(k).append(" x").append(v);
        });
        return sb.toString();
    }
}

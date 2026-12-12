package com.mycompany.jogo.model;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * "Memória" do jogo: guarda dinheiro, dia, estoque, preços da loja e a seleção
 * atual do pedido. Tudo é static, então qualquer tela acessa o mesmo estado.
 * (Ainda não salva em banco: ao fechar o jogo, volta ao início.)
 * LinkedHashMap mantém os ingredientes sempre na mesma ordem na tela.
 */
public class GameState {
    public static int money = 150;
    public static int day = 1;
    public static int customersServed = 0;
    public static int failedOrders = 0;

    public static final Map<String, Integer> stock = new LinkedHashMap<>();
    public static final Map<String, Integer> prices = new LinkedHashMap<>();

    // Current order selection in gameplay
    public static final Map<String, Integer> currentSelection = new LinkedHashMap<>();

    static {
        // Initial stock
        stock.put("Café", 10);
        stock.put("Leite", 6);
        stock.put("Açúcar", 8);
        stock.put("Chocolate", 4);
        stock.put("Chantilly", 3);
        stock.put("Canela", 5);

        // Prices in store
        prices.put("Café", 5);
        prices.put("Leite", 4);
        prices.put("Açúcar", 3);
        prices.put("Chocolate", 8);
        prices.put("Chantilly", 7);
        prices.put("Canela", 4);
    }

    public static void resetSelection() {
        currentSelection.clear();
    }

    public static boolean hasStock(String ingredient, int qty) {
        return stock.getOrDefault(ingredient, 0) >= qty;
    }

    public static void consume(String ingredient, int qty) {
        stock.put(ingredient, stock.getOrDefault(ingredient, 0) - qty);
    }

    public static void addStock(String ingredient, int qty) {
        stock.put(ingredient, stock.getOrDefault(ingredient, 0) + qty);
    }
}

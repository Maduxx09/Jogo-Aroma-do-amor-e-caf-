package com.mycompany.jogo.model;

import com.mycompany.jogo.App;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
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

    private static final Map<String, String> IMAGENS = Map.ofEntries(
            Map.entry("Matcha", "matcha.png"),
            Map.entry("Chocolate Quente", "chocolate.png"),
            Map.entry("Expresso", "expresso.png"),
            Map.entry("Latte", "latte.png"),
            Map.entry("Latte de Morango", "morango.png"),
            Map.entry("Cappuccino", "cappuccino.png"),
            Map.entry("Mocha", "mocca.png"),
            Map.entry("Café Extra Açúcar", "cafe_extra.png"),
            Map.entry("Cookie", "cookie.png"),
            Map.entry("Dois Cookies", "cookie2.png"));

    static {
        add("Matcha",            "Matcha", 1, "Leite", 1);
        add("Chocolate Quente",  "Chocolate", 1, "Leite", 1);
        add("Expresso",          "Café", 1);
        add("Latte",             "Café", 1, "Leite", 2);
        add("Latte de Morango",  "Leite", 2, "Morango", 1);
        add("Cappuccino",        "Café", 1, "Leite", 1, "Chantilly", 1);
        add("Mocha",             "Café", 1, "Leite", 1, "Chocolate", 1);
        add("Café Extra Açúcar", "Café", 1, "Açúcar", 2);
        add("Cookie",            "Cookie", 1);
        add("Dois Cookies",      "Cookie", 2);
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

    /** Imagem da bebida, ou null se ela ainda não tiver uma. */
    public static ImageView imagem(String nome, double tamanho) {
        String arquivo = IMAGENS.get(nome);
        if (arquivo == null) return null;
        ImageView img = new ImageView(
                new Image(App.class.getResource("bebidas/" + arquivo).toExternalForm()));
        img.setFitWidth(tamanho);
        img.setPreserveRatio(true);
        img.setSmooth(false); // mantém o pixel art nítido
        return img;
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

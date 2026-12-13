package com.mycompany.jogo.util;

import com.mycompany.jogo.model.GameState;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Tudo que o jogo lê e grava no PostgreSQL. */
public class Banco {

    private static int jogadorId = 0; // 0 = jogando sem banco
    private static String nomeJogador = "";

    public static String getNomeJogador() {
        return nomeJogador;
    }

    /** Nomes de todos os jogadores já salvos. */
    public static List<String> jogadores() throws SQLException {
        List<String> nomes = new ArrayList<>();
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT nome FROM jogadores ORDER BY nome");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                nomes.add(rs.getString(1));
            }
        }
        return nomes;
    }

    /** Carrega o jogo salvo desse nome, ou cria um jogador novo. */
    public static void entrar(String nome) throws SQLException {
        if (nome.equals(nomeJogador) && jogadorId != 0) return; // já está carregado

        salvar(); // guarda o jogador anterior
        if (!nome.equals(nomeJogador)) GameState.reiniciar();
        nomeJogador = nome;
        jogadorId = 0;

        try (Connection con = ConnectionFactory.getConnection()) {
            int id = 0;
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT id, moedas, dia_atual FROM jogadores WHERE nome = ?")) {
                ps.setString(1, nome);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        id = rs.getInt("id");
                        GameState.reiniciar();
                        GameState.money = rs.getInt("moedas");
                        GameState.day = rs.getInt("dia_atual");
                    }
                }
            }
            if (id != 0) {
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT nome_item, quantidade FROM inventario WHERE id_jogador = ?")) {
                    ps.setInt(1, id);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            // ignora itens antigos que não existem mais no jogo
                            if (GameState.stock.containsKey(rs.getString(1))) {
                                GameState.stock.put(rs.getString(1), rs.getInt(2));
                            }
                        }
                    }
                }
            } else {
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO jogadores (nome, moedas, dia_atual) VALUES (?, ?, ?) RETURNING id")) {
                    ps.setString(1, nome);
                    ps.setInt(2, GameState.money);
                    ps.setInt(3, GameState.day);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        id = rs.getInt(1);
                    }
                }
            }
            jogadorId = id;
        }
        salvar();
    }

    /** Grava moedas, dia e estoque do jogador atual. */
    public static void salvar() {
        if (jogadorId == 0) return;
        try (Connection con = ConnectionFactory.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE jogadores SET moedas = ?, dia_atual = ? WHERE id = ?")) {
                ps.setInt(1, GameState.money);
                ps.setInt(2, GameState.day);
                ps.setInt(3, jogadorId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO inventario (id_jogador, nome_item, quantidade) VALUES (?, ?, ?) "
                    + "ON CONFLICT (id_jogador, nome_item) DO UPDATE SET quantidade = EXCLUDED.quantidade")) {
                for (var item : GameState.stock.entrySet()) {
                    ps.setInt(1, jogadorId);
                    ps.setString(2, item.getKey());
                    ps.setInt(3, item.getValue());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            con.commit();
        } catch (SQLException e) {
            System.err.println("Erro ao salvar o jogo: " + e.getMessage());
        }
    }

    /** Grava o resultado do dia que acabou (é o que alimenta o ranking). */
    public static void registrarDia() {
        if (jogadorId == 0) return;
        String sql = "INSERT INTO partidas (id_jogador, pontuacao, moedas_ganhas, duracao_segundos, "
                + "dia, clientes_atendidos, erros) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, jogadorId);
            ps.setInt(2, GameState.ganhoHoje);
            ps.setInt(3, GameState.ganhoHoje);
            ps.setInt(4, GameState.DURACAO_DIA);
            ps.setInt(5, GameState.day);
            ps.setInt(6, GameState.atendidosHoje);
            ps.setInt(7, GameState.errosHoje);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Erro ao registrar o dia: " + e.getMessage());
        }
    }

    /** Os 10 melhores: posição, nome, moedas, dias, clientes, erros. */
    public static List<String[]> ranking() throws SQLException {
        List<String[]> linhas = new ArrayList<>();
        try (Connection con = ConnectionFactory.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT * FROM vw_ranking ORDER BY moedas_ganhas DESC, erros LIMIT 10");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                linhas.add(new String[]{String.valueOf(linhas.size() + 1), rs.getString("nome"),
                    rs.getString("moedas_ganhas"), rs.getString("dias"),
                    rs.getString("clientes"), rs.getString("erros")});
            }
        }
        return linhas;
    }
}

package com.mycompany.jogo.model;

/** Modelo de um jogador (nome e moedas totais). Reservado para o banco/ranking; ainda não usado. */
public class Jogador {
    private int id;
    private String nome;
    private int moedasTotais;

    public Jogador() {}

    public Jogador(String nome) {
        this.nome = nome;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public int getMoedasTotais() { return moedasTotais; }
    public void setMoedasTotais(int moedasTotais) { this.moedasTotais = moedasTotais; }
}

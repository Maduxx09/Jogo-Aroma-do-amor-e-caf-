package com.mycompany.jogo.model;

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

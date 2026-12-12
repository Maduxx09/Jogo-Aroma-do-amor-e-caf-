package com.mycompany.jogo.model;

/** Modelo de uma partida (moedas, dias e clientes). Reservado para o banco/ranking; ainda não usado. */
public class Partida {
    private int id;
    private int jogadorId;
    private int moedas;
    private int dias;
    private int clientesAtendidos;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getJogadorId() { return jogadorId; }
    public void setJogadorId(int jogadorId) { this.jogadorId = jogadorId; }

    public int getMoedas() { return moedas; }
    public void setMoedas(int moedas) { this.moedas = moedas; }

    public int getDias() { return dias; }
    public void setDias(int dias) { this.dias = dias; }

    public int getClientesAtendidos() { return clientesAtendidos; }
    public void setClientesAtendidos(int clientesAtendidos) { this.clientesAtendidos = clientesAtendidos; }
}

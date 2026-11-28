package com.vintediferente.model;

public class Jogador {

    private Long id;
    private Conta conta;
    private int vidas;

    protected Jogador() {
    }

    public Jogador(Conta conta, int vidas) {
        this.conta = conta;
        this.vidas = vidas;
    }

    public Long getId() {
        return id;
    }

    public Conta getConta() {
        return conta;
    }

    public int getVidas() {
        return vidas;
    }

    public void setVidas(int vidas) {
        this.vidas = vidas;
    }

    public void adicionarVidas(int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException(
                "A quantidade de vidas deve ser positiva."
            );
        }

        vidas += quantidade;
    }

    public int perderVidas(int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException(
                "A quantidade de vidas deve ser positiva."
            );
        }

        int vidasPerdidas = Math.min(vidas, quantidade);

        vidas -= vidasPerdidas;

        return vidasPerdidas;
    }
}
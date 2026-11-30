
package com.vintediferente.partida.model;

import java.util.ArrayList;
import java.util.List;

import com.vintediferente.carta.model.Carta;

public class Rodada {

    private int numeroRodada;
    private int vidasDisputadas;
    private int limite = 21;

    private boolean jogador1Passou;
    private boolean jogador2Passou;
    private boolean vezJogador1 = true;

    private List<Carta> cartasJogador1;
    private List<Carta> cartasJogador2;

    private int pontosJogador1;
    private int pontosJogador2;

    public Rodada(int numeroRodada, int vidasDisputadas) {
        this.numeroRodada = numeroRodada;
        this.vidasDisputadas = vidasDisputadas;

        this.jogador1Passou = false;
        this.jogador2Passou = false;

        this.cartasJogador1 = new ArrayList<>();
        this.cartasJogador2 = new ArrayList<>();
    }

    public void passarVez() {
        if (ambosJogadoresPassaram()) {
            throw new IllegalStateException("A rodada já terminou.");
        }

        if (vezJogador1) {
            jogador1Passou = true;
        } else {
            jogador2Passou = true;
        }

        vezJogador1 = !vezJogador1;
    }

    public void registrarUsoPowerUp() {
        jogador1Passou = false;
        jogador2Passou = false;
    }

    public boolean ambosJogadoresPassaram() {
        return jogador1Passou && jogador2Passou;
    }

    public void comprarCarta(Carta carta) {
        if (ambosJogadoresPassaram()) {
            throw new IllegalStateException("A rodada já terminou.");
        }

        if (vezJogador1) {
            adicionarCartaJogador1(carta);
        } else {
            adicionarCartaJogador2(carta);
        }

        jogador1Passou = false;
        jogador2Passou = false;

        vezJogador1 = !vezJogador1;
    }

    public void adicionarCartaJogador1(Carta carta) {
        cartasJogador1.add(carta);
        pontosJogador1 += carta.getValor();
    }

    public void adicionarCartaJogador2(Carta carta) {
        cartasJogador2.add(carta);
        pontosJogador2 += carta.getValor();
    }

    public Carta removerUltimaCarta(boolean jogador1) {
        List<Carta> cartas = jogador1
            ? cartasJogador1
            : cartasJogador2;

        if (cartas.isEmpty()) {
            throw new IllegalStateException(
                "O jogador não possui cartas para remover."
            );
        }

        Carta carta = cartas.remove(cartas.size() - 1);

        if (jogador1) {
            pontosJogador1 -= carta.getValor();
        } else {
            pontosJogador2 -= carta.getValor();
        }

        return carta;
    }

    public int getPontosJogador(boolean jogador1) {
        return jogador1 ? pontosJogador1 : pontosJogador2;
    }

    public List<Carta> getCartasJogador(boolean jogador1) {
        return jogador1
            ? new ArrayList<>(cartasJogador1)
            : new ArrayList<>(cartasJogador2);
    }

    public void definirVidasDisputadas(int quantidade) {
        if (quantidade < 1) {
            throw new IllegalArgumentException(
                "A aposta não pode ser menor que uma vida."
            );
        }

        vidasDisputadas = quantidade;
    }

    public void definirLimite(int novoLimite) {
        if (novoLimite <= 0) {
            throw new IllegalArgumentException(
                "O limite deve ser positivo."
            );
        }

        limite = novoLimite;
    }

    public int verificarVencedor() {
        if (!ambosJogadoresPassaram()) {
            throw new IllegalStateException(
                "A rodada ainda não terminou."
            );
        }

        boolean jogador1Estourou = pontosJogador1 > limite;
        boolean jogador2Estourou = pontosJogador2 > limite;

        if (jogador1Estourou && !jogador2Estourou) {
            return 2;
        }

        if (!jogador1Estourou && jogador2Estourou) {
            return 1;
        }

        int distanciaJogador1 = Math.abs(limite - pontosJogador1);
        int distanciaJogador2 = Math.abs(limite - pontosJogador2);

        if (distanciaJogador1 < distanciaJogador2) {
            return 1;
        }

        if (distanciaJogador2 < distanciaJogador1) {
            return 2;
        }

        return 0;
    }

    public void adicionarCartaParaJogador(
        boolean jogador1,
        Carta carta
    ) {
        if (jogador1) {
            adicionarCartaJogador1(carta);
        } else {
            adicionarCartaJogador2(carta);
        }
        
        jogador1Passou = false;
        jogador2Passou = false;
    }


    public int getNumeroRodada() {
        return numeroRodada;
    }

    public int getVidasDisputadas() {
        return vidasDisputadas;
    }

    public int getLimite() {
        return limite;
    }

    public boolean isVezJogador1() {
        return vezJogador1;
    }
}

package com.vintediferente.model;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import com.vintediferente.enums.StatusPartida;

public class Partida {

    private Jogador jogador1;
    private Jogador jogador2;

    private StatusPartida status;

    private List<PowerUp> catalogoPowerUps = new ArrayList<>();
    private final List<Carta> baralhoCompleto;
    private List<Carta> cartasDisponiveis;

    private Rodada rodadaAtual;

    private int numeroRodada;
    private int vidasEmDisputa;

    public Partida(Jogador jogador1, List<Carta> cartasDisponiveis) {
        this.jogador1 = jogador1;

        this.baralhoCompleto = new ArrayList<>(cartasDisponiveis);
        this.cartasDisponiveis = new ArrayList<>(cartasDisponiveis);

        this.status = StatusPartida.AGUARDANDO_JOGADOR;
    }

    public void setJogador2(Jogador jogador2) {
        this.jogador2 = jogador2;
    }

   public void iniciarPartida() {
        if (jogador2 == null) {
            throw new IllegalStateException(
                "É necessário um segundo jogador."
            );
        }

        if (status != StatusPartida.AGUARDANDO_JOGADOR) {
            throw new IllegalStateException(
                "A partida já foi iniciada."
            );
        }

        if (catalogoPowerUps.isEmpty()) {
            throw new IllegalStateException(
                "O catálogo de Power-Ups não foi carregado."
            );
        }

        status = StatusPartida.EM_ANDAMENTO;

        numeroRodada = 1;
        vidasEmDisputa = 1;

        iniciarRodada();
    }

    private void iniciarRodada() {
        iniciarRodada(true);
    }

    private void iniciarRodada(boolean distribuirNovosPowerUps) {
        cartasDisponiveis = new ArrayList<>(baralhoCompleto);

        rodadaAtual = new Rodada(numeroRodada, vidasEmDisputa);

        if (distribuirNovosPowerUps) {
            distribuirPowerUps(jogador1);
            distribuirPowerUps(jogador2);
        }
    }

    public Carta comprarCarta() {
        if (status != StatusPartida.EM_ANDAMENTO) {
            throw new IllegalStateException(
                "A partida não está em andamento."
            );
        }

        if (rodadaAtual.ambosJogadoresPassaram()) {
            throw new IllegalStateException(
                "A rodada já terminou."
            );
        }

        if (cartasDisponiveis.isEmpty()) {
            throw new IllegalStateException(
                "Não há cartas disponíveis."
            );
        }

        Carta carta = cartasDisponiveis.remove(0);

        rodadaAtual.comprarCarta(carta);

        return carta;
    }

    public void passarVez() {
        if (status != StatusPartida.EM_ANDAMENTO) {
            throw new IllegalStateException(
                "A partida não está em andamento."
            );
        }

        rodadaAtual.passarVez();
    }

    public void encerrarRodada() {
        if (status != StatusPartida.EM_ANDAMENTO) {
            throw new IllegalStateException(
                "A partida não está em andamento."
            );
        }

        int resultado = rodadaAtual.verificarVencedor();

        // Empate: repete a mesma rodada.
        if (resultado == 0) {
            iniciarRodada(false);
            return;
        }

        Jogador vencedor;
        Jogador perdedor;

        if (resultado == 1) {
            vencedor = jogador1;
            perdedor = jogador2;
        } else {
            vencedor = jogador2;
            perdedor = jogador1;
        }

        int vidasPerdidas = perdedor.perderVidas(vidasEmDisputa);

        vencedor.adicionarVidas(vidasPerdidas);

        if (perdedor.getVidas() == 0) {
            status = StatusPartida.FINALIZADA;
            return;
        }

        // Prepara a próxima rodada.
        numeroRodada++;
        vidasEmDisputa++;

        iniciarRodada();
    }

    public Jogador getAdversario(Jogador jogador) {
        if (jogador == jogador1) {
            return jogador2;
        }

        if (jogador == jogador2) {
            return jogador1;
        }

        throw new IllegalArgumentException(
            "Jogador não pertence a esta partida."
        );
    }

    public boolean isJogador1(Jogador jogador) {
        if (jogador == jogador1) {
            return true;
        }

        if (jogador == jogador2) {
            return false;
        }

        throw new IllegalArgumentException(
            "Jogador não pertence a esta partida."
        );
    }

    public Carta comprarCartaEspecifica(int valor) {
        for (int i = 0; i < cartasDisponiveis.size(); i++) {
            Carta carta = cartasDisponiveis.get(i);

            if (carta.getValor() == valor) {
                cartasDisponiveis.remove(i);
                return carta;
            }
        }

        return null;
    }

    public void devolverCartaAoBaralho(Carta carta) {
        cartasDisponiveis.add(carta);
    }

    public int getQuantidadeCartasDisponiveis() {
        return cartasDisponiveis.size();
    }

    public List<Carta> getCartasDisponiveis() {
        return new ArrayList<>(cartasDisponiveis);
    }

    public void alterarVidasEmDisputa(int quantidade) {
        int novaQuantidade = vidasEmDisputa + quantidade;

        if (novaQuantidade < 1) {
            novaQuantidade = 1;
        }

        rodadaAtual.alterarVidasDisputadas(novaQuantidade);
        vidasEmDisputa = rodadaAtual.getVidasDisputadas();
    }


    public Carta comprarCartaPara(Jogador jogador) {
        if (cartasDisponiveis.isEmpty()) {
            return null;
        }

        Carta carta = cartasDisponiveis.remove(0);

        rodadaAtual.adicionarCartaParaJogador(
            isJogador1(jogador),
            carta
        );

        return carta;
    }

    public Carta comprarCartaEspecificaPara(
        Jogador jogador,
        int valor
    ) {
        Carta carta = comprarCartaEspecifica(valor);

        if (carta == null) {
            return null;
        }

        rodadaAtual.adicionarCartaParaJogador(
            isJogador1(jogador),
            carta
        );

        return carta;
    }

    public Carta comprarCartaMaisProximaDoLimite(
        Jogador jogador
    ) {
        boolean jogador1 = isJogador1(jogador);

        int pontosAtuais =
            rodadaAtual.getPontosJogador(jogador1);

        int limite = rodadaAtual.getLimite();

        Carta melhorCarta = null;
        int menorDistancia = Integer.MAX_VALUE;

        for (Carta carta : cartasDisponiveis) {
            int novaPontuacao = pontosAtuais + carta.getValor();

            if (novaPontuacao <= limite) {
                int distancia = limite - novaPontuacao;

                if (distancia < menorDistancia) {
                    menorDistancia = distancia;
                    melhorCarta = carta;
                }
            }
        }

        if (melhorCarta == null) {
            return null;
        }

        cartasDisponiveis.remove(melhorCarta);

        rodadaAtual.adicionarCartaParaJogador(
            jogador1,
            melhorCarta
        );

    return melhorCarta;
    }

    public Carta removerUltimaCartaDoJogador(Jogador jogador) {
        boolean jogador1 = isJogador1(jogador);

        Carta carta = rodadaAtual.removerUltimaCarta(jogador1);

        devolverCartaAoBaralho(carta);

        return carta;
    }

    public void setCatalogoPowerUps(List<PowerUp> catalogo) {
    if (status != StatusPartida.AGUARDANDO_JOGADOR) {
            throw new IllegalStateException(
                "O catálogo deve ser definido antes da partida."
            );
        }

        if (catalogo == null || catalogo.isEmpty()) {
            throw new IllegalArgumentException(
                "O catálogo de Power-Ups está vazio."
            );
        }

        this.catalogoPowerUps = new ArrayList<>(catalogo);
    }

    private void distribuirPowerUps(Jogador jogador) {
        for (int i = 0; i < 3; i++) {
            int indice = ThreadLocalRandom.current()
                .nextInt(catalogoPowerUps.size());

            PowerUp sorteado = catalogoPowerUps.get(indice);

            jogador.adicionarPowerUp(sorteado);
        }
    }

    public Jogador getJogador1() {
        return jogador1;
    }

    public Jogador getJogador2() {
        return jogador2;
    }

    public StatusPartida getStatus() {
        return status;
    }

    public Rodada getRodadaAtual() {
        return rodadaAtual;
    }

    public int getNumeroRodada() {
        return numeroRodada;
    }

    public int getVidasEmDisputa() {
        return vidasEmDisputa;
    }
}
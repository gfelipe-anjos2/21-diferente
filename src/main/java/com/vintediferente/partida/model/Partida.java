package com.vintediferente.partida.model;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import com.vintediferente.carta.model.Carta;
import com.vintediferente.enums.partida.StatusPartida;
import com.vintediferente.jogador.model.Jogador;
import com.vintediferente.powerup.model.PowerUp;

public class Partida {

    private Jogador jogador1;
    private Jogador jogador2;

    private StatusPartida status;

    private List<PowerUp> catalogoPowerUps = new ArrayList<>();
    private Baralho baralho;

    private Rodada rodadaAtual;

    private int numeroRodada;
    private int vidasEmDisputa;

    private ResultadoRodada resultadoRodada;
    private Jogador vencedorPartida;

    private boolean aguardandoConfirmacaoResultado;
    private Boolean decisaoJogador1;
    private Boolean decisaoJogador2;
    private String motivoFinalizacao;
    private String jogadorDesconectado;

    public Partida(Jogador jogador1, List<Carta> cartasDisponiveis) {

        this.jogador1 = jogador1;
        this.baralho = new Baralho(cartasDisponiveis);

        this.status = StatusPartida.AGUARDANDO_JOGADOR;
    }

    public void setJogador2(Jogador jogador2) {
    if (status != StatusPartida.AGUARDANDO_JOGADOR) {
        throw new IllegalStateException(
            "Não é possível adicionar jogador após o início."
        );
    }

    if (jogador2 == null) {
        throw new IllegalArgumentException(
            "O segundo jogador não pode ser nulo."
        );
    }

    if (this.jogador2 != null) {
        throw new IllegalStateException(
            "A sala já possui um segundo jogador."
        );
    }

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

        baralho.iniciarNovaRodada();

        rodadaAtual = new Rodada(
            numeroRodada,
            vidasEmDisputa
        );

        distribuirCartasIniciais();

        if (distribuirNovosPowerUps) {
            distribuirPowerUps(jogador1);
            distribuirPowerUps(jogador2);
        }
    }
    
    private void distribuirCartasIniciais() {

        if (baralho.getQuantidadeDisponivel() < 4) {
            throw new IllegalStateException(
                "Não há cartas suficientes para iniciar a rodada."
            );
        }

        Carta primeiraJogador1 = baralho.comprarCarta();
        Carta primeiraJogador2 = baralho.comprarCarta();

        Carta segundaJogador1 = baralho.comprarCarta();
        Carta segundaJogador2 = baralho.comprarCarta();

        rodadaAtual.adicionarCartaJogador1(primeiraJogador1);
        rodadaAtual.adicionarCartaJogador2(primeiraJogador2);

        rodadaAtual.adicionarCartaJogador1(segundaJogador1);
        rodadaAtual.adicionarCartaJogador2(segundaJogador2);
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

    Carta carta = baralho.comprarCarta();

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

        if (aguardandoConfirmacaoResultado) {
            throw new IllegalStateException(
                "Aguardando os jogadores confirmarem o resultado."
            );
        }

        int pontosJogador1 = rodadaAtual.getPontosJogador(true);
        int pontosJogador2 = rodadaAtual.getPontosJogador(false);
        int numeroRodadaEncerrada = numeroRodada;

        int resultado = rodadaAtual.verificarVencedor();

        decisaoJogador1 = null;
        decisaoJogador2 = null;
        aguardandoConfirmacaoResultado = true;

        // Empate: aguarda os dois jogadores antes de repetir a rodada.
        if (resultado == 0) {
            resultadoRodada = new ResultadoRodada(
                numeroRodadaEncerrada,
                0,
                pontosJogador1,
                pontosJogador2,
                0,
                false
            );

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

        boolean partidaFinalizada = perdedor.getVidas() == 0;

        resultadoRodada = new ResultadoRodada(
            numeroRodadaEncerrada,
            resultado,
            pontosJogador1,
            pontosJogador2,
            vidasPerdidas,
            partidaFinalizada
        );

        if (partidaFinalizada) {
            status = StatusPartida.FINALIZADA;
            vencedorPartida = vencedor;
        }
    }
    
    public void finalizarLobbyPorAbandono(Jogador jogador) {

        if (status != StatusPartida.AGUARDANDO_JOGADOR) {
            return;
        }

        if (jogador != jogador1) {
            throw new IllegalArgumentException(
                "Somente o criador da sala pode encerrá-la por abandono."
            );
        }

        this.motivoFinalizacao = "LIDER_SAIU_LOBBY";
        this.jogadorDesconectado =
            jogador.getConta().getNickname();

        this.status = StatusPartida.FINALIZADA;
    }
    
    public void finalizarPorAbandono(Jogador jogadorDesconectado) {
        if (status != StatusPartida.EM_ANDAMENTO) {
            return;
        }

        if (jogadorDesconectado != jogador1
                && jogadorDesconectado != jogador2) {
            throw new IllegalArgumentException(
                "Jogador não pertence a esta partida."
            );
        }

        Jogador vencedor = getAdversario(jogadorDesconectado);

        int pontosJogador1 = rodadaAtual.getPontosJogador(true);
        int pontosJogador2 = rodadaAtual.getPontosJogador(false);

        int numeroRodadaEncerrada = numeroRodada;
        int codigoVencedor = vencedor == jogador1 ? 1 : 2;

        this.vencedorPartida = vencedor;
        this.motivoFinalizacao = "ABANDONO";
        this.jogadorDesconectado =
            jogadorDesconectado.getConta().getNickname();

        this.resultadoRodada = new ResultadoRodada(
            numeroRodadaEncerrada,
            codigoVencedor,
            pontosJogador1,
            pontosJogador2,
            0,
            true
        );

        this.aguardandoConfirmacaoResultado = false;
        this.decisaoJogador1 = null;
        this.decisaoJogador2 = null;
        this.status = StatusPartida.FINALIZADA;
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

    public void alterarVidasEmDisputa(int quantidade) {

        int novaQuantidade = vidasEmDisputa + quantidade;

        if (novaQuantidade < 1) {
            novaQuantidade = 1;
        }

        rodadaAtual.definirVidasDisputadas(novaQuantidade);

        vidasEmDisputa = novaQuantidade;
    }


    public Carta comprarCartaEspecifica(int valor) {
        return baralho.comprarCartaEspecifica(valor);
    }

    public void devolverCartaAoBaralho(Carta carta) {
        baralho.devolverCarta(carta);
    }

    public int getQuantidadeCartasDisponiveis() {
        return baralho.getQuantidadeDisponivel();
    }

    public List<Carta> getCartasDisponiveis() {
        return baralho.getCartasDisponiveis();
    }

    public Carta comprarCartaPara(Jogador jogador) {

        if (baralho.estaVazio()) {
            return null;
        }

        Carta carta = baralho.comprarCarta();

        rodadaAtual.adicionarCartaParaJogador(
            isJogador1(jogador),
            carta
        );

        return carta;
    }

    public Carta comprarCartaEspecificaPara(
            Jogador jogador,
            int valor) {

        Carta carta = baralho.comprarCartaEspecifica(valor);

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
            Jogador jogador) {

        boolean jogador1 = isJogador1(jogador);

        int pontosAtuais =
            rodadaAtual.getPontosJogador(jogador1);

        int limite = rodadaAtual.getLimite();

        Carta melhorCarta = null;
        int menorDistancia = Integer.MAX_VALUE;

        for (Carta carta : baralho.getCartasDisponiveis()) {

            int novaPontuacao =
                pontosAtuais + carta.getValor();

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

        Carta cartaRetirada = baralho.retirarCarta(melhorCarta);

        if (cartaRetirada == null) {
            return null;
        }

        rodadaAtual.adicionarCartaParaJogador(
            jogador1,
            cartaRetirada
        );

        return cartaRetirada;
    }

    public Carta removerUltimaCartaDoJogador(Jogador jogador) {

        boolean jogador1 = isJogador1(jogador);

        Carta carta = rodadaAtual.removerUltimaCarta(jogador1);

        if (carta != null) {
            baralho.devolverCarta(carta);
        }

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

    public void registrarDecisaoResultado(
        Jogador jogador,
        boolean continuar
    ) {
        if (!aguardandoConfirmacaoResultado || resultadoRodada == null) {
            throw new IllegalStateException(
                "Não há resultado aguardando confirmação."
            );
        }

        if (jogador == jogador1) {
            if (decisaoJogador1 != null) {
                throw new IllegalStateException(
                    "Você já confirmou sua decisão."
                );
            }

            decisaoJogador1 = continuar;

        } else if (jogador == jogador2) {
            if (decisaoJogador2 != null) {
                throw new IllegalStateException(
                    "Você já confirmou sua decisão."
                );
            }

            decisaoJogador2 = continuar;

        } else {
            throw new IllegalArgumentException(
                "Jogador não pertence a esta partida."
            );
        }

        if (decisaoJogador1 == null || decisaoJogador2 == null) {
            return;
        }

        if (!decisaoJogador1 || !decisaoJogador2
                || resultadoRodada.partidaFinalizada()) {
            status = StatusPartida.FINALIZADA;
            aguardandoConfirmacaoResultado = false;
            return;
        }

        boolean empate = resultadoRodada.vencedor() == 0;

        if (!empate) {
            numeroRodada++;
            vidasEmDisputa++;
        }

        iniciarRodada(!empate);

        resultadoRodada = null;
        aguardandoConfirmacaoResultado = false;
        decisaoJogador1 = null;
        decisaoJogador2 = null;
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

    public ResultadoRodada getResultadoRodada() {
        return resultadoRodada;
    }

    public Jogador getVencedorPartida() {
        return vencedorPartida;
    }

    public String getMotivoFinalizacao() {
        return motivoFinalizacao;
    }

    public String getJogadorDesconectado() {
        return jogadorDesconectado;
    }
    
    public boolean isAguardandoConfirmacaoResultado() {
        return aguardandoConfirmacaoResultado;
    }

    public boolean isJogador1ConfirmouResultado() {
        return decisaoJogador1 != null;
    }

    public boolean isJogador2ConfirmouResultado() {
        return decisaoJogador2 != null;
    }
    public record ResultadoRodada(
        int numeroRodada,
        int vencedor,
        int pontosJogador1,
        int pontosJogador2,
        int vidasTransferidas,
        boolean partidaFinalizada
    ) {}
}
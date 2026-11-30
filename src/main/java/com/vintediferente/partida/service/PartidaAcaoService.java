
package com.vintediferente.partida.service;

import java.util.Objects;

import org.springframework.stereotype.Service;

import com.vintediferente.enums.partida.StatusPartida;
import com.vintediferente.jogador.model.Jogador;
import com.vintediferente.partida.model.Partida;
import com.vintediferente.powerup.service.PowerUpService;

@Service
public class PartidaAcaoService {

    private final PartidaService partidaService;
    private final PartidaNotificacaoService notificacaoService;
    private final PowerUpService powerUpService;

    public PartidaAcaoService(
            PartidaService partidaService,
            PartidaNotificacaoService notificacaoService,
            PowerUpService powerUpService) {

        this.partidaService = partidaService;
        this.notificacaoService = notificacaoService;
        this.powerUpService = powerUpService;
    }

    public void comprarCarta(String codigo, Long contaId) {

        Partida partida = buscarPartida(codigo);

        synchronized (partida) {

            validarPartidaEmAndamento(partida);

            Jogador jogador = identificarJogador(
                partida,
                contaId
            );

            validarVezDoJogador(partida, jogador);

            partida.comprarCarta();

            notificacaoService.enviarEstado(codigo, partida);
        }
    }

    public void passarVez(String codigo, Long contaId) {

        Partida partida = buscarPartida(codigo);

        synchronized (partida) {

            validarPartidaEmAndamento(partida);

            Jogador jogador = identificarJogador(
                partida,
                contaId
            );

            validarVezDoJogador(partida, jogador);

            partida.passarVez();

            if (partida.getRodadaAtual()
                    .ambosJogadoresPassaram()) {

                partida.encerrarRodada();
            }

            notificacaoService.enviarEstado(codigo, partida);
        }
    }

    public void usarPowerUp(
            String codigo,
            Long contaId,
            Long powerUpId) {

        Partida partida = buscarPartida(codigo);

        synchronized (partida) {

            validarPartidaEmAndamento(partida);

            Jogador jogador = identificarJogador(
                partida,
                contaId
            );

            validarVezDoJogador(partida, jogador);

            powerUpService.usarPowerUp(
                powerUpId,
                partida,
                jogador
            );

            partida.getRodadaAtual().registrarUsoPowerUp();

            notificacaoService.enviarEstado(codigo, partida);
        }
    }

    public void confirmarResultado(
            String codigo,
            Long contaId,
            boolean continuar) {

        Partida partida = buscarPartida(codigo);

        synchronized (partida) {

            Jogador jogador = identificarJogador(
                partida,
                contaId
            );

            partida.registrarDecisaoResultado(
                jogador,
                continuar
            );

            notificacaoService.enviarEstado(codigo, partida);
        }
    }

    private Partida buscarPartida(String codigo) {
        return partidaService.buscarPartida(codigo);
    }

    private Jogador identificarJogador(
            Partida partida,
            Long contaId) {

        if (partida.getJogador1() != null
                && Objects.equals(
                    partida.getJogador1().getConta().getId(),
                    contaId)) {

            return partida.getJogador1();
        }

        if (partida.getJogador2() != null
                && Objects.equals(
                    partida.getJogador2().getConta().getId(),
                    contaId)) {

            return partida.getJogador2();
        }

        throw new IllegalArgumentException(
            "Você não participa desta partida."
        );
    }

    private void validarPartidaEmAndamento(Partida partida) {

        if (partida.getStatus() != StatusPartida.EM_ANDAMENTO) {
            throw new IllegalArgumentException(
                "A partida não está em andamento."
            );
        }

        if (partida.isAguardandoConfirmacaoResultado()) {
            throw new IllegalArgumentException(
                "Aguarde os dois jogadores confirmarem o resultado."
            );
        }
    }

    private void validarVezDoJogador(
            Partida partida,
            Jogador jogador) {

        boolean vezJogador1 =
            partida.getRodadaAtual().isVezJogador1();

        if (partida.isJogador1(jogador) != vezJogador1) {
            throw new IllegalArgumentException(
                "Não é sua vez de jogar."
            );
        }
    }
}

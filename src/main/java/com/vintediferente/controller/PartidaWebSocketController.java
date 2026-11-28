
package com.vintediferente.controller;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;

import com.vintediferente.model.Jogador;
import com.vintediferente.model.Partida;
import com.vintediferente.service.PartidaNotificacaoService;
import com.vintediferente.service.PartidaService;

@Controller
public class PartidaWebSocketController {

    private final PartidaService partidaService;
    private final PartidaNotificacaoService notificacaoService;

    public PartidaWebSocketController(
        PartidaService partidaService,
        PartidaNotificacaoService notificacaoService
    ) {
        this.partidaService = partidaService;
        this.notificacaoService = notificacaoService;
    }

    @MessageMapping("/partidas/comprar")
    public void comprarCarta(@Payload AcaoPartida mensagem) {

        Partida partida = partidaService.buscarPartida(
            mensagem.codigo()
        );

        synchronized (partida) {
            Jogador jogador = identificarJogador(
                partida,
                mensagem.contaId()
            );

            verificarVez(partida, jogador);

            partida.comprarCarta();

            notificacaoService.enviarEstado(
                mensagem.codigo(),
                partida
            );
        }
    }

    @MessageMapping("/partidas/passar")
    public void passarVez(@Payload AcaoPartida mensagem) {

        Partida partida = partidaService.buscarPartida(
            mensagem.codigo()
        );

        synchronized (partida) {
            Jogador jogador = identificarJogador(
                partida,
                mensagem.contaId()
            );

            verificarVez(partida, jogador);

            partida.passarVez();

            if (partida.getRodadaAtual().ambosJogadoresPassaram()) {
                partida.encerrarRodada();
            }

            notificacaoService.enviarEstado(
                mensagem.codigo(),
                partida
            );
        }
    }

    private Jogador identificarJogador(
        Partida partida,
        Long contaId
    ) {
        if (contaId == null) {
            throw new IllegalArgumentException(
                "O ID da conta é obrigatório."
            );
        }

        if (partida.getJogador1().getConta().getId().equals(contaId)) {
            return partida.getJogador1();
        }

        if (partida.getJogador2() != null
                && partida.getJogador2().getConta().getId().equals(contaId)) {
            return partida.getJogador2();
        }

        throw new IllegalArgumentException(
            "Jogador não pertence a esta partida."
        );
    }

    private void verificarVez(
        Partida partida,
        Jogador jogador
    ) {
        boolean vezJogador1 =
            partida.getRodadaAtual().isVezJogador1();

        if (partida.isJogador1(jogador) != vezJogador1) {
            throw new IllegalStateException(
                "Não é sua vez de jogar."
            );
        }
    }

    public record AcaoPartida(
        String codigo,
        Long contaId
    ) {}
}

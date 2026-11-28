
package com.vintediferente.service;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import com.vintediferente.model.Partida;
import com.vintediferente.model.Rodada;

@Service
public class PartidaNotificacaoService {

    private final SimpMessagingTemplate messagingTemplate;

    public PartidaNotificacaoService(
        SimpMessagingTemplate messagingTemplate
    ) {
        this.messagingTemplate = messagingTemplate;
    }

    public void enviarEstado(String codigo, Partida partida) {

        Rodada rodada = partida.getRodadaAtual();

        EstadoPartida estado = new EstadoPartida(
            codigo.toUpperCase(),
            partida.getStatus().name(),
            partida.getJogador1().getConta().getNickname(),
            partida.getJogador2() == null
                ? null
                : partida.getJogador2().getConta().getNickname(),
            partida.getJogador1().getVidas(),
            partida.getJogador2() == null
                ? null
                : partida.getJogador2().getVidas(),
            partida.getNumeroRodada(),
            partida.getVidasEmDisputa(),
            rodada == null ? 0 : rodada.getLimite(),
            rodada == null ? 0 : rodada.getPontosJogador(true),
            rodada == null ? 0 : rodada.getPontosJogador(false),
            rodada != null && rodada.isVezJogador1()
        );

        messagingTemplate.convertAndSend(
            "/topic/partidas/" + codigo.toUpperCase(),
            estado
        );
    }

    public record EstadoPartida(
        String codigo,
        String status,
        String jogador1,
        String jogador2,
        int vidasJogador1,
        Integer vidasJogador2,
        int numeroRodada,
        int vidasEmDisputa,
        int limite,
        int pontosJogador1,
        int pontosJogador2,
        boolean vezJogador1
    ) {}
}

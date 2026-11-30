package com.vintediferente.partida.service;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import com.vintediferente.jogador.model.Jogador;
import com.vintediferente.partida.dto.EstadoPartida;
import com.vintediferente.partida.mapper.PartidaEstadoMapper;
import com.vintediferente.partida.model.Partida;

@Service
public class PartidaNotificacaoService {

    private final SimpMessagingTemplate messagingTemplate;
    private final PartidaEstadoMapper estadoMapper;

    public PartidaNotificacaoService(
            SimpMessagingTemplate messagingTemplate,
            PartidaEstadoMapper estadoMapper) {

        this.messagingTemplate = messagingTemplate;
        this.estadoMapper = estadoMapper;
    }

    public void enviarEstado(String codigo, Partida partida) {

        enviarParaJogador(
            codigo,
            partida,
            partida.getJogador1()
        );

        if (partida.getJogador2() != null) {
            enviarParaJogador(
                codigo,
                partida,
                partida.getJogador2()
            );
        }
    }

    private void enviarParaJogador(
            String codigo,
            Partida partida,
            Jogador destinatario) {

        EstadoPartida estado =
            estadoMapper.criarEstadoParaJogador(
                codigo,
                partida,
                destinatario
            );

        Long contaId = destinatario.getConta().getId();

        messagingTemplate.convertAndSend(
            "/topic/partidas/" + codigo.toUpperCase()
                + "/jogador/" + contaId,
            estado
        );
    }

    public EstadoPartida criarEstadoParaJogador(
        String codigo,
        Partida partida,
        Jogador jogador
    ) {
        return estadoMapper.criarEstadoParaJogador(
            codigo,
            partida,
            jogador
        );
    }
}
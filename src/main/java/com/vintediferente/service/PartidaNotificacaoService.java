
package com.vintediferente.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import com.vintediferente.model.Carta;
import com.vintediferente.model.Jogador;
import com.vintediferente.model.Partida;
import com.vintediferente.model.Rodada;
import com.vintediferente.service.PartidaNotificacaoService.ResultadoRodadaResposta;

@Service
public class PartidaNotificacaoService {

    private final SimpMessagingTemplate messagingTemplate;

    public PartidaNotificacaoService(
        SimpMessagingTemplate messagingTemplate
    ) {
        this.messagingTemplate = messagingTemplate;
    }

    public void enviarEstado(String codigo, Partida partida) {

        enviarEstadoParaJogador(
            codigo,
            partida,
            partida.getJogador1(),
            true
        );

        if (partida.getJogador2() != null) {
            enviarEstadoParaJogador(
                codigo,
                partida,
                partida.getJogador2(),
                false
            );
        }
    }

    private void enviarEstadoParaJogador(
        String codigo,
        Partida partida,
        Jogador destinatario,
        boolean jogador1
    ) {
        EstadoPartida estado = criarEstadoParaJogador(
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
        Jogador destinatario
    ) {
        boolean souJogador1;

        if (destinatario == partida.getJogador1()) {
            souJogador1 = true;
        } else if (destinatario == partida.getJogador2()) {
            souJogador1 = false;
        } else {
            throw new IllegalArgumentException(
                "Jogador não pertence a esta partida."
            );
        }

        Jogador jogador1 = partida.getJogador1();
        Jogador jogador2 = partida.getJogador2();

        Rodada rodada = partida.getRodadaAtual();

        List<CartaResposta> cartasJogador1 =
            converterCartas(
                rodada,
                true,
                souJogador1
            );

        List<CartaResposta> cartasJogador2 =
            converterCartas(
                rodada,
                false,
                !souJogador1
            );

        int pontosJogador1 = somarCartasVisiveis(
            cartasJogador1
        );

        int pontosJogador2 = somarCartasVisiveis(
            cartasJogador2
        );

        Partida.ResultadoRodada resultado = partida.getResultadoRodada();

        ResultadoRodadaResposta resultadoResposta = null;

        if (resultado != null) {
            String vencedorRodada;

            if (resultado.vencedor() == 0) {
                vencedorRodada = null;
            } else if (resultado.vencedor() == 1) {
                vencedorRodada = jogador1.getConta().getNickname();
            } else {
                vencedorRodada = jogador2.getConta().getNickname();
            }

            resultadoResposta = new ResultadoRodadaResposta(
                resultado.numeroRodada(),
                vencedorRodada,
                resultado.pontosJogador1(),
                resultado.pontosJogador2(),
                resultado.vidasTransferidas(),
                resultado.partidaFinalizada()
            );
        }

        String vencedorPartida = partida.getVencedorPartida() == null
            ? null
            : partida.getVencedorPartida().getConta().getNickname();

        return new EstadoPartida(
            codigo.toUpperCase(),
            partida.getStatus().name(),
            jogador1.getConta().getNickname(),
            jogador2 == null
                ? null
                : jogador2.getConta().getNickname(),
            jogador1.getVidas(),
            jogador2 == null
                ? null
                : jogador2.getVidas(),
            partida.getNumeroRodada(),
            partida.getVidasEmDisputa(),
            rodada == null ? 0 : rodada.getLimite(),
            pontosJogador1,
            pontosJogador2,
            rodada != null && rodada.isVezJogador1(),
            souJogador1,
            cartasJogador1,
            cartasJogador2,
            resultadoResposta,
            vencedorPartida,
            partida.isAguardandoConfirmacaoResultado(),
            partida.isJogador1ConfirmouResultado(),
            partida.isJogador2ConfirmouResultado()
        );
    }

    private List<CartaResposta> converterCartas(
        Rodada rodada,
        boolean cartasDoJogador1,
        boolean donoDaMao
    ) {
        List<CartaResposta> resultado = new ArrayList<>();

        if (rodada == null) {
            return resultado;
        }

        List<Carta> cartas = rodada.getCartasJogador(
            cartasDoJogador1
        );

        for (int i = 0; i < cartas.size(); i++) {
            Carta carta = cartas.get(i);

            boolean cartaOculta = !donoDaMao && i == 0;

            if (cartaOculta) {
                resultado.add(
                    new CartaResposta(
                        null,
                        "Carta oculta",
                        null,
                        true
                    )
                );
            } else {
                resultado.add(
                    new CartaResposta(
                        carta.getId(),
                        carta.getNome(),
                        carta.getValor(),
                        false
                    )
                );
            }
        }

        return resultado;
    }

    private int somarCartasVisiveis(
        List<CartaResposta> cartas
    ) {
        int total = 0;

        for (CartaResposta carta : cartas) {
            if (carta.valor() != null) {
                total += carta.valor();
            }
        }

        return total;
    }

    public record CartaResposta(
        Long id,
        String nome,
        Integer valor,
        boolean oculta
    ) {}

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
        boolean vezJogador1,
        boolean souJogador1,
        List<CartaResposta> cartasJogador1,
        List<CartaResposta> cartasJogador2,
        ResultadoRodadaResposta resultadoRodada,
        String vencedorPartida,
        boolean aguardandoConfirmacaoResultado,
        boolean jogador1ConfirmouResultado,
        boolean jogador2ConfirmouResultado
    ) {}

    public record ResultadoRodadaResposta(
        int numeroRodada,
        String vencedor,
        int pontosJogador1,
        int pontosJogador2,
        int vidasTransferidas,
        boolean partidaFinalizada
    ) {}
}

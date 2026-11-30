
package com.vintediferente.partida.controller;

import java.util.Map;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Controller;

import com.vintediferente.partida.service.PartidaAcaoService;

@Controller
public class PartidaWebSocketController {

    private final PartidaAcaoService partidaAcaoService;

    public PartidaWebSocketController(
            PartidaAcaoService partidaAcaoService) {

        this.partidaAcaoService = partidaAcaoService;
    }

    @MessageMapping("/partidas/comprar")
    public void comprarCarta(
            @Payload AcaoPartida dados,
            SimpMessageHeaderAccessor headers) {

        Long contaId = obterContaIdDaSessao(headers);

        partidaAcaoService.comprarCarta(
            dados.codigo(),
            contaId
        );
    }

    @MessageMapping("/partidas/passar")
    public void passarVez(
            @Payload AcaoPartida dados,
            SimpMessageHeaderAccessor headers) {

        Long contaId = obterContaIdDaSessao(headers);

        partidaAcaoService.passarVez(
            dados.codigo(),
            contaId
        );
    }

    @MessageMapping("/partidas/power-up")
    public void usarPowerUp(
            @Payload UsoPowerUp dados,
            SimpMessageHeaderAccessor headers) {

        Long contaId = obterContaIdDaSessao(headers);

        partidaAcaoService.usarPowerUp(
            dados.codigo(),
            contaId,
            dados.powerUpId()
        );
    }

    @MessageMapping("/partidas/resultado/confirmar")
    public void confirmarResultado(
            @Payload ConfirmacaoResultado dados,
            SimpMessageHeaderAccessor headers) {

        Long contaId = obterContaIdDaSessao(headers);

        partidaAcaoService.confirmarResultado(
            dados.codigo(),
            contaId,
            dados.continuar()
        );
    }

    private Long obterContaIdDaSessao(
            SimpMessageHeaderAccessor headers) {

        Map<String, Object> atributos =
            headers.getSessionAttributes();

        if (atributos == null) {
            throw new IllegalArgumentException(
                "Sessão não encontrada. Faça login novamente."
            );
        }

        Object valor = atributos.get("contaId");

        if (!(valor instanceof Long contaId)) {
            throw new IllegalArgumentException(
                "Sessão inválida. Faça login novamente."
            );
        }

        return contaId;
    }

    public record AcaoPartida(String codigo) {}

    public record UsoPowerUp(
        String codigo,
        Long powerUpId
    ) {}

    public record ConfirmacaoResultado(
        String codigo,
        boolean continuar
    ) {}
}

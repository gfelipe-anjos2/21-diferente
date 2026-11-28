
package com.vintediferente.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.vintediferente.model.Conta;
import com.vintediferente.model.Partida;
import com.vintediferente.repository.ContaRepository;
import com.vintediferente.service.PartidaNotificacaoService;
import com.vintediferente.service.PartidaService;

@RestController
@RequestMapping("/api/partidas")
public class PartidaController {

    private final PartidaService partidaService;
    private final ContaRepository contaRepository;
    private final PartidaNotificacaoService notificacaoService;

    public PartidaController(
        PartidaService partidaService,
        ContaRepository contaRepository,
        PartidaNotificacaoService notificacaoService
    ) {
        this.partidaService = partidaService;
        this.contaRepository = contaRepository;
        this.notificacaoService = notificacaoService;
    }

    @PostMapping
    public CriarPartidaResposta criarPartida(
        @RequestBody CriarPartidaRequest request
    ) {
        Conta conta = buscarConta(request.contaId());

        String codigo = partidaService.criarPartida(conta);

        Partida partida = partidaService.buscarPartida(codigo);
        notificacaoService.enviarEstado(codigo, partida);

        return new CriarPartidaResposta(codigo);
    }

    @PostMapping("/{codigo}/entrar")
    public PartidaResposta entrarPartida(
        @PathVariable String codigo,
        @RequestBody EntrarPartidaRequest request
    ) {
        Conta conta = buscarConta(request.contaId());

        Partida partida = partidaService.entrarPartida(
            codigo,
            conta
        );

        notificacaoService.enviarEstado(codigo, partida);

        return converterResposta(codigo, partida);
    }

    @GetMapping("/{codigo}")
    public PartidaResposta buscarPartida(
        @PathVariable String codigo
    ) {
        Partida partida = partidaService.buscarPartida(codigo);

        return converterResposta(codigo, partida);
    }

    private Conta buscarConta(Long contaId) {
        if (contaId == null) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "O ID da conta é obrigatório."
            );
        }

        return contaRepository.findById(contaId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Conta não encontrada."
            ));
    }

    private PartidaResposta converterResposta(
        String codigo,
        Partida partida
    ) {
        String nicknameJogador1 =
            partida.getJogador1().getConta().getNickname();

        String nicknameJogador2 = null;
        Integer vidasJogador2 = null;

        if (partida.getJogador2() != null) {
            nicknameJogador2 =
                partida.getJogador2().getConta().getNickname();

            vidasJogador2 =
                partida.getJogador2().getVidas();
        }

        return new PartidaResposta(
            codigo,
            partida.getStatus().name(),
            nicknameJogador1,
            nicknameJogador2,
            partida.getJogador1().getVidas(),
            vidasJogador2,
            partida.getNumeroRodada(),
            partida.getVidasEmDisputa()
        );
    }

    public record CriarPartidaRequest(Long contaId) {}

    public record EntrarPartidaRequest(Long contaId) {}

    public record CriarPartidaResposta(String codigo) {}

    public record PartidaResposta(
        String codigo,
        String status,
        String jogador1,
        String jogador2,
        Integer vidasJogador1,
        Integer vidasJogador2,
        int numeroRodada,
        int vidasEmDisputa
    ) {}
}

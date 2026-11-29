
package com.vintediferente.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.vintediferente.model.Conta;
import com.vintediferente.model.Partida;
import com.vintediferente.repository.ContaRepository;
import com.vintediferente.service.PartidaNotificacaoService;
import com.vintediferente.service.PartidaService;

import jakarta.servlet.http.HttpSession;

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
        HttpSession sessao
    ) {
        Conta conta = buscarContaDaSessao(sessao);

        String codigo = partidaService.criarPartida(conta);

        Partida partida = partidaService.buscarPartida(codigo);

        notificacaoService.enviarEstado(codigo, partida);

        return new CriarPartidaResposta(codigo);

    }

    public record SalaDisponivelResposta( String codigo,String criador) {}

    @PostMapping("/{codigo}/entrar")
    public PartidaNotificacaoService.EstadoPartida entrarPartida(
        @PathVariable String codigo,
        HttpSession sessao
    ) {
        Conta conta = buscarContaDaSessao(sessao);

        Partida partida = partidaService.entrarPartida(
            codigo,
            conta
        );

        notificacaoService.enviarEstado(codigo, partida);

        return notificacaoService.criarEstadoParaJogador(
            codigo,
            partida,
            partida.getJogador2()
        );
    }

    @GetMapping("/{codigo}")
    public PartidaNotificacaoService.EstadoPartida buscarPartida(
        @PathVariable String codigo,
        HttpSession sessao
    ) {
        Conta conta = buscarContaDaSessao(sessao);

        Partida partida = partidaService.buscarPartida(codigo);

        if (partida == null) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Partida não encontrada."
            );
        }

        boolean jogador1 =
            partida.getJogador1().getConta().getId().equals(conta.getId());

        boolean jogador2 =
            partida.getJogador2() != null
            && partida.getJogador2().getConta().getId().equals(conta.getId());

        if (!jogador1 && !jogador2) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Esta conta não pertence à partida."
            );
        }

        return notificacaoService.criarEstadoParaJogador(
            codigo,
            partida,
            jogador1 ? partida.getJogador1() : partida.getJogador2()
        );
    }

    private Conta buscarContaDaSessao(HttpSession sessao) {
        Long contaId = (Long) sessao.getAttribute("contaId");

        if (contaId == null) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Você precisa fazer login novamente."
            );
        }

        return contaRepository.findById(contaId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "A conta da sessão não foi encontrada."
            ));
    }

    public record CriarPartidaResposta(String codigo) {}

    @GetMapping("/disponiveis")
    public List<SalaDisponivelResposta> listarPartidasDisponiveis(
            HttpSession sessao) {

        buscarContaDaSessao(sessao);

        Map<String, Partida> partidas =
            partidaService.listarPartidasDisponiveis();

        List<SalaDisponivelResposta> salas = new ArrayList<>();

        partidas.forEach((codigo, partida) -> {
            String criador = partida.getJogador1()
                .getConta()
                .getNickname();

            salas.add(new SalaDisponivelResposta(
                codigo,
                criador
            ));
        });

        return salas;
    }
}

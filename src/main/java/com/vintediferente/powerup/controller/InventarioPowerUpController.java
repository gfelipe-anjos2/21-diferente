
package com.vintediferente.powerup.controller;

import java.util.List;
import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.vintediferente.conta.model.Conta;
import com.vintediferente.conta.repository.ContaRepository;
import com.vintediferente.jogador.model.Jogador;
import com.vintediferente.partida.model.Partida;
import com.vintediferente.partida.service.PartidaService;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/partidas")
public class InventarioPowerUpController {

    private final PartidaService partidaService;
    private final ContaRepository contaRepository;

    public InventarioPowerUpController(
            PartidaService partidaService,
            ContaRepository contaRepository) {

        this.partidaService = partidaService;
        this.contaRepository = contaRepository;
    }

    @GetMapping("/{codigo}/power-ups")
    public List<PowerUpResposta> listarPowerUps(
            @PathVariable String codigo,
            HttpSession sessao) {

        Object atributo = sessao.getAttribute("contaId");

        if (!(atributo instanceof Long contaId)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Faça login para consultar seus Power-Ups."
            );
        }

        Conta conta = contaRepository.findById(contaId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Conta não encontrada."
                ));

        Partida partida = partidaService.buscarPartida(codigo);

        if (partida == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Partida não encontrada."
            );
        }

        Jogador jogador = identificarJogador(partida, conta);

        return jogador.getPowerUps().stream()
                .map(powerUp -> new PowerUpResposta(
                        powerUp.getId(),
                        powerUp.getNome(),
                        powerUp.getDescricao(),
                        powerUp.getCodigoEfeito(),
                        powerUp.getCodigoAcao(),
                        powerUp.getValor()
                ))
                .toList();
    }

    private Jogador identificarJogador(
            Partida partida,
            Conta conta) {

        if (partida.getJogador1() != null
                && Objects.equals(
                        partida.getJogador1().getConta().getId(),
                        conta.getId())) {
            return partida.getJogador1();
        }

        if (partida.getJogador2() != null
                && Objects.equals(
                        partida.getJogador2().getConta().getId(),
                        conta.getId())) {
            return partida.getJogador2();
        }

        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Você não participa desta partida."
        );
    }

    public record PowerUpResposta(
            Long id,
            String nome,
            String descricao,
            int codigoEfeito,
            int codigoAcao,
            int valor
    ) {}
}

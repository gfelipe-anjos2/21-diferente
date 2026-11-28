
package com.vintediferente.service;

import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;

import com.vintediferente.factory.PowerUpFactory;
import com.vintediferente.model.Jogador;
import com.vintediferente.model.Partida;
import com.vintediferente.model.PowerUp;
import com.vintediferente.repository.PowerUpRepository;
import com.vintediferente.strategy.PowerUpStrategy;

@Service
public class PowerUpService {

    private final PowerUpRepository powerUpRepository;
    private final PowerUpFactory powerUpFactory;

    public PowerUpService(PowerUpRepository powerUpRepository) {
        this.powerUpRepository = powerUpRepository;
        this.powerUpFactory = new PowerUpFactory();
    }

    public List<PowerUp> listarTodos() {
        return powerUpRepository.findAll();
    }

    public String usarPowerUp(
        Long id,
        Partida partida,
        Jogador jogador
    ) {
        partida.isJogador1(jogador);

        PowerUp powerUp = null;

        for (PowerUp item : jogador.getPowerUps()) {
            if (Objects.equals(item.getId(), id)) {
                powerUp = item;
                break;
            }
        }

        if (powerUp == null) {
            throw new IllegalStateException(
                "O jogador não possui esse Power-Up."
            );
        }

        PowerUpStrategy estrategia =
            powerUpFactory.buscarEstrategia(powerUp);

        String resultado = estrategia.aplicar(
            powerUp,
            partida,
            jogador
        );

        jogador.removerPowerUp(id);

        return resultado;
    }
}

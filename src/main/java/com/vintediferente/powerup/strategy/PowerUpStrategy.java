
package com.vintediferente.powerup.strategy;

import org.springframework.stereotype.Component;

import com.vintediferente.jogador.model.Jogador;
import com.vintediferente.partida.model.Partida;
import com.vintediferente.powerup.model.PowerUp;

@Component
public interface PowerUpStrategy {

    String aplicar(
        PowerUp powerUp,
        Partida partida,
        Jogador jogador
    );
}

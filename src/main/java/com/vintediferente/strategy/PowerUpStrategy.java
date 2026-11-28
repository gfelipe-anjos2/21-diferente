
package com.vintediferente.strategy;

import com.vintediferente.model.Jogador;
import com.vintediferente.model.Partida;
import com.vintediferente.model.PowerUp;

public interface PowerUpStrategy {

    String aplicar(
        PowerUp powerUp,
        Partida partida,
        Jogador jogador
    );
}

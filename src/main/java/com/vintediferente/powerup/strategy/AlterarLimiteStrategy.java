
package com.vintediferente.powerup.strategy;
import org.springframework.stereotype.Component;

import com.vintediferente.jogador.model.Jogador;
import com.vintediferente.partida.model.Partida;
import com.vintediferente.powerup.model.PowerUp;


@Component
public class AlterarLimiteStrategy
        implements PowerUpStrategy {

    @Override
    public String aplicar(
        PowerUp powerUp,
        Partida partida,
        Jogador jogador
    ) {
        partida.getRodadaAtual().definirLimite(
            powerUp.getValor()
        );

        return "O limite da rodada foi alterado para "
            + powerUp.getValor() + ".";
    }
}


package com.vintediferente.strategy;

import com.vintediferente.model.Jogador;
import com.vintediferente.model.Partida;
import com.vintediferente.model.PowerUp;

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

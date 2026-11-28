
package com.vintediferente.strategy;

import com.vintediferente.model.Jogador;
import com.vintediferente.model.Partida;
import com.vintediferente.model.PowerUp;

public class AlterarVidasApostaStrategy
        implements PowerUpStrategy {

    @Override
    public String aplicar(
        PowerUp powerUp,
        Partida partida,
        Jogador jogador
    ) {
        partida.alterarVidasEmDisputa(powerUp.getValor());

        return "Quantidade de vidas em aposta alterada.";
    }
}

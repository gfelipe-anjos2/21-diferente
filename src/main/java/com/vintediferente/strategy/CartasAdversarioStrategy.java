
package com.vintediferente.strategy;

import com.vintediferente.model.*;
import com.vintediferente.enums.AcaoPowerUp;
import com.vintediferente.model.Jogador;
import com.vintediferente.model.Partida;
import com.vintediferente.model.PowerUp;

public class CartasAdversarioStrategy
        implements PowerUpStrategy {

    @Override
    public String aplicar(
        PowerUp powerUp,
        Partida partida,
        Jogador jogador
    ) {
        Jogador adversario = partida.getAdversario(jogador);

        AcaoPowerUp acao = AcaoPowerUp.buscarPorCodigo(
            powerUp.getCodigoAcao()
        );

        switch (acao) {

            case FORCAR_COMPRA_ADVERSARIO:
                Carta carta = partida.comprarCartaPara(adversario);

                if (carta == null) {
                    return "Não há cartas disponíveis no baralho.";
                }

                return "O adversário comprou uma carta.";

            case REMOVER_ULTIMA_CARTA_ADVERSARIO:
                try {
                    partida.removerUltimaCartaDoJogador(adversario);
                    return "A última carta do adversário foi removida.";
                } catch (IllegalStateException e) {
                    return "O adversário não possui cartas para remover.";
                }

            default:
                throw new IllegalArgumentException(
                    "Ação inválida para cartas do adversário."
                );
        }
    }
}

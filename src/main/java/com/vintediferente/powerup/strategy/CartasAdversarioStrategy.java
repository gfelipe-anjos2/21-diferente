
package com.vintediferente.powerup.strategy;

import org.springframework.stereotype.Component;

import com.vintediferente.carta.model.Carta;
import com.vintediferente.enums.powerup.AcaoPowerUp;
import com.vintediferente.jogador.model.Jogador;
import com.vintediferente.partida.model.Partida;
import com.vintediferente.powerup.model.PowerUp;

@Component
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

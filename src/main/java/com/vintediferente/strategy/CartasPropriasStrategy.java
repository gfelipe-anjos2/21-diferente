
package com.vintediferente.strategy;

import com.vintediferente.model.*;
import com.vintediferente.enums.AcaoPowerUp;
import com.vintediferente.model.Jogador;
import com.vintediferente.model.Partida;
import com.vintediferente.model.PowerUp;

public class CartasPropriasStrategy
        implements PowerUpStrategy {

    @Override
    public String aplicar(
        PowerUp powerUp,
        Partida partida,
        Jogador jogador
    ) {
        AcaoPowerUp acao = AcaoPowerUp.buscarPorCodigo(
            powerUp.getCodigoAcao()
        );

        switch (acao) {

            case COMPRAR_CARTA_ESPECIFICA:
                Carta especifica =
                    partida.comprarCartaEspecificaPara(
                        jogador,
                        powerUp.getValor()
                    );

                if (especifica == null) {
                    return "A carta desejada não está disponível.";
                }

                return "Carta específica comprada.";

            case COMPRAR_CARTA_MAIS_PROXIMA:
                Carta melhor =
                    partida.comprarCartaMaisProximaDoLimite(
                        jogador
                    );

                if (melhor == null) {
                    return "Não há cartas disponíveis que não ultrapassem o limite.";
                }

                return "Carta mais próxima do limite comprada.";

            case REMOVER_ULTIMA_CARTA_PROPRIA:
                try {
                    partida.removerUltimaCartaDoJogador(jogador);
                    return "Sua última carta foi removida.";
                } catch (IllegalStateException e) {
                    return "Você não possui cartas para remover.";
                }

            default:
                throw new IllegalArgumentException(
                    "Ação inválida para cartas próprias."
                );
        }
    }
}


package com.vintediferente.factory;

import java.util.Map;

import com.vintediferente.enums.AcaoPowerUp;
import com.vintediferente.enums.TipoEfeitoPowerUp;
import com.vintediferente.model.PowerUp;
import com.vintediferente.strategy.AlterarLimiteStrategy;
import com.vintediferente.strategy.AlterarVidasApostaStrategy;
import com.vintediferente.strategy.CartasAdversarioStrategy;
import com.vintediferente.strategy.CartasPropriasStrategy;
import com.vintediferente.strategy.PowerUpStrategy;

public class PowerUpFactory {

    private final Map<Integer, PowerUpStrategy> estrategias =
        Map.of(
            AcaoPowerUp.ALTERAR_APOSTA.getCodigo(),
            new AlterarVidasApostaStrategy(),

            AcaoPowerUp.COMPRAR_CARTA_ESPECIFICA.getCodigo(),
            new CartasPropriasStrategy(),

            AcaoPowerUp.COMPRAR_CARTA_MAIS_PROXIMA.getCodigo(),
            new CartasPropriasStrategy(),

            AcaoPowerUp.REMOVER_ULTIMA_CARTA_PROPRIA.getCodigo(),
            new CartasPropriasStrategy(),

            AcaoPowerUp.FORCAR_COMPRA_ADVERSARIO.getCodigo(),
            new CartasAdversarioStrategy(),

            AcaoPowerUp.REMOVER_ULTIMA_CARTA_ADVERSARIO.getCodigo(),
            new CartasAdversarioStrategy(),

            AcaoPowerUp.DEFINIR_LIMITE.getCodigo(),
            new AlterarLimiteStrategy()
        );

    public PowerUpStrategy buscarEstrategia(PowerUp powerUp) {

        TipoEfeitoPowerUp tipo =
            TipoEfeitoPowerUp.buscarPorCodigo(
                powerUp.getCodigoEfeito()
            );

        AcaoPowerUp acao =
            AcaoPowerUp.buscarPorCodigo(
                powerUp.getCodigoAcao()
            );

        boolean combinacaoValida =
            switch (acao) {
                case ALTERAR_APOSTA ->
                    tipo == TipoEfeitoPowerUp.VIDAS_APOSTA;

                case COMPRAR_CARTA_ESPECIFICA,
                     COMPRAR_CARTA_MAIS_PROXIMA,
                     REMOVER_ULTIMA_CARTA_PROPRIA ->
                    tipo == TipoEfeitoPowerUp.CARTAS_PROPRIAS;

                case FORCAR_COMPRA_ADVERSARIO,
                     REMOVER_ULTIMA_CARTA_ADVERSARIO ->
                    tipo == TipoEfeitoPowerUp.CARTAS_ADVERSARIO;

                case DEFINIR_LIMITE ->
                    tipo == TipoEfeitoPowerUp.LIMITE_RODADA;
            };

        if (!combinacaoValida) {
            throw new IllegalArgumentException(
                "A ação não corresponde à área de efeito."
            );
        }

        PowerUpStrategy estrategia =
            estrategias.get(powerUp.getCodigoAcao());

        if (estrategia == null) {
            throw new IllegalArgumentException(
                "Estratégia não encontrada."
            );
        }

        return estrategia;
    }
}

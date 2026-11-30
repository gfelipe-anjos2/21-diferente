package com.vintediferente.powerup.factory;

import java.util.Map;

import org.springframework.stereotype.Component;

import com.vintediferente.enums.powerup.AcaoPowerUp;
import com.vintediferente.enums.powerup.TipoEfeitoPowerUp;
import com.vintediferente.powerup.model.PowerUp;
import com.vintediferente.powerup.strategy.AlterarLimiteStrategy;
import com.vintediferente.powerup.strategy.AlterarVidasApostaStrategy;
import com.vintediferente.powerup.strategy.CartasAdversarioStrategy;
import com.vintediferente.powerup.strategy.CartasPropriasStrategy;
import com.vintediferente.powerup.strategy.PowerUpStrategy;

@Component
public class PowerUpFactory {

    private final Map<Integer, PowerUpStrategy> estrategias;

    public PowerUpFactory(
            AlterarVidasApostaStrategy alterarVidasApostaStrategy,
            CartasPropriasStrategy cartasPropriasStrategy,
            CartasAdversarioStrategy cartasAdversarioStrategy,
            AlterarLimiteStrategy alterarLimiteStrategy) {

        this.estrategias = Map.of(
            AcaoPowerUp.ALTERAR_APOSTA.getCodigo(),
            alterarVidasApostaStrategy,

            AcaoPowerUp.COMPRAR_CARTA_ESPECIFICA.getCodigo(),
            cartasPropriasStrategy,

            AcaoPowerUp.COMPRAR_CARTA_MAIS_PROXIMA.getCodigo(),
            cartasPropriasStrategy,

            AcaoPowerUp.REMOVER_ULTIMA_CARTA_PROPRIA.getCodigo(),
            cartasPropriasStrategy,

            AcaoPowerUp.FORCAR_COMPRA_ADVERSARIO.getCodigo(),
            cartasAdversarioStrategy,

            AcaoPowerUp.REMOVER_ULTIMA_CARTA_ADVERSARIO.getCodigo(),
            cartasAdversarioStrategy,

            AcaoPowerUp.DEFINIR_LIMITE.getCodigo(),
            alterarLimiteStrategy
        );
    }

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
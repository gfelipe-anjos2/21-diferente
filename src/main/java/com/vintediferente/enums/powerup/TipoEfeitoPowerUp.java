
package com.vintediferente.enums.powerup;

public enum TipoEfeitoPowerUp {

    VIDAS_APOSTA(1),
    CARTAS_PROPRIAS(2),
    CARTAS_ADVERSARIO(3),
    LIMITE_RODADA(4);

    private final int codigo;

    TipoEfeitoPowerUp(int codigo) {
        this.codigo = codigo;
    }

    public int getCodigo() {
        return codigo;
    }

    public static TipoEfeitoPowerUp buscarPorCodigo(int codigo) {
        for (TipoEfeitoPowerUp tipo : values()) {
            if (tipo.codigo == codigo) {
                return tipo;
            }
        }
        throw new IllegalArgumentException(
            "Código de efeito inválido: " + codigo
        );
    }
}

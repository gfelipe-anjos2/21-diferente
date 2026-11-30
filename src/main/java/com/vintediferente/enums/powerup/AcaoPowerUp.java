
package com.vintediferente.enums.powerup;

public enum AcaoPowerUp {

    ALTERAR_APOSTA(1),

    COMPRAR_CARTA_ESPECIFICA(2),
    COMPRAR_CARTA_MAIS_PROXIMA(3),
    REMOVER_ULTIMA_CARTA_PROPRIA(4),

    FORCAR_COMPRA_ADVERSARIO(5),
    REMOVER_ULTIMA_CARTA_ADVERSARIO(6),

    DEFINIR_LIMITE(7);

    private final int codigo;

    AcaoPowerUp(int codigo) {
        this.codigo = codigo;
    }

    public int getCodigo() {
        return codigo;
    }

    public static AcaoPowerUp buscarPorCodigo(int codigo) {
        for (AcaoPowerUp acao : values()) {
            if (acao.codigo == codigo) {
                return acao;
            }
        }

        throw new IllegalArgumentException(
            "Código de ação inválido: " + codigo
        );
    }
}

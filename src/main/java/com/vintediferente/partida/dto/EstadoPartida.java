package com.vintediferente.partida.dto;

import java.util.List;

public record EstadoPartida(
    String codigo,
    String status,
    String jogador1,
    String jogador2,
    int vidasJogador1,
    Integer vidasJogador2,
    int numeroRodada,
    int vidasEmDisputa,
    int limite,
    int pontosJogador1,
    int pontosJogador2,
    boolean vezJogador1,
    boolean souJogador1,
    List<CartaResposta> cartasJogador1,
    List<CartaResposta> cartasJogador2,
    ResultadoRodadaResposta resultadoRodada,
    String vencedorPartida,
    boolean aguardandoConfirmacaoResultado,
    boolean jogador1ConfirmouResultado,
    boolean jogador2ConfirmouResultado,
    String motivoFinalizacao,
    String jogadorDesconectado
) {}
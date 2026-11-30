package com.vintediferente.partida.dto;

public record ResultadoRodadaResposta(
    int numeroRodada,
    String vencedor,
    int pontosJogador1,
    int pontosJogador2,
    int vidasTransferidas,
    boolean partidaFinalizada
) {}
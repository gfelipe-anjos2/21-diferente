package com.vintediferente.partida.dto;

public record CartaResposta(
    Long id,
    String nome,
    Integer valor,
    boolean oculta
) {}
package com.vintediferente.carta.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vintediferente.carta.model.Carta;

public interface CartaRepository extends JpaRepository<Carta, Long> {
}
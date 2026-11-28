package com.vintediferente.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vintediferente.model.Carta;

public interface CartaRepository extends JpaRepository<Carta, Long> {
}
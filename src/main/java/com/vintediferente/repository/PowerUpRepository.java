package com.vintediferente.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vintediferente.model.PowerUp;

public interface PowerUpRepository
        extends JpaRepository<PowerUp, Long> {
}
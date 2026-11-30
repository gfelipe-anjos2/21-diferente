package com.vintediferente.powerup.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.vintediferente.powerup.model.PowerUp;

public interface PowerUpRepository
        extends JpaRepository<PowerUp, Long> {
}
package com.vintediferente.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.vintediferente.model.PowerUp;
import com.vintediferente.repository.PowerUpRepository;

@Service
public class PowerUpService {

    private final PowerUpRepository powerUpRepository;

    public PowerUpService(PowerUpRepository powerUpRepository) {
        this.powerUpRepository = powerUpRepository;
    }

    public List<PowerUp> listarTodos() {
        return powerUpRepository.findAll();
    }
}
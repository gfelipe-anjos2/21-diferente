package com.vintediferente.carta.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.vintediferente.carta.model.Carta;
import com.vintediferente.carta.repository.CartaRepository;

@Service
public class CartaService {

    private final CartaRepository cartaRepository;

    public CartaService(CartaRepository cartaRepository) {
        this.cartaRepository = cartaRepository;
    }

    public List<Carta> carregarCartas() {
        return new ArrayList<>(cartaRepository.findAll());
    }
}

package com.vintediferente.partida.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.vintediferente.carta.model.Carta;

public class Baralho {

    private final List<Carta> cartasOriginais;
    private final List<Carta> cartasDisponiveis;

    public Baralho(List<Carta> cartas) {

        if (cartas == null || cartas.isEmpty()) {
            throw new IllegalArgumentException(
                "O baralho precisa possuir cartas."
            );
        }

        this.cartasOriginais = new ArrayList<>(cartas);
        this.cartasDisponiveis = new ArrayList<>();
        
        iniciarNovaRodada();
    }

    public void iniciarNovaRodada() {
        cartasDisponiveis.clear();
        cartasDisponiveis.addAll(cartasOriginais);

        Collections.shuffle(cartasDisponiveis);
    }

    public Carta comprarCarta() {

        if (cartasDisponiveis.isEmpty()) {
            throw new IllegalStateException(
                "Não há cartas disponíveis."
            );
        }

        return cartasDisponiveis.remove(0);
    }

    public Carta comprarCartaEspecifica(int valor) {

        for (int i = 0; i < cartasDisponiveis.size(); i++) {

            Carta carta = cartasDisponiveis.get(i);

            if (carta.getValor() == valor) {
                return cartasDisponiveis.remove(i);
            }
        }

        return null;
    }

    public void devolverCarta(Carta carta) {

        if (carta == null) {
            throw new IllegalArgumentException(
                "A carta não pode ser nula."
            );
        }

        cartasDisponiveis.add(carta);
    }

    public int getQuantidadeDisponivel() {
        return cartasDisponiveis.size();
    }

    public List<Carta> getCartasDisponiveis() {
        return new ArrayList<>(cartasDisponiveis);
    }

    public boolean estaVazio() {
        return cartasDisponiveis.isEmpty();
    }

    public Carta retirarCarta(Carta carta) {

        if (carta == null) {
            return null;
        }

        boolean removida = cartasDisponiveis.remove(carta);

        return removida ? carta : null;
    }
}

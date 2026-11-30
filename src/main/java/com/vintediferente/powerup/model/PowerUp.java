package com.vintediferente.powerup.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "power_ups")
public class PowerUp {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, length = 255)
    private String descricao;

    @Column(nullable = false)
    private int codigoEfeito;

    @Column(nullable = false)
    private int codigoAcao;

    @Column(nullable = false)
    private int valor;

    protected PowerUp() {
    }

    public PowerUp(String nome,String descricao,int codigoEfeito,int codigoAcao,int valor) {
        this.nome = nome;
        this.descricao = descricao;
        this.codigoEfeito = codigoEfeito;
        this.codigoAcao = codigoAcao;
        this.valor = valor;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public int getCodigoEfeito() {
        return codigoEfeito;
    }
    public int getCodigoAcao() {
        return codigoAcao;
    }

    public int getValor() {
        return valor;
    }
}
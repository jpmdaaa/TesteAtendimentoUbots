package com.flowpay.atendimento.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
public class TimeDeAtendimento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;

    @OneToMany(mappedBy = "timeDeAtendimento", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Atendente> atendentes = new ArrayList<>();

    public TimeDeAtendimento() {
    }

    public TimeDeAtendimento(String nome) {
        this.nome = nome;
    }
    
    public void adicionarAtendente(Atendente atendente) {
        this.atendentes.add(atendente);
        atendente.setTimeDeAtendimento(this);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public List<Atendente> getAtendentes() {
        return atendentes;
    }

    public void setAtendentes(List<Atendente> atendentes) {
        this.atendentes = atendentes;
    }
}
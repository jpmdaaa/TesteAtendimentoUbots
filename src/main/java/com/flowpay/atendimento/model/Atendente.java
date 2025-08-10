package com.flowpay.atendimento.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Atendente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;

    @OneToMany(mappedBy = "atendente", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Solicitacao> atendimentos = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "time_id")
    @JsonIgnore
    private TimeDeAtendimento timeDeAtendimento;

    private static final int LIMITE = 3;

    public Atendente() {
    }

    public Atendente(String nome) {
        this.nome = nome;
    }

    public boolean podeAtender() {
        return this.atendimentos.size() < LIMITE;
    }

    public void adicionarSolicitacao(Solicitacao s) {
        if (podeAtender()) {
            this.atendimentos.add(s);
            s.setAtendente(this);
        }
    }

    public void encerrarAtendimento(Solicitacao s) {
        this.atendimentos.remove(s);
        s.setAtendente(null);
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

    public List<Solicitacao> getAtendimentos() {
        return atendimentos;
    }

    public void setAtendimentos(List<Solicitacao> atendimentos) {
        this.atendimentos = atendimentos;
    }

    public TimeDeAtendimento getTimeDeAtendimento() {
        return timeDeAtendimento;
    }

    public void setTimeDeAtendimento(TimeDeAtendimento timeDeAtendimento) {
        this.timeDeAtendimento = timeDeAtendimento;
    }
}
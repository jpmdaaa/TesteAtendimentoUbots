package com.flowpay.atendimento.service;

import com.flowpay.atendimento.model.*;
import com.flowpay.atendimento.repository.*;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
public class DistribuidorSolicitacoes {

    @Autowired
    private TimeDeAtendimentoRepository timeRepository;
    @Autowired
    private AtendenteRepository atendenteRepository;
    @Autowired
    private SolicitacaoRepository solicitacaoRepository;

    @PostConstruct
    @Transactional
    public void init() {
        if (timeRepository.count() == 0) {
            TimeDeAtendimento timeCartoes = new TimeDeAtendimento("Cartões");
            timeCartoes.adicionarAtendente(new Atendente("Ana"));
            timeCartoes.adicionarAtendente(new Atendente("Carlos"));

            TimeDeAtendimento timeEmprestimos = new TimeDeAtendimento("Empréstimos");
            timeEmprestimos.adicionarAtendente(new Atendente("Beatriz"));
            timeEmprestimos.adicionarAtendente(new Atendente("João"));

            TimeDeAtendimento timeOutros = new TimeDeAtendimento("Outros Assuntos");
            timeOutros.adicionarAtendente(new Atendente("Eduardo"));
            timeOutros.adicionarAtendente(new Atendente("Lucia"));

            timeRepository.saveAll(List.of(timeCartoes, timeEmprestimos, timeOutros));
        }
    }

    @Transactional
    public void processarSolicitacao(Solicitacao solicitacao) {
        String assunto = solicitacao.getAssunto().toLowerCase();
        String nomeTime;

        if (assunto.contains("cartão")) {
            nomeTime = "Cartões";
        } else if (assunto.contains("empréstimo")) {
            nomeTime = "Empréstimos";
        } else {
            nomeTime = "Outros Assuntos";
        }

        solicitacaoRepository.save(solicitacao);
        distribuirDaFila(nomeTime);
    }

    @Transactional
    public void distribuirDaFila(String nomeTime) {
        timeRepository.findByNome(nomeTime).ifPresent(time -> {
            List<Solicitacao> fila = solicitacaoRepository.findByAtendenteIsNull();
            for (Solicitacao s : fila) {
                for (Atendente a : time.getAtendentes()) {
                    if (a.podeAtender()) {
                        a.adicionarSolicitacao(s);
                        atendenteRepository.save(a);
                        break; 
                    }
                }
            }
        });
    }
    
    public List<TimeDeAtendimento> getTimes() {
        return timeRepository.findAll();
    }
    
    @Transactional
    public void finalizarAtendimento(String nomeAtendente, Solicitacao solicitacaoParaEncerrar) {
        atendenteRepository.findByNomeIgnoreCase(nomeAtendente).ifPresent(atendente -> {
            Optional<Solicitacao> solicitacaoRealOpt = atendente.getAtendimentos().stream()
                    .filter(s -> s.getCliente().equals(solicitacaoParaEncerrar.getCliente())
                            && s.getAssunto().equals(solicitacaoParaEncerrar.getAssunto()))
                    .findFirst();

            solicitacaoRealOpt.ifPresent(solicitacaoReal -> {
                solicitacaoRepository.delete(solicitacaoReal);
                String nomeTime = atendente.getTimeDeAtendimento().getNome();
                distribuirDaFila(nomeTime);
            });
        });
    }
}
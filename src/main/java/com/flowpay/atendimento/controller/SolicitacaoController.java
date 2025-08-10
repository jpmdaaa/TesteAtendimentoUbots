package com.flowpay.atendimento.controller;

import com.flowpay.atendimento.dto.SolicitacaoDTO;
import com.flowpay.atendimento.model.Atendente;
import com.flowpay.atendimento.model.Solicitacao;
import com.flowpay.atendimento.model.TimeDeAtendimento;
import com.flowpay.atendimento.repository.SolicitacaoRepository;
import com.flowpay.atendimento.service.DistribuidorSolicitacoes;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/solicitacoes")
public class SolicitacaoController {

    @Autowired
    private DistribuidorSolicitacoes distribuidor;

    @Autowired
    private SolicitacaoRepository solicitacaoRepository;

    @PostMapping
    public String criarSolicitacao(@RequestBody SolicitacaoDTO dto) {
        Solicitacao solicitacao = new Solicitacao(dto.getCliente(), dto.getAssunto());
        distribuidor.processarSolicitacao(solicitacao);
        return "Solicitação recebida com sucesso!";
    }

    @GetMapping("/fila")
    public List<String> listarFilas() {
        return solicitacaoRepository.findByAtendenteIsNull().stream()
                .map(s -> s.getCliente() + " - " + s.getAssunto())
                .collect(Collectors.toList());
    }

    @GetMapping("/atendentes")
    public Map<String, Map<String, List<String>>> listarAtendentes() {
        Map<String, Map<String, List<String>>> status = new HashMap<>();
        List<TimeDeAtendimento> times = distribuidor.getTimes();

        for (TimeDeAtendimento time : times) {
            Map<String, List<String>> atendentesMap = new HashMap<>();
            for (Atendente a : time.getAtendentes()) {
                List<String> atendimentosStr = new ArrayList<>();
                for (Solicitacao s : a.getAtendimentos()) {
                    atendimentosStr.add(s.getCliente() + " - " + s.getAssunto());
                }
                atendentesMap.put(a.getNome(), atendimentosStr);
            }
            status.put(time.getNome(), atendentesMap);
        }
        return status;
    }

    @PostMapping("/atendentes/{nomeAtendente}/encerrar")
    public String encerrarAtendimento(@PathVariable String nomeAtendente, @RequestBody SolicitacaoDTO dto) {
        distribuidor.finalizarAtendimento(nomeAtendente, new Solicitacao(dto.getCliente(), dto.getAssunto()));
        return "Atendimento finalizado para " + nomeAtendente;
    }
}
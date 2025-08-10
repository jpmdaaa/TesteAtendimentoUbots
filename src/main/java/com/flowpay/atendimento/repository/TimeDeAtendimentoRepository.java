package com.flowpay.atendimento.repository;

import com.flowpay.atendimento.model.TimeDeAtendimento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TimeDeAtendimentoRepository extends JpaRepository<TimeDeAtendimento, Long> {
    Optional<TimeDeAtendimento> findByNome(String nome);
}
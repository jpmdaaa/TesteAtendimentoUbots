package com.flowpay.atendimento.repository;

import com.flowpay.atendimento.model.Atendente;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AtendenteRepository extends JpaRepository<Atendente, Long> {
    Optional<Atendente> findByNomeIgnoreCase(String nome);
}
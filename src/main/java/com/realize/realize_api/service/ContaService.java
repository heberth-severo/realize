package com.realize.realize_api.service;

import com.realize.realize_api.domain.Conta;
import com.realize.realize_api.dto.ContaRequest;
import com.realize.realize_api.dto.ContaResponse;
import com.realize.realize_api.exception.ResourceNotFoundException;
import com.realize.realize_api.repository.ContaRepository;
import com.realize.realize_api.specification.ContaSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ContaService {

    private final ContaRepository accountRepository;

    @Transactional(readOnly = true)
    public List<ContaResponse> findAll() {
        return findAll(null, null, null);
    }

    @Transactional(readOnly = true)
    public List<ContaResponse> findAll(String name, java.math.BigDecimal minBalance, java.math.BigDecimal maxBalance) {
        var spec = ContaSpecification.withFilters(name, minBalance, maxBalance);
        return accountRepository.findAll(spec, Sort.by("nome")).stream()
                .map(ContaResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ContaResponse findByUuid(UUID uuid) {
        Conta account = accountRepository.findByUuid(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("Conta não encontrada: " + uuid));
        return ContaResponse.from(account);
    }

    @Transactional
    public ContaResponse create(ContaRequest request) {
        Conta account = new Conta(request.nome(), request.saldoInicial());
        account = accountRepository.save(account);
        return ContaResponse.from(account);
    }

    @Transactional(readOnly = true)
    public Conta getEntityByUuid(UUID uuid) {
        return accountRepository.findByUuid(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("Conta não encontrada: " + uuid));
    }
}

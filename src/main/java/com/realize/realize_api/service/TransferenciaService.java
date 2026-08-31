package com.realize.realize_api.service;

import com.realize.realize_api.domain.Conta;
import com.realize.realize_api.domain.Transferencia;
import com.realize.realize_api.dto.MovimentacaoResponse;
import com.realize.realize_api.dto.TransferenciaRequest;
import com.realize.realize_api.dto.TransferenciaResponse;
import com.realize.realize_api.event.TransferCompletedEvent;
import com.realize.realize_api.exception.BusinessException;
import com.realize.realize_api.exception.ResourceNotFoundException;
import com.realize.realize_api.repository.ContaRepository;
import com.realize.realize_api.repository.TransferenciaRepository;
import com.realize.realize_api.specification.TransferenciaSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransferenciaService {

    private final ContaRepository accountRepository;
    private final TransferenciaRepository transferRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public TransferenciaResponse transfer(TransferenciaRequest request) {
        if (request.contaOrigemUuid().equals(request.contaDestinoUuid())) {
            throw new BusinessException("Conta de origem e destino não podem ser iguais.");
        }

        Conta from = accountRepository.findByUuid(request.contaOrigemUuid())
                .orElseThrow(() -> new ResourceNotFoundException("Conta de origem não encontrada: " + request.contaOrigemUuid()));
        Conta to = accountRepository.findByUuid(request.contaDestinoUuid())
                .orElseThrow(() -> new ResourceNotFoundException("Conta de destino não encontrada: " + request.contaDestinoUuid()));

        from = accountRepository.findByIdForUpdate(from.getId()).orElseThrow();
        to = accountRepository.findByIdForUpdate(to.getId()).orElseThrow();

        BigDecimal amount = request.valor();
        if (from.getSaldo().compareTo(amount) < 0) {
            throw new BusinessException("Saldo insuficiente na conta de origem.");
        }

        from.setSaldo(from.getSaldo().subtract(amount));
        to.setSaldo(to.getSaldo().add(amount));
        accountRepository.save(from);
        accountRepository.save(to);

        Transferencia transfer = new Transferencia(from, to, amount);
        transfer = transferRepository.save(transfer);

        eventPublisher.publishEvent(new TransferCompletedEvent(transfer));

        return TransferenciaResponse.from(transfer);
    }

    @Transactional(readOnly = true)
    public List<TransferenciaResponse> listByAccount(UUID accountUuid) {
        if (accountRepository.findByUuid(accountUuid).isEmpty()) {
            throw new ResourceNotFoundException("Conta não encontrada: " + accountUuid);
        }
        var spec = TransferenciaSpecification.withAccountUuid(accountUuid);
        return transferRepository.findAll(spec, Sort.by(Sort.Direction.DESC, "criadoEm")).stream()
                .map(TransferenciaResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<MovimentacaoResponse> listMovementsByAccount(UUID accountUuid) {
        if (accountRepository.findByUuid(accountUuid).isEmpty()) {
            throw new ResourceNotFoundException("Conta não encontrada: " + accountUuid);
        }
        var spec = TransferenciaSpecification.withAccountUuid(accountUuid);
        return transferRepository.findAll(spec, Sort.by(Sort.Direction.DESC, "criadoEm")).stream()
                .flatMap(t -> {
                    if (t.getContaOrigem().getUuid().equals(accountUuid)) {
                        return List.of(new MovimentacaoResponse(
                                t.getUuid(), "SAIDA", t.getContaDestino().getUuid(), t.getContaDestino().getNome(),
                                t.getValor().negate(), t.getCriadoEm())).stream();
                    } else {
                        return List.of(new MovimentacaoResponse(
                                t.getUuid(), "ENTRADA", t.getContaOrigem().getUuid(), t.getContaOrigem().getNome(),
                                t.getValor(), t.getCriadoEm())).stream();
                    }
                })
                .toList();
    }
}

package com.realize.realize_api.service;

import com.realize.realize_api.domain.Conta;
import com.realize.realize_api.domain.Notificacao;
import com.realize.realize_api.domain.Transferencia;
import com.realize.realize_api.event.TransferCompletedEvent;
import com.realize.realize_api.repository.NotificacaoRepository;
import com.realize.realize_api.specification.NotificacaoSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NotificacaoService {

    private final NotificacaoRepository notificationRepository;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void onTransferCompleted(TransferCompletedEvent event) {
        notifyTransferCompleted(event.transfer());
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void notifyTransferCompleted(Transferencia transfer) {
        Conta from = transfer.getContaOrigem();
        Conta to = transfer.getContaDestino();
        BigDecimal amount = transfer.getValor();

        String messageOut = String.format(
                "Transferência enviada: R$ %s para %s (conta %s).",
                amount, to.getNome(), to.getUuid()
        );
        String messageIn = String.format(
                "Transferência recebida: R$ %s de %s (conta %s).",
                amount, from.getNome(), from.getUuid()
        );

        notificationRepository.save(new Notificacao(transfer, from, messageOut));
        notificationRepository.save(new Notificacao(transfer, to, messageIn));
    }

    @Transactional(readOnly = true)
    public List<Notificacao> findByAccountUuid(UUID accountUuid) {
        var spec = NotificacaoSpecification.withAccountUuid(accountUuid);
        return notificationRepository.findAll(spec, Sort.by(Sort.Direction.DESC, "enviadoEm"));
    }
}

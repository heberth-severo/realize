package com.realize.realize_api.service;

import com.realize.realize_api.domain.Conta;
import com.realize.realize_api.domain.Transferencia;
import com.realize.realize_api.dto.TransferenciaRequest;
import com.realize.realize_api.event.TransferCompletedEvent;
import com.realize.realize_api.exception.BusinessException;
import com.realize.realize_api.exception.ResourceNotFoundException;
import com.realize.realize_api.repository.ContaRepository;
import com.realize.realize_api.repository.TransferenciaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    private static final UUID UUID_FROM = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID UUID_TO = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final UUID UUID_TRANSFER = UUID.fromString("00000000-0000-0000-0000-000000000010");
    private static final UUID UUID_ACCOUNT = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID UUID_999 = UUID.fromString("00000000-0000-0000-0000-000000000999");

    @Mock
    private ContaRepository accountRepository;

    @Mock
    private TransferenciaRepository transferRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private TransferenciaService transferService;

    @Test
    void transfer_quandoContasValidas_executaTransferencia() {
        Conta from = new Conta("Stephen Curry", new BigDecimal("1000"));
        from.setId(1L);
        from.setUuid(UUID_FROM);
        Conta to = new Conta("Tom Brady", new BigDecimal("500"));
        to.setId(2L);
        to.setUuid(UUID_TO);

        when(accountRepository.findByUuid(UUID_FROM)).thenReturn(Optional.of(from));
        when(accountRepository.findByUuid(UUID_TO)).thenReturn(Optional.of(to));
        when(accountRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(from));
        when(accountRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(to));

        Transferencia saved = new Transferencia(from, to, new BigDecimal("100"));
        saved.setId(10L);
        saved.setUuid(UUID_TRANSFER);
        when(transferRepository.save(any(Transferencia.class))).thenReturn(saved);

        TransferenciaRequest request = new TransferenciaRequest(UUID_FROM, UUID_TO, new BigDecimal("100"));
        var result = transferService.transfer(request);

        assertThat(result.uuid()).isEqualTo(UUID_TRANSFER);
        assertThat(result.contaOrigemUuid()).isEqualTo(UUID_FROM);
        assertThat(result.contaDestinoUuid()).isEqualTo(UUID_TO);
        assertThat(result.valor()).isEqualByComparingTo("100");
        assertThat(from.getSaldo()).isEqualByComparingTo("900");
        assertThat(to.getSaldo()).isEqualByComparingTo("600");
        verify(accountRepository).save(from);
        verify(accountRepository).save(to);
        verify(eventPublisher).publishEvent(any(TransferCompletedEvent.class));
    }

    @Test
    void transfer_quandoMesmaConta_lancaBusinessException() {
        TransferenciaRequest request = new TransferenciaRequest(UUID_FROM, UUID_FROM, new BigDecimal("10"));

        assertThatThrownBy(() -> transferService.transfer(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("não podem ser iguais");
        verify(transferRepository, never()).save(any());
    }

    @Test
    void transfer_quandoSaldoInsuficiente_lancaBusinessException() {
        Conta from = new Conta("Stephen Curry", new BigDecimal("50"));
        from.setId(1L);
        from.setUuid(UUID_FROM);
        Conta to = new Conta("Tom Brady", new BigDecimal("100"));
        to.setId(2L);
        to.setUuid(UUID_TO);
        when(accountRepository.findByUuid(UUID_FROM)).thenReturn(Optional.of(from));
        when(accountRepository.findByUuid(UUID_TO)).thenReturn(Optional.of(to));
        when(accountRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(from));
        when(accountRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(to));

        TransferenciaRequest request = new TransferenciaRequest(UUID_FROM, UUID_TO, new BigDecimal("100"));

        assertThatThrownBy(() -> transferService.transfer(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Saldo insuficiente");
        verify(transferRepository, never()).save(any());
    }

    @Test
    void transfer_quandoContaOrigemNaoExiste_lancaResourceNotFoundException() {
        when(accountRepository.findByUuid(UUID_999)).thenReturn(Optional.empty());
        TransferenciaRequest request = new TransferenciaRequest(UUID_999, UUID_TO, new BigDecimal("10"));

        assertThatThrownBy(() -> transferService.transfer(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("origem");
    }

    @Test
    void listByAccount_quandoContaExiste_retornaTransferencias() {
        Conta from = new Conta("A", BigDecimal.ONE);
        from.setId(1L);
        from.setUuid(UUID_FROM);
        Conta to = new Conta("B", BigDecimal.ONE);
        to.setId(2L);
        to.setUuid(UUID_TO);
        Transferencia t = new Transferencia(from, to, new BigDecimal("50"));
        t.setId(1L);
        t.setUuid(UUID_TRANSFER);
        when(accountRepository.findByUuid(UUID_ACCOUNT)).thenReturn(Optional.of(from));
        when(transferRepository.findAll(any(Specification.class), any(Sort.class))).thenReturn(List.of(t));

        var result = transferService.listByAccount(UUID_ACCOUNT);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).contaOrigemUuid()).isEqualTo(UUID_FROM);
        assertThat(result.get(0).contaDestinoUuid()).isEqualTo(UUID_TO);
        verify(transferRepository).findAll(any(Specification.class), any(Sort.class));
    }

    @Test
    void listByAccount_quandoContaNaoExiste_lancaResourceNotFoundException() {
        when(accountRepository.findByUuid(UUID_999)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> transferService.listByAccount(UUID_999))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}

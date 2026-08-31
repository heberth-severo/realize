package com.realize.realize_api.service;

import com.realize.realize_api.domain.Conta;
import com.realize.realize_api.domain.Notificacao;
import com.realize.realize_api.domain.Transferencia;
import com.realize.realize_api.repository.NotificacaoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    private static final UUID UUID_ACCOUNT = UUID.fromString("00000000-0000-0000-0000-000000000001");

    @Mock
    private NotificacaoRepository notificationRepository;

    @InjectMocks
    private NotificacaoService notificationService;

    @Test
    void notifyTransferCompleted_persisteDuasNotificacoes() {
        Conta from = new Conta("Stephen Curry", BigDecimal.ZERO);
        from.setId(1L);
        from.setUuid(UUID.fromString("00000000-0000-0000-0000-000000000001"));
        Conta to = new Conta("Tom Brady", BigDecimal.ZERO);
        to.setId(2L);
        to.setUuid(UUID.fromString("00000000-0000-0000-0000-000000000002"));
        Transferencia transfer = new Transferencia(from, to, new BigDecimal("100"));
        transfer.setId(1L);
        transfer.setUuid(UUID.fromString("00000000-0000-0000-0000-000000000010"));
        when(notificationRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        notificationService.notifyTransferCompleted(transfer);

        ArgumentCaptor<Notificacao> captor =
                ArgumentCaptor.forClass(Notificacao.class);
        verify(notificationRepository, times(2)).save(captor.capture());
        List<Notificacao> saved = captor.getAllValues();
        assertThat(saved.get(0).getMensagem()).contains("enviada").contains("Tom Brady");
        assertThat(saved.get(1).getMensagem()).contains("recebida").contains("Stephen Curry");
    }

    @Test
    void findByAccountUuid_retornaNotificacoesOrdenadas() {
        when(notificationRepository.findAll(any(Specification.class), any(Sort.class))).thenReturn(List.of());

        var result = notificationService.findByAccountUuid(UUID_ACCOUNT);

        assertThat(result).isEmpty();
        verify(notificationRepository).findAll(any(Specification.class), any(Sort.class));
    }
}

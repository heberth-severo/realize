package com.realize.realize_api.controller;

import com.realize.realize_api.constant.ApiPaths;
import com.realize.realize_api.dto.TransferenciaResponse;
import com.realize.realize_api.exception.BusinessException;
import com.realize.realize_api.service.TransferenciaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransferenciaController.class)
class TransferControllerTest {

    private static final UUID UUID_FROM = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID UUID_TO = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final UUID UUID_TRANSFER = UUID.fromString("00000000-0000-0000-0000-000000000010");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TransferenciaService transferService;

    @Test
    void transfer_comDadosValidos_retorna200() throws Exception {
        String body = "{\"contaOrigemUuid\":\"00000000-0000-0000-0000-000000000001\",\"contaDestinoUuid\":\"00000000-0000-0000-0000-000000000002\",\"valor\":100.00}";
        when(transferService.transfer(any())).thenReturn(
                new TransferenciaResponse(UUID_TRANSFER, UUID_FROM, UUID_TO, new BigDecimal("100"), Instant.now())
        );

        mockMvc.perform(post(ApiPaths.PATH_TRANSFERENCIAS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uuid").value(UUID_TRANSFER.toString()))
                .andExpect(jsonPath("$.contaOrigemUuid").value(UUID_FROM.toString()))
                .andExpect(jsonPath("$.contaDestinoUuid").value(UUID_TO.toString()))
                .andExpect(jsonPath("$.valor").value(100));
        verify(transferService).transfer(any());
    }

    @Test
    void transfer_saldoInsuficiente_retorna422() throws Exception {
        String body = "{\"contaOrigemUuid\":\"00000000-0000-0000-0000-000000000001\",\"contaDestinoUuid\":\"00000000-0000-0000-0000-000000000002\",\"valor\":99999.00}";
        when(transferService.transfer(any())).thenThrow(new BusinessException("Saldo insuficiente na conta de origem."));

        mockMvc.perform(post(ApiPaths.PATH_TRANSFERENCIAS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void listByAccount_retorna200() throws Exception {
        when(transferService.listByAccount(UUID_FROM)).thenReturn(List.of(
                new TransferenciaResponse(UUID_TRANSFER, UUID_FROM, UUID_TO, new BigDecimal("50"), Instant.now())
        ));

        mockMvc.perform(get(ApiPaths.PATH_TRANSFERENCIAS + "/" + ApiPaths.SEGMENT_CONTA + "/" + UUID_FROM))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].contaOrigemUuid").value(UUID_FROM.toString()))
                .andExpect(jsonPath("$[0].contaDestinoUuid").value(UUID_TO.toString()));
        verify(transferService).listByAccount(UUID_FROM);
    }
}

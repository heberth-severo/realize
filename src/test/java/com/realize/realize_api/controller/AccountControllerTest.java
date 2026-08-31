package com.realize.realize_api.controller;

import com.realize.realize_api.constant.ApiPaths;
import com.realize.realize_api.dto.ContaResponse;
import com.realize.realize_api.dto.MovimentacaoResponse;
import com.realize.realize_api.exception.ResourceNotFoundException;
import com.realize.realize_api.service.ContaService;
import com.realize.realize_api.service.TransferenciaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ContaController.class)
class AccountControllerTest {

    private static final UUID UUID_1 = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final UUID UUID_2 = UUID.fromString("00000000-0000-0000-0000-000000000002");
    private static final UUID UUID_3 = UUID.fromString("00000000-0000-0000-0000-000000000003");
    private static final UUID UUID_999 = UUID.fromString("00000000-0000-0000-0000-000000000999");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ContaService accountService;

    @MockitoBean
    private TransferenciaService transferService;

    @Test
    void findAll_retorna200ELista() throws Exception {
        when(accountService.findAll()).thenReturn(List.of(
                new ContaResponse(UUID_1, "Stephen Curry", new BigDecimal("1000"))
        ));

        mockMvc.perform(get(ApiPaths.PATH_CONTAS))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].uuid").value(UUID_1.toString()))
                .andExpect(jsonPath("$[0].nome").value("Stephen Curry"))
                .andExpect(jsonPath("$[0].saldo").value(1000));
    }

    @Test
    void findByUuid_quandoExiste_retorna200() throws Exception {
        when(accountService.findByUuid(UUID_1)).thenReturn(new ContaResponse(UUID_1, "Stephen Curry", new BigDecimal("500")));

        mockMvc.perform(get(ApiPaths.PATH_CONTAS + "/" + UUID_1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uuid").value(UUID_1.toString()))
                .andExpect(jsonPath("$.nome").value("Stephen Curry"));
    }

    @Test
    void findByUuid_quandoNaoExiste_retorna404() throws Exception {
        when(accountService.findByUuid(UUID_999)).thenThrow(new ResourceNotFoundException("Conta não encontrada: " + UUID_999));

        mockMvc.perform(get(ApiPaths.PATH_CONTAS + "/" + UUID_999))
                .andExpect(status().isNotFound());
    }

    @Test
    void create_comDadosValidos_retorna201() throws Exception {
        String body = "{\"nome\":\"Michael Jordan\",\"saldoInicial\":200.00}";
        when(accountService.create(any())).thenReturn(new ContaResponse(UUID_3, "Michael Jordan", new BigDecimal("200")));

        mockMvc.perform(post(ApiPaths.PATH_CONTAS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.uuid").value(UUID_3.toString()))
                .andExpect(jsonPath("$.nome").value("Michael Jordan"));
        verify(accountService).create(any());
    }

    @Test
    void getMovements_retorna200() throws Exception {
        when(transferService.listMovementsByAccount(UUID_1)).thenReturn(List.of(
                new MovimentacaoResponse(UUID_1, "SAIDA", UUID_2, "Tom Brady", new BigDecimal("-50"), java.time.Instant.now())
        ));

        mockMvc.perform(get(ApiPaths.PATH_CONTAS + "/" + UUID_1 + "/" + ApiPaths.SEGMENT_MOVIMENTACOES))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tipo").value("SAIDA"))
                .andExpect(jsonPath("$[0].valor").value(-50));
        verify(transferService).listMovementsByAccount(UUID_1);
    }
}

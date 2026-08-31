package com.realize.realize_api.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record MovimentacaoResponse(
        UUID transferenciaUuid,
        String tipo,
        UUID contaRelacionadaUuid,
        String nomeContaRelacionada,
        BigDecimal valor,
        Instant criadoEm
) {
}

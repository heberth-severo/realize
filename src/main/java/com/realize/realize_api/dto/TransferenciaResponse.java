package com.realize.realize_api.dto;

import com.realize.realize_api.domain.Transferencia;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransferenciaResponse(
        UUID uuid,
        UUID contaOrigemUuid,
        UUID contaDestinoUuid,
        BigDecimal valor,
        Instant criadoEm
) {

    public static TransferenciaResponse from(Transferencia transfer) {
        return new TransferenciaResponse(
                transfer.getUuid(),
                transfer.getContaOrigem().getUuid(),
                transfer.getContaDestino().getUuid(),
                transfer.getValor(),
                transfer.getCriadoEm()
        );
    }
}

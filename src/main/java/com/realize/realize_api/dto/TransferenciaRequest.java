package com.realize.realize_api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.UUID;

public record TransferenciaRequest(
        @NotNull(message = "UUID da conta de origem é obrigatório")
        UUID contaOrigemUuid,

        @NotNull(message = "UUID da conta de destino é obrigatório")
        UUID contaDestinoUuid,

        @NotNull(message = "Valor é obrigatório")
        @Positive(message = "Valor deve ser positivo")
        BigDecimal valor
) {
}

package com.realize.realize_api.dto;

import com.realize.realize_api.domain.Conta;

import java.math.BigDecimal;
import java.util.UUID;

public record ContaResponse(UUID uuid, String nome, BigDecimal saldo) {

    public static ContaResponse from(Conta account) {
        return new ContaResponse(
                account.getUuid(),
                account.getNome(),
                account.getSaldo()
        );
    }
}

package com.realize.realize_api.specification;

import com.realize.realize_api.domain.Transferencia;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

public final class TransferenciaSpecification {

    private TransferenciaSpecification() {
    }

    public static Specification<Transferencia> withAccountUuid(UUID accountUuid) {
        if (accountUuid == null) {
            return (root, query, cb) -> cb.conjunction();
        }
        return (root, query, cb) -> {
            if (query.getResultType() != Long.class && query.getResultType() != long.class) {
                root.fetch("contaOrigem", JoinType.LEFT);
                root.fetch("contaDestino", JoinType.LEFT);
            }
            return cb.or(
                    cb.equal(root.get("contaOrigem").get("uuid"), accountUuid),
                    cb.equal(root.get("contaDestino").get("uuid"), accountUuid)
            );
        };
    }
}

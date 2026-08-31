package com.realize.realize_api.specification;

import com.realize.realize_api.domain.Notificacao;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.util.UUID;

public final class NotificacaoSpecification {

    private NotificacaoSpecification() {
    }

    public static Specification<Notificacao> withAccountUuid(UUID accountUuid) {
        if (accountUuid == null) {
            return (root, query, cb) -> cb.conjunction();
        }
        return (root, query, cb) -> {
            if (query.getResultType() != Long.class && query.getResultType() != long.class) {
                root.fetch("transferencia", JoinType.LEFT);
                root.fetch("conta", JoinType.LEFT);
            }
            return cb.equal(root.get("conta").get("uuid"), accountUuid);
        };
    }
}

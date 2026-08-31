package com.realize.realize_api.specification;

import com.realize.realize_api.domain.Conta;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public final class ContaSpecification {

    private ContaSpecification() {
    }

    public static Specification<Conta> nameContains(String name) {
        if (name == null || name.isBlank()) {
            return (root, query, cb) -> cb.conjunction();
        }
        String pattern = "%" + name.trim().toLowerCase() + "%";
        return (root, query, cb) -> cb.like(cb.lower(root.get("nome")), pattern);
    }

    public static Specification<Conta> balanceGreaterThanOrEqual(BigDecimal min) {
        if (min == null) {
            return (root, query, cb) -> cb.conjunction();
        }
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("saldo"), min);
    }

    public static Specification<Conta> balanceLessThanOrEqual(BigDecimal max) {
        if (max == null) {
            return (root, query, cb) -> cb.conjunction();
        }
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("saldo"), max);
    }

    public static Specification<Conta> withFilters(String name, BigDecimal minBalance, BigDecimal maxBalance) {
        return nameContains(name)
                .and(balanceGreaterThanOrEqual(minBalance))
                .and(balanceLessThanOrEqual(maxBalance));
    }
}

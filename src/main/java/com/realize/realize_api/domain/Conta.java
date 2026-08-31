package com.realize.realize_api.domain;

import com.realize.realize_api.constant.ColumnNames;
import com.realize.realize_api.constant.TableNames;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = TableNames.CONTAS, indexes = @Index(columnList = ColumnNames.UUID, unique = true))
@Getter
@Setter
@NoArgsConstructor
public class Conta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(name = ColumnNames.UUID, nullable = false, unique = true, updatable = false, length = 36)
    private UUID uuid;

    @NotBlank
    @Column(nullable = false)
    private String nome;

    @NotNull
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal saldo = BigDecimal.ZERO;

    @Version
    private Long version;

    @OneToMany(mappedBy = "contaOrigem", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Transferencia> transfersOut = new ArrayList<>();

    @OneToMany(mappedBy = "contaDestino", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Transferencia> transfersIn = new ArrayList<>();

    @PrePersist
    protected void onPrePersist() {
        if (uuid == null) {
            uuid = UUID.randomUUID();
        }
    }

    public Conta(String name, BigDecimal balance) {
        this.nome = name;
        this.saldo = balance != null ? balance : BigDecimal.ZERO;
    }
}

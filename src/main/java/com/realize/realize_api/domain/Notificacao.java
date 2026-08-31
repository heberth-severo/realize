package com.realize.realize_api.domain;

import com.realize.realize_api.constant.ColumnNames;
import com.realize.realize_api.constant.TableNames;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = TableNames.NOTIFICACOES, indexes = @Index(columnList = ColumnNames.UUID, unique = true))
@Getter
@Setter
@NoArgsConstructor
public class Notificacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(name = ColumnNames.UUID, nullable = false, unique = true, updatable = false, length = 36)
    private UUID uuid;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = ColumnNames.TRANSFERENCIA_ID, nullable = false)
    private Transferencia transferencia;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = ColumnNames.CONTA_ID, nullable = false)
    private Conta conta;

    @Column(nullable = false)
    private String mensagem;

    @Column(nullable = false, updatable = false)
    private Instant enviadoEm = Instant.now();

    @PrePersist
    protected void onPrePersist() {
        if (uuid == null) {
            uuid = UUID.randomUUID();
        }
    }

    public Notificacao(Transferencia transfer, Conta account, String message) {
        this.transferencia = transfer;
        this.conta = account;
        this.mensagem = message;
    }
}

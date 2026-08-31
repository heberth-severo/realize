package com.realize.realize_api.event;

import com.realize.realize_api.domain.Transferencia;

public record TransferCompletedEvent(Transferencia transfer) {
}

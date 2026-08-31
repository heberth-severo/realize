package com.realize.realize_api.controller;

import com.realize.realize_api.constant.ApiPaths;
import com.realize.realize_api.dto.TransferenciaRequest;
import com.realize.realize_api.dto.TransferenciaResponse;
import com.realize.realize_api.service.TransferenciaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(ApiPaths.PATH_TRANSFERENCIAS)
@Tag(name = "Transferências", description = "Transferência entre contas e consulta")
@RequiredArgsConstructor
public class TransferenciaController {

    private final TransferenciaService transferService;

    @PostMapping
    @Operation(summary = "Realizar transferência")
    public TransferenciaResponse transfer(@Valid @RequestBody TransferenciaRequest request) {
        return transferService.transfer(request);
    }

    @GetMapping("/" + ApiPaths.SEGMENT_CONTA + "/{" + ApiPaths.PATH_PARAM_CONTA_UUID + "}")
    @Operation(summary = "Listar transferências da conta")
    public List<TransferenciaResponse> listByAccount(@PathVariable(ApiPaths.PATH_PARAM_CONTA_UUID) UUID accountUuid) {
        return transferService.listByAccount(accountUuid);
    }
}

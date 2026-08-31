package com.realize.realize_api.controller;

import com.realize.realize_api.constant.ApiPaths;
import com.realize.realize_api.dto.ContaRequest;
import com.realize.realize_api.dto.ContaResponse;
import com.realize.realize_api.dto.MovimentacaoResponse;
import com.realize.realize_api.service.ContaService;
import com.realize.realize_api.service.TransferenciaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(ApiPaths.PATH_CONTAS)
@Tag(name = "Contas", description = "Gestão de contas e movimentações")
@RequiredArgsConstructor
public class ContaController {

    private final ContaService accountService;
    private final TransferenciaService transferService;

    @GetMapping
    @Operation(summary = "Listar contas")
    public List<ContaResponse> findAll() {
        return accountService.findAll();
    }

    @GetMapping("/{" + ApiPaths.PATH_PARAM_UUID + "}")
    @Operation(summary = "Buscar conta por UUID")
    public ContaResponse findByUuid(@PathVariable(ApiPaths.PATH_PARAM_UUID) UUID uuid) {
        return accountService.findByUuid(uuid);
    }

    @GetMapping("/{" + ApiPaths.PATH_PARAM_UUID + "}/" + ApiPaths.SEGMENT_MOVIMENTACOES)
    @Operation(summary = "Listar movimentações da conta")
    public List<MovimentacaoResponse> getMovements(@PathVariable(ApiPaths.PATH_PARAM_UUID) UUID uuid) {
        return transferService.listMovementsByAccount(uuid);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cadastrar nova conta")
    public ContaResponse create(@Valid @RequestBody ContaRequest request) {
        return accountService.create(request);
    }
}

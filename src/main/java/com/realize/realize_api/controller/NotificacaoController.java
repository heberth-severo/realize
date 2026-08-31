package com.realize.realize_api.controller;

import com.realize.realize_api.constant.ApiPaths;
import com.realize.realize_api.domain.Notificacao;
import com.realize.realize_api.service.NotificacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping(ApiPaths.PATH_NOTIFICACOES)
@Tag(name = "Notificações", description = "Consulta de notificações por conta")
@RequiredArgsConstructor
public class NotificacaoController {

    private final NotificacaoService notificationService;

    @GetMapping("/" + ApiPaths.SEGMENT_CONTA + "/{" + ApiPaths.PATH_PARAM_CONTA_UUID + "}")
    @Operation(summary = "Listar notificações da conta")
    public List<Map<String, Object>> listByAccount(@PathVariable(ApiPaths.PATH_PARAM_CONTA_UUID) UUID accountUuid) {
        return notificationService.findByAccountUuid(accountUuid).stream()
                .map(this::toMap)
                .collect(Collectors.toList());
    }

    private Map<String, Object> toMap(Notificacao n) {
        return Map.of(
                "uuid", n.getUuid().toString(),
                "mensagem", n.getMensagem(),
                "enviadoEm", n.getEnviadoEm().toString()
        );
    }
}

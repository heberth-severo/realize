package com.realize.realize_api.constant;

public final class ApiPaths {

    public static final String API_BASE = "/api";

    public static final String RESOURCE_CONTAS = "contas";
    public static final String RESOURCE_TRANSFERENCIAS = "transferencias";
    public static final String RESOURCE_NOTIFICACOES = "notificacoes";

    public static final String PATH_CONTAS = API_BASE + "/" + RESOURCE_CONTAS;
    public static final String PATH_TRANSFERENCIAS = API_BASE + "/" + RESOURCE_TRANSFERENCIAS;
    public static final String PATH_NOTIFICACOES = API_BASE + "/" + RESOURCE_NOTIFICACOES;

    public static final String PATH_PARAM_UUID = "uuid";
    public static final String PATH_PARAM_CONTA_UUID = "contaUuid";

    public static final String SEGMENT_CONTA = "conta";
    public static final String SEGMENT_MOVIMENTACOES = "movimentacoes";

    private ApiPaths() {
    }
}

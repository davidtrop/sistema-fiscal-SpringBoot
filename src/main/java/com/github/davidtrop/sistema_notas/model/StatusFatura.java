package com.github.davidtrop.sistema_notas.model;

public enum StatusFatura {
    RECEBIDA,
    VALIDADA,
    ERRO_VALIDACAO,
    PERSISTIDA,
    NF_EMISSAO_PENDENTE,
    NF_EMITIDA,
    NOTIFICACAO_ENVIADA,
    FALHA_PERMANENTE_EMISSAO_NF,
    FALHA_NOTIFICACAO
}
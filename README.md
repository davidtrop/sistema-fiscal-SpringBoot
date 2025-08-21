# Sistema Assíncrono de Processamento de Faturas com Tolerância a Falhas e Observabilidade

## Contexto

    Uma empresa de serviços precisa de um sistema robusto e escalável para processar faturas eletrônicas enviadas por diferentes fontes. Cada fatura passa por etapas como validação, persistência, emissão de nota fiscal, e envio de notificação ao cliente.

## Funcionalidades

    1. A aplicação expõe uma API REST para receber lotes de faturas (até 100 por requisição).
    2. Cada fatura passa pelas seguintes etapas:
        • Validação (campos obrigatórios, CNPJ válido, total positivo, etc.).
        • Persistência em banco de dados MongoDB.
        • Emissão de nota fiscal (chamada simulada para API externa).
        • Envio de notificação simulado via Kafka.
    3. As etapas ocorrerem de forma assíncrona e desacoplada, utilizando filas ou workers.
    4. Em caso de falhas temporárias, o sistema tenta novamente (retry com backoff).
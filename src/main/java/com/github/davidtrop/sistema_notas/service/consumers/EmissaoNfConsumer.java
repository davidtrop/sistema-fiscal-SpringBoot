package com.github.davidtrop.sistema_notas.service.consumers;

import com.github.davidtrop.sistema_notas.model.Fatura;
import com.github.davidtrop.sistema_notas.model.StatusFatura;
import com.github.davidtrop.sistema_notas.repository.FaturaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.retrytopic.TopicSuffixingStrategy;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.retry.annotation.Backoff;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

@Service
public class EmissaoNfConsumer {
    private static final Logger log = LoggerFactory.getLogger(EmissaoNfConsumer.class);

    private final FaturaRepository faturaRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final RestTemplate restTemplate;
    private final String topicoParaNotificacao;
    private final String apiUrl;

    public EmissaoNfConsumer(
            FaturaRepository faturaRepository,
            KafkaTemplate<String, String> kafkaTemplate,
            @Value("${app.kafka.topics.faturas-para-notificacao}") String topicoParaNotificacao,
            @Value("${api.externa.nf.url}") String apiUrl
    ) {
        this.faturaRepository = faturaRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.topicoParaNotificacao = topicoParaNotificacao;
        this.apiUrl = apiUrl;
        this.restTemplate = new RestTemplate();
    }

    @RetryableTopic(
            attempts = "4", // 1 tentativa original + 3 retentativas
            backoff = @Backoff(delay = 1000, multiplier = 2.0), // 1s, 2s, 4s
            include = {HttpServerErrorException.class}, // Tenta novamente apenas para erros 5xx
            topicSuffixingStrategy = TopicSuffixingStrategy.SUFFIX_WITH_INDEX_VALUE
    )
    @KafkaListener(topics = "${app.kafka.topics.faturas-para-emissao}")
    public void consumir(String idFaturaCliente, @Header(KafkaHeaders.RECEIVED_TOPIC) String topic) {
        log.info("Recebida fatura {} do tópico {} para emissão de NF.", idFaturaCliente, topic);

        Fatura fatura = faturaRepository.findByIdFaturaCliente(idFaturaCliente)
                .orElseThrow(() -> new IllegalStateException("Fatura não encontrada: " + idFaturaCliente));

        fatura.setStatus(StatusFatura.NF_EMISSAO_PENDENTE);
        faturaRepository.save(fatura);

        try {
            // Simula chamada a uma API externa
            // Para testar o retry, esta API deve retornar um erro 5xx
            log.info("Chamando API externa para emissão da NF da fatura {}", idFaturaCliente);
            // restTemplate.postForEntity(apiUrl, fatura, String.class);
            // Simulando falha para teste
            if (System.currentTimeMillis() % 2 == 0) { // Simula falha 50% das vezes
                throw new HttpServerErrorException(org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE);
            }

            fatura.setStatus(StatusFatura.NF_EMITIDA);
            faturaRepository.save(fatura);
            log.info("NF emitida para fatura {}. Enviando para notificação.", idFaturaCliente);
            kafkaTemplate.send(topicoParaNotificacao, idFaturaCliente);

        } catch (Exception e) {
            log.error("Erro ao tentar emitir NF para fatura {}: {}", idFaturaCliente, e.getMessage());
            throw e; // Re-lança a exceção para o Spring Kafka acionar o retry
        }
    }

    @DltHandler
    public void handleDlt(String idFaturaCliente, @Header(KafkaHeaders.RECEIVED_TOPIC) String topic) {
        log.error("FALHA PERMANENTE: Fatura {} movida para DLT do tópico {}. Todas as tentativas falharam.", idFaturaCliente, topic);
        Fatura fatura = faturaRepository.findByIdFaturaCliente(idFaturaCliente)
                .orElse(null);
        if (fatura != null) {
            fatura.setStatus(StatusFatura.FALHA_PERMANENTE_EMISSAO_NF);
            fatura.setDetalhesErro("Não foi possível emitir a nota fiscal após múltiplas tentativas.");
            faturaRepository.save(fatura);
        }
    }
}
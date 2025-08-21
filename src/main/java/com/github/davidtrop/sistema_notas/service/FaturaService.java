package com.github.davidtrop.sistema_notas.service;

import com.github.davidtrop.sistema_notas.dto.FaturaDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FaturaService {
    private static final Logger log = LoggerFactory.getLogger(FaturaService.class);

    private final KafkaTemplate<String, FaturaDTO> kafkaTemplate;
    private final String topicoFaturasRecebidas;

    public FaturaService(
            KafkaTemplate<String, FaturaDTO> kafkaTemplate,
            @Value("${app.kafka.topics.faturas-recebidas}") String topicoFaturasRecebidas
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.topicoFaturasRecebidas = topicoFaturasRecebidas;
    }

    public void processarLote(List<FaturaDTO> faturas) {
        faturas.forEach(fatura -> {
            log.info("Enviando fatura {} para o tópico {}", fatura.getIdFaturaCliente(), topicoFaturasRecebidas);
            kafkaTemplate.send(topicoFaturasRecebidas, fatura.getIdFaturaCliente(), fatura);
        });
    }
}
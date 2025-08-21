package com.github.davidtrop.sistema_notas.service.consumers;

import com.github.davidtrop.sistema_notas.dto.FaturaDTO;
import com.github.davidtrop.sistema_notas.model.Fatura;
import com.github.davidtrop.sistema_notas.model.StatusFatura;
import com.github.davidtrop.sistema_notas.repository.FaturaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class ValidacaoPersistenceConsumer {
    private static final Logger log = LoggerFactory.getLogger(ValidacaoPersistenceConsumer.class);

    private final FaturaRepository faturaRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final String topicoParaEmissao;

    public ValidacaoPersistenceConsumer(FaturaRepository faturaRepository,
                                        KafkaTemplate<String, String> kafkaTemplate,
                                        @Value("${app.kafka.topics.faturas-para-emissao}") String topicoParaEmissao) {
        this.faturaRepository = faturaRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.topicoParaEmissao = topicoParaEmissao;
    }

    @KafkaListener(topics = "${app.kafka.topics.faturas-recebidas}", containerFactory = "kafkaListenerContainerFactory")
    public void consumir(FaturaDTO dto) {
        log.info("Recebida fatura para validação e persistência: {}", dto.getIdFaturaCliente());

        // Simula validação de CNPJ
        boolean isCnpjValido = dto.getCnpjCliente() != null && !dto.getCnpjCliente().endsWith("0000");

        Fatura fatura = new Fatura();
        fatura.setIdFaturaCliente(dto.getIdFaturaCliente());
        fatura.setCnpjCliente(dto.getCnpjCliente());
        fatura.setValorTotal(dto.getValorTotal());
        fatura.setDescricao(dto.getDescricao());

        if (isCnpjValido) {
            fatura.setStatus(StatusFatura.VALIDADA);
            faturaRepository.save(fatura);
            log.info("Fatura {} validada e persistida. Enviando para emissão de NF.", fatura.getIdFaturaCliente());
            kafkaTemplate.send(topicoParaEmissao, fatura.getIdFaturaCliente());
        } else {
            fatura.setStatus(StatusFatura.ERRO_VALIDACAO);
            fatura.setDetalhesErro("CNPJ inválido.");
            faturaRepository.save(fatura);
            log.error("Fatura {} possui dados inválidos. Processo encerrado para esta fatura.", fatura.getIdFaturaCliente());
        }
    }
}
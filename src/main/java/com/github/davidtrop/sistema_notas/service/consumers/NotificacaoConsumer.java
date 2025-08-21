package com.github.davidtrop.sistema_notas.service.consumers;

import com.github.davidtrop.sistema_notas.model.Fatura;
import com.github.davidtrop.sistema_notas.model.StatusFatura;
import com.github.davidtrop.sistema_notas.repository.FaturaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class NotificacaoConsumer {
    private static final Logger log = LoggerFactory.getLogger(NotificacaoConsumer.class);

    private final FaturaRepository faturaRepository;

    public NotificacaoConsumer(FaturaRepository faturaRepository) {
        this.faturaRepository = faturaRepository;
    }

    @KafkaListener(topics = "${app.kafka.topics.faturas-para-notificacao}")
    public void consumir(String idFaturaCliente) {
        log.info("Recebida fatura {} para envio de notificação.", idFaturaCliente);

        Fatura fatura = faturaRepository.findByIdFaturaCliente(idFaturaCliente)
                .orElseThrow(() -> new IllegalStateException("Fatura não encontrada para notificação: " + idFaturaCliente));

        try {
            // SIMULAÇÃO: Aqui iria o código para enviar um e-mail, SMS ou push.
            log.info(">>> NOTIFICAÇÃO: E-mail enviado para cliente do CNPJ {} sobre a fatura {}.",
                    fatura.getCnpjCliente(), fatura.getIdFaturaCliente());

            fatura.setStatus(StatusFatura.NOTIFICACAO_ENVIADA);
            log.info("Processo da fatura {} finalizado com sucesso.", idFaturaCliente);
        } catch (Exception e) {
            log.error("Falha ao enviar notificação para fatura {}: {}", idFaturaCliente, e.getMessage());
            fatura.setStatus(StatusFatura.FALHA_NOTIFICACAO);
            fatura.setDetalhesErro("Erro no serviço de notificação: " + e.getMessage());
        } finally {
            faturaRepository.save(fatura);
        }
    }
}
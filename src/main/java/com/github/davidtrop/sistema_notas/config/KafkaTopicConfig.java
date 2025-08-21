package com.github.davidtrop.sistema_notas.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Value("${app.kafka.topics.faturas-recebidas}")
    private String faturasRecebidasTopic;

    @Value("${app.kafka.topics.faturas-para-emissao}")
    private String faturasParaEmissaoTopic;

    @Value("${app.kafka.topics.faturas-para-notificacao}")
    private String faturasParaNotificacaoTopic;

    @Bean
    public NewTopic faturasRecebidas() {
        return TopicBuilder.name(faturasRecebidasTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic faturasParaEmissao() {
        return TopicBuilder.name(faturasParaEmissaoTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic faturasParaNotificacao() {
        return TopicBuilder.name(faturasParaNotificacaoTopic)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
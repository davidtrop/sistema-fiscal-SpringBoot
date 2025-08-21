package com.github.davidtrop.sistema_notas.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Document(collection = "faturasdb")
@Data
@NoArgsConstructor
public class Fatura {

    @Id
    @Indexed(unique = true)
    private String id;

    private String idFaturaCliente;
    private String cnpjCliente;
    private BigDecimal valorTotal;
    private String descricao;
    private StatusFatura status;
    private String detalhesErro;
    private LocalDateTime dataCriacao = LocalDateTime.now();
    private LocalDateTime dataUltimaAtualizacao = LocalDateTime.now();
}